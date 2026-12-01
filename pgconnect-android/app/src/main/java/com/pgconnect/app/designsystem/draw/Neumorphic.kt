package com.pgconnect.app.designsystem.draw

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.NeuState
import com.pgconnect.app.designsystem.theme.PgPalette

/**
 * Shadow rendering strategy.
 *
 * Android's `Paint.setShadowLayer` only produces a shadow for text on hardware-accelerated
 * canvases; for shapes it silently draws nothing unless the canvas is backed by a software
 * layer. Compose draws its UI through RenderNodes on a hardware canvas, so the blur route is
 * unreliable across API levels (including minSdk 26).
 *
 * The default [Gradient] strategy therefore fakes the dual neumorphic shadow with stacked
 * translucent rounded rectangles plus gradient rims. It is deterministic on API 26 through the
 * latest API, needs no software layers, and allocates nothing per frame (all brushes are built
 * inside drawWithCache). [BlurPaint] is kept for the gallery comparison tile so the behaviour
 * can be re-verified on a device; [Flat] is the Reduced Effects fallback.
 */
enum class NeuShadowStrategy { Gradient, BlurPaint, Flat }

/**
 * Raised neumorphic surface: dark soft shadow bottom-right, white highlight top-left,
 * then the surface fill.
 */
fun Modifier.neuRaised(
    cornerRadius: Dp,
    depth: NeuDepth = NeuDepth.Normal,
    surface: Color = PgPalette.Raised.compose,
    darkShadow: Color = PgPalette.ShadowDark.compose,
    lightShadow: Color = PgPalette.ShadowLight.compose,
    strategy: NeuShadowStrategy = NeuShadowStrategy.Gradient,
    border: Color? = null,
): Modifier =
    drawWithCache {
        val radiusPx = cornerRadius.toPx()
        val spreadPx = depth.spread.toPx()
        val layers = depth.layers
        val darkAlpha = depth.darkAlpha
        val lightAlpha = depth.lightAlpha
        val fill = Brush.verticalGradient(
            colors = listOf(surface.lighten(0.06f), surface, surface.darken(0.03f)),
        )
        val usesFlat = strategy == NeuShadowStrategy.Flat || layers == 0

        onDrawBehind {
            if (usesFlat) {
                drawRoundRect(color = surface, cornerRadius = CornerRadius(radiusPx))
                drawRoundRect(
                    color = border ?: PgPalette.Hairline.compose,
                    cornerRadius = CornerRadius(radiusPx),
                    style = Stroke(width = 1.dp.toPx()),
                )
                return@onDrawBehind
            }
            // Dark shadow, growing outwards towards bottom-right.
            for (i in layers downTo 1) {
                val t = i.toFloat() / layers
                val grow = spreadPx * (0.45f + t)
                drawRoundRect(
                    color = darkShadow.copy(alpha = darkAlpha * (1f - t) + 0.02f),
                    topLeft = Offset(grow * 0.55f, grow * 0.7f),
                    size = Size(size.width + grow * 1.1f, size.height + grow * 1.4f),
                    cornerRadius = CornerRadius(radiusPx + grow),
                )
            }
            // Highlight, growing outwards towards top-left.
            for (i in layers downTo 1) {
                val t = i.toFloat() / layers
                val grow = spreadPx * (0.35f + t)
                drawRoundRect(
                    color = lightShadow.copy(alpha = lightAlpha * (1f - t) + 0.02f),
                    topLeft = Offset(-grow * 0.55f, -grow * 0.7f),
                    size = Size(size.width + grow * 1.1f, size.height + grow * 1.4f),
                    cornerRadius = CornerRadius(radiusPx + grow),
                )
            }
            drawRoundRect(brush = fill, cornerRadius = CornerRadius(radiusPx))
            border?.let {
                drawRoundRect(color = it, cornerRadius = CornerRadius(radiusPx), style = Stroke(width = 1.dp.toPx()))
            }
        }
    }

/**
 * Inset neumorphic surface for pressed/selected states and text fields: the light source
 * is still top-left, so the top-left rim is dark and the bottom-right rim is bright.
 */
