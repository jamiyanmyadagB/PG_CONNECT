package com.pgconnect.app.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.pgconnect.app.R

/**
 * Plus Jakarta Sans, SIL Open Font License 1.1, bundled in res/font
 * (see docs/VERSIONS.md). One rounded geometric sans for the whole app.
 */
val PgFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

private val evenLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

/** Semantic type tokens. Sizes are sp so font scale 2.0 keeps working. */
object PgType {
    val display = TextStyle(
        fontFamily = PgFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp,
        lineHeightStyle = evenLineHeight,
    )
    val headline = TextStyle(
        fontFamily = PgFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
        lineHeightStyle = evenLineHeight,
    )
    val title = TextStyle(
        fontFamily = PgFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        lineHeightStyle = evenLineHeight,
    )
    val body = TextStyle(
        fontFamily = PgFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        lineHeightStyle = evenLineHeight,
    )
    val bodyStrong = body.copy(fontWeight = FontWeight.Medium)
    val caption = TextStyle(
        fontFamily = PgFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        lineHeightStyle = evenLineHeight,
    )
    val label = TextStyle(
        fontFamily = PgFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        lineHeightStyle = evenLineHeight,
    )
    val numeric = TextStyle(
        fontFamily = PgFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
        lineHeightStyle = evenLineHeight,
    )
}

internal val PgMaterialTypography = Typography(
    displayLarge = PgType.display,
    headlineLarge = PgType.headline,
    headlineSmall = PgType.headline,
    titleLarge = PgType.title,
    titleMedium = PgType.title,
    bodyLarge = PgType.body,
    bodyMedium = PgType.body,
    bodySmall = PgType.caption,
    labelLarge = PgType.label,
    labelMedium = PgType.caption,
    labelSmall = PgType.caption,
)
