package com.manikandan.applock.domain

interface CredentialManager {
    suspend fun hasPin(): Boolean
    suspend fun setPin(pin: CharArray)
    suspend fun verify(pin: CharArray): PinResult
}
