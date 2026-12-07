package com.pgconnect.app.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.components.BarSeriesChart
import com.pgconnect.app.designsystem.components.BedLegend
import com.pgconnect.app.designsystem.components.BedStatus
import com.pgconnect.app.designsystem.components.BedTile
import com.pgconnect.app.designsystem.components.BottomDestination
import com.pgconnect.app.designsystem.components.CenterActionBottomBar
import com.pgconnect.app.designsystem.components.ChartCard
import com.pgconnect.app.designsystem.components.ChatBubble
import com.pgconnect.app.designsystem.components.ComplaintPriority
import com.pgconnect.app.designsystem.components.DonutChart
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.GlassCard
import com.pgconnect.app.designsystem.components.GlassValueRow
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuChip
import com.pgconnect.app.designsystem.components.NeuSegmentedControl
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.components.NeuTextField
import com.pgconnect.app.designsystem.components.NeuTile
import com.pgconnect.app.designsystem.components.NotchedTopBar
import com.pgconnect.app.designsystem.components.PaymentStatus
import com.pgconnect.app.designsystem.components.PillStrip
import com.pgconnect.app.designsystem.components.PriorityChip
import com.pgconnect.app.designsystem.components.SearchPill
import com.pgconnect.app.designsystem.components.StatusChip
import com.pgconnect.app.designsystem.components.SyncState
import com.pgconnect.app.designsystem.components.TrendLineChart
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.draw.NeuShadowStrategy
import com.pgconnect.app.designsystem.draw.neuRaised
import com.pgconnect.app.designsystem.effects.rememberAnimationsEnabled
import com.pgconnect.app.designsystem.effects.rememberReducedEffectsDefault
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.NeuState
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Debug-only gallery of every Soft Wave component and its states, with role and
 * Reduced Effects switches. Used to review the look before screens are built.
 */
@Composable
fun DesignGalleryScreen(
    initialRole: AppRole = AppRole.RESIDENT,
    initialReduced: Boolean? = null,
) {
    var role by remember { mutableStateOf(initialRole) }
    var reducedOverride by remember { mutableStateOf(initialReduced) }
    val reducedDefault = rememberReducedEffectsDefault()
    val animations = rememberAnimationsEnabled()
    val reduced = reducedOverride ?: reducedDefault

    PgConnectTheme(role = role, reducedEffects = reduced, animationsEnabled = animations) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PgPalette.Sheet.compose)
                .testTag("design_gallery"),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.md),
        ) {
            item(key = "header") {
                GalleryHeader(
                    role = role,
                    onRoleChange = { role = it },
                    reduced = reduced,
                    onReducedChange = { reducedOverride = it },
                )
            }
            item(key = "tokens") { TokenSection() }
            item(key = "surfaces") { SurfaceSection() }
            item(key = "wave") { WaveSection() }
            item(key = "topbar") { TopBarSection() }
            item(key = "glass") { GlassSection() }
            item(key = "tiles") { TileSection() }
            item(key = "pills") { PillSection() }
            item(key = "fields") { FieldSection() }
            item(key = "chips") { ChipSection() }
            item(key = "beds") { BedSection() }
            item(key = "charts") { ChartSection() }
            item(key = "chat") { ChatSection() }
            item(key = "states") { StateSection() }
            item(key = "bottom") { BottomSection() }
            item(key = "spacer") { Box(Modifier.height(PgSpacing.xxl)) }
        }
    }
}

@Composable
private fun GalleryHeader(
    role: AppRole,
    onRoleChange: (AppRole) -> Unit,
    reduced: Boolean,
    onReducedChange: (Boolean) -> Unit,
) {
    val palette = com.pgconnect.app.designsystem.theme.LocalRolePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(palette.headerTop.compose, palette.headerBottom.compose)))
            .statusBarsPadding()
            .padding(PgSpacing.md),
        verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
    ) {
        Text("Soft Wave — design gallery", style = PgType.headline, color = PgPalette.OnDark.compose)
        Text(
            "Debug build only. Every component, every state.",
            style = PgType.caption,
            color = PgPalette.OnDarkSecondary.compose,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
            AppRole.entries.forEach { entry ->
                NeuChip(
                    text = entry.name.lowercase().replaceFirstChar { it.uppercase() },
                    selected = entry == role,
                    onClick = { onRoleChange(entry) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Reduced Effects", style = PgType.body, color = PgPalette.OnDark.compose)
            Switch(checked = reduced, onCheckedChange = onReducedChange, modifier = Modifier.testTag("reduced_switch"))
        }
    }
}

@Composable
private fun Section(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PgSpacing.md),
        verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
    ) {
        Text(title, style = PgType.title, color = PgPalette.TextPrimary.compose)
        content()
    }
}

