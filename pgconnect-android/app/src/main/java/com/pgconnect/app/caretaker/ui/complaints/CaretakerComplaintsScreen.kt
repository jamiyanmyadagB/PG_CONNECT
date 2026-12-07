package com.pgconnect.app.caretaker.ui.complaints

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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.pgconnect.app.designsystem.components.PillStrip
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgColor
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.resident.domain.CategorizeResponse
import com.pgconnect.app.resident.domain.ComplaintResponse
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

private val PRIORITY_LABELS = listOf("Low", "Medium", "High")
private val PRIORITY_VALUES = listOf("low", "medium", "high")
private val STATUS_LABELS = listOf("Open", "In progress", "Resolved")
private val STATUS_VALUES = listOf("open", "in_progress", "resolved")

/**
 * Caretaker complaints: the side that owns priority. AI suggests an urgency/category, the
 * caretaker can override it and move the complaint through open → in progress → resolved.
 */
@Composable
fun CaretakerComplaintsScreen(
    viewModel: CaretakerComplaintsViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    var showResolved by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.load() }

    val visible = uiState.complaints.filter { complaint ->
        if (showResolved) isResolved(complaint.status) else !isResolved(complaint.status)
    }

    SheetScreenScaffold(
        title = "Complaints",
        subtitle = "Assign priority and update status",
        onBack = onBack,
        modifier = Modifier.testTag("caretaker-complaints-screen"),
    ) {
        PillStrip(
            items = listOf("Active", "Resolved"),
            selectedIndex = if (showResolved) 1 else 0,
            onSelect = { showResolved = it == 1 },
            label = "Complaint filter",
        )

        when {
            uiState.isLoading && uiState.complaints.isEmpty() ->
                LoadingSkeleton(rows = 3, label = "Loading complaints")
            uiState.error != null && uiState.complaints.isEmpty() -> ErrorState(
                title = "Couldn't load complaints",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.load() },
            )
            visible.isEmpty() -> EmptyState(
                icon = PgIcons.Check,
                title = if (showResolved) "No resolved complaints" else "No active complaints",
                message = if (showResolved) {
                    "Resolved complaints will be listed here once you close them."
                } else {
                    "Residents' active complaints appear here for priority assignment."
                },
            )
            else -> {
                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }
                uiState.message?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Paid.compose)
                }
                SectionTitle("${visible.size} complaints")
                visible.forEach { complaint ->
                    key(complaint.complaintId.ifBlank { complaint.id }) {
                        CaretakerComplaintCard(
                            complaint = complaint,
                            suggestion = uiState.suggestions[complaint.complaintId],
                            saving = uiState.savingId == complaint.complaintId,
                            onSuggest = { viewModel.suggest(complaint) },
                            onSave = { priority, status ->
                                viewModel.update(complaint, priority, status)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CaretakerComplaintCard(
    complaint: ComplaintResponse,
    suggestion: CategorizeResponse?,
    saving: Boolean,
    onSuggest: () -> Unit,
    onSave: (priority: String, status: String) -> Unit,
) {
    val palette = LocalRolePalette.current
    var priorityIndex by remember(complaint.complaintId) {
        mutableIntStateOf(PRIORITY_VALUES.indexOf(complaint.priority.lowercase()).coerceAtLeast(1))
    }
    var statusIndex by remember(complaint.complaintId) {
        mutableIntStateOf(STATUS_VALUES.indexOf(complaint.status.lowercase()).coerceAtLeast(0))
    }

    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    label = complaint.status.replace('_', ' ').replaceFirstChar { it.uppercase() },
                    tint = statusTint(complaint.status),
                    icon = if (isResolved(complaint.status)) PgIcons.Check else PgIcons.Wrench,
                )
                StatusPill(
                    label = complaint.priority.replaceFirstChar { it.uppercase() } + " priority",
                    tint = priorityTint(complaint.priority),
                )
            }
            Text(
                text = complaint.description,
                style = PgType.body,
                color = PgPalette.TextPrimary.compose,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            val meta = listOf(
                complaint.complaintId.ifBlank { complaint.id },
                complaint.residentId.takeIf { it.isNotBlank() }?.let { "Resident ${it.take(8)}" } ?: "",
                complaint.createdAt,
            ).filter { it.isNotEmpty() }.joinToString(" · ")
            if (meta.isNotEmpty()) {
                Text(text = meta, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onSuggest,
                    shape = PgRadius.pillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PgPalette.Info.compose,
                        contentColor = PgPalette.OnDark.compose,
                    ),
                    modifier = Modifier.sizeIn(minHeight = PgSize.minTouchTarget),
                ) {
                    Text("Ask AI", style = PgType.label)
                }
                Text(
                    text = "AI urgency / category",
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                )
            }
            suggestion?.let { result ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        label = result.category.replace('_', ' ').replaceFirstChar { it.uppercase() }
                            .ifBlank { "General" },
                        tint = PgPalette.Info,
                        icon = PgIcons.Sparkle,
                    )
                    StatusPill(
                        label = result.priority.replaceFirstChar { it.uppercase() } + " urgency",
                        tint = PgPalette.PriorityMedium,
                        icon = PgIcons.Alert,
                    )
                    Text(
                        text = "Tap AI priority to apply",
                        style = PgType.caption,
                        color = PgPalette.TextSecondary.compose,
                        modifier = Modifier.padding(start = PgSpacing.xxs),
                    )
                }
                Button(
                    onClick = { onSave(result.priority.ifBlank { complaint.priority }, complaint.status) },
                    enabled = !saving,
                    shape = PgRadius.pillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.fill.compose,
                        contentColor = palette.onFill.compose,
                    ),
                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
                ) {
                    Text("Apply AI priority", style = PgType.label)
                }
            }

            Text("Assigned priority", style = PgType.caption, color = PgPalette.TextSecondary.compose)
            PillStrip(
                items = PRIORITY_LABELS,
                selectedIndex = priorityIndex,
                onSelect = { priorityIndex = it },
                label = "Assigned priority",
            )
            Text("Status", style = PgType.caption, color = PgPalette.TextSecondary.compose)
            PillStrip(
                items = STATUS_LABELS,
                selectedIndex = statusIndex,
                onSelect = { statusIndex = it },
                label = "Complaint status",
            )
            Button(
                onClick = { onSave(PRIORITY_VALUES[priorityIndex], STATUS_VALUES[statusIndex]) },
                enabled = !saving,
                shape = PgRadius.pillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.strong.compose,
                    contentColor = palette.onStrong.compose,
                ),
                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
            ) {
                Text(text = if (saving) "Saving…" else "Save priority & status", style = PgType.label)
            }
        }
    }
}

