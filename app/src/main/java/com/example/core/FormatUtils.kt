package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {

    private val whitespaceRegex = Regex("\\s+")

    private fun <T> threadLocal(initial: () -> T): ThreadLocal<T> = object : ThreadLocal<T>() {
        override fun initialValue(): T = initial()
    }

    private val timeFormat = threadLocal { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    private val weekdayFormat = threadLocal { SimpleDateFormat("EEE", Locale.getDefault()) }
    private val monthDayFormat = threadLocal { SimpleDateFormat("d MMM", Locale.getDefault()) }
    private val shortDateFormat = threadLocal { SimpleDateFormat("d/M/yy", Locale.getDefault()) }
    private val fullDayMonthFormat = threadLocal { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()) }
    private val fullDateYearFormat = threadLocal { SimpleDateFormat("d MMMM yyyy", Locale.getDefault()) }
    private val scheduledFormat = threadLocal { SimpleDateFormat("EEE, d MMM • h:mm a", Locale.getDefault()) }

    private val calA = threadLocal { Calendar.getInstance() }
    private val calB = threadLocal { Calendar.getInstance() }

    private fun dateStr(tl: ThreadLocal<SimpleDateFormat>, millis: Long): String {
        val fmt = tl.get() ?: SimpleDateFormat("h:mm a", Locale.getDefault())
        return fmt.format(Date(millis))
    }

    fun formatConversationTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis <= 0L) return ""
        val calNow = calA.get()!!.apply { timeInMillis = nowMillis }
        val calMsg = calB.get()!!.apply { timeInMillis = timestampMillis }

        return when {
            isSameDay(calNow, calMsg) -> dateStr(timeFormat, timestampMillis)
            isYesterday(calNow, calMsg) -> "Yesterday"
            calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) &&
                calNow.get(Calendar.WEEK_OF_YEAR) == calMsg.get(Calendar.WEEK_OF_YEAR) -> {
                dateStr(weekdayFormat, timestampMillis)
            }
            calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) -> {
                dateStr(monthDayFormat, timestampMillis)
            }
            else -> dateStr(shortDateFormat, timestampMillis)
        }
    }

    fun formatMessageTime(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return ""
        return dateStr(timeFormat, timestampMillis)
    }

    fun formatDateSeparator(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        if (timestampMillis <= 0L) return ""
        val calNow = calA.get()!!.apply { timeInMillis = nowMillis }
        val calMsg = calB.get()!!.apply { timeInMillis = timestampMillis }
        return when {
            isSameDay(calNow, calMsg) -> "Today"
            isYesterday(calNow, calMsg) -> "Yesterday"
            calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) -> {
                dateStr(fullDayMonthFormat, timestampMillis)
            }
            else -> dateStr(fullDateYearFormat, timestampMillis)
        }
    }

    fun formatScheduledTime(timestampMillis: Long): String {
        return dateStr(scheduledFormat, timestampMillis)
    }

    fun extractInitials(displayName: String): String {
        val parts = displayName.trim().split(whitespaceRegex).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "?"
        val first = parts.first().firstOrNull()?.uppercaseChar()?.toString() ?: ""
        val second = if (parts.size > 1) parts.last().firstOrNull()?.uppercaseChar()?.toString() ?: "" else ""
        return (first + second).ifEmpty { displayName.take(2).uppercase(Locale.getDefault()) }
    }

    fun isSameCalendarDay(aMillis: Long, bMillis: Long): Boolean {
        val a = calA.get()!!.apply { timeInMillis = aMillis }
        val b = calB.get()!!.apply { timeInMillis = bMillis }
        return isSameDay(a, b)
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun isYesterday(now: Calendar, target: Calendar): Boolean {
        val nowYear = now.get(Calendar.YEAR)
        val nowDay = now.get(Calendar.DAY_OF_YEAR)
        val targetYear = target.get(Calendar.YEAR)
        val targetDay = target.get(Calendar.DAY_OF_YEAR)
        if (nowYear == targetYear) return nowDay - targetDay == 1
        // Handle Jan 1 rollover without cloning Calendar objects.
        if (nowYear - targetYear == 1 && nowDay == 1) {
            return targetDay == target.getActualMaximum(Calendar.DAY_OF_YEAR)
        }
        return false
    }
}
