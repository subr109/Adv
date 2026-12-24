package com.example.domain

import com.example.core.util.AppDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

enum class CalendarEventType(val labelEn: String, val labelBn: String) {
    GOVT_HOLIDAY("Govt Holiday", "সরকারি ছুটি"),
    AMAVASYA("Amavasya", "অমাবস্যা"),
    PURNIMA("Purnima", "পূর্ণিমা"),
    FESTIVAL("Festival", "উৎসব"),
    OBSERVANCE("Observance", "দিবস / তিথি"),
}

data class CalendarEvent(
    val date: AppDate,
    val titleEn: String,
    val titleBn: String,
    val type: CalendarEventType,
    val description: String = "",
)

data class BengaliDate(
    val year: Int,
    val monthIndex: Int, // 0 = Boishakh .. 11 = Chaitra
    val day: Int,        // 1..32
) {
    val monthNameEn: String get() = BengaliCalendarEngine.MONTH_NAMES_EN[monthIndex]
    val monthNameBn: String get() = BengaliCalendarEngine.MONTH_NAMES_BN[monthIndex]

    fun formattedBn(): String =
        "${BengaliCalendarEngine.toBengaliDigits(day)} $monthNameBn ${BengaliCalendarEngine.toBengaliDigits(year)}"

    fun formattedEn(): String = "$day $monthNameEn $year BS"
}

data class TithiInfo(
    val index: Int, // 1..30 (1..15 Shukla, 16..30 Krishna; 15=Purnima, 30=Amavasya)
    val pakshaEn: String,
    val pakshaBn: String,
    val nameEn: String,
    val nameBn: String,
) {
    val isPurnima: Boolean get() = index == 15
    val isAmavasya: Boolean get() = index == 30
    val isEkadashi: Boolean get() = index == 11 || index == 26
}

data class DayCalendarDetails(
    val englishDate: AppDate,
    val bengaliDate: BengaliDate,
    val tithi: TithiInfo,
    val events: List<CalendarEvent>,
)

/**
 * Offline astronomical Bengali & English calendar engine supporting 1900-01-01 to 2100-12-31.
 * Uses solar/lunar ecliptic longitude approximations (Meeus) with Lahiri ayanamsa evaluated
 * at ~06:00 IST (00:30 UTC), API 24+ safe (no java.time.* dependencies).
 */
object BengaliCalendarEngine {
    const val MIN_YEAR = 1900
    const val MAX_YEAR = 2100

    val MONTH_NAMES_EN = listOf(
        "Boishakh", "Jyoishtho", "Ashar", "Shraban", "Bhadro", "Ashwin",
        "Kartik", "Agrahayan", "Poush", "Magh", "Falgun", "Chaitra",
    )

