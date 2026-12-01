package com.pgconnect.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pgconnect.app.auth.ui.login.LoginScreen
import com.pgconnect.app.auth.ui.splash.SplashScreen
import com.pgconnect.app.designsystem.effects.rememberAnimationsEnabled
import com.pgconnect.app.designsystem.effects.rememberReducedEffectsDefault
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.PgConnectTheme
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
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onNavigate = { dest ->
                navController.navigate(dest) {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("login") {
            LoginScreen(onLoginSuccess = { role, status ->
                val dest = when (status) {
                    "PENDING_ALLOCATION" -> "waiting"
                    "PENDING_ONBOARDING" -> "create_pg"
                    else -> "dashboard/$role"
                }
                navController.navigate(dest) {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("waiting") {
            // Resident waiting for room allocation
            androidx.compose.material3.Text("Waiting for room allocation...")
        }
        composable("create_pg") {
            // Owner create PG onboarding
            androidx.compose.material3.Text("Create your PG")
        }
        composable(
            "dashboard/{role}",
            arguments = listOf(navArgument("role") { type = NavType.StringType }),
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "RESIDENT"
            androidx.compose.material3.Text("Dashboard: $role")
        }
    }
}
