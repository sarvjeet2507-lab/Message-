package com.example.data.spam

import com.example.data.model.SpamCheckResult
import java.util.Locale

/**
 * Transparent, strictly on-device rule-based spam detector.
 * Zero network calls, zero tracking — returns explicit human-readable reasons for every flag.
 */
class SpamDetector {

    private val shortUrlHosts = listOf(
        "bit.ly/", "tinyurl.com/", "t.co/", "is.gd/", "cutt.ly/", "rb.gy/", "shorturl.at/", "tiny.cc/"
    )

    private val ipUrlRegex = Regex("""https?://\d{1,3}(\.\d{1,3}){3}""")
    private val shortcodeRegex = Regex("^[A-Za-z]{2}-[A-Za-z0-9]{4,8}$")

    private val lureKeywords = listOf(
        "won a prize" to "Prize / lottery wording",
        "congratulations! you won" to "Lottery claim language",
        "claim your reward" to "Reward lure phrase",
        "free gift" to "Promotional bait phrase",
        "urgent action required" to "Urgency pressure tactic",
        "account suspended" to "Account suspension scare tactic",
        "kyc update" to "KYC phishing pattern",
        "kyc expired" to "KYC phishing pattern",
        "pan card link" to "Sensitive ID link lure",
        "verify immediately" to "Urgent verification request",
        "click here to claim" to "Suspicious claim link prompt",
        "instant loan approved" to "Unsolicited loan offer",
        "double your money" to "Financial scam pattern",
        "crypto giveaway" to "Crypto scam keyword",
        "electricity will be disconnected" to "Utility disconnection threat",
        "parcel held" to "Delivery fee phishing lure"
    )

    private val sensitiveDataRequests = listOf(
        "share otp", "send your otp", "tell me your pin", "enter cvv", "bank password"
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
                score += 45
                reasons.add("Requests sensitive security info (OTP/PIN/CVV)")
                break
            }
        }

        if (shortUrlHosts.any { lowerBody.contains(it) }) {
            score += 30
            reasons.add("Contains shortened link")
        } else if (ipUrlRegex.containsMatchIn(lowerBody)) {
            score += 45
            reasons.add("Contains raw IP address link")
        } else if (lowerBody.contains("http://") && !lowerBody.contains("https://")) {
            score += 15
            reasons.add("Uses unencrypted HTTP link")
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
        val isBulkShortcode = shortcodeRegex.matches(trimmedSender)
        if (isBulkShortcode && score > 0) {
            score += 10
            reasons.add("Unknown promotional sender ID")
        }

        return SpamCheckResult(
            isSuspicious = score >= 45,
            score = score.coerceAtMost(100),
            reasons = reasons.distinct()
        )
    }
}
