package com.pgconnect.app.caretaker.ui.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.caretaker.domain.PriorityItem
import com.pgconnect.app.designsystem.components.BottomDestination
import com.pgconnect.app.designsystem.components.CenterActionBottomBar
import com.pgconnect.app.designsystem.components.ComplaintPriority
import com.pgconnect.app.designsystem.components.GlassCard
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.components.NeuTile
import com.pgconnect.app.designsystem.components.PriorityChip
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Caretaker dashboard: dark wave header with a glass summary, then a grid of stat tiles and the
 * AI-ranked priority list on the lavender sheet.
 */
@Composable
fun CaretakerDashboardScreen(
    viewModel: CaretakerDashboardViewModel = hiltViewModel(),
    onManageComplaints: () -> Unit = {},
    onOpenSection: (String) -> Unit = {},
    onOpenNotices: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenMore: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val dashboard = uiState.dashboard

    LaunchedEffect(Unit) { viewModel.loadDashboard() }

    Box(modifier = Modifier.fillMaxSize().testTag("caretaker-dashboard")) {
        WaveSheetScaffold(
            header = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Caretaker",
                        style = PgType.caption,
                        color = PgPalette.OnDarkSecondary.compose,
                    )
                    Icon(
                        painter = painterResource(PgIcons.Bell),
                        contentDescription = "Notices and broadcasts",
                        tint = PgPalette.OnDark.compose,
                        modifier = Modifier
                            .size(PgSize.iconMd)
                            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onOpenNotices),
                    )
                }
                Spacer(Modifier.height(PgSpacing.sm))
                Text("Good morning", style = PgType.display, color = PgPalette.OnDark.compose)
                Text(
                    text = "Sunrise Heights PG · today's work",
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
                        Text("Couldn't load the dashboard", style = PgType.title, color = PgPalette.OnDark.compose)
                        Text(
                            text = uiState.error ?: "",
                            style = PgType.caption,
                            color = PgPalette.OnDarkSecondary.compose,
                        )
                    }
                    else -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Your PG at a glance", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                        val residents = dashboard?.residentsCount ?: 0
                        val rooms = dashboard?.occupiedRooms ?: 0
                        val vacant = dashboard?.vacantBeds ?: 0
                        val pending = dashboard?.pendingComplaints ?: 0
                        Text(
                            text = "$residents residents · $rooms rooms",
                            style = PgType.title,
                            color = PgPalette.OnDark.compose,
                        )
                        Text(
                            text = "$vacant vacant beds · $pending open complaints",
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
                    Text("Today", style = PgType.title, color = PgPalette.TextPrimary.compose)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    ) {
                        NeuTile(
                            icon = PgIcons.Users,
                            label = "Residents",
                            caption = "${dashboard?.residentsCount ?: 0} staying",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("residents") },
                        )
                        NeuTile(
                            icon = PgIcons.Bed,
                            label = "Rooms",
                            caption = "${dashboard?.occupiedRooms ?: 0} occupied",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("rooms") },
                        )
                        NeuTile(
                            icon = PgIcons.Complaint,
                            label = "Complaints",
                            caption = "${dashboard?.pendingComplaints ?: 0} pending",
                            modifier = Modifier.weight(1f),
                            onClick = onManageComplaints,
                            depth = com.pgconnect.app.designsystem.theme.NeuDepth.Normal,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    ) {
                        NeuTile(
                            icon = PgIcons.Wallet,
                            label = "Overdue",
                            caption = "${dashboard?.overduePayments ?: 0} payments",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("payments") },
                        )
                        NeuTile(
                            icon = PgIcons.Wrench,
                            label = "Cleaning",
                            caption = "${dashboard?.cleaningTasks ?: 0} tasks",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("cleaning") },
                        )
                        NeuTile(
                            icon = PgIcons.Bed,
                            label = "Vacant beds",
                            caption = "${dashboard?.vacantBeds ?: 0} free",
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenSection("rooms") },
                        )
                    }

                    Spacer(Modifier.height(PgSpacing.sm))
                    DailyTriageCard(
                        pendingComplaints = dashboard?.pendingComplaints ?: 0,
                        hygieneTasks = dashboard?.cleaningTasks ?: 0,
                        urgentTitle = dashboard?.todayPriority?.firstOrNull()?.title,
                        onOpenComplaints = onManageComplaints,
                        onOpenHygiene = { onOpenSection("cleaning") },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    ) {
                        NeuTile(
                            icon = PgIcons.Users,
                            label = "Profile",
                            caption = "Your account",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenProfile,
                        )
                        NeuTile(
                            icon = PgIcons.Grid,
                            label = "More",
                            caption = "Profile, settings, logout",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenMore,
                        )
                    }

                    Spacer(Modifier.height(PgSpacing.sm))
                    Text("Priority today", style = PgType.title, color = PgPalette.TextPrimary.compose)
                    if (dashboard?.todayPriority.isNullOrEmpty()) {
                        NeuSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = PgRadius.glass) {
                            Text(
                                text = "Nothing urgent. New complaints will appear here.",
                                style = PgType.body,
                                color = PgPalette.TextSecondary.compose,
                                modifier = Modifier.padding(PgSpacing.md),
                            )
                        }
                    } else {
                        dashboard?.todayPriority?.forEach { priority ->
                            PriorityRow(priority, onClick = onManageComplaints)
                        }
                    }
                }
            },
        )

        CenterActionBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            left = listOf(
                BottomDestination("Dashboard", PgIcons.Home),
                BottomDestination("Residents", PgIcons.Users),
            ),
            right = listOf(
                BottomDestination("Complaints", PgIcons.Complaint),
                BottomDestination("More", PgIcons.Grid),
            ),
            centerLabel = "Tasks",
            selectedIndex = 0,
            onSelect = { index ->
                when (index) {
                    1 -> onOpenSection("residents")
                    2 -> onManageComplaints()
                    3 -> onOpenMore()
                }
            },
            onCenterAction = { onOpenSection("cleaning") },
        )
    }
}