fun Modifier.neuInset(
    cornerRadius: Dp,
    surface: Color = PgPalette.Inset.compose,
    darkShadow: Color = PgPalette.ShadowDark.compose,
    lightShadow: Color = PgPalette.ShadowLight.compose,
    strategy: NeuShadowStrategy = NeuShadowStrategy.Gradient,
    border: Color? = null,
): Modifier =
    drawWithCache {
        val radiusPx = cornerRadius.toPx()
        val fill = Brush.linearGradient(
            colors = listOf(surface.darken(0.06f), surface, surface.lighten(0.05f)),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height),
        )
        val topLeft = Brush.linearGradient(
            colors = listOf(darkShadow.copy(alpha = 0.38f), Color.Transparent),
            start = Offset(0f, 0f),
            end = Offset(size.width * 0.75f, size.height * 0.75f),
        )
        val bottomRight = Brush.linearGradient(
            colors = listOf(Color.Transparent, lightShadow.copy(alpha = 0.75f)),
            start = Offset(size.width * 0.35f, size.height * 0.35f),
            end = Offset(size.width, size.height),
        )
        val outline = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    cornerRadius = CornerRadius(radiusPx),
                ),
            )
        }
        val usesFlat = strategy == NeuShadowStrategy.Flat

        onDrawBehind {
            if (usesFlat) {
                drawRoundRect(color = surface, cornerRadius = CornerRadius(radiusPx))
                drawRoundRect(
                    color = border ?: PgPalette.Hairline.compose,
                    cornerRadius = CornerRadius(radiusPx),
                    style = Stroke(width = 1.dp.toPx()),
                )
                return@onDrawBehind
            }
            drawRoundRect(brush = fill, cornerRadius = CornerRadius(radiusPx))
            clipPath(outline) {
                drawRect(brush = topLeft)
                drawRect(brush = bottomRight)
            }
            drawRoundRect(
                color = border ?: darkShadow.copy(alpha = 0.35f),
                cornerRadius = CornerRadius(radiusPx),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }

/** Flat/outlined fallback used by Reduced Effects mode. */
fun Modifier.neuFlat(
    cornerRadius: Dp,
    surface: Color = PgPalette.Raised.compose,
    border: Color = PgPalette.Hairline.compose,
): Modifier =
    drawWithCache {
        val radiusPx = cornerRadius.toPx()
        onDrawBehind {
            drawRoundRect(color = surface, cornerRadius = CornerRadius(radiusPx))
            drawRoundRect(color = border, cornerRadius = CornerRadius(radiusPx), style = Stroke(width = 1.dp.toPx()))
        }
    }

/**
 * Explicit 2dp focus ring so keyboard/TalkBack focus is never signalled by shadow alone.
 */
fun Modifier.focusRing(
    focused: Boolean,
    cornerRadius: Dp,
    color: Color,
): Modifier =
    drawWithCache {
        val radiusPx = cornerRadius.toPx()
        onDrawBehind {
            if (focused) {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(radiusPx),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
    }

internal fun Color.lighten(amount: Float): Color {
    val f = 1f + amount
    return Color(
        red = (red * f).coerceIn(0f, 1f),
        green = (green * f).coerceIn(0f, 1f),
        blue = (blue * f).coerceIn(0f, 1f),
        alpha = alpha,
    )
}

internal fun Color.darken(amount: Float): Color {
    val f = 1f - amount
    return Color(
        red = (red * f).coerceIn(0f, 1f),
        green = (green * f).coerceIn(0f, 1f),
        blue = (blue * f).coerceIn(0f, 1f),
        alpha = alpha,
    )
}

/** Maps a neumorphic state onto the right modifier for the current effects mode. */
internal fun Modifier.neuSurface(
    state: NeuState,
    cornerRadius: Dp,
    depth: NeuDepth,
    reducedEffects: Boolean,
    surface: Color,
    border: Color? = null,
): Modifier =
    when {
        reducedEffects || depth == NeuDepth.Flat -> neuFlat(cornerRadius, surface, border ?: PgPalette.Hairline.compose)
        state == NeuState.Inset -> neuInset(cornerRadius, surface, border = border)
        else -> neuRaised(cornerRadius, depth, surface, border = border)
    }
