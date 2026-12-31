package com.manikandan.applock.core.designsystem.biometric

import android.content.Context
import androidx.biometric.BiometricManager

object BiometricUtils {

    fun isBiometricEnrolled(context: Context): Boolean {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun getBiometricStatusReason(context: Context): String? {
        val manager = BiometricManager.from(context)
        return when (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> null
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "No enrolled fingerprint found on this device"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "No fingerprint hardware available"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "Fingerprint hardware is currently unavailable"
            else -> "Fingerprint authentication unavailable"
        }
    }
}
