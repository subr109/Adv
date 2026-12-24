package com.example.domain

import com.example.core.util.AppDate
import java.text.SimpleDateFormat
import java.util.Locale

data class AgeMilestone(
    val label: String,
    val years: Int,
    val targetDate: AppDate,
    val isReached: Boolean,
)

data class AgeResult(
    val birthDate: AppDate,
    val asOnDate: AppDate,
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val totalMonths: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val birthWeekday: String,
    val bengaliBirthDate: BengaliDate,
    val nextBirthdayDate: AppDate,
    val nextBirthdayWeekday: String,
    val daysUntilNextBirthday: Long,
    val milestones: List<AgeMilestone>,
)

/**
 * Pure API 24+ age & legal milestone calculator (supports dates from 1900 to 2100).
 */
object AgeCalculator {

    private val FLEX_SLASH_REGEX = Regex("""^(\d{1,2})[/\-.](\d{1,2})[/\-.](\d{4})$""")
    private val FLEX_ISO_REGEX = Regex("""^(\d{4})[/\-.](\d{1,2})[/\-.](\d{1,2})$""")

    fun parseFlexibleDate(raw: String): AppDate? {
        val text = raw.trim()
        FLEX_ISO_REGEX.matchEntire(text)?.let { m ->
            val y = m.groupValues[1].toIntOrNull() ?: return null
            val mo = m.groupValues[2].toIntOrNull() ?: return null
            val d = m.groupValues[3].toIntOrNull() ?: return null
            if (y !in BengaliCalendarEngine.MIN_YEAR..BengaliCalendarEngine.MAX_YEAR) return null
            return AppDate.of(y, mo, d)
        }
        FLEX_SLASH_REGEX.matchEntire(text)?.let { m ->
            val d = m.groupValues[1].toIntOrNull() ?: return null
            val mo = m.groupValues[2].toIntOrNull() ?: return null
            val y = m.groupValues[3].toIntOrNull() ?: return null
            if (y !in BengaliCalendarEngine.MIN_YEAR..BengaliCalendarEngine.MAX_YEAR) return null
            return AppDate.of(y, mo, d)
        }
        return null
    }

    fun calculate(birthDate: AppDate, asOnDate: AppDate): AgeResult? {
        if (birthDate > asOnDate) return null

        var years = asOnDate.year - birthDate.year
        var months = asOnDate.month - birthDate.month
        var days = asOnDate.dayOfMonth - birthDate.dayOfMonth

        if (days < 0) {
            months -= 1
            val prevMonthRef = asOnDate.minusMonths(1)
            days += prevMonthRef.lengthOfMonth()
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        val totalDays = daysBetween(birthDate, asOnDate).coerceAtLeast(0L)
        val totalWeeks = totalDays / 7L
        val totalMonths = (years * 12L) + months.toLong()
        val totalHours = totalDays * 24L
        val totalMinutes = totalHours * 60L

        val birthWeekday = formatWeekday(birthDate)
        val bengaliDob = BengaliCalendarEngine.toBengaliDate(birthDate)

        // Next birthday (handles Feb 29 cleanly by falling back to Feb 28 in non-leap years)
        val candidateThisYear = safeBirthdayInYear(birthDate, asOnDate.year)
        val nextBday = if (candidateThisYear > asOnDate) {
            candidateThisYear
        } else {
            safeBirthdayInYear(birthDate, asOnDate.year + 1)
        }
        val daysToNextBday = daysBetween(asOnDate, nextBday).coerceAtLeast(0L)

        val milestones = listOf(
            "Age of Majority (Legal Adult)" to 18,
            "21 Years Milestone" to 21,
            "Senior Citizen Milestone" to 60,
        ).map { (label, yrs) ->
            val dt = safeBirthdayInYear(birthDate, birthDate.year + yrs)
            AgeMilestone(
                label = label,
                years = yrs,
                targetDate = dt,
                isReached = asOnDate >= dt,
            )
        }

        return AgeResult(
            birthDate = birthDate,
            asOnDate = asOnDate,
            years = years,
            months = months,
            days = days,
            totalDays = totalDays,
            totalWeeks = totalWeeks,
            totalMonths = totalMonths,
            totalHours = totalHours,
            totalMinutes = totalMinutes,
            birthWeekday = birthWeekday,
            bengaliBirthDate = bengaliDob,
            nextBirthdayDate = nextBday,
            nextBirthdayWeekday = formatWeekday(nextBday),
            daysUntilNextBirthday = daysToNextBday,
            milestones = milestones,
        )
    }

    private fun safeBirthdayInYear(dob: AppDate, year: Int): AppDate {
        return AppDate.of(year, dob.month, dob.dayOfMonth)
            ?: AppDate.of(year, 2, 28)
            ?: AppDate(year, dob.month, 1)
    }

    private fun daysBetween(start: AppDate, end: AppDate): Long {
        val diffMillis = end.toEpochMillisAt(12, 0) - start.toEpochMillisAt(12, 0)
        return Math.round(diffMillis / 86_400_000.0)
    }

    fun formatWeekday(date: AppDate): String =
        SimpleDateFormat("EEEE", Locale.ENGLISH).format(date.toCalendar().time)
}
