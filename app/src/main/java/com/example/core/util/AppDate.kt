package com.example.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * API 24+ compatible date utilities (avoids java.time.* calls that require API 26
 * when core library desugaring is not enabled).
 */
data class AppDate(
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int,
) : Comparable<AppDate> {

    override fun compareTo(other: AppDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return dayOfMonth.compareTo(other.dayOfMonth)
    }

    override fun toString(): String = toIsoString()

    fun toIsoString(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, dayOfMonth)

    /** User-facing date format (dd/MM/yyyy). */
    fun toDisplayString(): String = String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month, year)

    /** Compact day/month label (dd/MM). */
    fun toShortDayMonth(): String = String.format(Locale.US, "%02d/%02d", dayOfMonth, month)

    fun toYearMonthKey(): String = String.format(Locale.US, "%04d-%02d", year, month)

    fun toCalendar(): Calendar = Calendar.getInstance().apply {
        clear()
        set(year, month - 1, dayOfMonth, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }

    fun plusDays(days: Int): AppDate = fromCalendar(toCalendar().apply { add(Calendar.DAY_OF_MONTH, days) })

    fun minusDays(days: Int): AppDate = plusDays(-days)

    fun plusWeeks(weeks: Int): AppDate = plusDays(weeks * 7)

    fun minusWeeks(weeks: Int): AppDate = plusDays(-weeks * 7)

    fun plusMonths(months: Int): AppDate = fromCalendar(toCalendar().apply { add(Calendar.MONTH, months) })

    fun minusMonths(months: Int): AppDate = plusMonths(-months)

    fun startOfWeekMonday(): AppDate {
        val cal = toCalendar()
        val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1, Mon=2 .. Sat=7
        val diffFromMonday = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        cal.add(Calendar.DAY_OF_MONTH, -diffFromMonday)
        return fromCalendar(cal)
    }

    /** Returns 1 for Monday .. 7 for Sunday. */
    fun dayOfWeekIso(): Int {
        val dow = toCalendar().get(Calendar.DAY_OF_WEEK)
        return if (dow == Calendar.SUNDAY) 7 else dow - 1
    }

    fun lengthOfMonth(): Int = toCalendar().getActualMaximum(Calendar.DAY_OF_MONTH)

    fun monthDisplayName(locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat("MMMM", locale).format(toCalendar().time)
    }

    fun toEpochMillisAt(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    companion object {
        private val ISO_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})$""")
        private val FLEX_ISO_REGEX = Regex("""^(\d{4})[/\-.](\d{1,2})[/\-.](\d{1,2})$""")
        private val FLEX_DMY_REGEX = Regex("""^(\d{1,2})[/\-.](\d{1,2})[/\-.](\d{4})$""")

        fun today(): AppDate = fromCalendar(Calendar.getInstance())

        fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

        fun fromCalendar(cal: Calendar): AppDate = AppDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
        )

        fun of(year: Int, month: Int, dayOfMonth: Int): AppDate? {
            if (month !in 1..12 || dayOfMonth < 1) return null
            val cal = Calendar.getInstance().apply {
                isLenient = false
                clear()
                set(year, month - 1, dayOfMonth)
            }
            return runCatching {
                cal.timeInMillis
                fromCalendar(cal)
            }.getOrNull()
        }

        fun parseIso(raw: String): AppDate? {
            val match = ISO_REGEX.matchEntire(raw.trim()) ?: return null
            val y = match.groupValues[1].toIntOrNull() ?: return null
            val m = match.groupValues[2].toIntOrNull() ?: return null
            val d = match.groupValues[3].toIntOrNull() ?: return null
            return of(y, m, d)
        }

        /** Parses either dd/MM/yyyy (preferred) or YYYY-MM-DD (legacy/internal). */
        fun parseFlexible(raw: String): AppDate? {
            val text = raw.trim()
            if (text.isEmpty()) return null
            FLEX_DMY_REGEX.matchEntire(text)?.let { match ->
                val d = match.groupValues[1].toIntOrNull() ?: return null
                val m = match.groupValues[2].toIntOrNull() ?: return null
                val y = match.groupValues[3].toIntOrNull() ?: return null
                return of(y, m, d)
            }
            FLEX_ISO_REGEX.matchEntire(text)?.let { match ->
                val y = match.groupValues[1].toIntOrNull() ?: return null
                val m = match.groupValues[2].toIntOrNull() ?: return null
                val d = match.groupValues[3].toIntOrNull() ?: return null
                return of(y, m, d)
            }
            return null
        }

        /** Formats any ISO or dd/MM/yyyy string for UI display as dd/MM/yyyy. */
        fun formatIsoToDisplay(raw: String): String {
            val text = raw.trim()
            if (text.isEmpty()) return ""
            return parseFlexible(text)?.toDisplayString() ?: text
        }

        /** Converts user input (dd/MM/yyyy or YYYY-MM-DD) to internal ISO YYYY-MM-DD. */
        fun parseDisplayToIso(raw: String): String? = parseFlexible(raw)?.toIsoString()
    }
}
