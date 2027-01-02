package com.manikandan.applock.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.manikandan.applock.R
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

private val LockIcon: ImageVector
    get() {
        if (_lockIcon != null) return _lockIcon!!
        _lockIcon = ImageVector.Builder(
            name = "Lock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(18f, 8f)
                lineTo(17f, 8f)
                lineTo(17f, 6f)
                curveTo(17f, 3.24f, 14.76f, 1f, 12f, 1f)
                curveTo(9.24f, 1f, 7f, 3.24f, 7f, 6f)
                lineTo(7f, 8f)
                lineTo(6f, 8f)
                curveTo(4.9f, 8f, 4f, 8.9f, 4f, 10f)
                lineTo(4f, 20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                lineTo(18f, 22f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                lineTo(20f, 10f)
                curveTo(20f, 8.9f, 19.1f, 8f, 18f, 8f)
                close()
                moveTo(12f, 17f)
                curveTo(10.9f, 17f, 10f, 16.1f, 10f, 15f)
                curveTo(10f, 13.9f, 10.9f, 13f, 12f, 13f)
                curveTo(13.1f, 13f, 14f, 13.9f, 14f, 15f)
                curveTo(14f, 16.1f, 13.1f, 17f, 12f, 17f)
                close()
                moveTo(15.1f, 8f)
                lineTo(8.9f, 8f)
                lineTo(8.9f, 6f)
                curveTo(8.9f, 4.29f, 10.29f, 2.9f, 12f, 2.9f)
                curveTo(13.71f, 2.9f, 15.1f, 4.29f, 15.1f, 6f)
                lineTo(15.1f, 8f)
                close()
            }
        }.build()
        return _lockIcon!!
    }
private var _lockIcon: ImageVector? = null

@Composable
fun AppNavHost(
    detectionTracker: DetectionTracker,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel(),
    onboardingViewModel: OnboardingViewModel = hiltViewModel()
) {
    var hasPin by remember { mutableStateOf<Boolean?>(null) }
    val onboardingCompletedState by onboardingViewModel.onboardingCompleted.collectAsState(initial = null)

    LaunchedEffect(Unit) {
        hasPin = authViewModel.hasPin()
    }

    val isLoaded = hasPin != null && onboardingCompletedState != null

    if (!isLoaded) {
        // Branded background hold screen while state resolves (eliminates onboarding flash)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else {
        val isSetupComplete = (hasPin == true) && (onboardingCompletedState == true)
        val startDestination = if (isSetupComplete) Screen.VerifyPin.route else Screen.Onboarding.route

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val showBottomBar = currentRoute in listOf(Screen.AppList.route, Screen.Settings.route)

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 4.dp
                    ) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 0.dp,
                            modifier = Modifier.height(64.dp)
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == Screen.AppList.route,
                                onClick = {
                                    if (currentRoute != Screen.AppList.route) {
                                        navController.navigate(Screen.AppList.route) {
                                            popUpTo(Screen.AppList.route) { inclusive = true }
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = LockIcon,
                                        contentDescription = "Protected Apps",
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Apps",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )

                            NavigationBarItem(
                                selected = currentRoute == Screen.Settings.route,
                                onClick = {
                                    if (currentRoute != Screen.Settings.route) {
                                        navController.navigate(Screen.Settings.route) {
                                            popUpTo(Screen.AppList.route) { inclusive = false }
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_settings_custom),
                                        contentDescription = "Settings",
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Settings",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(paddingValues)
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
    }
}
