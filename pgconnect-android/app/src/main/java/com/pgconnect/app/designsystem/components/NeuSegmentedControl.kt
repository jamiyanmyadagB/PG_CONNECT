package com.pgconnect.app.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.pgconnect.app.designsystem.draw.neuSurface
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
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
 * Inset track with a raised selected segment. Used for complaint tabs and the
 * Low / Medium / High urgency picker.
 */
@Composable
fun NeuSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val reduced = LocalReducedEffects.current
    val palette = LocalRolePalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PgRadius.segmentShape)
            .neuSurface(
                state = NeuState.Inset,
                cornerRadius = PgRadius.segment,
                depth = NeuDepth.Light,
                reducedEffects = reduced,
                surface = PgPalette.Inset.compose,
            ).selectableGroup()
            .padding(PgSpacing.xxs)
            .semantics { if (label != null) contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(PgSize.minTouchTarget)
                    .clip(RoundedCornerShape(PgRadius.segment - PgSpacing.xxs))
                    .then(
                        if (selected) {
                            Modifier
                                .neuSurface(
                                    state = NeuState.Raised,
                                    cornerRadius = PgRadius.segment - PgSpacing.xxs,
                                    depth = NeuDepth.Light,
                                    reducedEffects = reduced,
                                    surface = PgPalette.Raised.compose,
                                )
                        } else {
                            Modifier
                        },
                    ).background(
                        if (selected && reduced) {
                            Brush.linearGradient(
                                listOf(
                                    palette.strong.compose.copy(alpha = 0.16f),
                                    palette.fill.compose.copy(alpha = 0.10f),
                                ),
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.Transparent,
                                    androidx.compose.ui.graphics.Color.Transparent,
                                ),
                            )
                        },
                    ).selectable(
                        selected = selected,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option,
                    style = if (selected) PgType.label else PgType.body,
                    color = if (selected) palette.strong.compose else PgPalette.TextSecondary.compose,
                )
            }
        }
    }
}

@Preview(name = "Segmented control", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun SegmentedPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Box(Modifier.padding(PgSpacing.md)) {
            NeuSegmentedControl(
                options = listOf("Low", "Medium", "High"),
                selectedIndex = 1,
                onSelect = {},
                label = "Urgency",
            )
        }
    }
}

@Preview(name = "Segmented control, reduced", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun SegmentedReducedPreview() {
    PgConnectTheme(role = AppRole.CARETAKER, reducedEffects = true) {
        Box(Modifier.padding(PgSpacing.md)) {
            NeuSegmentedControl(
                options = listOf("All", "Pending", "In progress", "Resolved"),
                selectedIndex = 0,
                onSelect = {},
            )
        }
    }
}
