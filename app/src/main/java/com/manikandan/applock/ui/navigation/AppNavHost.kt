package com.manikandan.applock.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.manikandan.applock.ui.screens.AppListScreen
import com.manikandan.applock.ui.screens.OnboardingScreen
import com.manikandan.applock.ui.screens.PinSetupScreen
import com.manikandan.applock.ui.screens.SettingsScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Onboarding.route
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToAppList = { navController.navigate(Screen.AppList.route) },
                onNavigateToPinSetup = { navController.navigate(Screen.PinSetup.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.AppList.route) {
            AppListScreen(
                onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.route) },
                onNavigateToPinSetup = { navController.navigate(Screen.PinSetup.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.PinSetup.route) {
            PinSetupScreen(
                onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.route) },
                onNavigateToAppList = { navController.navigate(Screen.AppList.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.route) },
                onNavigateToAppList = { navController.navigate(Screen.AppList.route) },
                onNavigateToPinSetup = { navController.navigate(Screen.PinSetup.route) }
            )
        }
    }
}
