package com.pgconnect.app.auth.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.auth.domain.AuthRole
import com.pgconnect.app.auth.domain.LoginStep
import com.pgconnect.app.designsystem.components.NeuTextField

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: (role: String, status: String) -> Unit = { _, _ -> },
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (uiState.step == LoginStep.ROLE_SELECT || uiState.step == LoginStep.EMAIL) {
            RoleTabRow(
                selectedRole = uiState.selectedRole,
                onRoleSelected = { viewModel.selectRole(it) },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        when (uiState.step) {
            LoginStep.ROLE_SELECT -> {
                RoleSelectContent(
                    role = uiState.selectedRole,
                    onContinue = { viewModel.proceedToEmail() },
                )
            }
            LoginStep.EMAIL -> {
                EmailContent(
                    email = uiState.email,
                    onEmailChange = { viewModel.updateEmail(it) },
                    onRequestOtp = { viewModel.requestOtp() },
                    onRegister = { mode, email, pgCode, inviteCode ->
                        viewModel.register(mode, email, pgCode, inviteCode)
                    },
                    isLoading = uiState.isLoading,
                    error = uiState.error,
                    selectedRole = uiState.selectedRole,
                )
            }
            LoginStep.OTP -> {
                OtpContent(
                    otp = uiState.otp,
                    onOtpChange = { viewModel.updateOtp(it) },
                    onVerify = { viewModel.verifyOtp() },
                    isLoading = uiState.isLoading,
                    error = uiState.error,
                    attemptsLeft = uiState.otpAttemptsLeft,
                    resendTimer = uiState.resendTimerSeconds,
                )
            }
        }

        if (uiState.showRoleMismatch) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissRoleMismatch() },
                title = { Text("Signed in as ${uiState.serverRole}") },
                text = {
                    Text(
                        "You selected ${uiState.selectedRole.displayName} but your account is ${uiState.serverRole}. You will be routed to the ${uiState.serverRole} dashboard.",
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.dismissRoleMismatch()
                        onLoginSuccess(uiState.serverRole ?: "", "ACTIVE")
                    }) { Text("Continue") }
                },
            )
        }

        if (uiState.serverRole != null && !uiState.showRoleMismatch && uiState.step == LoginStep.OTP) {
            LaunchedEffect(uiState.serverRole) {
                onLoginSuccess(uiState.serverRole!!, "ACTIVE")
            }
        }
    }
}

@Composable
private fun RoleTabRow(
    selectedRole: AuthRole,
    onRoleSelected: (AuthRole) -> Unit,
) {
    TabRow(selectedTabIndex = selectedRole.ordinal) {
        AuthRole.entries.forEach { role ->
            Tab(
                selected = selectedRole == role,
                onClick = { onRoleSelected(role) },
                text = { Text(role.displayName) },
            )
        }
    }
}

@Composable
private fun RoleSelectContent(
    role: AuthRole,
    onContinue: () -> Unit,
) {
    val helperText = when (role) {
        AuthRole.RESIDENT -> "Join your PG with a code from your caretaker or owner."
        AuthRole.CARETAKER -> "Accept an invite code from your PG owner."
        AuthRole.OWNER -> "Create your PG and manage everything."
    }

    Text(text = helperText, style = MaterialTheme.typography.bodyLarge)
    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = onContinue) {
        Text("Continue")
    }
}

@Composable
private fun EmailContent(
    email: String,
    onEmailChange: (String) -> Unit,
    onRequestOtp: () -> Unit,
    onRegister: (String, String, String?, String?) -> Unit,
    isLoading: Boolean,
    error: String?,
    selectedRole: AuthRole,
) {
    NeuTextField(
        value = email,
        onValueChange = onEmailChange,
        label = "Email",
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(8.dp))

    Button(
        onClick = onRequestOtp,
        enabled = !isLoading && email.isNotBlank(),
        modifier = Modifier.weight(1f),
    ) {
        Text(if (isLoading) "Sending..." else "Send OTP")
    }

    error?.let {
        Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun OtpContent(
    otp: String,
    onOtpChange: (String) -> Unit,
    onVerify: () -> Unit,
    isLoading: Boolean,
    error: String?,
    attemptsLeft: Int,
    resendTimer: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        repeat(6) { index ->
            OutlinedTextField(
                value = if (index < otp.length) otp[index].toString() else "",
                onValueChange = { newValue ->
                    if (newValue.length <= 1) {
                        val newOtp = otp.padEnd(6, ' ').toCharArray()
                        if (newValue.isNotEmpty()) {
                            newOtp[index] = newValue[0]
                        } else {
                            newOtp[index] = ' '
                        }
                        onOtpChange(String(newOtp).trim())
                    }
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(text = "Attempts left: $attemptsLeft", style = MaterialTheme.typography.bodySmall)

    if (resendTimer > 0) {
        Text(text = "Resend in ${resendTimer}s", style = MaterialTheme.typography.bodySmall)
    }

    Spacer(modifier = Modifier.height(16.dp))
    Button(
        onClick = onVerify,
        enabled = !isLoading && otp.length == 6,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(if (isLoading) "Verifying..." else "Verify")
    }

    error?.let {
        Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
    }
}
