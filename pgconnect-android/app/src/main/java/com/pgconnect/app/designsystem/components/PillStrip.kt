package com.pgconnect.app.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.draw.neuSurface
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.NeuState
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Pill selector for payment months, task days and report periods. The selected pill is raised
 * with an accent glow; it is never the only selected cue (state description + weight change).
 * Every pill has a testTag for Compose UI tests.
 */
@Composable
fun PillStrip(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val reduced = LocalReducedEffects.current
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .semantics { if (label != null) contentDescription = label }
            .testTag("pill-strip"),
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            PillItem(
                text = item,
                selected = index == selectedIndex,
                reduced = reduced,
                onClick = { onSelect(index) },
            )
        }
    }
}

@Composable
private fun PillItem(
    text: String,
    selected: Boolean,
    reduced: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalRolePalette.current
    val glow = palette.fill.compose
    Row(
        modifier = Modifier
            .height(PgSize.minTouchTarget)
            .sizeIn(minWidth = PgSize.minTouchTarget)
            .let { base ->
                if (selected) {
                    base
                        .then(
                            Modifier.drawWithCache {
                                val radius = size.height / 2f
                                val brush = Brush.horizontalGradient(
                                    listOf(palette.strong.compose, palette.strong.compose),
                                )
                                onDrawBehind {
                                    if (!reduced) {
                                        drawRoundRect(
                                            color = glow.copy(alpha = 0.35f),
                                            topLeft = Offset(-2.dp.toPx(), 2.dp.toPx()),
                                            size = Size(size.width + 4.dp.toPx(), size.height + 3.dp.toPx()),
                                            cornerRadius = CornerRadius(radius),
                                        )
                                    }
                                    drawRoundRect(brush = brush, cornerRadius = CornerRadius(radius))
                                }
                            },
                        )
                } else {
                    base.neuSurface(
                        state = NeuState.Raised,
                        cornerRadius = PgSize.minTouchTarget / 2,
                        depth = NeuDepth.Light,
                        reducedEffects = reduced,
                        surface = PgPalette.Raised.compose,
                    )
                }
            }.clip(CircleShape)
            .semantics {
                contentDescription = text
                stateDescription = if (selected) "Selected" else "Not selected"
            }.clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = PgSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = if (selected) PgType.label else PgType.body,
            color = if (selected) palette.onStrong.compose else PgPalette.TextSecondary.compose,
        )
    }
}

@Preview(name = "Pill strip", showBackground = true, backgroundColor = 0xFFE3E5F3, widthDp = 380)
@Composable
private fun PillStripPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Row(Modifier.padding(PgSpacing.md)) {
            PillStrip(
                items = listOf("Oct", "Nov", "Dec", "Jan"),
                selectedIndex = 2,
                onSelect = {},
                label = "Payment month",
            )
        }
    }
}
