package com.pgconnect.app.resident.ui.more

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.components.NeuTextField
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * More: PG feedback submission plus the utility entry points that do not have their own primary
 * button (house rules, emergency contacts, help, profile, settings and log out).
 */
@Composable
fun MoreScreen(
    onBack: (() -> Unit)? = null,
    onProfile: () -> Unit = {},
    onSettings: () -> Unit = {},
    onHouseRules: () -> Unit = {},
    onEmergencyContacts: () -> Unit = {},
    onHelp: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: MoreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var feedback by remember { mutableStateOf("") }

    SheetScreenScaffold(
        title = "More",
        subtitle = "Feedback, help and account",
        onBack = onBack,
        modifier = Modifier.testTag("more-screen"),
    ) {
        SectionTitle("Share PG feedback")
        NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
            Column(
                modifier = Modifier.padding(PgSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
            ) {
                Text(
                    text = "Tell your PG what's working and what could be better.",
                    style = PgType.body,
                    color = PgPalette.TextSecondary.compose,
                )
                NeuTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = "Your feedback",
                    placeholder = "e.g. Please add a water cooler on the second floor",
                    singleLine = false,
                    leadingIcon = PgIcons.Document,
                )
                Button(
                    onClick = {
                        viewModel.submitFeedback(feedback.trim())
                        feedback = ""
                    },
                    enabled = feedback.isNotBlank() && !uiState.isSubmitting,
                    shape = PgRadius.pillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalRolePalette.current.strong.compose,
                        contentColor = LocalRolePalette.current.onStrong.compose,
                    ),
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
                ) {
                    Text(
                        text = if (uiState.isSubmitting) "Sending…" else "Submit feedback",
                        style = PgType.label,
                    )
                }
                uiState.confirmation?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Paid.compose)
                }
                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }
            }
        }

        SectionTitle("Account")
        SettingsRow(
            icon = PgIcons.Users,
            label = "Profile",
            caption = "Your details and PG membership",
            onClick = onProfile,
        )
        SettingsRow(
            icon = PgIcons.Wrench,
            label = "Settings",
            caption = "Notifications, app info and effects",
            onClick = onSettings,
        )

        SectionTitle("Help & information")
        SettingsRow(
            icon = PgIcons.Document,
            label = "House rules",
            caption = "Quiet hours, visitors and shared spaces",
            onClick = onHouseRules,
        )
        SettingsRow(
            icon = PgIcons.Alert,
            label = "Emergency contacts",
            caption = "Caretaker, owner and local helplines",
            onClick = onEmergencyContacts,
        )
        SettingsRow(
            icon = PgIcons.Bell,
            label = "Help & support",
            caption = "Get help using PGConnect",
            onClick = onHelp,
        )

        SectionTitle("Session")
        SettingsRow(
            icon = PgIcons.CloudOff,
            label = "Log out",
            caption = "Sign out of this device",
            onClick = onLogout,
        )
    }
}

@Composable
private fun SettingsRow(
    @DrawableRes icon: Int,
    label: String,
    caption: String,
    onClick: () -> Unit,
) {
    val palette = LocalRolePalette.current
    NeuSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        depth = NeuDepth.Light,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PgSpacing.md, vertical = PgSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.fill.compose.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = palette.strong.compose,
                    modifier = Modifier.size(PgSize.iconMd),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(text = label, style = PgType.bodyStrong, color = PgPalette.TextPrimary.compose)
                Text(text = caption, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
            Icon(
                painter = painterResource(PgIcons.ChevronRight),
                contentDescription = null,
                tint = PgPalette.TextSecondary.compose,
                modifier = Modifier.size(PgSize.iconSm),
            )
        }
    }
}

data class MoreUiState(
    val isSubmitting: Boolean = false,
    val confirmation: String? = null,
    val error: String? = null,
)

@HiltViewModel
class MoreViewModel
    @Inject
    constructor(private val residentApi: ResidentApi) : ViewModel() {
        private val _uiState = MutableStateFlow(MoreUiState())
        val uiState: StateFlow<MoreUiState> = _uiState.asStateFlow()

        fun submitFeedback(message: String) {
            if (message.isBlank()) {
                _uiState.value = _uiState.value.copy(error = "Write a little feedback first.")
                return
            }
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isSubmitting = true, error = null, confirmation = null)
                try {
                    residentApi.submitFeedback("feedback", 0, message)
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        confirmation = "Thanks! Your feedback was sent to the PG team.",
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        error = e.message ?: "Couldn't send feedback. Please try again.",
                    )
                }
            }
        }
    }
