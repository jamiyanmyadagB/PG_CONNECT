package com.pgconnect.app.resident.ui.notices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.resident.data.ResidentRepository
import com.pgconnect.app.resident.domain.ComplaintResponse
import com.pgconnect.app.resident.domain.NoticeResponse
import com.pgconnect.app.resident.ui.complaints.isResolved
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.StatusPill
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Notices: PG announcements plus the resident's resolved complaint history with real timestamps. */
@Composable
fun NoticesScreen(
    viewModel: NoticesViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    SheetScreenScaffold(
        title = "Notices",
        subtitle = "Announcements and resolved complaints",
        onBack = onBack,
        modifier = Modifier.testTag("notices-screen"),
    ) {
        when {
            uiState.isLoading -> LoadingSkeleton(rows = 3, label = "Loading notices")
            uiState.error != null && uiState.notices.isEmpty() && uiState.resolved.isEmpty() -> ErrorState(
                title = "Couldn't load notices",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.load() },
            )
            else -> {
                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }

                SectionTitle("PG announcements")
                if (uiState.notices.isEmpty()) {
                    EmptyState(
                        icon = PgIcons.Bell,
                        title = "No announcements yet",
                        message = "Notices from your PG owner or caretaker will appear here.",
                    )
                } else {
                    uiState.notices.forEach { notice -> NoticeCard(notice) }
                }

                SectionTitle("Resolved complaints history")
                if (uiState.resolved.isEmpty()) {
                    EmptyState(
                        icon = PgIcons.Check,
                        title = "Nothing solved yet",
                        message = "When a complaint is resolved it moves here with the dates it was raised and solved.",
                    )
                } else {
                    uiState.resolved.forEach { complaint -> ResolvedComplaintCard(complaint) }
                }
            }
        }
    }
}

@Composable
private fun NoticeCard(notice: NoticeResponse) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = notice.title.ifBlank { "Notice" },
                    style = PgType.title,
                    color = PgPalette.TextPrimary.compose,
                    modifier = Modifier.weight(1f),
                )
                if (notice.type.isNotEmpty()) {
                    StatusPill(
                        label = notice.type.replace('_', ' ').replaceFirstChar { it.uppercase() },
                        tint = PgPalette.Info,
                        icon = PgIcons.Document,
                    )
                }
            }
            if (notice.body.isNotEmpty()) {
                Text(text = notice.body, style = PgType.body, color = PgPalette.TextSecondary.compose)
            }
            if (notice.publishedAt.isNotEmpty()) {
                Text(text = notice.publishedAt, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
        }
    }
}

@Composable
private fun ResolvedComplaintCard(complaint: ComplaintResponse) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = complaint.complaintId.ifBlank { "Complaint" },
                    style = PgType.bodyStrong,
                    color = PgPalette.TextPrimary.compose,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                StatusPill(
                    label = complaint.status.replace('_', ' ').replaceFirstChar { it.uppercase() },
                    tint = PgPalette.Paid,
                    icon = PgIcons.Check,
                )
            }
            Text(
                text = complaint.description,
                style = PgType.body,
                color = PgPalette.TextPrimary.compose,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Submitted: ${complaint.createdAt.ifBlank { "—" }}",
                style = PgType.caption,
                color = PgPalette.TextSecondary.compose,
            )
            Text(
                text = "Solved: ${complaint.resolvedAt ?: complaint.updatedAt.ifBlank { "—" }}",
                style = PgType.caption,
                color = PgPalette.Paid.compose,
            )
        }
    }
}

data class NoticesUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val notices: List<NoticeResponse> = emptyList(),
    val resolved: List<ComplaintResponse> = emptyList(),
)

@HiltViewModel
class NoticesViewModel
    @Inject
    constructor(
        private val repository: ResidentRepository,
        private val residentApi: ResidentApi,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(NoticesUiState())
        val uiState: StateFlow<NoticesUiState> = _uiState.asStateFlow()

        fun load() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val noticesResult = runCatching { repository.getNotices() }
                val complaintsResult = runCatching { residentApi.getComplaints() }
                _uiState.value = NoticesUiState(
                    isLoading = false,
                    error = (noticesResult.exceptionOrNull() ?: complaintsResult.exceptionOrNull())?.message,
                    notices = noticesResult.getOrElse { emptyList() }.sortedByDescending { it.publishedAt },
                    resolved = complaintsResult.getOrElse { emptyList() }.filter { isResolved(it.status) },
                )
            }
        }
    }
