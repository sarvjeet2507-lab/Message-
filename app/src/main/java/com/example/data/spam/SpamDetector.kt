package com.example.data.spam

import com.example.data.model.SpamCheckResult
import java.util.Locale

/**
 * Transparent, strictly on-device rule-based spam detector.
 * Zero network calls, zero tracking — returns explicit human-readable reasons for every flag.
 */
class SpamDetector {

    private val shortUrlHosts = listOf(
        "bit.ly/", "tinyurl.com/", "t.co/", "is.gd/", "cutt.ly/", "rb.gy/", "shorturl.at/", "tiny.cc/",
        "rebrand.ly/", "s.id/", "ow.ly/", "t.ly/", "wa.me/", "telegram.me/", "t.me/",
        "surl.li/", "goo.su/", "v.gd/", "cli.re/", "short.io/", "adf.ly/", "lnkd.in/"
    )

    private val suspiciousTldRegex = Regex("""https?://[^\s/]+\.(xyz|top|click|loan|win|vip|icu|buzz|gq|tk|ml|cf|work|support|monster|quest|cyou|cfd|sbs|shop|online|site|live)(/|\b)""")
    private val ipUrlRegex = Regex("""https?://\d{1,3}(\.\d{1,3}){3}""")
    private val shortcodeRegex = Regex("^[A-Za-z]{2}[-_][A-Za-z0-9]{3,10}$")

    private val lureKeywords = listOf(
        "won a prize" to "Prize / lottery wording",
        "congratulations! you won" to "Lottery claim language",
        "you have won" to "Lottery claim language",
        "kbc lottery" to "Lottery impersonation scam",
        "claim your reward" to "Reward lure phrase",
        "free gift" to "Promotional bait phrase",
        "urgent action required" to "Urgency pressure tactic",
        "account suspended" to "Account suspension scare tactic",
        "account will be blocked" to "Account freeze threat",
        "sim will be blocked" to "SIM deactivation phishing",
        "kyc update" to "KYC phishing pattern",
        "kyc expired" to "KYC phishing pattern",
        "complete your kyc" to "KYC phishing pattern",
        "pan card link" to "Sensitive ID link lure",
        "aadhaar update" to "Government ID phishing lure",
        "verify immediately" to "Urgent verification request",
        "click here to claim" to "Suspicious claim link prompt",
        "instant loan approved" to "Unsolicited loan offer",
        "pre-approved loan" to "Unsolicited loan lure",
        "double your money" to "Financial scam pattern",
        "guaranteed return" to "Investment scam pattern",
        "crypto giveaway" to "Crypto scam keyword",
        "electricity will be disconnected" to "Utility disconnection threat",
        "power will be cut" to "Utility disconnection threat",
        "parcel held" to "Delivery fee phishing lure",
        "customs duty" to "Delivery fee phishing lure",
        "part time job" to "Work-from-home task scam",
        "work from home earn" to "Job / task scam pattern",
        "daily income" to "Job / task scam pattern",
        "install anydesk" to "Remote-access scam alert",
        "download anydesk" to "Remote-access scam alert",
        "install teamviewer" to "Remote-access scam alert",
        "install rustdesk" to "Remote-access scam alert",
        "download rustdesk" to "Remote-access scam alert",
        "quicksupport" to "Remote-access scam alert",
        "apk download" to "Suspicious app sideload prompt",
        "e-challan" to "Traffic fine phishing lure",
        "challan pending" to "Traffic fine phishing lure",
        "traffic fine" to "Traffic fine phishing lure",
        "delivery failed" to "Delivery phishing lure",
        "re-attempt delivery" to "Delivery phishing lure",
        "tax refund" to "Refund phishing scam",
        "refund pending" to "Refund phishing scam",
        "debit card blocked" to "Card suspension scare tactic",
        "credit card blocked" to "Card suspension scare tactic",
        "account deactivated" to "Account deactivation scare tactic",
        "welcome bonus" to "Betting / casino spam lure",
        "free bonus" to "Betting / casino spam lure",
        "cash prize" to "Lottery / prize bait phrase",
        "jackpot" to "Gambling / lottery spam lure",
        "telegram task" to "Task scam recruitment",
        "like and earn" to "Social media task scam",
        "youtube task" to "Social media task scam",
        "review and earn" to "Fake review task scam",
        "rating job" to "Fake rating task scam",
        "loan sanctioned" to "Unsolicited loan lure",
        "fast cash" to "Predatory loan spam",
        "claim free" to "Freebie phishing bait"
    )

    private val sensitiveDataRequests = listOf(
        "share otp", "send your otp", "tell me your pin", "enter cvv", "bank password",
        "upi pin", "netbanking password", "card number and cvv", "share verification code",
        "forward otp", "otp bypass", "screen share"
    )

    fun analyze(
        sender: String,
        body: String,
        isKnownContact: Boolean
    ): SpamCheckResult {
        if (isKnownContact) {
            return SpamCheckResult(isSuspicious = false, score = 0, reasons = emptyList())
        }

        val lowerBody = body.lowercase(Locale.ROOT)
        val reasons = mutableListOf<String>()
        var score = 0

        for ((phrase, reason) in lureKeywords) {
            if (lowerBody.contains(phrase)) {
                score += 35
                if (reason !in reasons) reasons.add(reason)
            }
        }

        for (phrase in sensitiveDataRequests) {
            if (lowerBody.contains(phrase)) {
                score += 50
                reasons.add("Requests sensitive security info (OTP/PIN/CVV)")
                break
            }
        }

        if (shortUrlHosts.any { lowerBody.contains(it) }) {
            score += 35
            reasons.add("Contains shortened or redirect link")
        } else if (ipUrlRegex.containsMatchIn(lowerBody)) {
            score += 50
            reasons.add("Contains raw IP address link")
        } else if (suspiciousTldRegex.containsMatchIn(lowerBody)) {
            score += 45
            reasons.add("Contains high-risk domain link")
        } else if (lowerBody.contains("http://") && !lowerBody.contains("https://")) {
            score += 18
            reasons.add("Uses unencrypted HTTP link")
        }

        if (lowerBody.endsWith(".apk") || lowerBody.contains(".apk?") || lowerBody.contains(".apk ")) {
            score += 50
            reasons.add("Links directly to an APK installer")
        }

        val hasUrgentPunctuation = body.count { it == '!' } >= 3
        if (hasUrgentPunctuation) {
            score += 15
            reasons.add("Excessive exclamation marks")
        }

        val letters = body.filter { it.isLetter() }
        if (letters.length >= 24 && letters.count { it.isUpperCase() } > letters.length * 0.72) {
            score += 15
            reasons.add("Mostly uppercase text")
        }

        val trimmedSender = sender.trim()
        val digits = trimmedSender.filter { it.isDigit() }
        if (digits.startsWith("140") || digits.startsWith("91140")) {
            score += 42
            reasons.add("Known telemarketing 140-series sender")
        }
        val isBulkShortcode = shortcodeRegex.matches(trimmedSender)
        if (isBulkShortcode && score > 0) {
            score += 12
            reasons.add("Promotional bulk sender ID")
        }

        return SpamCheckResult(
            isSuspicious = score >= 40,
            score = score.coerceAtMost(100),
            reasons = reasons.distinct()
        )
    }
}
