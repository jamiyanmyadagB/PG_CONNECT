package com.pgconnect.app.resident.ui.home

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.pgconnect.app.designsystem.components.BottomDestination
import com.pgconnect.app.designsystem.components.CenterActionBottomBar
import com.pgconnect.app.designsystem.components.GlassCard
import com.pgconnect.app.designsystem.components.NeuTile
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.domain.DashboardResponse

/**
 * Resident home in the Soft Wave language: a dark wave header carrying the rent card, a lavender
 * sheet with quick-action tiles below, and the floating centre-action bottom bar.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToMyRoom: () -> Unit = {},
    onNavigateToComplaints: () -> Unit = {},
    onNavigateToPayments: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToNotices: () -> Unit = {},
    onNavigateToServices: () -> Unit = {},
    onNavigateToMore: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize().testTag("home-screen")) {
        WaveSheetScaffold(
            header = {
                HomeTopRow(
                    avatarLabel = uiState.dashboard?.greeting?.removePrefix("Hello, ") ?: "You",
                    onNotificationsClick = onNavigateToNotifications,
                )
                Spacer(Modifier.height(PgSpacing.md))
                Text(
                    text = uiState.dashboard?.greeting?.ifBlank { "Hello" } ?: "Hello",
                    style = PgType.display,
                    color = PgPalette.OnDark.compose,
                )
                val home = uiState.dashboard
                val pgName = home?.pgName.orEmpty()
                val room = home?.roomNumber.orEmpty()
                val bed = home?.bedLabel.orEmpty()
                val subtitle = listOf(
                    pgName,
                    if (room.isNotEmpty()) "Room $room" else "",
                    bed,
                ).filter { it.isNotEmpty() }.joinToString(" · ")
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = PgType.caption,
                        color = PgPalette.OnDarkSecondary.compose,
                    )
                }
                Spacer(Modifier.height(PgSpacing.lg))
                when {
                    uiState.isLoading -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(PgSize.iconMd),
                                color = PgPalette.OnDark.compose,
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                    uiState.error != null -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Couldn't load your home", style = PgType.title, color = PgPalette.OnDark.compose)
                        Text(
                            text = uiState.error ?: "",
                            style = PgType.caption,
                            color = PgPalette.OnDarkSecondary.compose,
                        )
                        RetryPill(onClick = { viewModel.loadDashboard() })
                    }
                    else -> RentGlassCard(dashboard = uiState.dashboard)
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
                    Text("Quick actions", style = PgType.title, color = PgPalette.TextPrimary.compose)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    ) {
                        NeuTile(
                            icon = PgIcons.Bed,
                            label = "My Room",
                            caption = "Bed & amenities",
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToMyRoom,
                        )
                        NeuTile(
                            icon = PgIcons.Complaint,
                            label = "Complaints",
                            caption = "Raise & track",
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToComplaints,
                        )
                        NeuTile(
                            icon = PgIcons.Wallet,
                            label = "Payments",
                            caption = "Rent & receipts",
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToPayments,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                    ) {
                        NeuTile(
                            icon = PgIcons.Document,
                            label = "Notices",
                            caption = "Announcements",
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToNotices,
                        )
                        NeuTile(
                            icon = PgIcons.Wrench,
                            label = "Services",
                            caption = "Cleaning & more",
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToServices,
                        )
                        NeuTile(
                            icon = PgIcons.Grid,
                            label = "More",
                            caption = "Everything else",
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateToMore,
                        )
                    }
                    Spacer(Modifier.height(PgSpacing.sm))
                    NoticeStrip()
                }
            },
        )

        CenterActionBottomBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            left = listOf(
                BottomDestination("Home", PgIcons.Home),
                BottomDestination("Complaints", PgIcons.Complaint),
            ),
            right = listOf(
                BottomDestination("Payments", PgIcons.Wallet),
                BottomDestination("More", PgIcons.Grid),
            ),
            centerLabel = "Raise a complaint",
            selectedIndex = selectedTab,
            onSelect = { index ->
                selectedTab = index
                when (index) {
                    1 -> onNavigateToComplaints()
                    2 -> onNavigateToPayments()
                    3 -> onNavigateToMore()
                }
            },
            onCenterAction = onNavigateToComplaints,
        )
    }
}

@Composable
private fun HomeTopRow(
    avatarLabel: String,
    onNotificationsClick: () -> Unit,
) {
    val palette = LocalRolePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(PgIcons.Cloud),
                contentDescription = "Synced",
                tint = PgPalette.OnDarkSecondary.compose,
                modifier = Modifier.size(PgSize.iconSm),
            )
            Text("Synced", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(PgSize.avatar)
                    .clip(CircleShape)
                    .background(palette.fill.compose),
                contentAlignment = Alignment.Center,
            ) {
                val initials = avatarLabel
                    .trim()
                    .take(2)
                    .uppercase()
                    .ifEmpty { "PG" }
                Text(
                    text = initials,
                    style = PgType.caption,
                    color = palette.onFill.compose,
                )
            }
            Box(
                modifier = Modifier
                    .size(PgSize.minTouchTarget)
                    .clip(CircleShape)
                    .background(PgPalette.OnDark.compose.copy(alpha = 0.10f))
                    .clickable(role = Role.Button, onClick = onNotificationsClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(PgIcons.Bell),
                    contentDescription = "Notifications",
                    tint = PgPalette.OnDark.compose,
                    modifier = Modifier.size(PgSize.iconMd),
                )
            }
        }
    }
}

@Composable
private fun RentGlassCard(dashboard: DashboardResponse?) {
    val rentDue = dashboard?.rentDuePaise ?: 0L
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (rentDue > 0) "Rent due" else "All settled",
            style = PgType.caption,
            color = PgPalette.OnDarkSecondary.compose,
        )
        Text(
            text = if (rentDue > 0) "₹${rentDue / 100}" else "₹0",
            style = PgType.numeric,
            color = PgPalette.OnDark.compose,
        )
        val period = dashboard?.paymentPeriod.orEmpty()
        val status = dashboard?.paymentStatus.orEmpty()
        if (period.isNotEmpty() || status.isNotEmpty()) {
            Text(
                text = listOf(period, status.replaceFirstChar { it.uppercase() })
                    .filter { it.isNotEmpty() }
                    .joinToString(" · "),
                style = PgType.body,
                color = PgPalette.OnDarkSecondary.compose,
            )
        }
    }
}

@Composable
private fun RetryPill(onClick: () -> Unit) {
    val palette = LocalRolePalette.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.fill.compose)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = PgSpacing.md, vertical = PgSpacing.xs),
    ) {
        Text("Retry", style = PgType.caption, color = palette.onFill.compose)
    }
}

@Composable
private fun NoticeStrip() {
    val palette = LocalRolePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(PgPalette.Raised.compose)
            .padding(horizontal = PgSpacing.md, vertical = PgSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(PgIcons.Bell),
            contentDescription = null,
            tint = palette.strong.compose,
            modifier = Modifier.size(PgSize.iconSm),
        )
        Text(
            text = "New notices and updates from your PG appear here.",
            style = PgType.caption,
            color = PgPalette.TextSecondary.compose,
        )
    }
}
