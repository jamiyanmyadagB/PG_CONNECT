package com.pgconnect.app.owner.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.owner.api.OwnerApi
import com.pgconnect.app.owner.domain.OwnerDashboardMetrics
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Owner AI Copilot: offline, deterministic insights built from the PG dashboard metrics. */
@Composable
fun OwnerInsightsScreen(
    viewModel: OwnerInsightsViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    var focus by remember { mutableStateOf("All") }

    LaunchedEffect(Unit) { viewModel.load() }

    SheetScreenScaffold(
        title = "AI business insights",
        subtitle = "Smart PG copilot — works offline",
        onBack = onBack,
        modifier = Modifier.testTag("owner-insights-screen"),
    ) {
        when {
            uiState.isLoading -> LoadingSkeleton(rows = 4, label = "Loading insights")
            uiState.error != null && uiState.dashboard == null -> ErrorState(
                title = "Couldn't load insights",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.load() },
            )
            else -> {
                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }

                val dashboard = uiState.dashboard
                if (dashboard == null) {
                    EmptyState(
                        icon = PgIcons.Sparkle,
                        title = "No data yet",
                        message = "Insights appear once the PG has revenue, occupancy and complaint data.",
                    )
                } else {
                    SectionTitle("Revenue & occupancy forecast")
                    InsightCard(
                        title = "Revenue trend",
                        body = "Monthly revenue is ₹${dashboard.monthlyRevenuePaise / 100} " +
                            "(${if (dashboard.monthlyRevenuePctChange >= 0) "+" else ""}" +
                            "${"%.1f".format(dashboard.monthlyRevenuePctChange)}% vs last month). " +
                            "At this trend, next month ≈ ₹${forecastRevenue(dashboard)} " +
                            "with ${"%.0f".format(dashboard.occupancyPct)}% occupancy.",
                    )

                    SectionTitle("Pending rent risk alerts")
                    InsightCard(
                        title = "Rent at risk",
                        body = "${dashboard.pendingRentCount} residents have pending rent. " +
                            "Prioritise follow-up on overdue accounts before the next billing cycle " +
                            "to protect cash flow. Average response time: ${dashboard.avgResponseTimeHours}h.",
                    )

                    SectionTitle("Complaint hotspots")
                    InsightCard(
                        title = "Complaint load",
                        body = "${dashboard.openComplaints} open complaints. " +
                            "Caretaker activity score: ${dashboard.caretakerActivityScore}%. " +
                            (if (dashboard.openComplaints > 3)
                                "Hotspot: review rooms with repeat issues and schedule targeted maintenance."
                            else
                                "Complaint volume is healthy — keep the current response cadence."),
                    )

                    SectionTitle("AI copilot")
                    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
                        Column(
                            modifier = Modifier.padding(PgSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                        ) {
                            Text("Focus area", style = PgType.title, color = PgPalette.TextPrimary.compose)
                            Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
                                listOf("All", "Revenue", "Occupancy", "Complaints").forEach { option ->
                                    FocusChip(
                                        label = option,
                                        selected = focus == option,
                                        onClick = { focus = option },
                                    )
                                }
                            }
                            val palette = LocalRolePalette.current
                            Button(
                                onClick = { viewModel.generate(focus, dashboard) },
                                enabled = !uiState.isGenerating,
                                shape = PgRadius.pillShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.strong.compose,
                                    contentColor = palette.onStrong.compose,
                                ),
                                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
                            ) {
                                Text(text = if (uiState.isGenerating) "Generating…" else "Generate AI summary", style = PgType.label)
                            }
                            uiState.summary?.let { summary ->
                                Text(
                                    text = summary,
                                    style = PgType.body,
                                    color = PgPalette.TextSecondary.compose,
                                    maxLines = 12,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(title: String, body: String) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Text(title, style = PgType.title, color = PgPalette.TextPrimary.compose)
            Text(body, style = PgType.body, color = PgPalette.TextSecondary.compose)
        }
    }
}

@Composable
private fun FocusChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalRolePalette.current
    Text(
        text = label,
        style = PgType.caption,
        color = if (selected) palette.onStrong.compose else PgPalette.TextPrimary.compose,
        modifier = Modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
            .background(
                if (selected) palette.fill.compose else PgPalette.Raised.compose.copy(alpha = 0.6f),
            )
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(horizontal = PgSpacing.sm, vertical = PgSpacing.xxs),
    )
    // clickable applied separately to keep it simple
}

data class OwnerInsightsUiState(
    val isLoading: Boolean = true,
    val isGenerating: Boolean = false,
    val error: String? = null,
    val dashboard: OwnerDashboardMetrics? = null,
    val summary: String? = null,
)

@HiltViewModel
class OwnerInsightsViewModel
    @Inject
    constructor(private val ownerApi: OwnerApi) : ViewModel() {
        private val _uiState = MutableStateFlow(OwnerInsightsUiState())
        val uiState: StateFlow<OwnerInsightsUiState> = _uiState.asStateFlow()

        fun load() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                try {
                    val dashboard = ownerApi.getDashboard()
                    _uiState.value = _uiState.value.copy(isLoading = false, dashboard = dashboard)
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load insights",
                    )
                }
            }
        }

        fun generate(focus: String, dashboard: OwnerDashboardMetrics) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isGenerating = true)
                val summary = buildSummary(focus, dashboard)
                _uiState.value = _uiState.value.copy(isGenerating = false, summary = summary)
            }
        }
    }

private fun buildSummary(focus: String, d: OwnerDashboardMetrics): String {
    val revenue = "Revenue: ₹${d.monthlyRevenuePaise / 100} (${if (d.monthlyRevenuePctChange >= 0) "+" else ""}${"%.1f".format(d.monthlyRevenuePctChange)}%)."
    val occupancy = "Occupancy: ${"%.0f".format(d.occupancyPct)}%."
    val rent = "Pending rent: ${d.pendingRentCount} residents."
    val complaints = "Open complaints: ${d.openComplaints}; caretaker activity ${d.caretakerActivityScore}%."
    return when (focus) {
        "Revenue" -> "$revenue Forecast next month ≈ ₹${forecastRevenue(d)}."
        "Occupancy" -> "$occupancy $rent"
        "Complaints" -> complaints
        else -> "$revenue $occupancy $rent $complaints"
    }
}

private fun forecastRevenue(d: OwnerDashboardMetrics): Long {
    val change = d.monthlyRevenuePctChange / 100.0
    return ((d.monthlyRevenuePaise / 100.0) * (1.0 + change)).toLong()
}
