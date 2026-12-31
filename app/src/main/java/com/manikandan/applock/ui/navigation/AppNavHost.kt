package com.manikandan.applock.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.manikandan.applock.feature.onboarding.OnboardingViewModel
import com.manikandan.applock.feature.onboarding.OnboardingWizardScreen
import com.manikandan.applock.feature.settings.SettingsScreen
import com.manikandan.applock.ui.debug.DetectionTracker
import com.manikandan.applock.ui.screens.DebugScreen
import com.manikandan.applock.ui.screens.PinSetupScreen

@Composable
fun AppNavHost(
    detectionTracker: DetectionTracker,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel(),
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    var hasPin by remember { mutableStateOf<Boolean?>(null) }
    val onboardingCompleted by onboardingViewModel.onboardingCompleted.collectAsState()

    LaunchedEffect(Unit) {
        hasPin = authViewModel.hasPin()
    }

    val isSetupComplete = hasPin == true && onboardingCompleted

    val startDestination = when {
        hasPin == null -> Screen.Onboarding.route
        !isSetupComplete -> Screen.Onboarding.route
        else -> Screen.VerifyPin.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingWizardScreen(
                onOnboardingFinished = {
                    navController.navigate(Screen.AppList.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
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
                    navController.navigate(Screen.AppList.route) {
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
        composable(Screen.AppList.route) {
            AppListScreen(
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToDebug = if (com.manikandan.applock.BuildConfig.DEBUG) {
                    { navController.navigate(Screen.Debug.route) }
                } else null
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
