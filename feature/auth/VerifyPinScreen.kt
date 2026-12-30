package com.manikandan.applock.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.manikandan.applock.core.designsystem.component.PinPad

@Composable
fun VerifyPinScreen(
    viewModel: AuthViewModel,
    onPinVerified: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Enter PIN"
) {
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            onPinVerified()
            viewModel.resetState()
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
