package com.manikandan.applock.ui.navigation

sealed class Screen(val route: String) {
    object CreatePin : Screen("create_pin")
    object VerifyPin : Screen("verify_pin")
    object ChangePin : Screen("change_pin")
    object Onboarding : Screen("onboarding")
    object AppList : Screen("app_list")
    object PinSetup : Screen("pin_setup")
    object Settings : Screen("settings")
    object Debug : Screen("debug")
}
