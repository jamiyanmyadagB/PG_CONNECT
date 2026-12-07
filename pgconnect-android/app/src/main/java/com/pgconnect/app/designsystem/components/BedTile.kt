package com.pgconnect.app.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.draw.focusRing
import com.pgconnect.app.designsystem.draw.neuSurface
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.NeuState
import com.pgconnect.app.designsystem.theme.PgColor
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/** Bed occupancy state for the room grid. */
enum class BedStatus(
    val label: String,
) {
    OCCUPIED("Occupied"),
    AVAILABLE("Available"),
    MAINTENANCE("Maintenance"),
}

private fun bedColors(status: BedStatus): PgColor =
    when (status) {
        BedStatus.OCCUPIED -> PgPalette.Info
        BedStatus.AVAILABLE -> PgPalette.Paid
        BedStatus.MAINTENANCE -> PgPalette.Pending
    }

private fun bedContainer(status: BedStatus): PgColor =
    when (status) {
        BedStatus.OCCUPIED -> PgPalette.InfoContainer
        BedStatus.AVAILABLE -> PgPalette.PaidContainer
        BedStatus.MAINTENANCE -> PgPalette.PendingContainer
    }

private fun bedIcon(status: BedStatus): Int =
    when (status) {
        BedStatus.OCCUPIED -> PgIcons.Users
        BedStatus.AVAILABLE -> PgIcons.Check
        BedStatus.MAINTENANCE -> PgIcons.Wrench
    }

/** One bed tile: bed letter, occupant (first name only) or status, colour + icon + label. */
@Composable
fun BedTile(
    bedLabel: String,
    status: BedStatus,
    modifier: Modifier = Modifier,
    residentName: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val reduced = LocalReducedEffects.current
    val palette = LocalRolePalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val content = when (status) {
        BedStatus.OCCUPIED -> residentName ?: "Occupied"
        BedStatus.AVAILABLE -> "Available"
        BedStatus.MAINTENANCE -> "Under maintenance"
    }
    val description = "Bed $bedLabel, ${status.label}, $content"

    Box(
        modifier = modifier
            .sizeIn(minWidth = 96.dp, minHeight = PgSize.tileMinHeight)
            .neuSurface(
                state = if (pressed) NeuState.Inset else NeuState.Raised,
                cornerRadius = PgRadius.tile,
                depth = NeuDepth.Light,
                reducedEffects = reduced,
                surface = PgPalette.Raised.compose,
            ).clip(PgRadius.tileShape)
            .focusRing(focused, PgRadius.tile, palette.strong.compose)
            .semantics { contentDescription = description }
            .let { base ->
                if (onClick != null) {
                    base.selectable(
                        selected = false,
                        role = Role.Button,
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    base
                }
            }.padding(PgSpacing.sm),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PgSpacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Bed $bedLabel", style = PgType.title, color = PgPalette.TextPrimary.compose)
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(bedContainer(status).compose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(bedIcon(status)),
                        contentDescription = null,
                        tint = bedColors(status).compose,
                        modifier = Modifier.size(PgSize.iconSm),
                    )
                }
            }
            Text(text = content, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            Row(
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(bedColors(status).compose),
                )
                Text(text = status.label, style = PgType.caption, color = bedColors(status).compose)
            }
        }
    }
}

/** Legend that always accompanies a bed grid. */
@Composable
fun BedLegend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BedStatus.entries.forEach { status ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(bedColors(status).compose))
                Text(text = status.label, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
        }
    }
}

@Preview(name = "Bed tiles", showBackground = true, backgroundColor = 0xFFE3E5F3, widthDp = 380)
@Composable
private fun BedTilePreview() {
    PgConnectTheme(role = AppRole.CARETAKER) {
        Column(Modifier.padding(PgSpacing.md), verticalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
            Row(horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm)) {
                BedTile("A", BedStatus.OCCUPIED, residentName = "Rahul")
                BedTile("B", BedStatus.AVAILABLE)
                BedTile("C", BedStatus.MAINTENANCE)
            }
            BedLegend()
        }
    }
}
