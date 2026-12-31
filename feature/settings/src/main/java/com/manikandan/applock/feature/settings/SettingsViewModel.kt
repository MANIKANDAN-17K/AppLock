package com.manikandan.applock.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manikandan.applock.domain.CredentialManager
import com.manikandan.applock.domain.RelockPolicy
import com.manikandan.applock.domain.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val credentialManager: CredentialManager
) : ViewModel() {

    val relockPolicy: StateFlow<RelockPolicy> = settingsRepository.relockPolicy
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RelockPolicy.IMMEDIATELY)

    val biometricEnabled: StateFlow<Boolean> = settingsRepository.biometricEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val protectionEnabled: StateFlow<Boolean> = settingsRepository.protectionEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    suspend fun hasPin(): Boolean {
        return credentialManager.hasPin()
    }

    fun setRelockPolicy(policy: RelockPolicy) {
        viewModelScope.launch {
            settingsRepository.setRelockPolicy(policy)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setBiometricEnabled(enabled)
        }
    }

    fun setProtectionEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setProtectionEnabled(enabled)
        }
    }
}
