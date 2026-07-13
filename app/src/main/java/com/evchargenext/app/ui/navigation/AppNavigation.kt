package com.evchargenext.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.evchargenext.app.ui.screens.*
import com.evchargenext.app.ui.screens.analytics.AnalyticsScreen
import com.evchargenext.app.ui.screens.dashboard.DashboardScreen
import com.evchargenext.app.ui.screens.messaging.ChatScreen
import com.evchargenext.app.ui.screens.messaging.ConnectionsScreen
import com.evchargenext.app.ui.screens.messaging.ConversationsScreen
import com.evchargenext.app.ui.screens.messaging.SettingsScreen
import com.evchargenext.app.ui.viewmodel.AuthViewModel
import com.evchargenext.app.ui.viewmodel.MessageViewModel


object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val CREATE_ACCOUNT = "create_account"
    const val DASHBOARD = "dashboard"
    const val ANALYTICS = "analytics"
    const val MESSAGES = "messages"
    const val CHAT = "chat/{conversationId}/{conversationName}"
    const val CONNECTIONS = "connections"
    const val SETTINGS = "settings"
    const val CHARGING_STATIONS = "charging_stations"
    const val CHARGING_NETWORKS = "charging_networks"
    const val TRIP_PLANNER = "trip_planner"
    const val SERVICE_CENTERS = "service_centers"
    const val COMMUNITY = "community"
    const val PROFILE = "profile"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authVm: AuthViewModel = viewModel()
    val msgVm: MessageViewModel = viewModel()
    val userName by authVm.currentUser.collectAsStateWithLifecycle()

    val slideIn = slideInHorizontally(tween(300)) { it / 3 }
    val slideOut = slideOutHorizontally(tween(300)) { -it / 3 }
    val fadeIn = fadeIn(tween(300))
    val fadeOut = fadeOut(tween(300))

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = { slideIn + fadeIn },
        exitTransition = { slideOut + fadeOut },
        popEnterTransition = { slideInHorizontally(tween(300)) { -it / 3 } + fadeIn },
        popExitTransition = { slideOutHorizontally(tween(300)) { it / 3 } + fadeOut }
    ) {
        composable(Routes.SPLASH) {
            SplashScreen {
                val dest = if (authVm.isLoggedIn()) Routes.DASHBOARD else Routes.LOGIN
                navController.navigate(dest) { popUpTo(Routes.SPLASH) { inclusive = true } }
            }
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                vm = authVm,
                onSuccess = { navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onCreateAccount = { navController.navigate(Routes.CREATE_ACCOUNT) }
            )
        }

        composable(Routes.CREATE_ACCOUNT) {
            CreateAccountScreen(
                vm = authVm,
                onSuccess = { navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                userName = userName?.name ?: "EV Owner",
                onProfile = { navController.navigate(Routes.PROFILE) },
                onAnalytics = { navController.navigate(Routes.ANALYTICS) },
                onMessages = { navController.navigate(Routes.MESSAGES) },
                onConnections = { navController.navigate(Routes.CONNECTIONS) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.ANALYTICS) { AnalyticsScreen(onBack = { navController.popBackStack() }) }

        composable(Routes.MESSAGES) {
            ConversationsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CONNECTIONS) {
            ConnectionsScreen(
                vm = msgVm,
                userName = userName?.name ?: "User",
                onBack = { navController.popBackStack() },
                onStartChat = { userId, name ->
                    navController.navigate("chat/$userId/$name")
                }
            )
        }

        composable(
            Routes.CHAT,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType },
                navArgument("conversationName") { type = NavType.StringType }
            )
        ) { backStack ->
            val convName = backStack.arguments?.getString("conversationName") ?: "User"
            ChatScreen(
                vm = msgVm,
                userName = userName?.name ?: "Me",
                conversationName = convName,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                authVm = authVm,
                onBack = { navController.popBackStack() },
                onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } },
                onClearData = {
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                vm = authVm,
                onBack = { navController.popBackStack() },
                onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } }
            )
        }

        composable(Routes.CHARGING_STATIONS) {
            ChargingStationsScreen(networkFilter = null, onBack = { navController.popBackStack() })
        }

        composable(Routes.CHARGING_NETWORKS) {
            ChargingNetworksScreen(
                onBack = { navController.popBackStack() },
                onNetworkSelected = { networkId -> navController.navigate("charging_stations/$networkId") }
            )
        }

        composable(Routes.TRIP_PLANNER) {
            TripPlannerScreen(onBack = { navController.popBackStack() }, authVm = authVm)
        }

        composable(Routes.SERVICE_CENTERS) {
            ServiceCentersScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.COMMUNITY) {
            CommunityScreen(vm = authVm, onBack = { navController.popBackStack() })
        }
    }
}
