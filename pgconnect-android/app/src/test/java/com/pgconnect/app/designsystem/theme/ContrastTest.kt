package com.pgconnect.app.designsystem.theme

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fail the build when any text token pair drops below WCAG AA, and icon/large-text pairs
 * below 3:1. Runs on the JVM with no Android dependencies.
 */
class ContrastTest {
    private data class Pair(
        val name: String,
        val foreground: PgColor,
        val background: PgColor,
        val minimum: Double,
    )

    private val sheet = PgPalette.Sheet
    private val raised = PgPalette.Raised
    private val headerBottom = RolePalettes.Resident.headerBottom

    private val textPairs: List<Pair> = buildList {
        add(Pair("text primary on sheet", PgPalette.TextPrimary, sheet, 4.5))
        add(Pair("text primary on raised", PgPalette.TextPrimary, raised, 4.5))
        add(Pair("text secondary on sheet", PgPalette.TextSecondary, sheet, 4.5))
        add(Pair("text secondary on raised", PgPalette.TextSecondary, raised, 4.5))
        add(Pair("text disabled on sheet", PgPalette.TextDisabled, sheet, 4.5))
        add(Pair("heading on dark header", PgPalette.OnDark, headerBottom, 4.5))
        add(Pair("secondary text on dark header", PgPalette.OnDarkSecondary, headerBottom, 4.5))
        add(Pair("secondary text on nav bar", PgPalette.OnDarkSecondary, PgPalette.NavDark, 4.5))
        add(Pair("paid label on container", PgPalette.Paid, PgPalette.PaidContainer, 4.5))
        add(Pair("pending label on container", PgPalette.Pending, PgPalette.PendingContainer, 4.5))
        add(Pair("overdue label on container", PgPalette.Overdue, PgPalette.OverdueContainer, 4.5))
        add(Pair("low priority on container", PgPalette.PriorityLow, PgPalette.LowContainer, 4.5))
        add(Pair("medium priority on container", PgPalette.PriorityMedium, PgPalette.PendingContainer, 4.5))
        add(Pair("high priority on container", PgPalette.PriorityHigh, PgPalette.OverdueContainer, 4.5))
        add(Pair("info label on container", PgPalette.Info, PgPalette.InfoContainer, 4.5))
        add(Pair("offline badge on sheet", PgPalette.Offline, sheet, 4.5))
        add(Pair("glass body text", PgPalette.OnDark, PgPalette.GlassOverDark, 4.5))
        add(Pair("glass secondary text", PgPalette.OnDarkSecondary, PgPalette.GlassOverDark, 4.5))

        // Role accents: the strong variant is what text and icons use on the light sheet.
        AppRole.entries.forEach { role ->
            val palette = RolePalettes.of(role)
            add(Pair("$role accent text on sheet", palette.strong, sheet, 4.5))
            add(Pair("$role accent text on raised", palette.strong, raised, 4.5))
            add(Pair("$role accent on dark header", palette.onDark, palette.headerBottom, 4.5))
            add(Pair("$role label on control fill", palette.onStrong, palette.strong, 4.5))
        }
    }

    private val iconPairs: List<Pair> = buildList {
        add(Pair("text secondary icon on sheet", PgPalette.TextSecondary, sheet, 3.0))
        add(Pair("hairline on sheet", PgPalette.Hairline, sheet, 1.2))
        AppRole.entries.forEach { role ->
            val palette = RolePalettes.of(role)
            add(Pair("$role icon on dark header", palette.onDark, palette.headerBottom, 3.0))
            add(Pair("$role icon on accent fill", palette.onFill, palette.fill, 3.0))
        }
    }

    @Test
    fun `text token pairs meet WCAG AA`() {
        assertPairs(textPairs)
    }

    @Test
    fun `icon token pairs meet 3 to 1`() {
        assertPairs(iconPairs)
    }

    @Test
    fun `role palettes are visually distinct`() {
        val fills = AppRole.entries.map { RolePalettes.of(it).fill.argb }
        assertTrue("Role accent fills must differ", fills.toSet().size == AppRole.entries.size)
    }

    private fun assertPairs(pairs: List<Pair>) {
        val failures = pairs.mapNotNull { pair ->
            val ratio = pair.foreground.contrastRatio(pair.background)
            if (ratio < pair.minimum) {
                "${pair.name}: ${"%.2f".format(ratio)} < ${pair.minimum}"
            } else {
                null
            }
        }
        assertTrue(
            "Contrast failures:\n" + failures.joinToString(separator = "\n"),
            failures.isEmpty(),
        )
    }
}
