package com.manikandan.applock.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UnlockSessionsImplTest {

    private var currentTimeMillis = 1000L
    private var currentPolicy = RelockPolicy.IMMEDIATELY
    private lateinit var unlockSessions: UnlockSessionsImpl

    @Before
    fun setUp() {
        currentTimeMillis = 1000L
        currentPolicy = RelockPolicy.IMMEDIATELY
        unlockSessions = UnlockSessionsImpl(
            clock = { currentTimeMillis },
            getRelockPolicy = { currentPolicy }
        )
    }

    @Test
    fun testNoUnlockSession_needsLockReturnsTrue() {
        assertTrue(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testMarkUnlocked_needsLockReturnsFalse() {
        unlockSessions.markUnlocked("com.example.app")
        assertFalse(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testImmediatelyPolicy_leavingApp_needsLockReturnsTrue() {
        currentPolicy = RelockPolicy.IMMEDIATELY
        unlockSessions.markUnlocked("com.example.app")
        unlockSessions.onAppChanged("com.example.app")

        assertFalse(unlockSessions.needsLock("com.example.app"))

        // User switches to a different app
        unlockSessions.onAppChanged("com.other.app")

        assertTrue(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testAfter1MinPolicy_within60Seconds_needsLockReturnsFalse() {
        currentPolicy = RelockPolicy.AFTER_1_MIN
        unlockSessions.markUnlocked("com.example.app")
        unlockSessions.onAppChanged("com.example.app")

        // Leave app at t = 1000ms
        unlockSessions.onAppChanged("com.other.app")

        // Check 30 seconds later (t = 31000ms)
        currentTimeMillis = 31000L
        assertFalse(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testAfter1MinPolicy_after60Seconds_needsLockReturnsTrue() {
        currentPolicy = RelockPolicy.AFTER_1_MIN
        unlockSessions.markUnlocked("com.example.app")
        unlockSessions.onAppChanged("com.example.app")

        // Leave app at t = 1000ms
        unlockSessions.onAppChanged("com.other.app")

        // Check 60 seconds later (t = 61000ms)
        currentTimeMillis = 61000L
        assertTrue(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testOnScreenOffPolicy_leavingApp_remainsUnlockedUntilScreenOff() {
        currentPolicy = RelockPolicy.ON_SCREEN_OFF
        unlockSessions.markUnlocked("com.example.app")
        unlockSessions.onAppChanged("com.example.app")

        // Leave app
        unlockSessions.onAppChanged("com.other.app")
        assertFalse(unlockSessions.needsLock("com.example.app"))

        // Turn screen off
        unlockSessions.onScreenOff()
        assertTrue(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testPolicySwitchFromOnScreenOffToAfter1Min_after60Seconds_needsLockReturnsTrue() {
        currentPolicy = RelockPolicy.ON_SCREEN_OFF
        unlockSessions.markUnlocked("com.example.app")
        unlockSessions.onAppChanged("com.example.app")

        // Leave app at t = 1000ms under ON_SCREEN_OFF policy
        unlockSessions.onAppChanged("com.other.app")
        assertFalse(unlockSessions.needsLock("com.example.app"))

        // Switch policy to AFTER_1_MIN
        currentPolicy = RelockPolicy.AFTER_1_MIN

        // Advance time by 60 seconds (t = 61000ms)
        currentTimeMillis = 61000L

        // Under AFTER_1_MIN, 60 seconds have passed since departure at t = 1000ms
        assertTrue(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testPolicySwitchFromOnScreenOffToAfter1Min_returningAfter60Seconds_requiresLock() {
        currentPolicy = RelockPolicy.ON_SCREEN_OFF
        unlockSessions.markUnlocked("com.example.app")
        unlockSessions.onAppChanged("com.example.app")

        // Leave app at t = 1000ms under ON_SCREEN_OFF policy
        unlockSessions.onAppChanged("com.other.app")

        // Switch policy to AFTER_1_MIN
        currentPolicy = RelockPolicy.AFTER_1_MIN

        // Advance time by 60 seconds (t = 61000ms)
        currentTimeMillis = 61000L

        // Return to app after 60 seconds
        unlockSessions.onAppChanged("com.example.app")

        // App should be locked
        assertTrue(unlockSessions.needsLock("com.example.app"))
    }

    @Test
    fun testScreenOff_endsAllSessions_underImmediatelyPolicy() {
        currentPolicy = RelockPolicy.IMMEDIATELY
        unlockSessions.markUnlocked("com.example.app1")
        unlockSessions.markUnlocked("com.example.app2")

        unlockSessions.onScreenOff()

        assertTrue(unlockSessions.needsLock("com.example.app1"))
        assertTrue(unlockSessions.needsLock("com.example.app2"))
    }

    @Test
    fun testScreenOff_endsAllSessions_underAfter1MinPolicy() {
        currentPolicy = RelockPolicy.AFTER_1_MIN
        unlockSessions.markUnlocked("com.example.app1")
        unlockSessions.markUnlocked("com.example.app2")

        unlockSessions.onScreenOff()

        assertTrue(unlockSessions.needsLock("com.example.app1"))
        assertTrue(unlockSessions.needsLock("com.example.app2"))
    }

    @Test
    fun testScreenOff_endsAllSessions_underOnScreenOffPolicy() {
        currentPolicy = RelockPolicy.ON_SCREEN_OFF
        unlockSessions.markUnlocked("com.example.app1")
        unlockSessions.markUnlocked("com.example.app2")

        unlockSessions.onScreenOff()

        assertTrue(unlockSessions.needsLock("com.example.app1"))
        assertTrue(unlockSessions.needsLock("com.example.app2"))
    }
}
