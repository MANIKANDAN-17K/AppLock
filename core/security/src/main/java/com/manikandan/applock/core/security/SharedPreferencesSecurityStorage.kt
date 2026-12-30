package com.manikandan.applock.core.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64

class SharedPreferencesSecurityStorage(context: Context) : SecurityStorage {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getSalt(): ByteArray? {
        val encoded = prefs.getString(KEY_SALT, null) ?: return null
        return Base64.decode(encoded, Base64.NO_WRAP)
    }

    override fun getPbkdf2Hash(): ByteArray? {
        val encoded = prefs.getString(KEY_PBKDF2_HASH, null) ?: return null
        return Base64.decode(encoded, Base64.NO_WRAP)
    }

    override fun getHmac(): ByteArray? {
        val encoded = prefs.getString(KEY_HMAC, null) ?: return null
        return Base64.decode(encoded, Base64.NO_WRAP)
    }

    override fun savePinData(salt: ByteArray, pbkdf2Hash: ByteArray, hmac: ByteArray) {
        prefs.edit()
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_PBKDF2_HASH, Base64.encodeToString(pbkdf2Hash, Base64.NO_WRAP))
            .putString(KEY_HMAC, Base64.encodeToString(hmac, Base64.NO_WRAP))
            .apply()
    }

    override fun getFailedAttempts(): Int {
        return prefs.getInt(KEY_FAILED_ATTEMPTS, 0)
    }

    override fun setFailedAttempts(attempts: Int) {
        prefs.edit().putInt(KEY_FAILED_ATTEMPTS, attempts).apply()
    }

    override fun getBlockedUntilTimestamp(): Long {
        return prefs.getLong(KEY_BLOCKED_UNTIL, 0L)
    }

    override fun setBlockedUntilTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_BLOCKED_UNTIL, timestamp).apply()
    }

    companion object {
        private const val PREFS_NAME = "applock_security_prefs"
        private const val KEY_SALT = "pin_salt"
        private const val KEY_PBKDF2_HASH = "pin_pbkdf2_hash"
        private const val KEY_HMAC = "pin_hmac"
        private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        private const val KEY_BLOCKED_UNTIL = "blocked_until"
    }
}
