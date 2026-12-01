package com.pgconnect.app.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.pgconnect.app.designsystem.effects.LocalAnimationsEnabled
import com.pgconnect.app.designsystem.effects.LocalReducedEffects

val LocalRolePalette = staticCompositionLocalOf { RolePalettes.Resident }
val LocalAppRole = staticCompositionLocalOf { AppRole.RESIDENT }

/**
 * The Soft Wave theme: role tint + light lavender sheet + typography + effects mode.
 * Screens read tokens from this scope only.
 */
@Composable
fun PgConnectTheme(
    role: AppRole = AppRole.RESIDENT,
    reducedEffects: Boolean = false,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = RolePalettes.of(role)
    val scheme = lightColorScheme(
        primary = palette.strong.compose,
        onPrimary = palette.onFill.compose,
        primaryContainer = PgPalette.Raised.compose,
        onPrimaryContainer = PgPalette.TextPrimary.compose,
        secondary = palette.fill.compose,
        onSecondary = palette.onFill.compose,
        background = PgPalette.Sheet.compose,
        onBackground = PgPalette.TextPrimary.compose,
        surface = PgPalette.Sheet.compose,
        onSurface = PgPalette.TextPrimary.compose,
        surfaceVariant = PgPalette.Raised.compose,
        onSurfaceVariant = PgPalette.TextSecondary.compose,
        outline = PgPalette.Hairline.compose,
        error = PgPalette.Overdue.compose,
        onError = PgPalette.OnDark.compose,
    )

    CompositionLocalProvider(
        LocalRolePalette provides palette,
        LocalAppRole provides role,
        LocalReducedEffects provides reducedEffects,
        LocalAnimationsEnabled provides animationsEnabled,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = PgMaterialTypography,
            content = content,
        )
    }
}
