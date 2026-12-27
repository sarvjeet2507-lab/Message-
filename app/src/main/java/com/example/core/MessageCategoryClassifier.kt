package com.example.core

import com.example.data.model.Conversation
import java.util.Locale

/**
 * Strictly on-device classifier that separates automated/institutional messages
 * (banks, companies, telecom operators, OTPs, promotional alerts, and spam) into Inbox,
 * while keeping personal contacts and regular unknown phone numbers inside Chats.
 */
object MessageCategoryClassifier {

    // DLT / alphanumeric business headers e.g. VM-HDFCBK, AD-AIRTEL, JX-JIOINF, HDFC, AMAZON
    private val dltHeaderRegex = Regex("^[A-Za-z]{2}[-_][A-Za-z0-9]{3,12}$")
    private val hasAlphaRegex = Regex("[A-Za-z]")
    private val nonDigitRegex = Regex("[^0-9]")

    private val otpKeywords = listOf(
        "otp", "one time password", "one-time password", "verification code",
        "security code", "auth code", "login code", "passcode", "2fa",
        "do not share", "don't share", "valid for ", "expires in "
    )

    private val bankingKeywords = listOf(
        "debited", "credited", "available balance", "avl bal", "a/c ", "acct ",
        "account no", "bank", "upi", "imps", "neft", "rtgs", "txn ", "transaction",
        "rs.", "inr ", "spent on card", "credit card", "debit card", "ending with",
        "ending xx", "minimum due", "statement due", "emi ", "cheque", "wallet",
        "payment received", "payment of ", "auto-pay", "autopay"
    )

    private val telecomKeywords = listOf(
        "recharge", "data pack", "data balance", "gb/day", "gb left", "mb left",
        "validity", "plan expires", "plan expired", "talktime", "prepaid", "postpaid",
        "broadband", "roaming", "bill due", "mobile bill", "trai", "jio", "airtel",
        "vi care", "bsnl", "sim card", "esim", "missed call alert", "caller tune"
    )

    private val companyKeywords = listOf(
        "order id", "order #", "order confirmed", "shipped", "out for delivery",
        "delivered on", "tracking id", "awb", "pnr ", "booking confirmed",
        "ticket confirmed", "flight ", "invoice", "receipt", "unsubscribe",
        "t&c apply", "offer valid", "cashback", "coupon", "promo code",
        "use code", "flat % off", "% off", "limited period", "reward points",
        "kyc", "policy no", "premium due", "claim id", "dispatch"
    )

    /**
     * Returns true when a conversation belongs in the **Inbox** screen
     * (banks, companies, telecom operators, OTPs, promotional alerts, or spam).
     * Returns false when it belongs in **Chats** (personal contacts & unknown mobile numbers).
     */
    fun isServiceInboxConversation(conversation: Conversation): Boolean {
        // Spam always goes to Inbox / Spam banner flow.
        if (conversation.isSpam) return true

        // Saved contacts are personal people and belong in Chats.
        val isSavedContact = conversation.displayName != conversation.address
        if (isSavedContact) return false

        val sender = conversation.address.trim()
        if (sender.isEmpty()) return false

        // 1. Alphanumeric sender IDs (e.g., VM-HDFCBK, AD-AIRTEL, AMAZON, GOOGLE)
        if (dltHeaderRegex.matches(sender) || hasAlphaRegex.containsMatchIn(sender)) {
            return true
        }

        // 2. Shortcodes, toll-free, or telemarketing prefixes (e.g., 121, 198, 56767, 1800..., 140...)
        val digits = nonDigitRegex.replace(sender, "")
        if (digits.isNotEmpty() && digits.length <= 8) {
            return true
        }
        if (digits.startsWith("1800") || digits.startsWith("1860") ||
            digits.startsWith("140") || digits.startsWith("91140")
        ) {
            return true
        }

        // 3. Message content checks for OTP / bank / telecom / company alerts sent via numeric gateways
        val body = (conversation.lastIncomingPreview.ifBlank { conversation.lastMessagePreview })
            .lowercase(Locale.ROOT)
        if (body.isNotEmpty()) {
            if (otpKeywords.any { body.contains(it) }) return true
            if (bankingKeywords.any { body.contains(it) }) return true
            if (telecomKeywords.any { body.contains(it) }) return true
            if (companyKeywords.any { body.contains(it) }) return true
        }

        // Regular personal mobile/landline number (unsaved/unknown) → Chats
        return false
    }
}