    val MONTH_NAMES_BN = listOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র",
    )

    val WEEKDAYS_SHORT_EN = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val WEEKDAYS_SHORT_BN = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")

    private val TITHI_NAMES_EN = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
        "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
        "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi",
    )

    private val TITHI_NAMES_BN = listOf(
        "প্রতিপদ", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী",
        "ষষ্ঠী", "সপ্তমী", "অষ্টমী", "নবমী", "দশমী",
        "একাদশী", "দ্বাদশী", "ত্রয়োদশী", "চতুর্দশী",
    )

    private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    // Simple cache per Gregorian year for instant scrolling/searching across 1900..2100
    private val yearEventsCache = object : LinkedHashMap<Int, Map<String, List<CalendarEvent>>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, Map<String, List<CalendarEvent>>>?): Boolean =
            size > 12
    }

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())

    fun toBengaliDigits(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') append(BENGALI_DIGITS[ch - '0']) else append(ch)
        }
    }

    fun clampYear(year: Int): Int = year.coerceIn(MIN_YEAR, MAX_YEAR)

    // region Astronomical primitives (UTC Julian Day)

    private fun toJulianDayUtc(year: Int, month: Int, day: Int, hourUtc: Double = 0.5): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)) +
            floor(30.6001 * (m + 1)) +
            day + hourUtc / 24.0 + b - 1524.5
    }

    private fun normalizeDeg(angle: Double): Double {
        var v = angle % 360.0
        if (v < 0.0) v += 360.0
        return v
    }

    private fun degToRad(deg: Double): Double = deg * PI / 180.0

    /** Approximate Lahiri ayanamsa in degrees for Julian Day [jd]. */
    private fun lahiriAyanamsa(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        return 23.85708 + 1.396042 * t + 0.000308 * t * t
    }

    /** True tropical ecliptic longitude of the Sun (degrees 0..360). */
    private fun sunTropicalLongitude(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = normalizeDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = normalizeDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val mRad = degToRad(m)
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
            (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
            0.000289 * sin(3.0 * mRad)
        return normalizeDeg(l0 + c)
    }

    /** Sidereal longitude of the Sun (Lahiri / Nirayana) in degrees 0..360. */
    private fun sunSiderealLongitude(jd: Double): Double =
        normalizeDeg(sunTropicalLongitude(jd) - lahiriAyanamsa(jd))

    /** True tropical ecliptic longitude of the Moon (degrees 0..360), Meeus short series. */
    private fun moonTropicalLongitude(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lPrime = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t)
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t)
        val mPrime = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t)
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t)

        val dR = degToRad(d)
        val mR = degToRad(m)
        val mpR = degToRad(mPrime)
        val fR = degToRad(f)

        val corr = 6.288774 * sin(mpR) +
            1.274027 * sin(2.0 * dR - mpR) +
            0.658314 * sin(2.0 * dR) +
            0.213618 * sin(2.0 * mpR) -
            0.185116 * sin(mR) -
            0.114332 * sin(2.0 * fR) +
            0.058793 * sin(2.0 * dR - 2.0 * mpR) +
            0.057066 * sin(2.0 * dR - mR - mpR) +
            0.053322 * sin(2.0 * dR + mpR) +
            0.045758 * sin(2.0 * dR - mR) -
            0.040923 * sin(mR - mpR) -
            0.034720 * sin(dR) -
            0.030383 * sin(mR + mpR) +
            0.015327 * sin(2.0 * dR - 2.0 * fR)

        return normalizeDeg(lPrime + corr)
    }

    /** Sunrise JD approximation (~06:00 IST = 00:30 UTC). */
    private fun sunriseJd(date: AppDate): Double = toJulianDayUtc(date.year, date.month, date.dayOfMonth, 0.5)

    private fun solarRashiAt(jd: Double): Int = (sunSiderealLongitude(jd) / 30.0).toInt().coerceIn(0, 11)

    private fun tithiIndexAt(jd: Double): Int {
        val diff = normalizeDeg(moonTropicalLongitude(jd) - sunTropicalLongitude(jd))
        return (floor(diff / 12.0).toInt() % 30) + 1
    }

    // endregion

    fun getTithi(date: AppDate): TithiInfo = tithiFromIndex(tithiIndexAt(sunriseJd(date)))

    private fun tithiFromIndex(idx: Int): TithiInfo {
        return when {
            idx == 15 -> TithiInfo(15, "Shukla", "শুক্ল", "Purnima", "পূর্ণিমা")
            idx == 30 -> TithiInfo(30, "Krishna", "কৃষ্ণ", "Amavasya", "অমাবস্যা")
            idx in 1..14 -> TithiInfo(idx, "Shukla", "শুক্ল", TITHI_NAMES_EN[idx - 1], TITHI_NAMES_BN[idx - 1])
            else -> {
                val pos = (idx - 16).coerceIn(0, 13)
                TithiInfo(idx, "Krishna", "কৃষ্ণ", TITHI_NAMES_EN[pos], TITHI_NAMES_BN[pos])
            }
        }
    }

    /** Converts a Gregorian [date] (1900..2100) to its corresponding Bengali solar date. */
    fun toBengaliDate(date: AppDate): BengaliDate {
        val jd = sunriseJd(date)
        val monthIdx = solarRashiAt(jd) // 0=Mesha (Boishakh) .. 11=Meena (Chaitra)

        // Find the first day of this Bengali month by walking backward while rashi matches
        var dayCount = 1
        var probe = date.minusDays(1)
        while (dayCount <= 35 && solarRashiAt(sunriseJd(probe)) == monthIdx) {
            dayCount++
            probe = probe.minusDays(1)
        }

        // Bengali year = Gregorian year - 593 if on/after Pohela Boishakh, else - 594.
        // Pohela Boishakh falls in mid-April; months 0..8 before Jan 1 have year = gYear - 593,
        // months 8..11 (Poush..Chaitra) in Jan..Apr have year = gYear - 594.
        val banglaYear = if (date.month < 4 || (date.month == 4 && monthIdx == 11)) {
            date.year - 594
        } else {
            date.year - 593
        }
        return BengaliDate(year = banglaYear, monthIndex = monthIdx, day = dayCount)
    }

    fun getBengaliYearRangeLabel(englishYear: Int): String {
        val yStart = englishYear - 594
        val yEnd = englishYear - 593
        return "${toBengaliDigits(yStart)}-${toBengaliDigits(yEnd)}"
    }

    fun getBengaliMonthSpanLabel(englishYear: Int, englishMonth: Int): String {
        val first = AppDate.of(englishYear, englishMonth, 1) ?: return ""
        val last = AppDate.of(englishYear, englishMonth, first.lengthOfMonth()) ?: first
        val bFirst = toBengaliDate(first)
        val bLast = toBengaliDate(last)
        return if (bFirst.monthIndex == bLast.monthIndex && bFirst.year == bLast.year) {
            "${bFirst.monthNameBn} ${toBengaliDigits(bFirst.year)}"
        } else if (bFirst.year == bLast.year) {
            "${bFirst.monthNameBn}–${bLast.monthNameBn} ${toBengaliDigits(bFirst.year)}"
        } else {
            "${bFirst.monthNameBn} ${toBengaliDigits(bFirst.year)}–${bLast.monthNameBn} ${toBengaliDigits(bLast.year)}"
        }
    }

    fun getDayDetails(date: AppDate): DayCalendarDetails {
        val events = getEventsForDate(date)
        return DayCalendarDetails(
            englishDate = date,
            bengaliDate = toBengaliDate(date),
            tithi = getTithi(date),
            events = events,
        )
    }

    fun getEventsForDate(date: AppDate): List<CalendarEvent> {
        return getEventsForYear(date.year)[date.toIsoString()].orEmpty()
    }

    fun getEventsForMonth(year: Int, month: Int): List<CalendarEvent> {
        val prefix = String.format(java.util.Locale.US, "%04d-%02d-", year, month)
        return getEventsForYear(year)
            .filterKeys { it.startsWith(prefix) }
            .values
            .flatten()
            .sortedWith(compareBy<CalendarEvent> { it.date }.thenBy { it.type.ordinal })
    }

    fun getEventsForYear(year: Int): Map<String, List<CalendarEvent>> {
        val safeYear = clampYear(year)
        synchronized(yearEventsCache) {
            yearEventsCache[safeYear]?.let { return it }
        }
        val built = computeEventsForYear(safeYear)
        synchronized(yearEventsCache) {
            yearEventsCache[safeYear] = built
        }
        return built
    }

    fun findNextEvent(
        from: AppDate,
        typeFilter: CalendarEventType,
        maxDaysAhead: Int = 400,
    ): CalendarEvent? {
        var cur = from.plusDays(1)
        var checked = 0
        while (checked < maxDaysAhead && cur.year <= MAX_YEAR) {
            val match = getEventsForDate(cur).firstOrNull { it.type == typeFilter }
            if (match != null) return match
            cur = cur.plusDays(1)
            checked++
        }
        return null
    }

    fun searchEventsInYear(year: Int, query: String): List<CalendarEvent> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        return getEventsForYear(year)
            .values
            .flatten()
            .filter {
                it.titleEn.lowercase().contains(q) ||
                    it.titleBn.contains(q) ||
                    it.type.labelEn.lowercase().contains(q) ||
                    it.type.labelBn.contains(q) ||
                    it.date.toIsoString().contains(q)
            }
            .sortedWith(compareBy<CalendarEvent> { it.date }.thenBy { it.type.ordinal })
    }

    private fun computeEventsForYear(year: Int): Map<String, List<CalendarEvent>> {
        val map = linkedMapOf<String, MutableList<CalendarEvent>>()
        fun add(ev: CalendarEvent) {
            map.getOrPut(ev.date.toIsoString()) { mutableListOf() }.add(ev)
        }

        // 1. Fixed National & Government Holidays + Observances (all years 1900..2100)
        val fixedEvents = listOf(
            Triple(1, 1, Triple("New Year's Day", "ইংরেজি নববর্ষ", CalendarEventType.OBSERVANCE)),
            Triple(1, 12, Triple("Swami Vivekananda Jayanti", "স্বামী বিবেকানন্দ জয়ন্তী", CalendarEventType.GOVT_HOLIDAY)),
            Triple(1, 23, Triple("Netaji Subhas Chandra Bose Jayanti", "নেতাজি সুভাষচন্দ্র বসু জয়ন্তী", CalendarEventType.GOVT_HOLIDAY)),
            Triple(1, 26, Triple("Republic Day", "প্রজাতন্ত্র দিবস", CalendarEventType.GOVT_HOLIDAY)),
            Triple(2, 21, Triple("International Mother Language Day", "আন্তর্জাতিক মাতৃভাষা দিবস", CalendarEventType.OBSERVANCE)),
            Triple(3, 8, Triple("International Women's Day", "আন্তর্জাতিক নারী দিবস", CalendarEventType.OBSERVANCE)),
            Triple(4, 14, Triple("Ambedkar Jayanti", "আম্বেদকর জয়ন্তী", CalendarEventType.GOVT_HOLIDAY)),
            Triple(5, 1, Triple("May Day (Labour Day)", "মে দিবস", CalendarEventType.GOVT_HOLIDAY)),
            Triple(8, 15, Triple("Independence Day", "স্বাধীনতা দিবস", CalendarEventType.GOVT_HOLIDAY)),
            Triple(9, 5, Triple("Teachers' Day", "শিক্ষক দিবস", CalendarEventType.OBSERVANCE)),
            Triple(10, 2, Triple("Gandhi Jayanti", "গান্ধী জয়ন্তী", CalendarEventType.GOVT_HOLIDAY)),
            Triple(11, 14, Triple("Children's Day", "শিশু দিবস", CalendarEventType.OBSERVANCE)),
            Triple(12, 25, Triple("Christmas Day", "বড়দিন", CalendarEventType.GOVT_HOLIDAY)),
        )
        for ((m, d, info) in fixedEvents) {
            AppDate.of(year, m, d)?.let { dt ->
                add(CalendarEvent(dt, info.first, info.second, info.third))
            }
        }

        // 2. Gregorian Easter & Good Friday (exact Meeus/Jones/Butcher algorithm)
        val easter = computeGregorianEaster(year)
        if (easter != null) {
            add(CalendarEvent(easter.minusDays(2), "Good Friday", "গুড ফ্রাইডে", CalendarEventType.GOVT_HOLIDAY))
            add(CalendarEvent(easter, "Easter Sunday", "ইস্টার সানডে", CalendarEventType.FESTIVAL))
        }

        // 3. Walk all days in the year for Bengali Solar dates, Sankranti, Amavasya, Purnima, Ekadashi & Tithi festivals
        val start = AppDate.of(year, 1, 1) ?: return map
        val totalDays = if (isLeapYear(year)) 366 else 365
        var prevTithi = tithiIndexAt(sunriseJd(start.minusDays(1)))

        val seenLunarKeys = mutableSetOf<String>()
        for (offset in 0 until totalDays) {
            val d = start.plusDays(offset)
            val jd = sunriseJd(d)
            val bDate = toBengaliDate(d)
            val curTithi = tithiIndexAt(jd)
            val curRashi = bDate.monthIndex
            val nextRashi = solarRashiAt(jd + 1.0)

            // Bengali fixed calendar events
            if (bDate.monthIndex == 0 && bDate.day == 1) {
                add(CalendarEvent(d, "Pohela Boishakh (Bengali New Year)", "পহেলা বৈশাখ (শুভ নববর্ষ)", CalendarEventType.GOVT_HOLIDAY))
            }
            if (bDate.monthIndex == 0 && bDate.day == 25) {
                add(CalendarEvent(d, "Rabindra Jayanti", "রবীন্দ্র জয়ন্তী", CalendarEventType.GOVT_HOLIDAY))
            }
            if (bDate.monthIndex == 1 && bDate.day == 11) {
                add(CalendarEvent(d, "Nazrul Jayanti", "নজরুল জয়ন্তী", CalendarEventType.OBSERVANCE))
            }

            // Sankranti (last day of Bengali month)
            if (nextRashi != curRashi) {
                when (curRashi) {
                    8 -> add(CalendarEvent(d, "Makar / Poush Sankranti", "মকর / পৌষ সংক্রান্তি", CalendarEventType.FESTIVAL))
                    11 -> add(CalendarEvent(d, "Chaitra Sankranti / Charak", "চৈত্র সংক্রান্তি / চড়ক পূজা", CalendarEventType.FESTIVAL))
                    4 -> add(CalendarEvent(d, "Vishwakarma Puja", "বিশ্বকর্মা পূজা", CalendarEventType.FESTIVAL))
                    else -> add(CalendarEvent(d, "${MONTH_NAMES_EN[curRashi]} Sankranti", "${MONTH_NAMES_BN[curRashi]} সংক্রান্তি", CalendarEventType.OBSERVANCE))
                }
            }

            // Purnima & Amavasya detection (also catches skipped/short tithi crossing between sunrises)
            val isPurnimaDay = curTithi == 15 || (prevTithi < 15 && curTithi > 15)
            val isAmavasyaDay = curTithi == 30 || (prevTithi in 20..29 && curTithi in 1..4)

            if (isPurnimaDay) {
                val pKey = "P-${bDate.monthIndex}-${d.month}"
                if (seenLunarKeys.add(pKey)) {
                    add(CalendarEvent(d, "Purnima", "পূর্ণিমা", CalendarEventType.PURNIMA, "Full Moon (${MONTH_NAMES_EN[bDate.monthIndex]})"))
                    when (bDate.monthIndex) {
                        10 -> add(CalendarEvent(d, "Dol Yatra / Holi", "দোলযাত্রা / হোলি", CalendarEventType.GOVT_HOLIDAY))
                        0 -> add(CalendarEvent(d, "Buddha Purnima", "বুদ্ধ পূর্ণিমা", CalendarEventType.GOVT_HOLIDAY))
                        3 -> add(CalendarEvent(d, "Raksha Bandhan (Jhulan Purnima)", "রাখি বন্ধন / ঝুলন পূর্ণিমা", CalendarEventType.FESTIVAL))
                        5 -> add(CalendarEvent(d, "Kojagari Lakshmi Puja", "কোজাগরী লক্ষ্মীপূজা", CalendarEventType.GOVT_HOLIDAY))
                        6 -> add(CalendarEvent(d, "Raas Purnima / Guru Nanak Jayanti", "রাস পূর্ণিমা / গুরু নানক জয়ন্তী", CalendarEventType.GOVT_HOLIDAY))
                        9 -> add(CalendarEvent(d, "Maghi Purnima", "মাঘী পূর্ণিমা", CalendarEventType.FESTIVAL))
                        8 -> add(CalendarEvent(d, "Poush Purnima", "পৌষ পূর্ণিমা", CalendarEventType.OBSERVANCE))
                    }
                }
            }

            if (isAmavasyaDay) {
                val aKey = "A-${bDate.monthIndex}-${d.month}"
                if (seenLunarKeys.add(aKey)) {
                    add(CalendarEvent(d, "Amavasya", "অমাবস্যা", CalendarEventType.AMAVASYA, "New Moon (${MONTH_NAMES_EN[bDate.monthIndex]})"))
                    when (bDate.monthIndex) {
                        4 -> add(CalendarEvent(d, "Koushiki Amavasya", "কৌশিকী অমাবস্যা", CalendarEventType.FESTIVAL))
                        5 -> add(CalendarEvent(d, "Mahalaya", "মহালয়া", CalendarEventType.GOVT_HOLIDAY))
                        6 -> add(CalendarEvent(d, "Kali Puja / Diwali", "কালীপূজা / দীপাবলি", CalendarEventType.GOVT_HOLIDAY))
                        9 -> add(CalendarEvent(d, "Mauni / Ratanti Amavasya", "রটন্তী / মৌনী অমাবস্যা", CalendarEventType.OBSERVANCE))
                    }
                }
            }

            // Ekadashi
            if (curTithi == 11 || curTithi == 26) {
                val pakshaBn = if (curTithi == 11) "শুক্ল একাদশী" else "কৃষ্ণ একাদশী"
                val pakshaEn = if (curTithi == 11) "Shukla Ekadashi" else "Krishna Ekadashi"
                add(CalendarEvent(d, pakshaEn, pakshaBn, CalendarEventType.OBSERVANCE))
            }

            // Major Bengali/Indian Tithi Festivals
            fun matchTithi(target: Int): Boolean = curTithi == target && prevTithi != target
            if (bDate.monthIndex == 9 && matchTithi(5)) {
                add(CalendarEvent(d, "Saraswati Puja (Vasant Panchami)", "সরস্বতী পূজা (বসন্ত পঞ্চমী)", CalendarEventType.GOVT_HOLIDAY))
            }
            if (bDate.monthIndex == 10 && matchTithi(29)) {
                add(CalendarEvent(d, "Maha Shivaratri", "মহাশিবরাত্রি", CalendarEventType.GOVT_HOLIDAY))
            }
            if (bDate.monthIndex == 2 && matchTithi(2)) {
                add(CalendarEvent(d, "Rath Yatra", "রথযাত্রা", CalendarEventType.FESTIVAL))
            }
            if (bDate.monthIndex == 4 && matchTithi(23)) {
                add(CalendarEvent(d, "Janmashtami", "জন্মাষ্টমী", CalendarEventType.GOVT_HOLIDAY))
            }
            if (bDate.monthIndex == 5) {
                when {
                    matchTithi(6) -> add(CalendarEvent(d, "Durga Puja — Sasthi", "দুর্গাপূজা — মহাষষ্ঠী", CalendarEventType.FESTIVAL))
                    matchTithi(7) -> add(CalendarEvent(d, "Durga Puja — Saptami", "দুর্গাপূজা — মহাসপ্তমী", CalendarEventType.GOVT_HOLIDAY))
                    matchTithi(8) -> add(CalendarEvent(d, "Durga Puja — Ashtami", "দুর্গাপূজা — মহাষ্টমী", CalendarEventType.GOVT_HOLIDAY))
                    matchTithi(9) -> add(CalendarEvent(d, "Durga Puja — Nabami", "দুর্গাপূজা — মহানবমী", CalendarEventType.GOVT_HOLIDAY))
                    matchTithi(10) -> add(CalendarEvent(d, "Bijoya Dashami / Dussehra", "বিজয়া দশমী", CalendarEventType.GOVT_HOLIDAY))
                }
            }
            if (bDate.monthIndex == 6) {
                when {
                    matchTithi(2) -> add(CalendarEvent(d, "Bhai Phonta", "ভাইফোঁটা", CalendarEventType.GOVT_HOLIDAY))
                    matchTithi(6) -> add(CalendarEvent(d, "Chhath Puja", "ছট পূজা", CalendarEventType.GOVT_HOLIDAY))
                    matchTithi(9) -> add(CalendarEvent(d, "Jagaddhatri Puja", "জগদ্ধাত্রী পূজা", CalendarEventType.FESTIVAL))
                }
            }
            // Also guard against Chaitra/Shukla Ram Navami
            if (bDate.monthIndex == 11 && matchTithi(9)) {
                add(CalendarEvent(d, "Ram Navami", "রাম নবমী", CalendarEventType.FESTIVAL))
            }

            // Tabular Islamic Holidays (approximate ±1 day depending on moon sighting)
            val (_, hMonth, hDay) = gregorianToTabularHijri(d)
            when {
                hMonth == 1 && hDay == 10 -> add(CalendarEvent(d, "Muharram (approx.)", "মহরম (সম্ভাব্য)", CalendarEventType.GOVT_HOLIDAY, "Subject to moon sighting"))
                hMonth == 3 && hDay == 12 -> add(CalendarEvent(d, "Eid-e-Milad-un-Nabi (approx.)", "মিলাদ-উন-নবী (সম্ভাব্য)", CalendarEventType.GOVT_HOLIDAY, "Subject to moon sighting"))
                hMonth == 8 && hDay == 15 -> add(CalendarEvent(d, "Shab-e-Barat (approx.)", "শব-ই-বরাত (সম্ভাব্য)", CalendarEventType.OBSERVANCE, "Subject to moon sighting"))
                hMonth == 10 && hDay == 1 -> add(CalendarEvent(d, "Eid-ul-Fitr (approx.)", "ঈদ-উল-ফিতর (সম্ভাব্য)", CalendarEventType.GOVT_HOLIDAY, "Subject to moon sighting"))
                hMonth == 12 && hDay == 10 -> add(CalendarEvent(d, "Eid-ul-Adha / Bakrid (approx.)", "ঈদ-উল-আযহা / বকরি ঈদ (সম্ভাব্য)", CalendarEventType.GOVT_HOLIDAY, "Subject to moon sighting"))
            }

            prevTithi = curTithi
        }

        // Remove unused reference warning cleanly if needed
        return map
    }

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun computeGregorianEaster(year: Int): AppDate? {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return AppDate.of(year, month, day)
    }

    /** Kuwaiti/tabular civil Hijri conversion for approximate Islamic holiday dates (1900..2100). */
    private fun gregorianToTabularHijri(date: AppDate): Triple<Int, Int, Int> {
        val jd = floor(toJulianDayUtc(date.year, date.month, date.dayOfMonth, 12.0) + 0.5).toLong()
        var l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) +
            (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) -
            (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l) / 709L).toInt()
        val hDay = (l - (709L * hMonth) / 24L).toInt()
        val hYear = (30L * n + j - 30L).toInt()
        return Triple(hYear, hMonth, hDay)
    }
}