@Composable
private fun TokenSection() {
    val role = com.pgconnect.app.designsystem.theme.LocalAppRole.current
    Section("Colour tokens · $role") {
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
            listOf(
                PgPalette.Sheet to "Sheet",
                PgPalette.Raised to "Raised",
                PgPalette.TextPrimary to "Text",
                PgPalette.Paid to "Paid",
                PgPalette.Pending to "Pending",
                PgPalette.Overdue to "Overdue",
            ).forEach { (color, label) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(color.compose)
                            .border(1.dp, PgPalette.Hairline.compose, CircleShape),
                    )
                    Text(label, style = PgType.caption, color = PgPalette.TextSecondary.compose)
                }
            }
        }
        Text(
            "Type: display / headline / title / body / caption — Plus Jakarta Sans (OFL 1.1)",
            style = PgType.caption,
            color = PgPalette.TextSecondary.compose,
        )
    }
}

@Composable
private fun SurfaceSection() {
    Section("NeuSurface · raised / inset / flat") {
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
            listOf(
                Triple("Raised", NeuState.Raised, NeuDepth.Normal),
                Triple("Inset", NeuState.Inset, NeuDepth.Light),
                Triple("Flat", NeuState.Flat, NeuDepth.Flat),
            ).forEach { (label, state, depth) ->
                NeuSurface(
                    modifier = Modifier.size(96.dp),
                    state = state,
                    depth = depth,
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(label, style = PgType.caption, color = PgPalette.TextSecondary.compose)
                    }
                }
            }
        }
    }
}

@Composable
private fun WaveSection() {
    Section("Wave sheet · dark header + light body") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(PgRadius.glassShape),
        ) {
            WaveSheetScaffold(
                header = {
                    Text("Hello, Rahul", style = PgType.headline, color = PgPalette.OnDark.compose)
                    Text("Sunrise PG · Room 203", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                },
                body = {
                    Box(Modifier.padding(PgSpacing.md)) {
                        Text("Recent updates", style = PgType.title, color = PgPalette.TextPrimary.compose)
                    }
                },
            )
        }
    }
}

@Composable
private fun TopBarSection() {
    Section("Notched top bar + search pill") {
        Box(Modifier.fillMaxWidth().height(200.dp)) {
            NotchedTopBar(
                avatarLabel = "Rahul",
                onAvatarClick = {},
                onNotificationsClick = {},
                syncState = SyncState.Synced,
                lastUpdatedLabel = "5m ago",
                unreadCount = 3,
                greeting = {
                    Text("Hello, Rahul", style = PgType.headline, color = PgPalette.OnDark.compose)
                },
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PgRadius.glassShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            com.pgconnect.app.designsystem.theme.LocalRolePalette.current.headerTop.compose,
                            com.pgconnect.app.designsystem.theme.LocalRolePalette.current.headerBottom.compose,
                        ),
                    ),
                ).padding(PgSpacing.sm),
        ) {
            SearchPill(placeholder = "Search rooms, residents, complaints", onClick = {})
        }
    }
}

@Composable
private fun GlassSection() {
    Section("Glass card") {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PgRadius.glassShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            com.pgconnect.app.designsystem.theme.LocalRolePalette.current.headerTop.compose,
                            com.pgconnect.app.designsystem.theme.LocalRolePalette.current.headerBottom.compose,
                        ),
                    ),
                ).padding(PgSpacing.md),
        ) {
            GlassCard(progress = 0.68f, progressLabel = "₹5,800 of ₹8,500 paid") {
                Text("Rent due", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                Text("₹8,500", style = PgType.numeric, color = PgPalette.OnDark.compose)
                GlassValueRow("Due in", "3 days")
            }
        }
    }
}

