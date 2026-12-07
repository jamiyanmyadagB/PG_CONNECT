package com.pgconnect.app.resident.ui.notifications

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.hilt.navigation.compose.hiltViewModel
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.resident.domain.NotificationResponse
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.StatusPill

/** Notifications: unread updates from the PG, tap to mark one read. */
@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()

    SheetScreenScaffold(
        title = "Notifications",
        subtitle = when {
            uiState.unreadCount > 0 -> "${uiState.unreadCount} unread"
            uiState.notifications.isNotEmpty() -> "You're all caught up"
            else -> "Updates from your PG"
        },
        onBack = onBack,
        modifier = Modifier.testTag("notifications-screen"),
    ) {
        when {
            uiState.isLoading && uiState.notifications.isEmpty() ->
                LoadingSkeleton(rows = 3, label = "Loading notifications")
            uiState.error != null && uiState.notifications.isEmpty() -> ErrorState(
                title = "Couldn't load notifications",
                message = uiState.error.orEmpty(),
                onRetry = { viewModel.loadNotifications() },
            )
            uiState.notifications.isEmpty() -> EmptyState(
                icon = PgIcons.Bell,
                title = "No notifications yet",
                message = "Notifications for new complaints, tasks and announcements will appear here.",
            )
            else -> {
                if (uiState.unreadCount > 0) {
                    MarkAllReadButton(onClick = { viewModel.markAllAsRead() })
                }
                uiState.notifications.forEach { notification ->
                    NotificationCard(
                        notification = notification,
                        onClick = { viewModel.markAsRead(notification.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: NotificationResponse,
    onClick: () -> Unit,
) {
    NeuSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        depth = NeuDepth.Light,
    ) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = notification.title,
                    style = PgType.bodyStrong,
                    color = PgPalette.TextPrimary.compose,
                    modifier = Modifier.weight(1f),
                )
                if (!notification.read) {
                    StatusPill(
                        label = "Unread",
                        tint = LocalRolePalette.current.strong,
                        icon = PgIcons.Bell,
                    )
                }
            }
            if (notification.body.isNotEmpty()) {
                Text(
                    text = notification.body,
                    style = PgType.body,
                    color = PgPalette.TextSecondary.compose,
                )
            }
            if (notification.createdAt.isNotEmpty()) {
                Text(
                    text = notification.createdAt,
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                )
            }
        }
    }
}

@Composable
private fun MarkAllReadButton(onClick: () -> Unit) {
    val palette = LocalRolePalette.current
    Button(
        onClick = onClick,
        shape = PgRadius.pillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.strong.compose,
            contentColor = palette.onStrong.compose,
        ),
        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
    ) {
        Text(text = "Mark all as read", style = PgType.label)
    }
}
