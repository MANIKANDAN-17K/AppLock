package com.manikandan.applock.core.security

import com.manikandan.applock.domain.CredentialManager
import com.manikandan.applock.domain.PinResult
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CredentialManagerImpl @Inject constructor(
    private val storage: SecurityStorage,
    private val hmacSigner: @JvmSuppressWildcards (ByteArray) -> ByteArray,
    private val clock: () -> Long
) : CredentialManager {

    override suspend fun hasPin(): Boolean {
        return storage.getSalt() != null &&
                storage.getPbkdf2Hash() != null &&
                storage.getHmac() != null
    }

    override suspend fun setPin(pin: CharArray) {
        try {
            require(pin.size in 4..6 && pin.all { it.isDigit() }) {
                "PIN must be between 4 and 6 digits."
            }

            val salt = ByteArray(16).apply { SecureRandom().nextBytes(this) }
            val pbkdf2Hash = hashPbkdf2(pin, salt)
            val hmac = hmacSigner(salt + pbkdf2Hash)

            storage.savePinData(salt, pbkdf2Hash, hmac)
            storage.setFailedAttempts(0)
            storage.setBlockedUntilTimestamp(0L)
        } finally {
            pin.fill('0')
        }
    }

    override suspend fun verify(pin: CharArray): PinResult {
        try {
            val now = clock()
            val blockedUntil = storage.getBlockedUntilTimestamp()

            if (blockedUntil > now) {
                val timeLeft = blockedUntil - now
                return PinResult.Wrong(retryAfterMillis = timeLeft)
            }

            if (!hasPin()) {
                return PinResult.Wrong(retryAfterMillis = 0L)
            }

            if (pin.size !in 4..6 || !pin.all { it.isDigit() }) {
                return recordWrongAttempt(now)
            }

            val salt = storage.getSalt() ?: return recordWrongAttempt(now)
            val storedPbkdf2 = storage.getPbkdf2Hash() ?: return recordWrongAttempt(now)
            val storedHmac = storage.getHmac() ?: return recordWrongAttempt(now)

            val inputPbkdf2 = hashPbkdf2(pin, salt)
            val inputHmac = hmacSigner(salt + inputPbkdf2)

            val isPbkdf2Valid = storedPbkdf2.contentEquals(inputPbkdf2)
            val isHmacValid = storedHmac.contentEquals(inputHmac)

            if (isPbkdf2Valid && isHmacValid) {
                storage.setFailedAttempts(0)
                storage.setBlockedUntilTimestamp(0L)
                return PinResult.Success
            } else {
                return recordWrongAttempt(now)
            }
        } finally {
            pin.fill('0')
        }
    }

    private fun recordWrongAttempt(now: Long): PinResult {
        val currentAttempts = storage.getFailedAttempts() + 1
        storage.setFailedAttempts(currentAttempts)

        if (currentAttempts >= 5) {
            val multiplier = 1L shl (currentAttempts - 5)
            val lockoutDuration = 30_000L * multiplier
            val blockedUntil = now + lockoutDuration
            storage.setBlockedUntilTimestamp(blockedUntil)
            return PinResult.Wrong(retryAfterMillis = lockoutDuration)
        } else {
            return PinResult.Wrong(retryAfterMillis = 0L)
        }
    }

    companion object {
        fun hashPbkdf2(pin: CharArray, salt: ByteArray): ByteArray {
            val spec = PBEKeySpec(pin, salt, 10_000, 256)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            return factory.generateSecret(spec).encoded
        }
    }
}