@Composable
private fun DailyTriageCard(
    pendingComplaints: Int,
    hygieneTasks: Int,
    urgentTitle: String?,
    onOpenComplaints: () -> Unit,
    onOpenHygiene: () -> Unit,
) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = PgRadius.glass) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(PgIcons.Sparkle),
                    contentDescription = null,
                    tint = LocalRolePalette.current.strong.compose,
                    modifier = Modifier.size(PgSize.iconSm),
                )
                Spacer(Modifier.width(PgSpacing.xs))
                Text("AI daily triage", style = PgType.title, color = PgPalette.TextPrimary.compose)
            }
            Text(
                text = buildString {
                    append("$pendingComplaints open complaints and $hygieneTasks hygiene tasks due today.")
                    if (!urgentTitle.isNullOrBlank()) {
                        append(" Start with: $urgentTitle.")
                    }
                },
                style = PgType.body,
                color = PgPalette.TextSecondary.compose,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
                TriageAction(label = "Complaints queue", onClick = onOpenComplaints)
                TriageAction(label = "Hygiene tasks", onClick = onOpenHygiene)
            }
        }
    }
}

@Composable
private fun TriageAction(label: String, onClick: () -> Unit) {
    val palette = LocalRolePalette.current
    Text(
        text = label,
        style = PgType.label,
        color = palette.strong.compose,
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.fill.compose.copy(alpha = 0.14f))
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(horizontal = PgSpacing.sm, vertical = PgSpacing.xxs),
    )
}

@Composable
private fun PriorityRow(priority: PriorityItem, onClick: () -> Unit) {
    val palette = LocalRolePalette.current
    NeuSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick),
        cornerRadius = PgRadius.glass,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(PgSize.avatar)
                    .clip(CircleShape)
                    .background(palette.fill.compose.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(PgIcons.Wrench),
                    contentDescription = null,
                    tint = palette.strong.compose,
                    modifier = Modifier.size(PgSize.iconMd),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = priority.title.ifBlank { "Task" },
                    style = PgType.title,
                    color = PgPalette.TextPrimary.compose,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = priority.reason,
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            PriorityChip(priority = priority.urgency.toPriority())
        }
    }
}

private fun String.toPriority(): ComplaintPriority =
    when (lowercase()) {
        "high" -> ComplaintPriority.HIGH
        "low" -> ComplaintPriority.LOW
        else -> ComplaintPriority.MEDIUM
    }
