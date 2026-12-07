package com.pgconnect.app.designsystem.draw

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * The Soft Wave sheet edge: a smooth S-curve (cubic Bezier) that joins the dark header to
 * the light body sheet. [atTop] puts the curve on the body's top edge (default); when false
 * the sheet is flipped (light top, dark bottom).
 */
class WaveEdgeShape(
    private val amplitude: Dp,
    private val atTop: Boolean = true,
    private val inflection: Float = 0.55f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val amp = with(density) { amplitude.toPx() }.coerceAtMost(size.height / 2f)
        val path = Path()
        if (atTop) {
            path.moveTo(0f, amp)
            path.cubicTo(
                size.width * 0.32f,
                amp,
                size.width * inflection,
                0f,
                size.width,
                0f,
            )
            path.lineTo(size.width, size.height)
            path.lineTo(0f, size.height)
        } else {
            path.moveTo(0f, 0f)
            path.lineTo(size.width, 0f)
            path.lineTo(size.width, size.height - amp)
            path.cubicTo(
                size.width * inflection,
                size.height,
                size.width * 0.32f,
                size.height - amp,
                0f,
                size.height - amp,
            )
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * Rounded sheet used for flipped/dark bottom strips (date/month strips), where the curve is
 * decorative rather than the main join.
 */
fun softSheetShape(corner: Dp = Dp(28f)): Shape = RoundedCornerShape(corner)
