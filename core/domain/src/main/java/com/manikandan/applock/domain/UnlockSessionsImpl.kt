package com.manikandan.applock.domain

class UnlockSessionsImpl(
    private val clock: () -> Long,
    private val getRelockPolicy: () -> RelockPolicy
) : UnlockSessions {

    private val unlockedApps = mutableSetOf<String>()
    private val departedApps = mutableMapOf<String, Long>()
    private var currentForegroundApp: String? = null

    override fun needsLock(packageName: String): Boolean {
        if (!unlockedApps.contains(packageName)) {
            return true
        }

        return when (getRelockPolicy()) {
            RelockPolicy.IMMEDIATELY -> {
                if (currentForegroundApp != packageName) {
                    unlockedApps.remove(packageName)
                    departedApps.remove(packageName)
                    true
                } else {
                    false
                }
            }
            RelockPolicy.AFTER_1_MIN -> {
                val departureTime = departedApps[packageName]
                if (departureTime != null) {
                    val elapsedTime = clock() - departureTime
                    if (elapsedTime >= 60_000L) {
                        unlockedApps.remove(packageName)
                        departedApps.remove(packageName)
                        true
                    } else {
                        false
                    }
                } else {
                    false
                }
            }
            RelockPolicy.ON_SCREEN_OFF -> {
                false
            }
        }
    }

    override fun markUnlocked(packageName: String) {
        unlockedApps.add(packageName)
        departedApps.remove(packageName)
        if (currentForegroundApp == null) {
            currentForegroundApp = packageName
        }
    }

    override fun onAppChanged(packageName: String) {
        val previousApp = currentForegroundApp
        if (previousApp != null && previousApp != packageName) {
            if (unlockedApps.contains(previousApp)) {
                departedApps[previousApp] = clock()
                if (getRelockPolicy() == RelockPolicy.IMMEDIATELY) {
                    unlockedApps.remove(previousApp)
                    departedApps.remove(previousApp)
                }
            }
        }
        currentForegroundApp = packageName

        if (needsLock(packageName)) {
            // Policy check expired or requires lock
        } else {
            // App is still validly unlocked; clear departure timestamp upon return
            departedApps.remove(packageName)
        }
    }

    override fun onScreenOff() {
        unlockedApps.clear()
        departedApps.clear()
        currentForegroundApp = null
    }
}
