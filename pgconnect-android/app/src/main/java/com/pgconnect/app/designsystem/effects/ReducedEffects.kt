package com.pgconnect.app.designsystem.effects

import android.app.ActivityManager
import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Reduced Effects mode: swaps neumorphic shadows and glass for flat Material 3
 * surfaces with thin borders. Defaults ON for low-RAM devices so the app stays
 * usable on cheap hardware. Users can override it in Settings.
 */
val LocalReducedEffects = compositionLocalOf { false }

/**
 * True when the platform "Remove animations" accessibility setting is on
 * (Settings.Global.ANIMATOR_DURATION_SCALE == 0). Motion tokens collapse to 0 ms.
 */
val LocalAnimationsEnabled = staticCompositionLocalOf { true }

fun isLowRamDevice(context: Context): Boolean {
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    return manager?.isLowRamDevice == true
}

fun areSystemAnimationsDisabled(context: Context): Boolean =
    runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.getOrDefault(false)

@Composable
fun rememberReducedEffectsDefault(): Boolean {
    val context = LocalContext.current
    return remember(context) { isLowRamDevice(context) }
}

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) { !areSystemAnimationsDisabled(context) }
}
