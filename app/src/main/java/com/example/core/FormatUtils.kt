package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {

    fun formatConversationTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis <= 0L) return ""
        val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val calMsg = Calendar.getInstance().apply { timeInMillis = timestampMillis }

        return when {
            isSameDay(calNow, calMsg) -> {
                SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMillis))
            }
            isYesterday(calNow, calMsg) -> "Yesterday"
            calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) &&
                calNow.get(Calendar.WEEK_OF_YEAR) == calMsg.get(Calendar.WEEK_OF_YEAR) -> {
                SimpleDateFormat("EEE", Locale.getDefault()).format(Date(timestampMillis))
            }
            calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) -> {
                SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestampMillis))
            }
            else -> {
                SimpleDateFormat("d/M/yy", Locale.getDefault()).format(Date(timestampMillis))
            }
        }
    }

    fun formatMessageTime(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return ""
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMillis))
    }

    fun formatDateSeparator(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis <= 0L) return ""
        val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val calMsg = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return when {
            isSameDay(calNow, calMsg) -> "Today"
            isYesterday(calNow, calMsg) -> "Yesterday"
            calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) -> {
                SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date(timestampMillis))
            }
            else -> {
                SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date(timestampMillis))
            }
        }
    }

    fun formatScheduledTime(timestampMillis: Long): String {
        return SimpleDateFormat("EEE, d MMM • h:mm a", Locale.getDefault()).format(Date(timestampMillis))
    }

    fun extractInitials(displayName: String): String {
        val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "?"
        val first = parts.first().firstOrNull()?.uppercaseChar()?.toString() ?: ""
        val second = if (parts.size > 1) parts.last().firstOrNull()?.uppercaseChar()?.toString() ?: "" else ""
        return (first + second).ifEmpty { displayName.take(2).uppercase(Locale.getDefault()) }
    }

    fun isSameCalendarDay(aMillis: Long, bMillis: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = aMillis }
        val b = Calendar.getInstance().apply { timeInMillis = bMillis }
        return isSameDay(a, b)
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(now: Calendar, target: Calendar): Boolean {
        val yesterday = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isSameDay(yesterday, target)
    }
}
