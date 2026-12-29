package com.manikandan.applock.domain

sealed interface PinResult {
    data object Success : PinResult
    data class Wrong(val retryAfterMillis: Long) : PinResult
}
