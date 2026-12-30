package com.manikandan.applock.core.security

import com.manikandan.applock.domain.PinResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class CredentialManagerImplTest {

    private var currentTime = 1000L
    private lateinit var storage: InMemorySecurityStorage
    private lateinit var credentialManager: CredentialManagerImpl

    @Before
    fun setUp() {
        currentTime = 1000L
        storage = InMemorySecurityStorage()
        val testHmacSigner: (ByteArray) -> ByteArray = { data ->
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec("test_secret_key".toByteArray(), "HmacSHA256"))
            mac.doFinal(data)
        }
        credentialManager = CredentialManagerImpl(
            storage = storage,
            hmacSigner = testHmacSigner,
            clock = { currentTime }
        )
    }

    @Test
    fun testHasPin_initiallyReturnsFalse() = runBlocking {
        assertFalse(credentialManager.hasPin())
    }

    @Test
    fun testSetPin_and_verifyCorrectPin_returnsSuccess() = runBlocking {
        val pin = charArrayOf('1', '2', '3', '4')
        credentialManager.setPin(pin)

        assertTrue(credentialManager.hasPin())

        val verifyPin = charArrayOf('1', '2', '3', '4')
        val result = credentialManager.verify(verifyPin)

        assertTrue(result is PinResult.Success)
    }

    @Test
    fun testVerifyWrongPin_attempts1to4_returnsWrongWith0Delay() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3', '4'))

        for (i in 1..4) {
            val wrongPin = charArrayOf('9', '9', '9', '9')
            val result = credentialManager.verify(wrongPin)
            assertTrue("Attempt $i should be Wrong(0)", result is PinResult.Wrong && result.retryAfterMillis == 0L)
        }
    }

    @Test
    fun test5thWrongAttempt_blocksFor30Seconds() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3', '4'))

        for (i in 1..4) {
            credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        }

        val fifthAttempt = credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        assertTrue(fifthAttempt is PinResult.Wrong)
        assertEquals(30_000L, (fifthAttempt as PinResult.Wrong).retryAfterMillis)
    }

    @Test
    fun test6thWrongAttempt_blocksFor60Seconds_doubling() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3', '4'))

        // 5 wrong attempts at t = 1000ms
        for (i in 1..5) {
            credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        }

        // Advance clock past 30 seconds to t = 31001ms
        currentTime = 31001L

        // 6th wrong attempt
        val sixthAttempt = credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        assertTrue(sixthAttempt is PinResult.Wrong)
        assertEquals(60_000L, (sixthAttempt as PinResult.Wrong).retryAfterMillis)
    }

    @Test
    fun test7thWrongAttempt_blocksFor120Seconds_doubling() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3', '4'))

        // 5 wrong attempts at t = 1000ms (blocks until 31000ms)
        for (i in 1..5) {
            credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        }

        // 6th wrong attempt at t = 31001ms (blocks for 60s until 91001ms)
        currentTime = 31001L
        credentialManager.verify(charArrayOf('9', '9', '9', '9'))

        // 7th wrong attempt at t = 91002ms
        currentTime = 91002L
        val seventhAttempt = credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        assertTrue(seventhAttempt is PinResult.Wrong)
        assertEquals(120_000L, (seventhAttempt as PinResult.Wrong).retryAfterMillis)
    }

    @Test
    fun testWhileBlocked_returnsWrongWithTimeLeft_withoutCheckingPin() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3', '4'))

        // Trigger 30s lockout at t = 1000ms (blocked until 31000ms)
        for (i in 1..5) {
            credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        }

        // Advance to t = 11000ms (10 seconds into 30s lockout)
        currentTime = 11000L

        // Even with the CORRECT PIN, verify returns Wrong with time left (20000ms left)
        val result = credentialManager.verify(charArrayOf('1', '2', '3', '4'))
        assertTrue(result is PinResult.Wrong)
        assertEquals(20_000L, (result as PinResult.Wrong).retryAfterMillis)
    }

    @Test
    fun testCorrectPin_resetsFailedAttemptsCount() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3', '4'))

        // 3 wrong attempts
        for (i in 1..3) {
            credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        }
        assertEquals(3, storage.getFailedAttempts())

        // 1 correct attempt
        val correctResult = credentialManager.verify(charArrayOf('1', '2', '3', '4'))
        assertTrue(correctResult is PinResult.Success)
        assertEquals(0, storage.getFailedAttempts())

        // Next wrong attempt should be attempt #1 (retryAfterMillis = 0)
        val nextWrong = credentialManager.verify(charArrayOf('9', '9', '9', '9'))
        assertTrue(nextWrong is PinResult.Wrong)
        assertEquals(0L, (nextWrong as PinResult.Wrong).retryAfterMillis)
    }

    @Test
    fun testPinCharArrayIsZeroedAfterUse() = runBlocking {
        val pin = charArrayOf('1', '2', '3', '4')
        credentialManager.setPin(pin)
        assertArrayEquals(charArrayOf('0', '0', '0', '0'), pin)

        val verifyPin = charArrayOf('5', '6', '7', '8')
        credentialManager.verify(verifyPin)
        assertArrayEquals(charArrayOf('0', '0', '0', '0'), verifyPin)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidShortPin_throwsException() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3'))
    }

    @Test(expected = IllegalArgumentException::class)
    fun testInvalidLongPin_throwsException() = runBlocking {
        credentialManager.setPin(charArrayOf('1', '2', '3', '4', '5', '6', '7'))
    }

    private class InMemorySecurityStorage : SecurityStorage {
        private var salt: ByteArray? = null
        private var pbkdf2Hash: ByteArray? = null
        private var hmac: ByteArray? = null
        private var failedAttempts: Int = 0
        private var blockedUntil: Long = 0L

        override fun getSalt() = salt
        override fun getPbkdf2Hash() = pbkdf2Hash
        override fun getHmac() = hmac

        override fun savePinData(salt: ByteArray, pbkdf2Hash: ByteArray, hmac: ByteArray) {
            this.salt = salt
            this.pbkdf2Hash = pbkdf2Hash
            this.hmac = hmac
        }

        override fun getFailedAttempts() = failedAttempts
        override fun setFailedAttempts(attempts: Int) {
            this.failedAttempts = attempts
        }

        override fun getBlockedUntilTimestamp() = blockedUntil
        override fun setBlockedUntilTimestamp(timestamp: Long) {
            this.blockedUntil = timestamp
        }
    }
}
