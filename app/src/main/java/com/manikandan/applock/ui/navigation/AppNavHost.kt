package com.manikandan.applock.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.manikandan.applock.feature.applist.AppListScreen
import com.manikandan.applock.feature.auth.AuthViewModel
import com.manikandan.applock.feature.auth.ChangePinScreen
import com.manikandan.applock.feature.auth.CreatePinScreen
import com.manikandan.applock.feature.auth.VerifyPinScreen
import com.manikandan.applock.feature.settings.SettingsScreen
import com.manikandan.applock.ui.debug.DetectionTracker
import com.manikandan.applock.ui.screens.DebugScreen
import com.manikandan.applock.ui.screens.OnboardingScreen
import com.manikandan.applock.ui.screens.PinSetupScreen

@Composable
fun AppNavHost(
    detectionTracker: DetectionTracker,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var isPinSet by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(Unit) {
        isPinSet = authViewModel.hasPin()
    }

    val startDestination = when (isPinSet) {
        false -> Screen.CreatePin.route
        true -> Screen.VerifyPin.route
        null -> Screen.Onboarding.route
    }

    if (isPinSet != null) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Screen.CreatePin.route) {
                CreatePinScreen(
                    viewModel = authViewModel,
                    onPinCreated = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.CreatePin.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.VerifyPin.route) {
                VerifyPinScreen(
                    viewModel = authViewModel,
                    title = "AppLock",
                    onPinVerified = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.VerifyPin.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.ChangePin.route) {
                ChangePinScreen(
                    viewModel = authViewModel,
                    onPinChanged = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onNavigateToAppList = { navController.navigate(Screen.AppList.route) },
                    onNavigateToPinSetup = { navController.navigate(Screen.PinSetup.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToDebug = { navController.navigate(Screen.Debug.route) }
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
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToChangePin = { navController.navigate(Screen.ChangePin.route) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.route) },
                    onNavigateToAppList = { navController.navigate(Screen.AppList.route) },
                    onNavigateToPinSetup = { navController.navigate(Screen.PinSetup.route) }
                )
            }
            composable(Screen.Debug.route) {
                DebugScreen(
                    detectionTracker = detectionTracker,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
