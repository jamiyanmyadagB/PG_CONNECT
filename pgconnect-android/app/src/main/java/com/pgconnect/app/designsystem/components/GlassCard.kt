package com.pgconnect.app.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Translucent "glass" card for use on the dark header. Backdrop blur is not available on all
 * supported API levels, so the glass is faked with a translucent fill plus a gradient border.
 * In Reduced Effects mode it becomes a solid dark surface with a thin border.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    progressLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalRolePalette.current
    val reduced = LocalReducedEffects.current
    val radius = PgRadius.glass

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(
                if (reduced) {
                    Brush.verticalGradient(listOf(pgDark(0.72f), pgDark(0.86f)))
                } else {
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.02f)))
                },
            ).drawBehind {
                val corner = CornerRadius(radius.toPx())
                if (reduced) {
                    drawRoundRect(
                        color = PgPalette.HairlineOnDark.compose,
                        cornerRadius = corner,
                        style = androidx.compose.ui.graphics.drawscope
                            .Stroke(width = 1.dp.toPx()),
                    )
                } else {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.02f)),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                        cornerRadius = corner,
                        style = androidx.compose.ui.graphics.drawscope
                            .Stroke(width = 1.dp.toPx()),
                    )
                }
            }.padding(PgSpacing.md).testTag("glass-card"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
            content()
            if (progress != null) {
                val clamped = progress.coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(PgSize.progressHeight)
                            .clip(RoundedCornerShape(PgSize.progressHeight))
                            .background(Color.White.copy(alpha = 0.18f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clamped)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(PgSize.progressHeight))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.onDark.compose, palette.fill.compose),
                                    ),
                                ),
                        )
                    }
                    progressLabel?.let {
                        Text(text = it, style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                    }
                }
            }
        }
    }
}

/** Solid dark fallback fill for Reduced Effects glass. */
private fun pgDark(alpha: Float): Color = Color(0xFF1A1B3D).copy(alpha = alpha)

/** Small key/value row used inside glass cards. */
@Composable
fun GlassValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = PgType.body, color = PgPalette.OnDarkSecondary.compose)
        Text(text = value, style = PgType.bodyStrong, color = PgPalette.OnDark.compose)
    }
}

@Preview(name = "Glass card", showBackground = true, backgroundColor = 0xFF0E0F2B)
@Composable
private fun GlassCardPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Box(Modifier.padding(PgSpacing.md)) {
            GlassCard(progress = 0.68f, progressLabel = "68% of this month paid") {
                Text("Rent due", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                Text("₹8,500", style = PgType.numeric, color = PgPalette.OnDark.compose)
                GlassValueRow("Due in", "3 days")
            }
        }
    }
}

@Preview(name = "Glass card, reduced effects", showBackground = true, backgroundColor = 0xFF0E0F2B)
@Composable
private fun GlassCardReducedPreview() {
    PgConnectTheme(role = AppRole.OWNER, reducedEffects = true) {
        Box(Modifier.padding(PgSpacing.md)) {
            GlassCard(progress = 0.42f, progressLabel = "42% of monthly target") {
                Text("Revenue", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
                Text("₹1,24,000", style = PgType.numeric, color = PgPalette.OnDark.compose)
            }
        }
    }
}
