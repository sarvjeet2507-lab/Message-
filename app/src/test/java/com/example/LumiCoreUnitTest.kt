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

    @Test
    fun `messageCategoryClassifier routes banks telecom otp and spam to Inbox and people to Chats`() {
        val bank = com.example.data.model.Conversation(
            threadKey = "VM-HDFCBK",
            address = "VM-HDFCBK",
            displayName = "VM-HDFCBK",
            lastMessagePreview = "Rs. 500 debited from A/c XX1234",
            lastTimestamp = 1_000L
        )
        val telecomOtp = com.example.data.model.Conversation(
            threadKey = "56767",
            address = "56767",
            displayName = "56767",
            lastMessagePreview = "Your OTP is 492018. Valid for 5 mins.",
            lastTimestamp = 2_000L
        )
        val tollFree = com.example.data.model.Conversation(
            threadKey = "18001234567",
            address = "18001234567",
            displayName = "18001234567",
            lastMessagePreview = "Thank you for contacting support.",
            lastTimestamp = 3_000L
        )
        val spam = com.example.data.model.Conversation(
            threadKey = "9876543210",
            address = "+919876543210",
            displayName = "+919876543210",
            lastMessagePreview = "Hey check this out",
            lastTimestamp = 4_000L,
            isSpam = true
        )
        val numericOtp = com.example.data.model.Conversation(
            threadKey = "9811122233",
            address = "+919811122233",
            displayName = "+919811122233",
            lastMessagePreview = "Your verification code is 884422. Do not share.",
            lastTimestamp = 5_000L
        )
        val savedContact = com.example.data.model.Conversation(
            threadKey = "9876500001",
            address = "+919876500001",
            displayName = "Aarav Sharma",
            lastMessagePreview = "Your OTP is 1234 jk see you at 5",
            lastTimestamp = 6_000L
        )
        val unknownPersonal = com.example.data.model.Conversation(
            threadKey = "9876500002",
            address = "+919876500002",
            displayName = "+919876500002",
            lastMessagePreview = "Hi, is this Rahul? Call me back when free.",
            lastTimestamp = 7_000L
        )

        assertTrue(com.example.core.MessageCategoryClassifier.isServiceInboxConversation(bank))
        assertTrue(com.example.core.MessageCategoryClassifier.isServiceInboxConversation(telecomOtp))
        assertTrue(com.example.core.MessageCategoryClassifier.isServiceInboxConversation(tollFree))
        assertTrue(com.example.core.MessageCategoryClassifier.isServiceInboxConversation(spam))
        assertTrue(com.example.core.MessageCategoryClassifier.isServiceInboxConversation(numericOtp))
        assertFalse(com.example.core.MessageCategoryClassifier.isServiceInboxConversation(savedContact))
        assertFalse(com.example.core.MessageCategoryClassifier.isServiceInboxConversation(unknownPersonal))
    }

    @Test
    fun `wallpaper catalog includes 20 themes per category including Galaxies and Milky Way with zero anime`() {
        val entries = com.example.data.model.AppWallpaper.entries
        assertEquals(161, entries.size)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)
        assertTrue(entries.none { it.id.contains("anime", ignoreCase = true) })

        listOf(
            com.example.data.model.WallpaperCategory.NATURE,
            com.example.data.model.WallpaperCategory.OCEAN,
            com.example.data.model.WallpaperCategory.BEACH,
            com.example.data.model.WallpaperCategory.SPACE,
            com.example.data.model.WallpaperCategory.GALAXY,
            com.example.data.model.WallpaperCategory.MILKY_WAY,
            com.example.data.model.WallpaperCategory.MOON,
            com.example.data.model.WallpaperCategory.BLACK_HOLE
        ).forEach { category ->
            assertEquals(
                "Expected 20 wallpapers in ${category.name}",
                20,
                com.example.data.model.AppWallpaper.countForCategory(category)
            )
        }

        // Verify zero cross-category baseArt sharing
        val artToCategories = mutableMapOf<com.example.data.model.WallpaperBaseArt, MutableSet<com.example.data.model.WallpaperCategory>>()
        entries.filter { it.baseArt != com.example.data.model.WallpaperBaseArt.NONE }.forEach { wp ->
            artToCategories.getOrPut(wp.baseArt) { mutableSetOf() }.add(wp.category)
        }
        val overlapping = artToCategories.filterValues { it.size > 1 }
        assertTrue(
            "Expected zero cross-category wallpaper artwork overlap, found: $overlapping",
            overlapping.isEmpty()
        )
    }

    @Test
    fun `swipeAction parses valid names and falls back safely`() {
        assertEquals(
            com.example.data.model.SwipeAction.ARCHIVE,
            com.example.data.model.SwipeAction.fromName("ARCHIVE", com.example.data.model.SwipeAction.DELETE)
        )
        assertEquals(
            com.example.data.model.SwipeAction.DELETE,
            com.example.data.model.SwipeAction.fromName("UNKNOWN_VALUE", com.example.data.model.SwipeAction.DELETE)
        )
        assertEquals(
            com.example.data.model.SwipeAction.NONE,
            com.example.data.model.SwipeAction.fromName("NONE", com.example.data.model.SwipeAction.ARCHIVE)
        )
    }

    @Test
    fun `phoneOriginLookup identifies flags countries states and business headers offline`() {
        val mumbai = com.example.core.PhoneOriginLookup.lookup("+91 22 4000 1234")
        assertEquals("🇮🇳", mumbai.flagEmoji)
        assertEquals("India", mumbai.countryName)
        assertEquals("Mumbai, Maharashtra", mumbai.stateOrRegion)

        val dlt = com.example.core.PhoneOriginLookup.lookup("VM-HDFCBK")
        assertEquals("🇮🇳", dlt.flagEmoji)
        assertTrue(dlt.countryName.contains("DLT"))
        assertEquals("Mumbai", dlt.stateOrRegion)

        val sf = com.example.core.PhoneOriginLookup.lookup("+1 415 555 0199")
        assertEquals("🇺🇸", sf.flagEmoji)
        assertEquals("San Francisco, CA", sf.stateOrRegion)

        val uae = com.example.core.PhoneOriginLookup.lookup("+971501234567")
        assertEquals("🇦🇪", uae.flagEmoji)
        assertEquals("United Arab Emirates", uae.countryName)

        val telemarketer = com.example.core.PhoneOriginLookup.lookup("1409988776")
        assertTrue(telemarketer.stateOrRegion?.contains("140") == true)
    }

    @Test
    fun `spamDetector flags apk remote access and suspicious tld lures`() {
        val detector = SpamDetector()
        val apkScam = detector.analyze(
            sender = "1409988776",
            body = "Install update.apk or download AnyDesk to keep your account active http://bank-check.xyz",
            isKnownContact = false
        )
        assertTrue(apkScam.isSuspicious)
        assertTrue(apkScam.score >= 40)

        val echallan = detector.analyze(
            sender = "+919800001122",
            body = "Your e-challan pending notice. Pay traffic fine now via https://challan.cyou",
            isKnownContact = false
        )
        assertTrue(echallan.isSuspicious)

        val taskScam = detector.analyze(
            sender = "+919800003344",
            body = "Join our telegram task and like and earn daily income!",
            isKnownContact = false
        )
        assertTrue(taskScam.isSuspicious)

        val normalText = detector.analyze(
            sender = "+919812345678",
            body = "Hey, are we still meeting for coffee at 5 pm today?",
            isKnownContact = false
        )
        assertFalse(normalText.isSuspicious)
    }

    @Test
    fun `onlinePhoneIntelligence parses skipcalls and cloudflare security dns responses`() {
        val spamJson = """{"number":"+14155550199","is_spam":true,"response_time_ms":84,"status_code":"SCAM","status_description":"Telemarketer report"}"""
        val verdict = com.example.core.OnlinePhoneIntelligence.parseSkipCallsJson(spamJson)
        assertEquals(true, verdict?.isSpam)
        assertEquals("SCAM", verdict?.statusCode)
        assertEquals("Telemarketer report", verdict?.statusDescription)

        val cleanJson = """{"number":"+14155550100","is_spam":false,"response_time_ms":42}"""
        val cleanVerdict = com.example.core.OnlinePhoneIntelligence.parseSkipCallsJson(cleanJson)
        assertEquals(false, cleanVerdict?.isSpam)

        val blockedDns = """{"Status":0,"Answer":[{"name":"bad.example","type":1,"data":"0.0.0.0"}]}"""
        val safeDns = """{"Status":0,"Answer":[{"name":"ok.example","type":1,"data":"93.184.216.34"}]}"""
        assertTrue(com.example.core.OnlinePhoneIntelligence.parseCloudflareSecurityDnsJson(blockedDns))
        assertFalse(com.example.core.OnlinePhoneIntelligence.parseCloudflareSecurityDnsJson(safeDns))
    }

    @Test
    fun `onlinePhoneIntelligence sanitizes digits extracts hosts and resolves offline fallbacks`() {
        assertEquals("919876543210", com.example.core.OnlinePhoneIntelligence.sanitizePhoneDigits("+91 98765-43210"))
        val hosts = com.example.core.OnlinePhoneIntelligence.extractUrlHosts(
            "Verify now at https://secure-bank.xyz/login or bit.ly/claim123"
        )
        assertTrue(hosts.contains("secure-bank.xyz"))
        assertTrue(hosts.contains("bit.ly"))

        assertEquals(
            com.example.core.LookupSource.CACHED_OFFLINE,
            com.example.core.OnlinePhoneIntelligence.resolveFallbackSource(
                networkStatus = com.example.core.NetworkStatus.OFFLINE,
                hasCachedResult = true
            )
        )
        assertEquals(
            com.example.core.LookupSource.LIMITED_FALLBACK,
            com.example.core.OnlinePhoneIntelligence.resolveFallbackSource(
                networkStatus = com.example.core.NetworkStatus.LIMITED,
                hasCachedResult = false
            )
        )
        assertEquals(
            com.example.core.LookupSource.OFFLINE_RULES,
            com.example.core.OnlinePhoneIntelligence.resolveFallbackSource(
                networkStatus = com.example.core.NetworkStatus.OFFLINE,
                hasCachedResult = false
            )
        )
    }

    @Test
    fun `phoneOriginLookup identifies food delivery shops banks telecoms and individuals`() {
        val zomato = com.example.core.PhoneOriginLookup.lookup("VM-ZOMATO")
        assertEquals("Zomato", zomato.entityName)
        assertEquals("Food Delivery", zomato.entityCategory)

        val amazon = com.example.core.PhoneOriginLookup.lookup("AX-AMZNIN")
        assertEquals("Amazon", amazon.entityName)
        assertEquals("Shop / E-Commerce", amazon.entityCategory)

        val hdfc = com.example.core.PhoneOriginLookup.lookup("VM-HDFCBK")
        assertEquals("HDFC Bank", hdfc.entityName)
        assertEquals("Bank / Finance", hdfc.entityCategory)

        val jio = com.example.core.PhoneOriginLookup.lookup("JD-JIOINF")
        assertEquals("Jio", jio.entityName)
        assertEquals("Telecom Operator", jio.entityCategory)

        val personal = com.example.core.PhoneOriginLookup.lookup("+919876543210")
        assertEquals(null, personal.entityName)
        assertEquals("Individual", personal.entityCategory)
    }
}

