package com.manikandan.applock.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manikandan.applock.domain.CredentialManager
import com.manikandan.applock.domain.PinResult
import com.manikandan.applock.domain.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthState {
    data object Idle : AuthState
    data object Success : AuthState
    data class Error(val message: String) : AuthState
    data class Blocked(val secondsLeft: Long) : AuthState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val credentialManager: CredentialManager,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val isBiometricEnabled: StateFlow<Boolean> = settingsRepository.biometricEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private var countdownJob: Job? = null
    private var firstPinAttempt: CharArray? = null

    suspend fun hasPin(): Boolean {
        return credentialManager.hasPin()
    }

    fun verifyPin(pin: CharArray) {
        viewModelScope.launch {
            when (val result = credentialManager.verify(pin)) {
                is PinResult.Success -> {
                    _authState.value = AuthState.Success
                }
                is PinResult.Wrong -> {
                    if (result.retryAfterMillis > 0) {
                        startLockoutCountdown(result.retryAfterMillis)
                    } else {
                        _authState.value = AuthState.Error("Wrong PIN. Try again.")
                    }
                }
            }
        }
    }

    fun setBiometricSuccess() {
        _authState.value = AuthState.Success
    }

    fun createPinStep1(pin: CharArray) {
        firstPinAttempt = pin.clone()
        pin.fill('0')
    }

    fun createPinStep2(pin: CharArray, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val first = firstPinAttempt
            if (first == null) {
                _authState.value = AuthState.Error("Session error. Please start again.")
                return@launch
            }
            if (first.contentEquals(pin)) {
                credentialManager.setPin(pin)
                first.fill('0')
                firstPinAttempt = null
                _authState.value = AuthState.Success
                onSuccess()
            } else {
                first.fill('0')
                firstPinAttempt = null
                _authState.value = AuthState.Error("PINs do not match. Try again.")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    private fun startLockoutCountdown(initialMillis: Long) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var millisLeft = initialMillis
            while (millisLeft > 0) {
                val seconds = (millisLeft + 999) / 1000
                _authState.value = AuthState.Blocked(seconds)
                delay(1000L)
                millisLeft -= 1000L
            }
            _authState.value = AuthState.Idle
        }
    }
}
