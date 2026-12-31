package com.manikandan.applock.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.manikandan.applock.domain.RelockPolicy
import com.manikandan.applock.domain.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override val relockPolicy: Flow<RelockPolicy> = dataStore.data.map { prefs ->
        val policyName = prefs[KEY_RELOCK_POLICY] ?: RelockPolicy.IMMEDIATELY.name
        try {
            RelockPolicy.valueOf(policyName)
        } catch (e: Exception) {
            RelockPolicy.IMMEDIATELY
        }
    }

    override val biometricEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_BIOMETRIC_ENABLED] ?: false
    }

    override val onboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    override val protectionEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_PROTECTION_ENABLED] ?: true
    }

    override suspend fun setRelockPolicy(policy: RelockPolicy) {
        dataStore.edit { prefs ->
            prefs[KEY_RELOCK_POLICY] = policy.name
        }
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_BIOMETRIC_ENABLED] = enabled
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun setProtectionEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_PROTECTION_ENABLED] = enabled
        }
    }

    companion object {
        val KEY_RELOCK_POLICY = stringPreferencesKey("relock_policy")
        val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
    }
}
