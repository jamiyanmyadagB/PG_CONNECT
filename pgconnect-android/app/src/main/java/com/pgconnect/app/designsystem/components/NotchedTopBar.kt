package com.pgconnect.app.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pgconnect.app.designsystem.draw.NotchShape
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/** Offline-first sync status shown at the top-left of every main screen. */
enum class SyncState { Synced, Syncing, Offline }

/**
 * Top bar: sync status (left), avatar in the header notch (centre), notifications bell with
 * unread badge (right). Optional greeting and search pill slots sit underneath.
 */
@Composable
fun NotchedTopBar(
    avatarLabel: String,
    onAvatarClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
    syncState: SyncState = SyncState.Synced,
    lastUpdatedLabel: String? = null,
    unreadCount: Int = 0,
    headerBrush: Brush? = null,
    greeting: (@Composable () -> Unit)? = null,
    search: (@Composable () -> Unit)? = null,
) {
    val palette = LocalRolePalette.current
    val brush = headerBrush ?: Brush.verticalGradient(
        listOf(palette.headerTop.compose, palette.headerBottom.compose),
    )
    val notchRadius = PgSize.notchAvatar / 2 + PgSpacing.xs

    Box(modifier = modifier.fillMaxWidth().testTag("top-bar")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(NotchShape(notchRadius))
                .background(brush)
                .padding(
                    start = PgSpacing.md,
                    end = PgSpacing.md,
                    top = PgSpacing.xs,
                    bottom = PgSpacing.xl,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PgSpacing.xxl),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SyncBadge(syncState = syncState, lastUpdatedLabel = lastUpdatedLabel)
                IconCircleButton(
                    icon = PgIcons.Bell,
                    description = if (unreadCount > 0) "Notifications, $unreadCount unread" else "Notifications",
                    onClick = onNotificationsClick,
                    badgeCount = unreadCount,
                )
            }
            greeting?.invoke()
            search?.let { searchSlot ->
                Box(Modifier.padding(top = PgSpacing.sm)) { searchSlot() }
            }
        }
        AvatarNotch(
            label = avatarLabel,
            onClick = onAvatarClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = PgSpacing.md),
        )
    }
}

@Composable
private fun SyncBadge(
    syncState: SyncState,
    lastUpdatedLabel: String?,
) {
    val icon = when (syncState) {
        SyncState.Synced -> PgIcons.Cloud
        SyncState.Syncing -> PgIcons.Sync
        SyncState.Offline -> PgIcons.CloudOff
    }
    val text = when (syncState) {
        SyncState.Synced -> lastUpdatedLabel?.let { "Synced $it" } ?: "Synced"
        SyncState.Syncing -> "Syncing"
        SyncState.Offline -> lastUpdatedLabel?.let { "Offline, last updated $it" } ?: "Offline"
    }
    Row(
        modifier = Modifier.semantics { contentDescription = text },
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = if (syncState == SyncState.Offline) PgPalette.OnDark.compose else PgPalette.OnDarkSecondary.compose,
            modifier = Modifier.size(PgSize.iconSm),
        )
        Text(
            text = text,
            style = PgType.caption,
            color = if (syncState == SyncState.Offline) PgPalette.OnDark.compose else PgPalette.OnDarkSecondary.compose,
        )
    }
}

@Composable
private fun IconCircleButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    badgeCount: Int = 0,
) {
    Box(
        modifier = Modifier
            .sizeIn(minWidth = PgSize.minTouchTarget, minHeight = PgSize.minTouchTarget)
            .clip(CircleShape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = PgPalette.OnDark.compose,
                modifier = Modifier.size(PgSize.iconMd),
            )
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(LocalRolePalette.current.fill.compose),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    style = PgType.caption,
                    color = LocalRolePalette.current.onFill.compose,
                )
            }
        }
    }
}

@Composable
private fun AvatarNotch(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalRolePalette.current
    Box(
        modifier = modifier
            .size(PgSize.notchAvatar)
            .sizeIn(minWidth = PgSize.minTouchTarget, minHeight = PgSize.minTouchTarget)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(PgPalette.Sheet.compose, PgPalette.SheetDeep.compose)))
            .padding(4.dp)
            .semantics { contentDescription = "Profile, $label" }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(PgSize.notchAvatar - 12.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(palette.fill.compose, palette.strong.compose))),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = label.take(2).uppercase(), style = PgType.title, color = palette.onFill.compose)
        }
    }
}

/** Translucent search pill used under the top bar. */
@Composable
fun SearchPill(
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PgSize.minTouchTarget)
            .clip(PgRadius.pillShape)
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = PgSpacing.md)
            .semantics { contentDescription = "Search, $placeholder" },
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(PgIcons.Search),
            contentDescription = null,
            tint = PgPalette.OnDarkSecondary.compose,
            modifier = Modifier.size(PgSize.iconSm),
        )
        Text(text = placeholder, style = PgType.body, color = PgPalette.OnDarkSecondary.compose)
    }
}

@Preview(name = "Notched top bar", showBackground = true, backgroundColor = 0xFF0E0F2B, heightDp = 260)
@Composable
private fun NotchedTopBarPreview() {
    PgConnectTheme(role = AppRole.RESIDENT) {
        NotchedTopBar(
            avatarLabel = "Rahul",
            onAvatarClick = {},
            onNotificationsClick = {},
            syncState = SyncState.Synced,
            lastUpdatedLabel = "5m ago",
            unreadCount = 3,
            greeting = {
                Text("Hello, Rahul", style = PgType.headline, color = PgPalette.OnDark.compose)
                Text("Sunrise PG · Room 203", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
            },
            search = { SearchPill("Search help & notices", onClick = {}) },
        )
    }
}

@Preview(name = "Notched top bar offline", showBackground = true, backgroundColor = 0xFF0E0F2B, heightDp = 200)
@Composable
private fun NotchedTopBarOfflinePreview() {
    PgConnectTheme(role = AppRole.CARETAKER) {
        NotchedTopBar(
            avatarLabel = "Suresh",
            onAvatarClick = {},
            onNotificationsClick = {},
            syncState = SyncState.Offline,
            lastUpdatedLabel = "2h ago",
            unreadCount = 0,
            greeting = {
                Text("Good morning, Suresh", style = PgType.headline, color = PgPalette.OnDark.compose)
            },
        )
    }
}
