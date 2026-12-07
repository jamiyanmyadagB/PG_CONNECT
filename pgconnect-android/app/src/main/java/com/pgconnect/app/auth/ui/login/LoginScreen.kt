package com.pgconnect.app.auth.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.auth.domain.AuthRole
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.components.NeuTextField
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Minimalist sign-in screen: a single role dropdown plus a clean credential card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: (role: String, status: String) -> Unit = { _, _ -> },
) {
    val uiState by viewModel.uiState.collectAsState()
    val palette = LocalRolePalette.current
    var roleExpanded by remember { mutableStateOf(false) }

    WaveSheetScaffold(
        modifier = Modifier.testTag("login-screen"),
        header = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
            ) {
                Icon(
                    painter = painterResource(PgIcons.Cloud),
                    contentDescription = null,
                    tint = palette.onDark.compose,
                    modifier = Modifier.size(PgSize.iconMd),
                )
                Text("PGConnect", style = PgType.title, color = PgPalette.OnDark.compose)
            }
            Spacer(Modifier.height(PgSpacing.md))
            Text(
                text = "Welcome back",
                style = PgType.display,
                color = PgPalette.OnDark.compose,
            )
            Text(
                text = "Smarter PG management. Happier stays.",
                style = PgType.body,
                color = PgPalette.OnDarkSecondary.compose,
            )
        },
        body = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = PgSpacing.md)
                    .padding(top = PgSpacing.md, bottom = PgSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(PgSpacing.md),
            ) {
                NeuSurface(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = PgRadius.glass,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(PgSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(PgSpacing.md),
                    ) {
                        Text(
                            text = "Sign in",
                            style = PgType.headline,
                            color = PgPalette.TextPrimary.compose,
                        )
                        Text(
                            text = roleHelper(uiState.selectedRole),
                            style = PgType.body,
                            color = PgPalette.TextSecondary.compose,
                        )

                        ExposedDropdownMenuBox(
                            expanded = roleExpanded,
                            onExpandedChange = { roleExpanded = !roleExpanded },
                        ) {
                            OutlinedTextField(
                                value = uiState.selectedRole.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Role") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(androidx.compose.material3.ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            )
                            ExposedDropdownMenu(
                                expanded = roleExpanded,
                                onDismissRequest = { roleExpanded = false },
                            ) {
                                AuthRole.entries.forEach { role ->
                                    DropdownMenuItem(
                                        text = { Text(role.displayName) },
                                        onClick = {
                                            viewModel.selectRole(role)
                                            roleExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        when (uiState.step) {
                            LoginStep.ROLE_SELECT -> {
                                PrimaryButton(
                                    text = "Continue",
                                    enabled = true,
                                    onClick = { viewModel.proceedToCode() },
                                )
                            }
                            LoginStep.CODE -> {
                                NeuTextField(
                                    value = uiState.code,
                                    onValueChange = { viewModel.updateCode(it) },
                                    label = "Login code",
                                    placeholder = "e.g. PG12345",
                                    leadingIcon = PgIcons.Document,
                                    isError = uiState.error != null,
                                    supportingText = uiState.error,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                PrimaryButton(
                                    text = if (uiState.isLoading) "Signing in…" else "Sign in",
                                    enabled = !uiState.isLoading && uiState.code.isNotBlank(),
                                    onClick = { viewModel.login() },
                                    showSpinner = uiState.isLoading,
                                )
                            }
                        }
                    }
                }

                DemoCodesHint()
            }
        },
    )

    if (uiState.showRoleMismatch) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissRoleMismatch() },
            title = { Text("Signed in as ${uiState.serverRole}") },
            text = {
                Text(
                    "You selected ${uiState.selectedRole.displayName} but your account is " +
                        "${uiState.serverRole}. You will be routed to the ${uiState.serverRole} dashboard.",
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

    if (uiState.serverRole != null && !uiState.showRoleMismatch && uiState.step == LoginStep.CODE) {
        LaunchedEffect(uiState.serverRole) {
            onLoginSuccess(uiState.serverRole!!, "ACTIVE")
        }
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    showSpinner: Boolean = false,
) {
    val palette = LocalRolePalette.current
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(PgSize.minTouchTarget),
        shape = androidx.compose.foundation.shape.CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.strong.compose,
            contentColor = palette.onStrong.compose,
            disabledContainerColor = palette.strong.compose.copy(alpha = 0.35f),
            disabledContentColor = palette.onStrong.compose.copy(alpha = 0.7f),
        ),
    ) {
        if (showSpinner) {
            CircularProgressIndicator(
                modifier = Modifier.size(PgSize.iconMd),
                color = palette.onStrong.compose,
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.size(PgSpacing.xs))
        }
        Text(text = text, style = PgType.bodyStrong)
    }
}

@Composable
private fun DemoCodesHint() {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = "Demo codes  PG12345 · PG12346 · CTK2001 · OWN1001",
            style = PgType.caption,
            color = PgPalette.TextSecondary.compose,
            textAlign = TextAlign.Center,
        )
    }
}

private fun roleHelper(role: AuthRole): String =
    when (role) {
        AuthRole.RESIDENT -> "Track rent, raise complaints and follow your PG notices."
        AuthRole.CARETAKER -> "Manage residents, rooms and maintenance in one place."
        AuthRole.OWNER -> "See revenue, occupancy and caretaker performance at a glance."
    }
