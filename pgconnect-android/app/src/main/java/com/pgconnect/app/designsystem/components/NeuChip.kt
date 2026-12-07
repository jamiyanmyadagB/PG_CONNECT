package com.pgconnect.app.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.pgconnect.app.designsystem.draw.neuSurface
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.NeuState
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/** Raised (unselected) / inset (selected) chip used for suggestion and filter chips. */
@Composable
fun NeuChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIcon: Int? = null,
    enabled: Boolean = true,
) {
    val reduced = LocalReducedEffects.current
    val palette = LocalRolePalette.current
    Row(
        modifier = modifier
            .height(PgSize.minTouchTarget)
            .neuSurface(
                state = if (selected) NeuState.Inset else NeuState.Raised,
                cornerRadius = PgSize.minTouchTarget / 2,
                depth = NeuDepth.Light,
                reducedEffects = reduced,
                surface = if (selected) PgPalette.Inset.compose else PgPalette.Raised.compose,
            ).clip(PgRadius.pillShape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ).padding(horizontal = PgSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingIcon?.let {
            Icon(
                painter = painterResource(it),
                contentDescription = null,
                tint = if (selected) palette.strong.compose else PgPalette.TextSecondary.compose,
                modifier = Modifier.size(PgSize.iconSm),
            )
        }
        Text(
            text = text,
            style = PgType.body,
            color = if (selected) palette.strong.compose else PgPalette.TextPrimary.compose,
            maxLines = 1,
        )
    }
}

@Preview(name = "Chips", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun ChipPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Row(
            modifier = Modifier.padding(PgSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            NeuChip(text = "Show my payments", selected = false, onClick = {})
            NeuChip(text = "Report an issue", selected = true, onClick = {
            }, leadingIcon = com.pgconnect.app.designsystem.icons.PgIcons.Complaint)
        }
    }
}
