package com.pgconnect.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pgconnect.app.designsystem.effects.rememberAnimationsEnabled
import com.pgconnect.app.designsystem.effects.rememberReducedEffectsDefault
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.ui.ServerStatusScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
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
                PgNavHost()
            }
        }
    }
}

@Composable
private fun PgNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomePlaceholder() }
        composable("server_status") { ServerStatusScreen() }
    }
}

@Composable
private fun HomePlaceholder() {
    androidx.compose.material3.Text("PGConnect — server status at /server_status")
}
