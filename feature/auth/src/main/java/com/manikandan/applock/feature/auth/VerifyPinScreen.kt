package com.manikandan.applock.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.manikandan.applock.core.designsystem.biometric.BiometricPromptHelper
import com.manikandan.applock.core.designsystem.biometric.BiometricUtils
import com.manikandan.applock.core.designsystem.component.PinPad

@Composable
fun VerifyPinScreen(
    viewModel: AuthViewModel,
    onPinVerified: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Enter PIN"
) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            onPinVerified()
            viewModel.resetState()
        }
    }

    LaunchedEffect(isBiometricEnabled) {
        if (isBiometricEnabled && BiometricUtils.isBiometricEnrolled(context)) {
            val activity = context as? FragmentActivity
            if (activity != null) {
                BiometricPromptHelper.showBiometricPrompt(
                    activity = activity,
                    title = title,
                    subtitle = "Touch the fingerprint sensor",
                    onSuccess = {
                        viewModel.setBiometricSuccess()
                    }
                )
            }
        }
    }

    val subtitle = when (val state = authState) {
        is AuthState.Blocked -> "Blocked. Try again in ${state.secondsLeft} seconds"
        is AuthState.Error -> state.message
        else -> "Enter your PIN to continue"
    }

    val isBlocked = authState is AuthState.Blocked
    val isError = authState is AuthState.Error

    PinPad(
        title = title,
        subtitle = subtitle,
        isError = isError,
        isEnabled = !isBlocked,
        maxDigits = 6,
        modifier = modifier,
        onPinSubmitted = { pin ->
            viewModel.verifyPin(pin)
        }
    )
}
