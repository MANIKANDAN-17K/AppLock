package com.manikandan.applock.core.security

interface SecurityStorage {
    fun getSalt(): ByteArray?
    fun getPbkdf2Hash(): ByteArray?
    fun getHmac(): ByteArray?
    fun savePinData(salt: ByteArray, pbkdf2Hash: ByteArray, hmac: ByteArray)

    fun getFailedAttempts(): Int
    fun setFailedAttempts(attempts: Int)

    fun getBlockedUntilTimestamp(): Long
    fun setBlockedUntilTimestamp(timestamp: Long)
}
