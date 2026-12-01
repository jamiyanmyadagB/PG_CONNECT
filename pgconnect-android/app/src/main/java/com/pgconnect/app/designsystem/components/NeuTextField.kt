package com.pgconnect.app.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.pgconnect.app.designsystem.draw.focusRing
import com.pgconnect.app.designsystem.draw.neuSurface
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.icons.PgIcons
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

/**
 * Inset text field. Focus adds a ring, error adds a border plus an icon and message, so state
 * is never carried by colour alone. The label is always visible (not a floating placeholder).
 */
@Composable
fun NeuTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    @DrawableRes leadingIcon: Int? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val reduced = LocalReducedEffects.current
    val palette = LocalRolePalette.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs)) {
        Text(
            text = label,
            style = PgType.caption,
            color = if (isError) PgPalette.Overdue.compose else PgPalette.TextSecondary.compose,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PgRadius.fieldShape)
                .neuSurface(
                    state = NeuState.Inset,
                    cornerRadius = PgRadius.field,
                    depth = NeuDepth.Light,
                    reducedEffects = reduced,
                    surface = PgPalette.Raised.compose,
                    border = when {
                        isError -> PgPalette.Overdue.compose
                        focused -> palette.strong.compose
                        else -> null
                    },
                ).focusRing(focused, PgRadius.field, palette.strong.compose)
                .padding(horizontal = PgSpacing.md, vertical = PgSpacing.sm)
                .semantics { contentDescription = label },
            horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leadingIcon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    tint = PgPalette.TextSecondary.compose,
                    modifier = Modifier.size(PgSize.iconMd),
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                singleLine = singleLine,
                textStyle = PgType.body.copy(color = PgPalette.TextPrimary.compose),
                cursorBrush = SolidColor(palette.strong.compose),
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                interactionSource = interaction,
                decorationBox = { inner ->
                    if (value.isEmpty() && placeholder != null) {
                        Text(text = placeholder, style = PgType.body, color = PgPalette.TextSecondary.compose)
                    }
                    inner()
                },
            )
        }
        if (supportingText != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isError) {
                    Icon(
                        painter = painterResource(PgIcons.Alert),
                        contentDescription = "Error",
                        tint = PgPalette.Overdue.compose,
                        modifier = Modifier.size(PgSize.iconSm),
                    )
                }
                Text(
                    text = supportingText,
                    style = PgType.caption,
                    color = if (isError) PgPalette.Overdue.compose else PgPalette.TextSecondary.compose,
                )
            }
        }
    }
}

@Preview(name = "Text field", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun TextFieldPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Column(Modifier.padding(PgSpacing.md), verticalArrangement = Arrangement.spacedBy(PgSpacing.md)) {
            NeuTextField(value = "", onValueChange = {}, label = "Email", placeholder = "you@example.com")
            NeuTextField(
                value = "12",
                onValueChange = {},
                label = "Flat / room",
                isError = true,
                supportingText = "Enter a room number like 203",
            )
        }
    }
}

@Preview(name = "Text field disabled", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun TextFieldDisabledPreview() {
    PgConnectTheme(role = AppRole.OWNER, reducedEffects = true) {
        Column(Modifier.padding(PgSpacing.md)) {
            NeuTextField(value = "Sunrise PG", onValueChange = {}, label = "PG name", enabled = false)
        }
    }
}
