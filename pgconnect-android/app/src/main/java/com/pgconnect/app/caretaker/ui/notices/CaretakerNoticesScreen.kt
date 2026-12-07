package com.pgconnect.app.caretaker.ui.notices

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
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
import com.pgconnect.app.resident.domain.CreateNoticeRequest
import com.pgconnect.app.resident.domain.NoticeResponse
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.StatusPill
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Caretaker notices: read PG announcements and broadcast a new one to residents. */
@Composable
fun CaretakerNoticesScreen(
    viewModel: CaretakerNoticesViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.load() }

    SheetScreenScaffold(
        title = "Notices & broadcasts",
        subtitle = "Post updates for everyone in your PG",
        onBack = onBack,
        modifier = Modifier.testTag("caretaker-notices-screen"),
    ) {
        when {
            uiState.isLoading && uiState.notices.isEmpty() ->
                LoadingSkeleton(rows = 3, label = "Loading notices")
            uiState.error != null && uiState.notices.isEmpty() -> ErrorState(
                title = "Couldn't load notices",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.load() },
            )
            else -> {
                BroadcastCard(
                    title = title,
                    onTitleChange = { title = it },
                    body = body,
                    onBodyChange = { body = it },
                    submitEnabled = title.isNotBlank() && body.isNotBlank() && !uiState.isPosting,
                    onSubmit = {
                        viewModel.postNotice(title.trim(), body.trim())
                        title = ""
                        body = ""
                    },
                    status = uiState.statusMessage,
                )

                SectionTitle("Posted notices")
                if (uiState.notices.isEmpty()) {
                    EmptyState(
                        icon = PgIcons.Bell,
                        title = "No notices yet",
                        message = "Broadcasts you post will appear here and in every resident's Notices screen.",
                    )
                } else {
                    uiState.notices.forEach { notice -> CaretakerNoticeCard(notice) }
                }
            }
        }
    }
}

@Composable
private fun BroadcastCard(
    title: String,
    onTitleChange: (String) -> Unit,
    body: String,
    onBodyChange: (String) -> Unit,
    submitEnabled: Boolean,
    onSubmit: () -> Unit,
    status: String?,
) {
    val palette = LocalRolePalette.current
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            Text("Post a broadcast", style = PgType.title, color = PgPalette.TextPrimary.compose)
            Text(
                text = "Residents see this instantly under Notices.",
                style = PgType.caption,
                color = PgPalette.TextSecondary.compose,
            )
            NeuTextField(
                value = title,
                onValueChange = onTitleChange,
                label = "Title",
                placeholder = "e.g. Water tank cleaning on Sunday",
                singleLine = true,
                leadingIcon = PgIcons.Document,
            )
            NeuTextField(
                value = body,
                onValueChange = onBodyChange,
                label = "Message",
                placeholder = "What should residents know?",
                singleLine = false,
                leadingIcon = PgIcons.Bell,
            )
            status?.let { message ->
                Text(text = message, style = PgType.caption, color = PgPalette.Paid.compose)
            }
            Button(
                onClick = onSubmit,
                enabled = submitEnabled,
                shape = PgRadius.pillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.strong.compose,
                    contentColor = palette.onStrong.compose,
                ),
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
            ) {
                Text(text = "Send broadcast", style = PgType.label)
            }
        }
    }
}

@Composable
private fun CaretakerNoticeCard(notice: NoticeResponse) {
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
            if (notice.body.isNotBlank()) {
                Text(notice.body, style = PgType.body, color = PgPalette.TextSecondary.compose)
            }
            if (notice.publishedAt.isNotBlank()) {
                Text(
                    text = "Published ${notice.publishedAt}",
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                )
            }
        }
    }
}

data class CaretakerNoticesUiState(
    val isLoading: Boolean = true,
    val isPosting: Boolean = false,
    val error: String? = null,
    val statusMessage: String? = null,
    val notices: List<NoticeResponse> = emptyList(),
)

@HiltViewModel
class CaretakerNoticesViewModel
    @Inject
    constructor(private val residentApi: ResidentApi) : ViewModel() {
        private val _uiState = MutableStateFlow(CaretakerNoticesUiState())
        val uiState: StateFlow<CaretakerNoticesUiState> = _uiState.asStateFlow()

        fun load() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                try {
                    val notices = residentApi.getNotices()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        notices = notices.sortedByDescending { it.publishedAt },
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load notices",
                    )
                }
            }
        }

        fun postNotice(title: String, body: String) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isPosting = true, statusMessage = null, error = null)
                try {
                    val created = residentApi.createNotice(
                        CreateNoticeRequest(title = title, body = body),
                    )
                    _uiState.value = _uiState.value.copy(
                        isPosting = false,
                        statusMessage = "Broadcast sent to residents.",
                        notices = listOf(created) + _uiState.value.notices,
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isPosting = false,
                        statusMessage = null,
                        error = e.message ?: "Couldn't send the broadcast",
                    )
                }
            }
        }
    }
