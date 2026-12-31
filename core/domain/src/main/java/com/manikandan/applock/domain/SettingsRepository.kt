package com.manikandan.applock.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val relockPolicy: Flow<RelockPolicy>
    val biometricEnabled: Flow<Boolean>
    val onboardingCompleted: Flow<Boolean>
    val protectionEnabled: Flow<Boolean>
    suspend fun setRelockPolicy(policy: RelockPolicy)
    suspend fun setBiometricEnabled(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setProtectionEnabled(enabled: Boolean)
}
