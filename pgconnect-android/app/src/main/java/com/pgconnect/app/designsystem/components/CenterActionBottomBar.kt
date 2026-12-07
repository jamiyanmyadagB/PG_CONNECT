package com.pgconnect.app.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.draw.neuRaised
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/** One bottom-bar destination (left or right of the centre action). */
data class BottomDestination(
    val label: String,
    @DrawableRes val icon: Int,
)

/**
 * Bottom bar with two destinations on each side of a large circular centre action button
 * (Resident: Raise Complaint, Caretaker: Quick Actions, Owner: Ask AI).
 */
@Composable
fun CenterActionBottomBar(
    left: List<BottomDestination>,
    right: List<BottomDestination>,
    centerLabel: String,
    onSelect: (Int) -> Unit,
    onCenterAction: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes centerIcon: Int = PgIcons.Plus,
    selectedIndex: Int = 0,
) {
    val palette = LocalRolePalette.current
    val reduced = LocalReducedEffects.current

    Box(
        modifier = modifier.fillMaxWidth().testTag("bottom-bar")
            .background(PgPalette.NavDark.compose)
            .padding(horizontal = PgSpacing.xs),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(PgSize.bottomBarHeight),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
                left.forEachIndexed { index, destination ->
                    DestinationItem(
                        destination = destination,
                        selected = selectedIndex == index,
                        onClick = { onSelect(index) },
                    )
                }
            }
            Box(Modifier.width(PgSize.centerButton))
            Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
                right.forEachIndexed { index, destination ->
                    DestinationItem(
                        destination = destination,
                        selected = selectedIndex == left.size + index,
                        onClick = { onSelect(left.size + index) },
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp)
                .size(PgSize.centerButton)
                .neuRaised(
                    cornerRadius = PgSize.centerButton / 2,
                    depth = NeuDepth.Normal,
                    surface = palette.fill.compose,
                    strategy = if (reduced) {
                        com.pgconnect.app.designsystem.draw.NeuShadowStrategy.Flat
                    } else {
                        com.pgconnect.app.designsystem.draw.NeuShadowStrategy.Gradient
                    },
                ).clip(CircleShape)
                .background(Brush.linearGradient(listOf(palette.fill.compose, palette.strong.compose)))
                .semantics { contentDescription = centerLabel }
                .clickable(role = Role.Button, onClick = onCenterAction),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(centerIcon),
                    contentDescription = null,
                    tint = palette.onFill.compose,
                    modifier = Modifier.size(PgSize.iconLg),
                )
            }
        }
    }
}

@Composable
private fun DestinationItem(
    destination: BottomDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalRolePalette.current
    val tint = if (selected) palette.onDark.compose else PgPalette.OnDarkSecondary.compose
    Column(
        modifier = Modifier
            .sizeIn(minWidth = PgSize.minTouchTarget + 8.dp, minHeight = PgSize.minTouchTarget)
            .padding(horizontal = PgSpacing.xxs)
            .semantics {
                contentDescription = destination.label
                stateDescription = if (selected) "Selected" else "Not selected"
            }.clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(destination.icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(PgSize.iconMd),
        )
        Text(
            text = destination.label,
            style = PgType.caption,
            color = tint,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(width = 16.dp, height = 3.dp)
                .clip(CircleShape)
                .background(if (selected) palette.onDark.compose else androidx.compose.ui.graphics.Color.Transparent),
        )
    }
}

@Preview(name = "Bottom bar resident", showBackground = true, backgroundColor = 0xFF0B0C20, heightDp = 120)
@Composable
private fun BottomBarResidentPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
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
}

@Preview(name = "Bottom bar owner", showBackground = true, backgroundColor = 0xFF0B0C20, heightDp = 120)
@Composable
private fun BottomBarOwnerPreview() {
    PgConnectTheme(role = AppRole.OWNER, reducedEffects = true) {
        CenterActionBottomBar(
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
            selectedIndex = 3,
            onSelect = {},
            onCenterAction = {},
        )
    }
}