private fun statusTint(status: String): PgColor {
    val normalized = status.lowercase()
    return when {
        isResolved(normalized) -> PgPalette.Paid
        normalized.contains("progress") -> PgPalette.Info
        else -> PgPalette.Pending
    }
}

private fun priorityTint(priority: String): PgColor =
    when (priority.lowercase()) {
        "high" -> PgPalette.PriorityHigh
        "low" -> PgPalette.PriorityLow
        else -> PgPalette.PriorityMedium
    }

data class CaretakerComplaintsUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val message: String? = null,
    val savingId: String? = null,
    val complaints: List<ComplaintResponse> = emptyList(),
    val suggestions: Map<String, CategorizeResponse> = emptyMap(),
)

@HiltViewModel
class CaretakerComplaintsViewModel
    @Inject
    constructor(private val residentApi: ResidentApi) : ViewModel() {
        private val _uiState = MutableStateFlow(CaretakerComplaintsUiState())
        val uiState: StateFlow<CaretakerComplaintsUiState> = _uiState.asStateFlow()

        fun load() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                try {
                    val complaints = residentApi.getManagedComplaints()
                    _uiState.value = _uiState.value.copy(isLoading = false, complaints = complaints)
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load complaints",
                    )
                }
            }
        }

        fun suggest(complaint: ComplaintResponse) {
            val id = complaint.complaintId.ifBlank { complaint.id }
            viewModelScope.launch {
                try {
                    val result = residentApi.categorize(complaint.description)
                    _uiState.value = _uiState.value.copy(
                        suggestions = _uiState.value.suggestions + (id to result),
                        message = null,
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        message = "AI suggestion failed; assign priority manually.",
                    )
                }
            }
        }

        fun update(complaint: ComplaintResponse, priority: String, status: String) {
            val id = complaint.complaintId.ifBlank { complaint.id }
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(savingId = id, error = null, message = null)
                try {
                    residentApi.manageComplaint(id, priority, status)
                    val refreshed = runCatching { residentApi.getManagedComplaints() }
                        .getOrElse { _uiState.value.complaints }
                    _uiState.value = _uiState.value.copy(
                        savingId = null,
                        complaints = refreshed,
                        message = "Saved $priority priority · ${status.replace('_', ' ')}.",
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        savingId = null,
                        error = e.message ?: "Couldn't save the complaint.",
                    )
                }
            }
        }
    }
