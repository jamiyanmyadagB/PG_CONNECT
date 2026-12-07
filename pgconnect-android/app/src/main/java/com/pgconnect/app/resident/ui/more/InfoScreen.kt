package com.pgconnect.app.resident.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold

data class InfoEntry(val label: String, val detail: String)

private val HOUSE_RULES = listOf(
    InfoEntry("Quiet hours", "10:30 PM to 7:00 AM. Keep calls and music low in shared areas."),
    InfoEntry("Visitors", "Guests are welcome in common areas until 9:00 PM. Overnight guests need caretaker approval."),
    InfoEntry("Shared spaces", "Leave the kitchen and lounge clean after use; label food in the fridge."),
    InfoEntry("Safety", "No candles, incense or open flames inside rooms. Report damaged wiring immediately."),
    InfoEntry("Water & power", "Switch off lights and fans when leaving. Report leaks the same day."),
    InfoEntry("Rent", "Rent is due by the 5th of every month. Use Payments in the app for receipts."),
)

private val EMERGENCY_CONTACTS = listOf(
    InfoEntry("Caretaker", "Available 8:00 AM – 9:00 PM · use Complaints for non-urgent issues"),
    InfoEntry("PG owner", "Reachable through the PG office during business hours"),
    InfoEntry("Ambulance", "108"),
    InfoEntry("Police", "100"),
    InfoEntry("Fire", "101"),
    InfoEntry("Women's helpline", "1091"),
)

private val HELP_TOPICS = listOf(
    InfoEntry("Raise an issue", "Open Complaints, describe the problem and submit. Your caretaker assigns priority."),
    InfoEntry("See solved issues", "Notices keeps resolved complaints with submitted and solved dates."),
    InfoEntry("Pay rent", "Payments shows the current bill, history and a UPI / Google Pay button."),
    InfoEntry("Update your room", "My Room shows bed, amenities and roommates. Contact the caretaker for changes."),
    InfoEntry("Feedback", "Use the feedback form on this More screen for anything about the PG experience."),
)

enum class InfoKind(val title: String, val subtitle: String) {
    HOUSE_RULES("House rules", "Living together at the PG"),
    EMERGENCY("Emergency contacts", "Important numbers"),
    HELP("Help & support", "Getting things done in PGConnect"),
}

@Composable
fun InfoScreen(
    kind: InfoKind,
    onBack: (() -> Unit)? = null,
) {
    val entries = when (kind) {
        InfoKind.HOUSE_RULES -> HOUSE_RULES
        InfoKind.EMERGENCY -> EMERGENCY_CONTACTS
        InfoKind.HELP -> HELP_TOPICS
    }
    SheetScreenScaffold(
        title = kind.title,
        subtitle = kind.subtitle,
        onBack = onBack,
        modifier = Modifier.testTag("info-screen"),
    ) {
        SectionTitle(kind.title)
        entries.forEach { entry ->
            NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
                Column(
                    modifier = Modifier.padding(PgSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
                ) {
                    Text(text = entry.label, style = PgType.bodyStrong, color = PgPalette.TextPrimary.compose)
                    Text(text = entry.detail, style = PgType.body, color = PgPalette.TextSecondary.compose)
                }
            }
        }
        if (kind == InfoKind.HELP) {
            Text(
                text = "Still stuck? Raise a complaint and your caretaker will follow up.",
                style = PgType.caption,
                color = PgPalette.TextSecondary.compose,
            )
        }
    }
}
