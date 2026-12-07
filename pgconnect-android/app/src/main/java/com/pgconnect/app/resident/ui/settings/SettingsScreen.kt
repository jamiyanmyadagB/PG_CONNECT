package com.pgconnect.app.resident.ui.settings

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.pgconnect.app.BuildConfig
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgRadius
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.ui.common.SectionTitle
import com.pgconnect.app.ui.common.SheetScreenScaffold
import com.pgconnect.app.ui.common.ValueRow

/** Settings: a small, honest set of working options — no unused feature switches. */
@Composable
fun SettingsScreen(
    onBack: (() -> Unit)? = null,
    onLogout: () -> Unit = {},
) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("pgconnect_settings", Context.MODE_PRIVATE)
    }
    var notificationsEnabled by remember {
        mutableStateOf(prefs.getBoolean("notifications_enabled", true))
    }
    val palette = LocalRolePalette.current

    SheetScreenScaffold(
        title = "Settings",
        subtitle = "Preferences and app info",
        onBack = onBack,
        modifier = Modifier.testTag("settings-screen"),
    ) {
        SectionTitle("Preferences")
        NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs)) {
                    Text("Notifications", style = PgType.bodyStrong, color = PgPalette.TextPrimary.compose)
                    Text(
                        text = "In-app alerts for notices and complaint updates",
                        style = PgType.caption,
                        color = PgPalette.TextSecondary.compose,
                    )
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { checked ->
                        notificationsEnabled = checked
                        prefs.edit().putBoolean("notifications_enabled", checked).apply()
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.onStrong.compose,
                        checkedTrackColor = palette.strong.compose,
                    ),
                )
            }
        }

        SectionTitle("App info")
        NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
            Column(
                modifier = Modifier.padding(PgSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
            ) {
                ValueRow("App", "PGConnect")
                ValueRow("Version", BuildConfig.VERSION_NAME)
                ValueRow("Environment", BuildConfig.FLAVOR.ifBlank { "dev" })
                ValueRow("Backend", BuildConfig.API_ORIGIN)
            }
        }

        SectionTitle("Session")
        Button(
            onClick = onLogout,
            shape = PgRadius.pillShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.strong.compose,
                contentColor = palette.onStrong.compose,
            ),
            modifier = Modifier.fillMaxWidth().sizeIn(minHeight = PgSize.minTouchTarget),
        ) {
            Text("Log out", style = PgType.label)
        }
    }
}
