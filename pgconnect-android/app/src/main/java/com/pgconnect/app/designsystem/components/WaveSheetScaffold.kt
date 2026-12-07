package com.pgconnect.app.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.draw.WaveEdgeShape
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * The core Soft Wave layout: a dark gradient header and a light lavender body sheet joined by
 * a smooth cubic S-curve with a soft shadow along the curve.
 *
 * The curve band belongs to the header, so the scaffold paints [headerBrush] behind the body's
 * top amplitude before the sheet path is drawn; otherwise the gap above the curve would show the
 * page background. [flipped] places the dark area at the bottom (date/month strips).
 */
@Composable
fun WaveSheetScaffold(
    modifier: Modifier = Modifier,
    flipped: Boolean = false,
    header: @Composable ColumnScope.() -> Unit,
    body: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalRolePalette.current
    val headerBrush = Brush.verticalGradient(
        colors = if (flipped) {
            listOf(palette.headerBottom.compose, palette.headerTop.compose)
        } else {
            listOf(palette.headerTop.compose, palette.headerBottom.compose)
        },
    )
    val sheetBrush = Brush.verticalGradient(
        listOf(PgPalette.Sheet.compose, PgPalette.SheetDeep.compose),
    )

    if (flipped) {
        Column(modifier = modifier.fillMaxSize().background(PgPalette.Sheet.compose)) {
            Column(modifier = Modifier.weight(1f).fillMaxWidth()) { body() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .waveBackground(sheetBrush = headerBrush, backdropBrush = null)
                    .padding(top = PgSize.waveAmplitude, start = PgSpacing.md, end = PgSpacing.md),
            ) {
                Column { header() }
            }
        }
    } else {
        Column(modifier = modifier.fillMaxSize().background(PgPalette.Sheet.compose).testTag("wave-sheet")) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBrush)
                    .statusBarsPadding()
                    .padding(start = PgSpacing.md, end = PgSpacing.md, bottom = PgSize.waveAmplitude),
            ) {
                Column { header() }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .waveBackground(sheetBrush = sheetBrush, backdropBrush = headerBrush),
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(top = PgSize.waveAmplitude)) { body() }
            }
        }
    }
}

/**
 * Draws the S-curve sheet edge, the soft shadow along it and (optionally) the header colour that
 * fills the curve band. Paths and brushes are built inside drawWithCache, so nothing is allocated
 * while scrolling.
 */
private fun Modifier.waveBackground(
    sheetBrush: Brush,
    backdropBrush: Brush?,
): Modifier =
    drawWithCache {
        val shape = WaveEdgeShape(PgSize.waveAmplitude, atTop = true)
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = (outline as Outline.Generic).path
        val shadowPath = Path().apply { addPath(path, Offset(0f, 3.dp.toPx())) }
        val shadow = PgPalette.ShadowDark.compose.copy(alpha = 0.28f)
        onDrawBehind {
            backdropBrush?.let { brush ->
                // Painted edge to edge: the sheet path covers it everywhere below the curve, so
                // only the band above the curve shows the header colour.
                drawRect(brush = brush)
            }
            drawPath(shadowPath, shadow)
            drawPath(path, sheetBrush)
        }
    }

@Preview(name = "Wave sheet", showBackground = true, backgroundColor = 0xFFE3E5F3, heightDp = 420)
@Composable
private fun WaveSheetScaffoldPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        WaveSheetScaffold(
            header = {
                Text("Hello, Rahul", style = PgType.headline, color = PgPalette.OnDark.compose)
                Text("Sunrise PG · Room 203", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
            },
            body = {
                Box(Modifier.padding(PgSpacing.md)) {
                    Text("Body sheet", style = PgType.title, color = PgPalette.TextPrimary.compose)
                }
            },
        )
    }
}

@Preview(name = "Wave sheet flipped", showBackground = true, backgroundColor = 0xFFE3E5F3, heightDp = 420)
@Composable
private fun WaveSheetFlippedPreview() {
    PgConnectTheme(role = AppRole.OWNER) {
        WaveSheetScaffold(
            flipped = true,
            header = {
                Text("November 2026", style = PgType.title, color = PgPalette.OnDark.compose)
            },
            body = {
                Box(Modifier.padding(PgSpacing.md)) {
                    Text("Light top", style = PgType.title, color = PgPalette.TextPrimary.compose)
                }
            },
        )
    }
}
