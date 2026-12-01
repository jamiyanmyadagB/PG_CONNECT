package com.pgconnect.app.designsystem.theme

/**
 * The three role experiences. One app, three tints (AGENTS.md section 20.1).
 */
enum class AppRole { RESIDENT, CARETAKER, OWNER }

/**
 * Per-role tint. `fill` is decorative (progress bars, glows, large accents only);
 * `strong` is the AA-safe variant for text and icons on the light sheet;
 * `onDark` is the AA-safe accent for the dark gradient; `onFill` is the readable
 * foreground for a solid accent-filled control.
 */
data class RolePalette(
    val headerTop: PgColor,
    val headerBottom: PgColor,
    val fill: PgColor,
    val strong: PgColor,
    val onDark: PgColor,
    val onFill: PgColor,
    val onStrong: PgColor,
)

object RolePalettes {
    val Resident = RolePalette(
        headerTop = pg(0xFF23244F),
        headerBottom = pg(0xFF0E0F2B),
        fill = pg(0xFF5B6CFF),
        strong = pg(0xFF3346D6),
        onDark = pg(0xFF8E9BFF),
        onFill = pg(0xFFFFFFFF),
        onStrong = pg(0xFFFFFFFF),
    )

    val Caretaker = RolePalette(
        headerTop = pg(0xFF163A33),
        headerBottom = pg(0xFF081F1B),
        fill = pg(0xFF2FB67C),
        strong = pg(0xFF0B6B45),
        onDark = pg(0xFF5FD8A3),
        onFill = pg(0xFF06281A),
        onStrong = pg(0xFFFFFFFF),
    )

    val Owner = RolePalette(
        headerTop = pg(0xFF2E2159),
        headerBottom = pg(0xFF120B2C),
        fill = pg(0xFF8B6CFA),
        strong = pg(0xFF5B3FC4),
        onDark = pg(0xFFB9A3FF),
        onFill = pg(0xFF1B0F35),
        onStrong = pg(0xFFFFFFFF),
    )

    fun of(role: AppRole): RolePalette =
        when (role) {
            AppRole.RESIDENT -> Resident
            AppRole.CARETAKER -> Caretaker
            AppRole.OWNER -> Owner
        }
}

/**
 * Shared light-sheet, dark-header and semantic tokens. Every value is the only
 * place its colour literal appears; screens read tokens only.
 */
object PgPalette {
    val Sheet = pg(0xFFE3E5F3)
    val SheetDeep = pg(0xFFD8DBEE)
    val Raised = pg(0xFFECEEF9)
    val Inset = pg(0xFFDDE0F0)

    val ShadowLight = pg(0xFFFFFFFF)
    val ShadowDark = pg(0xFFB7BBD6)
    val Hairline = pg(0xFFC9CDE3)

    val TextPrimary = pg(0xFF1F2147)
    val TextSecondary = pg(0xFF5A5E85)
    val TextDisabled = pg(0xFF5A5E85)
    val OnDark = pg(0xFFFFFFFF)
    val OnDarkSecondary = pg(0xFFC9CCF2)
    val HairlineOnDark = pg(0xFF3A3C6B)
    val NavDark = pg(0xFF0B0C20)

    // Semantic states: always paired with an icon and a text label, never colour alone.
    val Paid = pg(0xFF12643E)
    val PaidContainer = pg(0xFFCDEBDC)
    val Pending = pg(0xFF8A5A00)
    val PendingContainer = pg(0xFFF3E4C2)
    val Overdue = pg(0xFFB3261E)
    val OverdueContainer = pg(0xFFF3D4D1)
    val PriorityHigh = pg(0xFFB3261E)
    val PriorityMedium = pg(0xFF8A5A00)
    val PriorityLow = pg(0xFF1B6B57)
    val LowContainer = pg(0xFFCFE9E1)
    val Info = pg(0xFF2A4B8D)
    val InfoContainer = pg(0xFFD6DFF6)
    val Offline = pg(0xFF7A4B00)

    /** Flattened approximation of a glass card fill over the dark header, for contrast tests. */
    val GlassOverDark = pg(0x33FFFFFF).blendOver(pg(0xFF0E0F2B))
}
