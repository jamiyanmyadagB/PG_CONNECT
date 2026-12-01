package com.pgconnect.app.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.draw.focusRing
import com.pgconnect.app.designsystem.draw.neuSurface
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.NeuState
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Base neumorphic surface: [state] switches the raised/inset/flat treatment, and Reduced
 * Effects mode swaps it for a flat surface with a hairline border.
 */
@Composable
fun NeuSurface(
    modifier: Modifier = Modifier,
    state: NeuState = NeuState.Raised,
    depth: NeuDepth = NeuDepth.Normal,
    cornerRadius: Dp = PgRadius.tile,
    surfaceColor: Color = PgPalette.Raised.compose,
    content: @Composable BoxScope.() -> Unit,
) {
    val reduced = LocalReducedEffects.current
    Box(
        modifier = modifier
            .neuSurface(state, cornerRadius, depth, reduced, surfaceColor)
            .clip(RoundedCornerShape(cornerRadius)),
        content = content,
    )
}

/**
 * Quick-action / stat tile: tinted icon, label, optional caption and badge. Pressed and
 * selected show an inset state; focus adds a ring, so affordance never relies on shadow alone.
 */
@Composable
fun NeuTile(
    @DrawableRes icon: Int,
    label: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    badge: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    depth: NeuDepth = NeuDepth.Light,
    onClick: () -> Unit,
) {
    val palette = LocalRolePalette.current
    val reduced = LocalReducedEffects.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val state = if (pressed || (selected && enabled)) NeuState.Inset else NeuState.Raised
    val description = listOfNotNull(label, caption, badge).joinToString(", ")

    Box(
        modifier = modifier
            .sizeIn(minWidth = PgSize.tileMinHeight, minHeight = PgSize.tileMinHeight)
            .neuSurface(state, PgRadius.tile, depth, reduced, PgPalette.Raised.compose)
            .clip(PgRadius.tileShape)
            .focusRing(focused, PgRadius.tile, palette.strong.compose)
            .semantics(mergeDescendants = true) {
                contentDescription = description
            }.selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ).padding(PgSpacing.sm),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    palette.fill.compose.copy(alpha = if (enabled) 0.9f else 0.4f),
                                    palette.fill.compose.copy(alpha = if (enabled) 0.55f else 0.25f),
                                ),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = palette.onFill.compose.copy(alpha = if (enabled) 1f else 0.6f),
                        modifier = Modifier.size(PgSize.iconMd),
                    )
                }
                badge?.let {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.strong.compose)
                            .padding(horizontal = PgSpacing.xs, vertical = 1.dp),
                    ) {
                        Text(text = it, style = PgType.caption, color = Color.White)
                    }
                }
            }
            Text(
                text = label,
                style = PgType.title,
                color = if (enabled) PgPalette.TextPrimary.compose else PgPalette.TextDisabled.compose,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            caption?.let {
                Text(
                    text = it,
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "NeuTile raised", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun NeuTileRaisedPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Box(Modifier.padding(PgSpacing.md)) {
            NeuTile(icon = PgIcons.Wallet, label = "Payments", caption = "Due in 3d", badge = "2", onClick = {})
        }
    }
}

@Preview(name = "NeuTile selected, reduced effects", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun NeuTileSelectedPreview() {
    PgConnectTheme(role = AppRole.CARETAKER, reducedEffects = true) {
        Box(Modifier.padding(PgSpacing.md)) {
            NeuTile(icon = PgIcons.Complaint, label = "Complaints", caption = "3 open", selected = true, onClick = {})
        }
    }
}

@Preview(name = "NeuTile disabled", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun NeuTileDisabledPreview() {
    PgConnectTheme(role = AppRole.OWNER) {
        Box(Modifier.padding(PgSpacing.md)) {
            NeuTile(icon = PgIcons.Chart, label = "Analytics", caption = "Coming soon", enabled = false, onClick = {})
        }
    }
}
