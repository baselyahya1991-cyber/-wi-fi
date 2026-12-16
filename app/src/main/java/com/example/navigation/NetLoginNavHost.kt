package com.example.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.AppContainer
import com.example.settings.SettingsScreen
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.manual.ManualPortalScreen
import com.example.ui.manual.ManualPortalViewModel
import com.example.ui.saved.SavedNetworksScreen
import com.example.ui.saved.SavedNetworksViewModel
import com.example.ui.splash.SplashScreen
import com.example.ui.webview.PortalWebViewScreen

@Composable
fun NetLoginNavHost(
    container: AppContainer,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(240),
            ) + fadeIn(animationSpec = tween(200))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(220),
            ) + fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(240),
            ) + fadeIn(animationSpec = tween(200))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220),
            ) + fadeOut(animationSpec = tween(180))
        },
    ) {
        composable(
            route = Routes.SPLASH,
            exitTransition = { fadeOut(animationSpec = tween(280)) },
        ) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    networkMonitor = container.networkMonitor,
                    speedMonitor = container.speedMonitor,
                    wifiScanner = container.wifiScanner,
                    appPreferences = container.appPreferences,
                ),
            )
            HomeScreen(
                viewModel = vm,
                hasScanPermission = { container.wifiScanner.hasScanPermission() },
                onOpenPortalWebView = { url ->
                    navController.navigate(Routes.portalWebViewRoute(url))
                },
                onNavigateToManualPortal = {
                    navController.navigate(Routes.MANUAL_PORTAL)
                },
                onNavigateToSavedNetworks = {
                    navController.navigate(Routes.SAVED_NETWORKS)
                },
                onNavigateToSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
            )
        }

        composable(Routes.MANUAL_PORTAL) {
            val vm: ManualPortalViewModel = viewModel(
                factory = ManualPortalViewModel.Factory(
                    repository = container.savedNetworksRepository,
                    networkMonitor = container.networkMonitor,
                    appPreferences = container.appPreferences,
                ),
            )
            ManualPortalScreen(
                viewModel = vm,
                onOpenPortalUrl = { url, title ->
                    navController.navigate(Routes.portalWebViewRoute(url, title))
                },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Routes.SAVED_NETWORKS) {
            val vm: SavedNetworksViewModel = viewModel(
                factory = SavedNetworksViewModel.Factory(
                    repository = container.savedNetworksRepository,
                    networkMonitor = container.networkMonitor,
                    appPreferences = container.appPreferences,
                ),
            )
            SavedNetworksScreen(
                viewModel = vm,
                onOpenPortalUrl = { url, networkName ->
                    navController.navigate(Routes.portalWebViewRoute(url, networkName))
                },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.PORTAL_WEBVIEW,
            arguments = listOf(
                navArgument(Routes.ARG_PORTAL_URL) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(Routes.ARG_NETWORK_TITLE) {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { backStackEntry ->
            val rawUrl = backStackEntry.arguments?.getString(Routes.ARG_PORTAL_URL).orEmpty()
            val rawTitle = backStackEntry.arguments?.getString(Routes.ARG_NETWORK_TITLE).orEmpty()
            val decodedUrl = Uri.decode(rawUrl)
            val decodedTitle = Uri.decode(rawTitle)

            PortalWebViewScreen(
                portalUrl = decodedUrl,
                networkTitle = decodedTitle,
                networkMonitor = container.networkMonitor,
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                appPreferences = container.appPreferences,
                onNavigateHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
            )
        }
    }
}
