package com.manikandan.applock.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.manikandan.applock.core.designsystem.component.PinPad

@Composable
fun ChangePinScreen(
    viewModel: AuthViewModel,
    onPinChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(1) }
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (step == 1 && authState is AuthState.Success) {
            viewModel.resetState()
            step = 2
        }
    }

    val title = when (step) {
        1 -> "Enter Current PIN"
        2 -> "Enter New PIN"
        else -> "Confirm New PIN"
    }

    val subtitle = when (val state = authState) {
        is AuthState.Blocked -> "Blocked. Try again in ${state.secondsLeft} seconds"
        is AuthState.Error -> state.message
        else -> when (step) {
            1 -> "Verify your old PIN first"
            2 -> "Enter a new 4 to 6 digit PIN"
            else -> "Re-enter new PIN to confirm"
        }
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
            when (step) {
                1 -> {
                    viewModel.verifyPin(pin)
                }
                2 -> {
                    viewModel.createPinStep1(pin)
                    viewModel.resetState()
                    step = 3
                }
                3 -> {
                    viewModel.createPinStep2(pin) {
                        onPinChanged()
                    }
                    step = 1
                }
            }
        }
    )
}
