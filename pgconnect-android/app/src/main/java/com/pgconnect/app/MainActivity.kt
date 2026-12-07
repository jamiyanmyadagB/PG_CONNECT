package com.pgconnect.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pgconnect.app.auth.ui.login.LoginScreen
import com.pgconnect.app.auth.ui.splash.SplashScreen
import com.pgconnect.app.caretaker.ui.complaints.CaretakerComplaintsScreen
import com.pgconnect.app.caretaker.ui.dashboard.CaretakerDashboardScreen
import com.pgconnect.app.caretaker.ui.notices.CaretakerNoticesScreen
import com.pgconnect.app.designsystem.effects.rememberAnimationsEnabled
import com.pgconnect.app.designsystem.effects.rememberReducedEffectsDefault
import com.pgconnect.app.designsystem.theme.AppRole
import com.pgconnect.app.designsystem.theme.PgConnectTheme
import com.pgconnect.app.owner.ui.dashboard.OwnerDashboardScreen
import com.pgconnect.app.owner.ui.insights.OwnerInsightsScreen
import com.pgconnect.app.resident.ui.complaints.ComplaintsScreen
import com.pgconnect.app.resident.ui.home.HomeScreen
import com.pgconnect.app.resident.ui.more.InfoKind
import com.pgconnect.app.resident.ui.more.InfoScreen
import com.pgconnect.app.resident.ui.more.MoreScreen
import com.pgconnect.app.resident.ui.myroom.MyRoomScreen
import com.pgconnect.app.resident.ui.notices.NoticesScreen
import com.pgconnect.app.resident.ui.notifications.NotificationsScreen
import com.pgconnect.app.resident.ui.payments.PaymentsScreen
import com.pgconnect.app.resident.ui.profile.ProfileScreen
import com.pgconnect.app.resident.ui.services.ServicesScreen
import com.pgconnect.app.resident.ui.settings.SettingsScreen
import com.pgconnect.app.ui.common.PgDetailScreen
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
            var role by remember { mutableStateOf(AppRole.RESIDENT) }
            PgConnectTheme(role = role, reducedEffects = reduced, animationsEnabled = animations) {
                PgNavHost(onRoleChanged = { role = it })
            }
        }
    }
}

@Composable
private fun PgNavHost(
    onRoleChanged: (AppRole) -> Unit,
    navController: NavHostController = rememberNavController(),
) {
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
                onRoleChanged(role.toAppRole())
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
            MyRoomScreen()
        }
        composable("create_pg") {
            androidx.compose.material3.Text("Create your PG")
        }
        composable("dashboard/{role}") { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "RESIDENT"
            val appRole = role.toAppRole()
            LaunchedEffect(appRole) { onRoleChanged(appRole) }
            RoleHome(
                role = appRole,
                navController = navController,
            )
        }
        composable("home") {
            ResidentHome(navController)
        }
        composable("my_room") {
            MyRoomScreen(onBack = { navController.popBackStack() })
        }
        composable("notifications") {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
        composable("notices") {
            NoticesScreen(onBack = { navController.popBackStack() })
        }
        composable("services") {
            ServicesScreen(onBack = { navController.popBackStack() })
        }
        composable("complaints") {
            ComplaintsScreen(onBack = { navController.popBackStack() })
        }
        composable("payments") {
            PaymentsScreen(onBack = { navController.popBackStack() })
        }
        composable("more") {
            MoreScreen(
                onBack = { navController.popBackStack() },
                onProfile = { navController.navigate("profile") },
                onSettings = { navController.navigate("settings") },
                onHouseRules = { navController.navigate("info/${InfoKind.HOUSE_RULES.name}") },
                onEmergencyContacts = { navController.navigate("info/${InfoKind.EMERGENCY.name}") },
                onHelp = { navController.navigate("info/${InfoKind.HELP.name}") },
                onLogout = { navController.returnToLogin() },
            )
        }
        composable("profile") {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = { navController.returnToLogin() },
            )
        }
        composable("info/{kind}") { backStackEntry ->
            val kind = runCatching {
                InfoKind.valueOf(backStackEntry.arguments?.getString("kind").orEmpty())
            }.getOrDefault(InfoKind.HELP)
            InfoScreen(kind = kind, onBack = { navController.popBackStack() })
        }
        composable("caretaker_complaints") {
            CaretakerComplaintsScreen(onBack = { navController.popBackStack() })
        }
        composable("caretaker_notices") {
            CaretakerNoticesScreen(onBack = { navController.popBackStack() })
        }
        composable("owner_insights") {
            OwnerInsightsScreen(onBack = { navController.popBackStack() })
        }
        composable("pg_detail/{section}") { backStackEntry ->
            PgDetailScreen(
                sectionRoute = backStackEntry.arguments?.getString("section"),
                onBack = { navController.popBackStack() },
            )
        }
    }
}

private fun NavHostController.returnToLogin() {
    navigate("login") {
        popUpTo(graph.id) { inclusive = true }
    }
}

@Composable
private fun ResidentHome(navController: NavHostController) {
    HomeScreen(
        onNavigateToMyRoom = { navController.navigate("my_room") },
        onNavigateToComplaints = { navController.navigate("complaints") },
        onNavigateToPayments = { navController.navigate("payments") },
        onNavigateToNotifications = { navController.navigate("notifications") },
        onNavigateToNotices = { navController.navigate("notices") },
        onNavigateToServices = { navController.navigate("services") },
        onNavigateToMore = { navController.navigate("more") },
    )
}

@Composable
private fun RoleHome(
    role: AppRole,
    navController: NavHostController,
) {
    when (role) {
        AppRole.RESIDENT -> ResidentHome(navController)
        AppRole.CARETAKER -> CaretakerDashboardScreen(
            onManageComplaints = { navController.navigate("caretaker_complaints") },
            onOpenSection = { section -> navController.navigate("pg_detail/$section") },
            onOpenNotices = { navController.navigate("caretaker_notices") },
            onOpenProfile = { navController.navigate("profile") },
            onOpenSettings = { navController.navigate("settings") },
            onOpenMore = { navController.navigate("more") },
        )
        AppRole.OWNER -> OwnerDashboardScreen(
            onOpenSection = { section -> navController.navigate("pg_detail/$section") },
            onOpenInsights = { navController.navigate("owner_insights") },
            onOpenNotices = { navController.navigate("notices") },
            onOpenMore = { navController.navigate("more") },
        )
    }
}

private fun String.toAppRole(): AppRole =
    when (uppercase()) {
        "OWNER" -> AppRole.OWNER
        "CARETAKER" -> AppRole.CARETAKER
        else -> AppRole.RESIDENT
    }
