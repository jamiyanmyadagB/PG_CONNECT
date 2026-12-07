package com.pgconnect.app.resident.ui.complaints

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.components.NeuTextField
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgColor
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.domain.ComplaintResponse
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.StatusPill

/**
 * Resident complaints: the resident only describes the issue. Priority and AI urgency are the
 * caretaker's job, so this form intentionally has no priority selector, and the list shows only
 * complaints that are still active — solved ones live in Notices & resolved history.
 */
@Composable
fun ComplaintsScreen(
    viewModel: ComplaintsViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    var description by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadComplaints()
    }

    val activeComplaints = uiState.complaints.filter { !isResolved(it.status) }
    val showSkeleton = uiState.isLoading && uiState.complaints.isEmpty()

    SheetScreenScaffold(
        title = "Complaints",
        subtitle = "Raise and track active issues",
        onBack = onBack,
        modifier = Modifier.testTag("complaints-screen"),
    ) {
        when {
            showSkeleton -> LoadingSkeleton(rows = 3, label = "Loading your complaints")
            uiState.error != null && uiState.complaints.isEmpty() -> ErrorState(
                title = "Couldn't load complaints",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.loadComplaints() },
            )
            else -> {
                RaiseComplaintCard(
                    description = description,
                    onDescriptionChange = { value -> description = value },
                    submitEnabled = description.isNotBlank() && !uiState.isLoading,
                    onSubmit = {
                        viewModel.raiseComplaint(description.trim(), "medium")
                        description = ""
                    },
                )

                SectionTitle(
                    text = if (activeComplaints.isEmpty()) {
                        "My complaints"
                    } else {
                        "My complaints (${activeComplaints.size})"
                    },
                )

                uiState.error?.let { message ->
                    Text(
                        text = message,
                        style = PgType.caption,
                        color = PgPalette.Overdue.compose,
                    )
                }

                if (activeComplaints.isEmpty()) {
                    EmptyState(
                        icon = PgIcons.Check,
                        title = "No active complaints",
                        message = "You're all clear. Anything new can be raised above; solved " +
                            "complaints are kept in Notices under resolved history.",
                    )
                } else {
                    activeComplaints.forEach { complaint ->
                        ComplaintCard(complaint = complaint)
                    }
                }
            }
        }
    }
}

@Composable
private fun RaiseComplaintCard(
    description: String,
    onDescriptionChange: (String) -> Unit,
    submitEnabled: Boolean,
    onSubmit: () -> Unit,
) {
    val palette = LocalRolePalette.current
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            Text(
                text = "Raise a complaint",
                style = PgType.title,
                color = PgPalette.TextPrimary.compose,
            )
            Text(
                text = "Describe the issue. Your caretaker assigns the priority and keeps you updated.",
                style = PgType.caption,
                color = PgPalette.TextSecondary.compose,
            )
            NeuTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = "What's wrong?",
                placeholder = "e.g. The bathroom tap keeps dripping",
                singleLine = false,
                leadingIcon = PgIcons.Document,
            )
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
                Text(text = "Submit complaint", style = PgType.label)
            }
        }
    }
}

@Composable
private fun ComplaintCard(complaint: ComplaintResponse) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    label = complaint.status.replace('_', ' ').replaceFirstChar { it.uppercase() },
                    tint = statusTint(complaint.status),
                    icon = PgIcons.Wrench,
                )
                if (complaint.priority.isNotEmpty()) {
                    StatusPill(
                        label = complaint.priority.replaceFirstChar { it.uppercase() } + " priority",
                        tint = priorityTint(complaint.priority),
                    )
                }
            }
            Text(
                text = complaint.description,
                style = PgType.body,
                color = PgPalette.TextPrimary.compose,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            val meta = listOf(complaint.complaintId, complaint.createdAt)
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                )
            }
        }
    }
}

fun isResolved(status: String): Boolean {
    val normalized = status.lowercase()
    return normalized.contains("resolv") || normalized.contains("closed") || normalized.contains("done")
}

private fun statusTint(status: String): PgColor {
    val normalized = status.lowercase()
    return when {
        isResolved(normalized) -> PgPalette.Paid
        normalized.contains("progress") || normalized.contains("assign") -> PgPalette.Info
        else -> PgPalette.Pending
    }
}

private fun priorityTint(priority: String): PgColor =
    when (priority.lowercase()) {
        "high" -> PgPalette.PriorityHigh
        "low" -> PgPalette.PriorityLow
        else -> PgPalette.PriorityMedium
    }
