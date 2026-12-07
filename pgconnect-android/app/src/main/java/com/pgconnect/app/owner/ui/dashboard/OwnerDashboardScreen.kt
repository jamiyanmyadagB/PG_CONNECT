package com.pgconnect.app.owner.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.designsystem.components.BottomDestination
import com.pgconnect.app.designsystem.components.CenterActionBottomBar
import com.pgconnect.app.designsystem.components.GlassCard
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.components.NeuTile
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Owner dashboard: revenue and occupancy in the dark header, KPI tiles and the revenue trend on
 * the lavender sheet.
 */
@Composable
fun OwnerDashboardScreen(
    viewModel: OwnerDashboardViewModel = hiltViewModel(),
    onOpenSection: (String) -> Unit = {},
    onOpenInsights: () -> Unit = {},
    onOpenNotices: () -> Unit = {},
    onOpenMore: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val dashboard = uiState.dashboard
    val occupancy = dashboard?.occupancyPct ?: 0.0

    LaunchedEffect(Unit) { viewModel.loadDashboard() }

    Box(modifier = Modifier.fillMaxSize().testTag("owner-dashboard")) {
        WaveSheetScaffold(
            header = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Owner", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                    Icon(
                        painter = painterResource(PgIcons.Bell),
                        contentDescription = "Notices",
                        tint = PgPalette.OnDark.compose,
                        modifier = Modifier
                            .size(PgSize.iconMd)
                            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onOpenNotices),
                    )
                }
                Spacer(Modifier.height(PgSpacing.sm))
                Text("PG performance", style = PgType.display, color = PgPalette.OnDark.compose)
                Text(
                    text = "Sunrise Heights PG",
                    style = PgType.caption,
                    color = PgPalette.OnDarkSecondary.compose,
                )
                Spacer(Modifier.height(PgSpacing.lg))
                when {
                    uiState.isLoading -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(PgSize.iconMd).align(Alignment.CenterHorizontally),
                            color = PgPalette.OnDark.compose,
                            strokeWidth = 2.dp,
                        )
                    }
                    uiState.error != null -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Couldn't load analytics", style = PgType.title, color = PgPalette.OnDark.compose)
                        Text(
                            text = uiState.error ?: "",
                            style = PgType.caption,
                            color = PgPalette.OnDarkSecondary.compose,
                        )
                    }
                    else -> GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        progress = (occupancy / 100.0).toFloat(),
                        progressLabel = "Occupancy ${"%.0f".format(occupancy)}%",
                    ) {
                        Text("Monthly revenue", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                        Text(
                            text = "₹${(dashboard?.monthlyRevenuePaise ?: 0L) / 100}",
                            style = PgType.numeric,
                            color = PgPalette.OnDark.compose,
                        )
                        Text(
                            text = "${if ((dashboard?.monthlyRevenuePctChange ?: 0.0) >= 0) "▲" else "▼"} " +
                                "${"%.1f".format(dashboard?.monthlyRevenuePctChange ?: 0.0)}% vs last month",
                            style = PgType.body,
                            color = PgPalette.OnDarkSecondary.compose,
                        )
                    }
                }
            },
            body = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = PgSpacing.md)
                        .padding(bottom = PgSize.bottomBarHeight + PgSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                ) {
                    Spacer(Modifier.height(PgSpacing.xs))
                    Text("Key metrics", style = PgType.title, color = PgPalette.TextPrimary.compose)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    ) {
                        NeuTile(
                            icon = PgIcons.Chart,
                            label = "Occupied",
                            caption = "${"%.0f".format(occupancy)}%",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("rooms") },
                        )
                        NeuTile(
                            icon = PgIcons.Wallet,
                            label = "Revenue",
                            caption = "₹${(dashboard?.monthlyRevenuePaise ?: 0L) / 100}",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("payments") },
                        )
                        NeuTile(
                            icon = PgIcons.Document,
                            label = "Pending rent",
                            caption = "${dashboard?.pendingRentCount ?: 0} residents",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("payments") },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    ) {
                        NeuTile(
                            icon = PgIcons.Complaint,
                            label = "Complaints",
                            caption = "${dashboard?.openComplaints ?: 0} open",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("complaints") },
                        )
                        NeuTile(
                            icon = PgIcons.Users,
                            label = "Caretaker",
                            caption = "${dashboard?.caretakerActivityScore ?: 0}% active",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("staff") },
                        )
                        NeuTile(
                            icon = PgIcons.Sparkle,
                            label = "Insights",
                            caption = "Ask AI",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenInsights,
                        )
                    }

                    Spacer(Modifier.height(PgSpacing.sm))
                    Text("Revenue trend", style = PgType.title, color = PgPalette.TextPrimary.compose)
                    if (dashboard?.revenueSeries.isNullOrEmpty()) {
                        NeuSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = PgRadius.glass) {
                            Text(
                                text = "Monthly revenue appears here once bills are generated.",
                                style = PgType.body,
                                color = PgPalette.TextSecondary.compose,
                                modifier = Modifier.padding(PgSpacing.md),
                            )
                        }
                    } else {
                        dashboard?.revenueSeries?.forEach { entry ->
                            NeuSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = PgRadius.tile) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = entry.monthLabel,
                                        style = PgType.bodyStrong,
                                        color = PgPalette.TextPrimary.compose,
                                    )
                                    Text(
                                        text = "₹${entry.revenuePaise / 100} · ${"%.1f".format(entry.pctChange)}%",
                                        style = PgType.caption,
                                        color = PgPalette.TextSecondary.compose,
                                    )
                                }
                            }
                        }
                    }
                }
            },
        )

        CenterActionBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            left = listOf(
                BottomDestination("Dashboard", PgIcons.Home),
                BottomDestination("Analytics", PgIcons.Chart),
            ),
            right = listOf(
                BottomDestination("Finance", PgIcons.Wallet),
                BottomDestination("More", PgIcons.Grid),
            ),
            centerLabel = "Ask AI",
            centerIcon = PgIcons.Sparkle,
            selectedIndex = 0,
            onSelect = { index ->
                when (index) {
                    1 -> onOpenInsights()
                    2 -> onOpenSection("payments")
                    3 -> onOpenMore()
                }
            },
            onCenterAction = onOpenInsights,
        )
    }
}
