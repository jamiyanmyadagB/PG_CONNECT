package com.pgconnect.app.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.PgColor
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/** Payment state. Never communicated by colour alone: each has an icon and a label. */
enum class PaymentStatus(
    val label: String,
) {
    PAID("Paid"),
    PENDING("Pending"),
    OVERDUE("Overdue"),
}

/** Complaint priority. */
enum class ComplaintPriority(
    val label: String,
) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}

private data class ChipColors(
    val container: PgColor,
    val content: PgColor,
)

private fun paymentColors(status: PaymentStatus): ChipColors =
    when (status) {
        PaymentStatus.PAID -> ChipColors(PgPalette.PaidContainer, PgPalette.Paid)
        PaymentStatus.PENDING -> ChipColors(PgPalette.PendingContainer, PgPalette.Pending)
        PaymentStatus.OVERDUE -> ChipColors(PgPalette.OverdueContainer, PgPalette.Overdue)
    }

private fun priorityColors(priority: ComplaintPriority): ChipColors =
    when (priority) {
        ComplaintPriority.LOW -> ChipColors(PgPalette.LowContainer, PgPalette.PriorityLow)
        ComplaintPriority.MEDIUM -> ChipColors(PgPalette.PendingContainer, PgPalette.PriorityMedium)
        ComplaintPriority.HIGH -> ChipColors(PgPalette.OverdueContainer, PgPalette.PriorityHigh)
    }

@Composable
fun StatusChip(
    status: PaymentStatus,
    modifier: Modifier = Modifier,
) {
    val colors = paymentColors(status)
    StatusPill(
        label = status.label,
        colors = colors,
        modifier = modifier,
        icon = if (status == PaymentStatus.PAID) PgIcons.Check else PgIcons.Alert,
        description = "Payment status ${status.label}",
    )
}

@Composable
fun PriorityChip(
    priority: ComplaintPriority,
    modifier: Modifier = Modifier,
) {
    val colors = priorityColors(priority)
    StatusPill(
        label = priority.label,
        colors = colors,
        modifier = modifier,
        icon = if (priority == ComplaintPriority.HIGH) PgIcons.Alert else PgIcons.Chart,
        description = "${priority.label} priority",
    )
}

@Composable
private fun StatusPill(
    label: String,
    colors: ChipColors,
    @DrawableRes icon: Int,
    description: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.container.compose)
            .padding(horizontal = PgSpacing.sm, vertical = PgSpacing.xxs)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = colors.content.compose,
            modifier = Modifier.size(PgSize.iconSm),
        )
        Text(text = label, style = PgType.caption, color = colors.content.compose)
    }
}

@Preview(name = "Payment chips", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun PaymentChipsPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Row(
            modifier = Modifier.padding(PgSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            PaymentStatus.entries.forEach { StatusChip(it) }
        }
    }
}

@Preview(name = "Priority chips", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun PriorityChipsPreview() {
    PgConnectTheme(role = AppRole.CARETAKER) {
        Row(
            modifier = Modifier.padding(PgSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            ComplaintPriority.entries.forEach { PriorityChip(it) }
        }
    }
}
