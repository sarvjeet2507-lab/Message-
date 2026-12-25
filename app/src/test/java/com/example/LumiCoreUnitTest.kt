package com.example

import com.example.core.FormatUtils
import com.example.core.PhoneNumberUtils
import com.example.data.spam.SpamDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LumiCoreUnitTest {

    @Test
    fun `normalizeKey matches formatted and country-prefixed phone numbers`() {
        val a = PhoneNumberUtils.normalizeKey("+91 98765-43210")
        val b = PhoneNumberUtils.normalizeKey("09876543210")
        val c = PhoneNumberUtils.normalizeKey("9876543210")
        assertEquals(a, b)
        assertEquals(b, c)
        assertEquals("9876543210", a)
    }

    @Test
    fun `normalizeKey preserves alphanumeric sender ids`() {
        assertEquals("VM-HDFCBK", PhoneNumberUtils.normalizeKey(" vm-hdfcbk "))
    }

    @Test
    fun `isValidRecipient validates phone numbers and rejects junk`() {
        assertTrue(PhoneNumberUtils.isValidRecipient("+1 (555) 234-5678"))
        assertTrue(PhoneNumberUtils.isValidRecipient("9876543210"))
        assertTrue(PhoneNumberUtils.isValidRecipient("56789"))
        assertFalse(PhoneNumberUtils.isValidRecipient(""))
        assertFalse(PhoneNumberUtils.isValidRecipient("abc-xyz"))
        assertFalse(PhoneNumberUtils.isValidRecipient("12"))
    }

    @Test
    fun `sanitizeForDialer strips unsafe characters`() {
        assertEquals("+919876543210", PhoneNumberUtils.sanitizeForDialer("+91 98765-43210 ext;alert"))
    }

    @Test
    fun `buildMessageDedupKey prevents duplicates within timestamp bucket`() {
        val k1 = PhoneNumberUtils.buildMessageDedupKey("9876543210", "Hello LUMI", 10_000L, true)
        val k2 = PhoneNumberUtils.buildMessageDedupKey("9876543210", "Hello LUMI", 10_500L, true)
        val k3 = PhoneNumberUtils.buildMessageDedupKey("9876543210", "Hello LUMI", 10_500L, false)
        assertEquals(k1, k2)
        assertNotEquals(k1, k3)
    }

    @Test
    fun `spamDetector flags phishing lures with transparent reasons`() {
        val detector = SpamDetector()
        val result = detector.analyze(
            sender = "AX-PROMO1",
            body = "URGENT ACTION REQUIRED! Your KYC expired, click bit.ly/claim123 and share OTP!!!",
            isKnownContact = false
        )
        assertTrue(result.isSuspicious)
        assertTrue(result.reasons.isNotEmpty())
    }

    @Test
    fun `spamDetector never flags known contacts`() {
        val detector = SpamDetector()
        val result = detector.analyze(
            sender = "+919876543210",
            body = "Congratulations! You won a prize! Share OTP now!",
            isKnownContact = true
        )
        assertFalse(result.isSuspicious)
        assertEquals(0, result.score)
    }

    @Test
    fun `extractInitials returns crisp initials`() {
        assertEquals("AS", FormatUtils.extractInitials("Aarav Sharma"))
        assertEquals("L", FormatUtils.extractInitials("LUMI"))
        assertEquals("?", FormatUtils.extractInitials("   "))
    }

    @Test
    fun `adaptive refresh drops to 1Hz when idle and scales up to 185Hz in motion`() {
        val idle = com.example.core.AdaptiveRefreshRateController.resolveTargetHz(
            demand = com.example.core.RefreshDemand.IDLE,
            minSupportedHz = 1f,
            maxSupportedHz = 185f,
            adaptiveEnabled = true,
            ecoCapActive = false
        )
        val interactive = com.example.core.AdaptiveRefreshRateController.resolveTargetHz(
            demand = com.example.core.RefreshDemand.INTERACTIVE,
            minSupportedHz = 1f,
            maxSupportedHz = 185f,
            adaptiveEnabled = true,
            ecoCapActive = false
        )
        val motion = com.example.core.AdaptiveRefreshRateController.resolveTargetHz(
            demand = com.example.core.RefreshDemand.HIGH_MOTION,
            minSupportedHz = 1f,
            maxSupportedHz = 240f,
            adaptiveEnabled = true,
            ecoCapActive = false
        )
        assertEquals(1f, idle, 0.01f)
        assertEquals(90f, interactive, 0.01f)
        assertEquals(185f, motion, 0.01f)
    }

    @Test
    fun `thermal or battery saver caps peak refresh rate at 60Hz`() {
        val capped = com.example.core.AdaptiveRefreshRateController.resolveTargetHz(
            demand = com.example.core.RefreshDemand.HIGH_MOTION,
            minSupportedHz = 1f,
            maxSupportedHz = 185f,
            adaptiveEnabled = true,
            ecoCapActive = true
        )
        assertEquals(60f, capped, 0.01f)
    }
}
