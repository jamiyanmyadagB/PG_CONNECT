package com.pgconnect.app.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * A color token stored as a packed ARGB value so contrast math can run in JVM unit tests
 * without touching android.graphics.Color.
 */
@JvmInline
value class PgColor(
    val argb: Long,
) {
    val compose: Color get() = Color(argb)

    private fun channel(shift: Int): Double {
        val srgb = ((argb shr shift) and 0xFF).toDouble() / 255.0
        return if (srgb <= 0.04045) srgb / 12.92 else Math.pow((srgb + 0.055) / 1.055, 2.4)
    }

    /** WCAG 2.x relative luminance. */
    fun relativeLuminance(): Double = 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)

    /** WCAG 2.x contrast ratio, between 1.0 and 21.0. */
    fun contrastRatio(against: PgColor): Double {
        val a = relativeLuminance()
        val b = against.relativeLuminance()
        return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
    }

    /** Same hue with a new alpha channel; used for glass fills and shadow layers. */
    fun withAlpha(alpha: Float): PgColor {
        val a = (alpha.coerceIn(0f, 1f) * 255f).toLong() and 0xFF
        return PgColor((a shl 24) or (argb and 0x00FFFFFF))
    }

    /** Flattens a translucent layer over an opaque background so contrast can be measured. */
    fun blendOver(background: PgColor): PgColor {
        val a = ((argb shr 24) and 0xFF).toInt() / 255f

        fun mix(shift: Int): Long {
            val fg = ((argb shr shift) and 0xFF).toFloat()
            val bg = ((background.argb shr shift) and 0xFF).toFloat()
            return (fg * a + bg * (1f - a)).toLong() and 0xFF
        }
        return PgColor((0xFFL shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0))
    }
}

fun pg(color: Long): PgColor = PgColor(color)
