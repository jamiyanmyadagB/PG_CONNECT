package com.pgconnect.app.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Spacing scale (AGENTS.md 20.2). Screens use these, never raw dp literals. */
object PgSpacing {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val sm: Dp = 12.dp
    val md: Dp = 16.dp
    val lg: Dp = 20.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
}

/** Corner radii for the neumorphic language. */
object PgRadius {
    val tile: Dp = 24.dp
    val glass: Dp = 28.dp
    val field: Dp = 18.dp
    val segment: Dp = 20.dp
    val chip: Dp = 16.dp

    val tileShape = RoundedCornerShape(tile)
    val glassShape = RoundedCornerShape(glass)
    val fieldShape = RoundedCornerShape(field)
    val segmentShape = RoundedCornerShape(segment)
    val chipShape = RoundedCornerShape(chip)
    val pillShape = CircleShape
}

/** Fixed component sizes. */
object PgSize {
    val minTouchTarget: Dp = 48.dp
    val tileMinHeight: Dp = 88.dp
    val centerButton: Dp = 72.dp
    val avatar: Dp = 40.dp
    val notchAvatar: Dp = 52.dp
    val iconSm: Dp = 18.dp
    val iconMd: Dp = 22.dp
    val iconLg: Dp = 26.dp
    val progressHeight: Dp = 6.dp
    val topBarHeight: Dp = 64.dp
    val bottomBarHeight: Dp = 76.dp
    val waveAmplitude: Dp = 48.dp
    val notchRadius: Dp = 32.dp
}

/**
 * Strength of the dual shadow treatment. `Light` is used inside dense scrolling
 * lists so shadow layers stay cheap; `Normal` is the default surface depth.
 */
enum class NeuDepth(
    val layers: Int,
    val spread: Dp,
    val darkAlpha: Float,
    val lightAlpha: Float,
) {
    Flat(0, 0.dp, 0f, 0f),
    Light(4, 3.dp, 0.28f, 0.70f),
    Normal(6, 5.dp, 0.32f, 0.90f),
}

/** Interaction treatment for a neumorphic surface. */
enum class NeuState { Raised, Inset, Flat }

object PgMotion {
    const val PRESS_MS = 120
    const val SELECT_MS = 180
    const val ENTER_MS = 220
}
