package com.manikandan.applock.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.manikandan.applock.core.designsystem.component.PinPad

@Composable
fun CreatePinScreen(
    viewModel: AuthViewModel,
    onPinCreated: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(1) }
    val authState by viewModel.authState.collectAsState()

    val title = if (step == 1) "Create a PIN" else "Confirm your PIN"
    val subtitle = when (authState) {
        is AuthState.Error -> (authState as AuthState.Error).message
        else -> if (step == 1) "Enter a 4 to 6 digit PIN" else "Re-enter your PIN to confirm"
    }
    val isError = authState is AuthState.Error

    PinPad(
        title = title,
        subtitle = subtitle,
        isError = isError,
        isEnabled = true,
        maxDigits = 6,
        modifier = modifier,
        onPinSubmitted = { pin ->
            if (step == 1) {
                viewModel.createPinStep1(pin)
                viewModel.resetState()
                step = 2
            } else {
                viewModel.createPinStep2(pin) {
                    onPinCreated()
                }
                step = 1
            }
        }
    )
}
