package com.example.core

import java.util.Locale

object PhoneNumberUtils {

    /**
     * Normalizes a phone number into a canonical comparison key so messages from
     * "+91 98765 43210", "09876543210", and "9876543210" map to the same conversation thread.
     * Preserves alphanumeric sender IDs (e.g., "VM-HDFCBK") in uppercase.
     */
    fun normalizeKey(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        val hasLetters = trimmed.any { it.isLetter() }
        if (hasLetters) {
            return trimmed.uppercase(Locale.ROOT).replace(Regex("\\s+"), "")
        }
        val digitsOnly = trimmed.filter { it.isDigit() }
        if (digitsOnly.isEmpty()) {
            return trimmed.uppercase(Locale.ROOT).replace(Regex("\\s+"), "")
        }
        return if (digitsOnly.length > 10) {
            digitsOnly.takeLast(10)
        } else {
            digitsOnly
        }
    }

    /**
     * Checks whether the input can be dialed or addressed as an SMS recipient.
     * Allows standard phone numbers (3-15 digits, optional leading '+', spaces, dashes, parens)
     * and short codes.
     */
    fun isValidRecipient(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        val cleaned = trimmed.replace(Regex("[\\s\\-().]"), "")
        if (cleaned.startsWith("+")) {
            val digits = cleaned.drop(1)
            return digits.length in 7..15 && digits.all { it.isDigit() }
        }
        return cleaned.length in 3..15 && cleaned.all { it.isDigit() }
    }

    /** Formats a dialable tel: URI value safely without injecting control characters. */
    fun sanitizeForDialer(raw: String): String {
        return raw.trim().filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
    }

    /** Builds a stable deduplication key for a message to prevent duplicate imports. */
    fun buildMessageDedupKey(
        normalizedAddress: String,
        body: String,
        timestampMillis: Long,
        isIncoming: Boolean
    ): String {
        // Bucket timestamps to 2-second granularity to avoid duplicates when carrier/provider
        // timestamps drift slightly between SMS_DELIVER and ContentProvider query.
        val timeBucket = timestampMillis / 2000L
        val direction = if (isIncoming) "IN" else "OUT"
        val normalizedBody = body.trim().hashCode()
        return "$normalizedAddress|$direction|$timeBucket|$normalizedBody"
    }
}
