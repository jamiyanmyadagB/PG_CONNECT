package com.pgconnect.app.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.draw.neuSurface
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.NeuState
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/** Chat message bubble: raised for the assistant, accent-filled for the user. */
@Composable
fun ChatBubble(
    message: String,
    fromUser: Boolean,
    modifier: Modifier = Modifier,
    timeLabel: String? = null,
) {
    val palette = LocalRolePalette.current
    val reduced = LocalReducedEffects.current
    val bubbleShape = if (fromUser) {
        RoundedCornerShape(
            topStart = PgRadius.chip,
            topEnd = PgRadius.chip,
            bottomStart = PgRadius.chip,
            bottomEnd = 6.dp,
        )
    } else {
        RoundedCornerShape(
            topStart = PgRadius.chip,
            topEnd = PgRadius.chip,
            bottomEnd = PgRadius.chip,
            bottomStart = 6.dp,
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .let { base ->
                    if (fromUser) {
                        base
                            .neuSurface(
                                state = NeuState.Raised,
                                cornerRadius = PgRadius.chip,
                                depth = NeuDepth.Flat,
                                reducedEffects = true,
                                surface = palette.strong.compose,
                            ).padding(PgSpacing.sm)
                    } else {
                        base
                            .neuSurface(
                                state = NeuState.Raised,
                                cornerRadius = PgRadius.chip,
                                depth = NeuDepth.Light,
                                reducedEffects = reduced,
                                surface = PgPalette.Raised.compose,
                            ).padding(PgSpacing.sm)
                    }
                },
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
        ) {
            Text(
                text = message,
                style = PgType.body,
                color = if (fromUser) palette.onStrong.compose else PgPalette.TextPrimary.compose,
            )
            timeLabel?.let {
                Text(
                    text = it,
                    style = PgType.caption,
                    color = if (fromUser) {
                        palette.onStrong.compose.copy(alpha = 0.85f)
                    } else {
                        PgPalette.TextSecondary.compose
                    },
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}

@Preview(name = "Chat bubbles", showBackground = true, backgroundColor = 0xFFE3E5F3, widthDp = 380)
@Composable
private fun ChatBubblePreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            ChatBubble(message = "How to request a room change?", fromUser = true, timeLabel = "10:24")
            ChatBubble(
                message = "Open More → Room change request, pick the room you prefer and add a reason. " +
                    "The caretaker will review it.",
                fromUser = false,
                timeLabel = "10:25",
            )
        }
    }
}
