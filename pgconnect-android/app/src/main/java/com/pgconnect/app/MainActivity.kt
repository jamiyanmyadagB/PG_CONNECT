package com.pgconnect.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pgconnect.app.designsystem.components.WaveSheetScaffold
import com.pgconnect.app.designsystem.effects.rememberAnimationsEnabled
import com.pgconnect.app.designsystem.effects.rememberReducedEffectsDefault
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType

/**
 * Temporary host. Feature screens (splash/login, resident home, caretaker and owner
 * dashboards) are built in the next slice on top of this design system.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            val reduced = rememberReducedEffectsDefault()
            val animations = rememberAnimationsEnabled()
            PgConnectTheme(role = AppRole.RESIDENT, reducedEffects = reduced, animationsEnabled = animations) {
                PlaceholderScreen()
            }
        }
    }
}

@Composable
private fun PlaceholderScreen() {
    WaveSheetScaffold(
        header = {
            Text("PGConnect", style = PgType.headline, color = PgPalette.OnDark.compose)
            Text("Soft Wave design system", style = PgType.caption, color = PgPalette.OnDarkSecondary.compose)
        },
        body = {
            Box(Modifier.fillMaxSize().padding(PgSpacing.md)) {
                Text(
                    text = "Screens arrive in the next slice.",
                    style = PgType.body,
                    color = PgPalette.TextSecondary.compose,
                )
            }
        },
    )
}
