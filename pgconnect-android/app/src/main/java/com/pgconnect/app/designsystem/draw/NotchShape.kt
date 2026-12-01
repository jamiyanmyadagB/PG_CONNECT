package com.pgconnect.app.designsystem.draw

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection

/**
 * Header background with a semicircular notch cut into its bottom edge, so the avatar
 * sits "in" the header and the light sheet flows around it.
 */
class NotchShape(
    private val notchRadius: Dp,
    private val centerFraction: Float = 0.5f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = with(density) { notchRadius.toPx() }.coerceAtMost(size.width / 3f)
        val cx = size.width * centerFraction
        val bottom = size.height
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, bottom)
            lineTo(cx + radius, bottom)
            // Semicircular cut rising into the header.
            arcTo(
                rect = Rect(cx - radius, bottom - radius, cx + radius, bottom + radius),
                startAngleDegrees = 0f,
                sweepAngleDegrees = -180f,
                forceMoveTo = false,
            )
            lineTo(0f, bottom)
            close()
        }
        return Outline.Generic(path)
    }
}
