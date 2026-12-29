package com.manikandan.applock.domain

interface UnlockSessions {
    fun needsLock(packageName: String): Boolean
    fun markUnlocked(packageName: String)
    fun onAppChanged(packageName: String)
    fun onScreenOff()
}
