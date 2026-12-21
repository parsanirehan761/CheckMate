package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val shortDateFormat: SimpleDateFormat
        get() = SimpleDateFormat("MMM d", Locale.US)

    private val fullDateFormat: SimpleDateFormat
        get() = SimpleDateFormat("EEEE, MMM d", Locale.US)

    private val monthYearFormat: SimpleDateFormat
        get() = SimpleDateFormat("MMMM yyyy", Locale.US)

    private val dayOfWeekShortFormat: SimpleDateFormat
        get() = SimpleDateFormat("EEE", Locale.US)

    fun todayIso(): String = isoFormat.format(Date())

    fun isoFromEpoch(epochMillis: Long): String = isoFormat.format(Date(epochMillis))

    fun formatShortDate(epochMillis: Long): String {
        if (epochMillis <= 0L) return "No date"
        return shortDateFormat.format(Date(epochMillis))
    }

    fun formatFullToday(): String = fullDateFormat.format(Date())

    fun formatMonthYear(year: Int, monthZeroIndexed: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return monthYearFormat.format(cal.time)
    }

    fun formatWeekday(epochMillis: Long): String = dayOfWeekShortFormat.format(Date(epochMillis))

    fun startOfTodayEpoch(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun endOfTodayEpoch(): Long = startOfTodayEpoch() + DAY_MILLIS - 1L

    fun addDaysEpoch(baseEpoch: Long, days: Int): Long = baseEpoch + (days * DAY_MILLIS)

    fun isToday(epochMillis: Long): Boolean {
        if (epochMillis <= 0L) return false
        return isoFromEpoch(epochMillis) == todayIso()
    }

    fun isOverdue(epochMillis: Long): Boolean {
        if (epochMillis <= 0L) return false
        return epochMillis < startOfTodayEpoch()
    }

    fun isUpcoming(epochMillis: Long): Boolean {
        if (epochMillis <= 0L) return false
        return epochMillis > endOfTodayEpoch()
    }

    fun recentDaysIso(count: Int): List<String> {
        val todayStart = startOfTodayEpoch()
        return (count - 1 downTo 0).map { offset ->
            isoFromEpoch(todayStart - offset * DAY_MILLIS)
        }
    }

    fun relativeDueLabel(epochMillis: Long): String {
        if (epochMillis <= 0L) return "Inbox"
        val todayStart = startOfTodayEpoch()
        return when {
            epochMillis < todayStart -> "Overdue · ${formatShortDate(epochMillis)}"
            epochMillis <= todayStart + DAY_MILLIS - 1 -> "Today"
            epochMillis <= todayStart + 2 * DAY_MILLIS - 1 -> "Tomorrow"
            else -> formatShortDate(epochMillis)
        }
    }

    fun formatDurationMinutes(minutes: Long): String {
        if (minutes <= 0L) return "0m"
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun epochForDay(year: Int, monthZeroIndexed: Int, day: Int): Long {
        return Calendar.getInstance(TimeZone.getDefault()).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroIndexed)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    const val DAY_MILLIS = 86_400_000L
}