@Composable
private fun TileSection() {
    Section("NeuTile · 3-column grid, 3×2 stats") {
        val tiles = listOf(
            Triple(PgIcons.Users, "Residents", "24 checked in"),
            Triple(PgIcons.Bed, "Occupied rooms", "18 of 22"),
            Triple(PgIcons.Bed, "Vacant beds", "6 free"),
            Triple(PgIcons.Complaint, "Pending complaints", "3 open"),
            Triple(PgIcons.Wallet, "Overdue payments", "2 overdue"),
            Triple(PgIcons.Wrench, "Cleaning tasks", "5 today"),
        )
        Column(verticalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
            tiles.chunked(3).forEachIndexed { rowIndex, rowTiles ->
                Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
                    rowTiles.forEachIndexed { index, (icon, label, caption) ->
                        NeuTile(
                            icon = icon,
                            label = label,
                            caption = caption,
                            badge = if (rowIndex == 1 && index == 0) "3" else null,
                            selected = rowIndex == 0 && index == 0,
                            modifier = Modifier.weight(1f),
                            onClick = {},
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
                NeuTile(
                    icon = PgIcons.Chart,
                    label = "Disabled tile",
                    caption = "Not available",
                    enabled = false,
                    modifier = Modifier.weight(1f),
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun PillSection() {
    Section("Pill strip + segmented control") {
        PillStrip(
            items = listOf("Aug", "Sep", "Oct", "Nov", "Dec"),
            selectedIndex = 3,
            onSelect = {},
            label = "Payment month",
        )
        NeuSegmentedControl(
            options = listOf("Low", "Medium", "High"),
            selectedIndex = 1,
            onSelect = {},
            label = "Urgency",
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
            NeuChip("Show my payments", selected = false, onClick = {})
            NeuChip("Report an issue", selected = true, onClick = {}, leadingIcon = PgIcons.Complaint)
        }
    }
}

@Composable
private fun FieldSection() {
    Section("NeuTextField") {
        NeuTextField(value = "", onValueChange = {}, label = "Email", placeholder = "you@example.com")
        NeuTextField(
            value = "12",
            onValueChange = {},
            label = "Room number",
            isError = true,
            supportingText = "Room numbers look like 203",
        )
        NeuTextField(value = "Compiled value", onValueChange = {}, label = "Disabled", enabled = false)
    }
}

@Composable
private fun ChipSection() {
    Section("Status chip + priority chip") {
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
            PaymentStatus.entries.forEach { StatusChip(it) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
            ComplaintPriority.entries.forEach { PriorityChip(it) }
        }
    }
}

@Composable
private fun BedSection() {
    Section("Bed tiles + legend") {
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
            BedTile("A", BedStatus.OCCUPIED, residentName = "Rahul", modifier = Modifier.weight(1f), onClick = {})
            BedTile("B", BedStatus.AVAILABLE, modifier = Modifier.weight(1f), onClick = {})
            BedTile("C", BedStatus.MAINTENANCE, modifier = Modifier.weight(1f), onClick = {})
        }
        BedLegend()
    }
}

@Composable
private fun ChartSection() {
    Section("Chart cards") {
        ChartCard(title = "Occupancy", subtitle = "87% of beds occupied") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                DonutChart(percent = 0.87f, centerLabel = "occupied")
            }
        }
        ChartCard(title = "Revenue trend", subtitle = "Last 6 months") {
            TrendLineChart(values = listOf(0.4f, 0.55f, 0.5f, 0.72f, 0.8f, 0.92f))
        }
        ChartCard(title = "Expenses") {
            BarSeriesChart(
                values = listOf(0.8f, 0.4f, 0.25f, 0.15f),
                labels = listOf("Maint.", "Utils", "Clean", "Other"),
            )
        }
    }
}

@Composable
private fun ChatSection() {
    Section("Chat bubbles") {
        ChatBubble(message = "How do I request a room change?", fromUser = true, timeLabel = "10:24")
        ChatBubble(
            message = "Open More → Room change request, choose the room and add a reason.",
            fromUser = false,
            timeLabel = "10:25",
        )
    }
}

@Composable
private fun StateSection() {
    Section("Empty / error / loading") {
        EmptyState(
            title = "No complaints yet",
            message = "Raise a complaint and your caretaker will pick it up.",
            actionLabel = "Raise complaint",
            onAction = {},
        )
        ErrorState(title = "Could not load payments", message = "Check your connection.", onRetry = {})
        LoadingSkeleton(rows = 2, label = "Loading payments")
    }
}

@Composable
private fun BottomSection() {
    Section("Bottom bar with centre action") {
        Box(Modifier.fillMaxWidth().clip(PgRadius.glassShape)) {
            CenterActionBottomBar(
                left = listOf(
                    BottomDestination("Home", PgIcons.Home),
                    BottomDestination("Complaints", PgIcons.Complaint),
                ),
                right = listOf(
                    BottomDestination("Payments", PgIcons.Wallet),
                    BottomDestination("More", PgIcons.Grid),
                ),
                centerLabel = "Raise Complaint",
                selectedIndex = 0,
                onSelect = {},
                onCenterAction = {},
            )
        }
        // Shadow-strategy proof tiles: gradient (default) vs Paint.setShadowLayer.
        Text(
            "Shadow strategies (default vs setShadowLayer)",
            style = PgType.caption,
            color = PgPalette.TextSecondary.compose,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(88.dp)
                    .clip(PgRadius.tileShape)
                    .neuRaised(PgRadius.tile, NeuDepth.Normal, strategy = NeuShadowStrategy.Gradient)
                    .testTag("shadow_gradient"),
                contentAlignment = Alignment.Center,
            ) {
                Text("Gradient", style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(88.dp)
                    .clip(PgRadius.tileShape)
                    .neuRaised(PgRadius.tile, NeuDepth.Normal, strategy = NeuShadowStrategy.BlurPaint)
                    .testTag("shadow_blur"),
                contentAlignment = Alignment.Center,
            ) {
                Text("setShadowLayer", style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
        }
    }
}

@Preview(name = "Design gallery", showBackground = true, heightDp = 900)
@Composable
private fun DesignGalleryPreview() {
    DesignGalleryScreen()
}
