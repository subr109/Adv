package com.example.domain

import com.example.data.local.entity.HearingEntity
import java.util.Locale

data class HearingClash(
    val date: String,
    val first: HearingEntity,
    val second: HearingEntity,
    val isTimeOverlap: Boolean,
)

object ClashDetector {
    fun detectClashes(hearings: List<HearingEntity>): List<HearingClash> {
        val courtHearings = hearings.filter { !it.isPersonalAppointment && it.deletedAt == null }
        val byDate = courtHearings.groupBy { it.hearingDate }
        val clashes = mutableListOf<HearingClash>()

        for ((date, dayHearings) in byDate) {
            if (dayHearings.size < 2) continue
            for (i in dayHearings.indices) {
                for (j in i + 1 until dayHearings.size) {
                    val a = dayHearings[i]
                    val b = dayHearings[j]
                    val courtA = a.courtName.trim().lowercase()
                    val courtB = b.courtName.trim().lowercase()
                    if (courtA.isNotEmpty() && courtB.isNotEmpty() && courtA != courtB) {
                        val endA = a.startTimeMinutes + a.durationMinutes
                        val endB = b.startTimeMinutes + b.durationMinutes
                        val overlaps = a.startTimeMinutes < endB && b.startTimeMinutes < endA
                        clashes.add(
                            HearingClash(
                                date = date,
                                first = a,
                                second = b,
                                isTimeOverlap = overlaps,
                            )
                        )
                    }
                }
            }
        }
        return clashes.sortedBy { it.date }
    }

    fun formatMinutesAsTime(minutes: Int): String {
        val h24 = (minutes / 60).coerceIn(0, 23)
        val m = (minutes % 60).coerceIn(0, 59)
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }
}
