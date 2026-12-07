package com.pgconnect.app.resident.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.auth.data.AuthRepository
import com.pgconnect.app.auth.domain.UserMe
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.data.ResidentRepository
import com.pgconnect.app.resident.domain.DashboardResponse
import com.pgconnect.app.resident.domain.RoomResponse
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.ValueRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Profile: the signed-in resident's identity, contact and PG/room membership. */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    SheetScreenScaffold(
        title = "Profile",
        subtitle = "Your account and membership",
        onBack = onBack,
        modifier = Modifier.testTag("profile-screen"),
    ) {
        when {
            uiState.isLoading -> LoadingSkeleton(rows = 3, label = "Loading your profile")
            uiState.error != null && uiState.me == null -> ErrorState(
                title = "Couldn't load your profile",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.load() },
            )
            else -> {
                val me = uiState.me
                SectionTitle("Account")
                NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
                    Column(
                        modifier = Modifier.padding(PgSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                    ) {
                        ValueRow("Name", uiState.name.ifBlank { "Not set" })
                        ValueRow("Role", me?.role?.replaceFirstChar { it.uppercase() } ?: "Resident")
                        ValueRow("Email", me?.email?.ifBlank { "Not provided" } ?: "Not provided")
                        ValueRow("Phone", me?.phone?.ifBlank { "Not added" } ?: "Not added")
                        ValueRow("Status", me?.status?.replace('_', ' ')?.replaceFirstChar { it.uppercase() } ?: "—")
                    }
                }

                SectionTitle("PG membership")
                NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
                    Column(
                        modifier = Modifier.padding(PgSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                    ) {
                        ValueRow("PG", uiState.dashboard?.pgName?.ifBlank { "Not assigned" } ?: "Not assigned")
                        ValueRow("Room", uiState.room?.roomNumber?.ifBlank { "Not allocated" } ?: "Not allocated")
                        ValueRow("Bed", uiState.room?.bedLabel?.ifBlank { "—" } ?: "—")
                        ValueRow("Staying since", uiState.room?.startDate?.ifBlank { "—" } ?: "—")
                        ValueRow("Monthly rent", "₹${(uiState.room?.rentPaise ?: 0L) / 100}")
                    }
                }

                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }
            }
        }
    }
}

data class ProfileUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val me: UserMe? = null,
    val dashboard: DashboardResponse? = null,
    val room: RoomResponse? = null,
    val name: String = "",
)

@HiltViewModel
class ProfileViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val residentRepository: ResidentRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(ProfileUiState())
        val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

        fun load() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val meResult = authRepository.getMe()
                val dashboard = runCatching { residentRepository.getDashboard() }.getOrNull()
                val room = runCatching { residentRepository.getMyRoom() }.getOrNull()
                val me = meResult.getOrNull()
                val greetingName = dashboard?.greeting
                    ?.removePrefix("Hello, ")
                    ?.trim()
                    .orEmpty()
                _uiState.value = ProfileUiState(
                    isLoading = false,
                    error = meResult.exceptionOrNull()?.message,
                    me = me,
                    dashboard = dashboard,
                    room = room,
                    name = greetingName.ifBlank { me?.email?.substringBefore('@').orEmpty() },
                )
            }
        }
    }
