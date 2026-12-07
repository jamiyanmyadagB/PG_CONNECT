package com.pgconnect.app.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.PgColor
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Secondary screen layout in the Soft Wave language: a compact dark header carrying the title
 * (plus an optional back affordance and an optional glass summary slot) above the lavender sheet.
 */
@Composable
fun SheetScreenScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    headerExtra: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    WaveSheetScaffold(
        modifier = modifier.fillMaxSize(),
        header = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    Box(
                        modifier = Modifier
                            .size(PgSize.minTouchTarget)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable(role = Role.Button, onClick = onBack)
                            .semantics { contentDescription = "Back" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(PgIcons.ChevronRight),
                            contentDescription = null,
                            tint = PgPalette.OnDark.compose,
                            modifier = Modifier.size(PgSize.iconMd).rotate(180f),
                        )
                    }
                } else {
                    Text(
                        text = "PGConnect",
                        style = PgType.caption,
                        color = PgPalette.OnDarkSecondary.compose,
                    )
                }
                Spacer(Modifier.size(PgSize.minTouchTarget))
            }
            Text(
                text = title,
                style = PgType.headline,
                color = PgPalette.OnDark.compose,
            )
            subtitle?.takeIf { it.isNotEmpty() }?.let {
                Text(
                    text = it,
                    style = PgType.caption,
                    color = PgPalette.OnDarkSecondary.compose,
                )
            }
            headerExtra?.let {
                Spacer(Modifier.height(PgSpacing.sm))
                it()
            }
            Spacer(Modifier.height(PgSpacing.xs))
        },
        body = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PgSpacing.md)
                    .padding(top = PgSpacing.xs, bottom = PgSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                content = content,
            )
        },
    )
}

/** Section heading on the light sheet. */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = PgType.title,
        color = PgPalette.TextPrimary.compose,
        modifier = modifier.padding(top = PgSpacing.xs),
    )
}

/** Small labelled state/priority pill: always carries an icon and a word, never colour alone. */
@Composable
fun StatusPill(
    label: String,
    tint: PgColor,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int = PgIcons.Alert,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(tint.compose.copy(alpha = 0.16f))
            .padding(horizontal = PgSpacing.sm, vertical = PgSpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = tint.compose,
            modifier = Modifier.size(PgSize.iconSm),
        )
        Text(
            text = label,
            style = PgType.caption,
            color = tint.compose,
        )
    }
}

/** Label/value row used inside detail cards. */
@Composable
fun ValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = PgType.body,
            color = PgPalette.TextSecondary.compose,
        )
        Text(
            text = value,
            style = PgType.bodyStrong,
            color = PgPalette.TextPrimary.compose,
        )
    }
}
