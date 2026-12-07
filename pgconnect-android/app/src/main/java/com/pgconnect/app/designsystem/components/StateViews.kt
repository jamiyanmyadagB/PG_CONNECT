package com.pgconnect.app.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.effects.LocalAnimationsEnabled
import com.pgconnect.app.designsystem.effects.LocalReducedEffects
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Empty / Error / Loading in the Soft Wave language: a raised sheet card with an accent icon,
 * readable copy and a single clear action.
 */
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = PgIcons.Document,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    StateShell(
        modifier = modifier,
        icon = icon,
        title = title,
        message = message,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Composable
fun ErrorState(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String = "Try again",
) {
    StateShell(
        modifier = modifier,
        icon = PgIcons.Alert,
        title = title,
        message = message,
        actionLabel = retryLabel,
        onAction = onRetry,
        tint = PgPalette.Overdue,
    )
}

@Composable
private fun StateShell(
    modifier: Modifier,
    @DrawableRes icon: Int,
    title: String,
    message: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    tint: com.pgconnect.app.designsystem.theme.PgColor = LocalRolePalette.current.strong,
) {
    NeuSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = PgRadius.glass,
        depth = com.pgconnect.app.designsystem.theme.NeuDepth.Normal,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PgSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(tint.compose.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = tint.compose,
                    modifier = Modifier.size(PgSize.iconLg),
                )
            }
            Text(
                text = title,
                style = PgType.title,
                color = PgPalette.TextPrimary.compose,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = PgType.body,
                color = PgPalette.TextSecondary.compose,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    shape = PgRadius.pillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalRolePalette.current.strong.compose,
                        contentColor = LocalRolePalette.current.onStrong.compose,
                    ),
                    modifier = Modifier.sizeIn(minHeight = PgSize.minTouchTarget),
                ) {
                    Text(actionLabel, style = PgType.label)
                }
            }
        }
    }
}

/**
 * Loading placeholder made of neumorphic bars. The shimmer is disabled when the platform
 * "remove animations" setting is on or Reduced Effects is active.
 */
@Composable
fun LoadingSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 3,
    label: String = "Loading",
) {
    val animations = LocalAnimationsEnabled.current
    val reduced = LocalReducedEffects.current
    val alpha = if (animations && !reduced) {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val value by transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "skeletonAlpha",
        )
        value
    } else {
        0.75f
    }

    NeuSurface(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = PgRadius.glass,
        depth = com.pgconnect.app.designsystem.theme.NeuDepth.Light,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
        ) {
            Text(text = label, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            repeat(rows) { index ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PgPalette.SheetDeep.compose.copy(alpha = alpha)),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(if (index % 2 == 0) 0.72f else 0.55f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(PgPalette.SheetDeep.compose.copy(alpha = alpha)),
                        )
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(PgPalette.SheetDeep.compose.copy(alpha = alpha * 0.8f)),
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Empty state", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun EmptyStatePreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        Box(Modifier.padding(PgSpacing.md)) {
            EmptyState(
                title = "No complaints yet",
                message = "Anything broken in your room? Raise a complaint and the caretaker will pick it up.",
                actionLabel = "Raise complaint",
                onAction = {},
            )
        }
    }
}

@Preview(name = "Error state", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun ErrorStatePreview() {
    PgConnectTheme(role = AppRole.CARETAKER) {
        Box(Modifier.padding(PgSpacing.md)) {
            ErrorState(title = "Could not load tasks", message = "Check your connection and try again.", onRetry = {})
        }
    }
}

@Preview(name = "Loading skeleton", showBackground = true, backgroundColor = 0xFFE3E5F3)
@Composable
private fun LoadingSkeletonPreview() {
    PgConnectTheme(role = AppRole.OWNER, animationsEnabled = false) {
        Box(Modifier.padding(PgSpacing.md)) {
            LoadingSkeleton(rows = 3, label = "Loading today's priorities")
        }
    }
}
