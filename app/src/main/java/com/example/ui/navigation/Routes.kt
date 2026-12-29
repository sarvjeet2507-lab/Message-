package com.example.ui.navigation

import android.net.Uri

object Routes {
    const val INBOX = "inbox"
    const val CHATS = "chats"
    const val CONTACTS = "contacts"
    const val SETTINGS = "settings"
    const val COMPOSE = "compose"
    const val SPAM_FOLDER = "spam_folder"
    const val BLOCKED_NUMBERS = "blocked_numbers"
    const val SCHEDULED_MESSAGES = "scheduled_messages"
    const val BACKUP_RESTORE = "backup_restore"
    const val RECENTLY_DELETED = "recently_deleted"
    const val ARCHIVED = "archived"
    const val ABOUT = "about"
    const val CONVERSATION = "conversation/{address}"

    fun conversation(address: String): String =
        "conversation/${Uri.encode(address)}"

    fun composeWithRecipient(address: String? = null): String =
        if (address.isNullOrBlank()) COMPOSE else "$COMPOSE?recipient=${Uri.encode(address)}"

    const val COMPOSE_PATTERN = "compose?recipient={recipient}"
}
