package com.example.domain.engine

import com.example.domain.model.HijriDate
import com.example.domain.model.MovementWindow
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

object HijriCalendarEngine {

    private val MONTH_ARABIC = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val MONTH_ENGLISH = listOf(
        "Al-Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    data class SimpleYmd(val year: Int, val monthOneBased: Int, val day: Int)

    /**
     * Kuwaiti / Standard Tabular Islamic calendar conversion from Gregorian date.
     */
    fun gregorianToHijri(gYear: Int, gMonthOneBased: Int, gDay: Int): Triple<Int, Int, Int> {
        var jd = gregorianToJdInt(gYear, gMonthOneBased, gDay)
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt()) * (floor((50 * l2) / 17719.0).toInt()) +
            (floor(l2 / 5670.0).toInt()) * (floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l3) / 709.0).toInt()
        val hDay = l3 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30
        return Triple(hYear, hMonth, hDay)
    }

    fun hijriToGregorian(hYear: Int, hMonth: Int, hDay: Int): SimpleYmd {
        val jd = floor((11 * hYear + 3) / 30.0).toInt() +
            354 * hYear + 30 * hMonth -
            floor((hMonth - 1) / 2.0).toInt() +
            hDay + 1948440 - 385
        return jdIntToGregorian(jd)
    }

    fun getHijriState(
        epochMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): HijriDate {
        val solarBounds = SolarCalculator.getActiveSolarDayBounds(
            epochMillis = epochMillis,
            latitude = latitude,
            longitude = longitude,
            timeZone = timeZone
        )
        // Use the local calendar date of the active solar day's Sunrise
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = solarBounds.sunriseMillis }
        val (hYearRaw, hMonthRaw, hDayRaw) = gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )

        var activeHYear = hYearRaw
        var startMuharramSunrise = muharram1SunriseMillis(activeHYear, latitude, longitude, timeZone)
        if (epochMillis < startMuharramSunrise) {
            activeHYear -= 1
            startMuharramSunrise = muharram1SunriseMillis(activeHYear, latitude, longitude, timeZone)
        }
        val nextMuharramSunrise = muharram1SunriseMillis(activeHYear + 1, latitude, longitude, timeZone)

        var activeMoonHYear = hYearRaw
        var startMuharramMoonrise = muharram1MoonriseMillis(activeMoonHYear, latitude, longitude, timeZone)
        if (epochMillis < startMuharramMoonrise) {
            activeMoonHYear -= 1
            startMuharramMoonrise = muharram1MoonriseMillis(activeMoonHYear, latitude, longitude, timeZone)
        }
        val nextMuharramMoonrise = muharram1MoonriseMillis(activeMoonHYear + 1, latitude, longitude, timeZone)

        return HijriDate(
            year = hYearRaw,
            month = hMonthRaw.coerceIn(1, 12),
            day = hDayRaw.coerceIn(1, 30),
            monthNameArabic = MONTH_ARABIC[(hMonthRaw - 1).coerceIn(0, 11)],
            monthNameEnglish = MONTH_ENGLISH[(hMonthRaw - 1).coerceIn(0, 11)],
            muharram1SunriseMillis = startMuharramSunrise,
            nextMuharram1SunriseMillis = nextMuharramSunrise,
            muharram1MoonriseMillis = startMuharramMoonrise,
            nextMuharram1MoonriseMillis = nextMuharramMoonrise
        )
    }

    private fun muharram1SunriseMillis(
        hYear: Int,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): Long {
        val g = hijriToGregorian(hYear, 1, 1)
        return SolarCalculator.computeSunriseSunsetForLocalDate(
            year = g.year,
            monthZeroBased = g.monthOneBased - 1,
            dayOfMonth = g.day,
            latitude = latitude,
            longitude = longitude,
            timeZone = timeZone
        ).sunriseMillis
    }

    private fun muharram1MoonriseMillis(
        hYear: Int,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): Long {
        val g = hijriToGregorian(hYear, 1, 1)
        val localMidnight = Calendar.getInstance(timeZone).apply {
            clear()
            set(g.year, g.monthOneBased - 1, g.day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return LunarRiseCalculator.findFirstMoonriseOnOrAfter(
            startMillis = localMidnight,
            latitude = latitude,
            longitude = longitude
        )
    }

    fun getYearlyRangeForAnchor(
        epochMillis: Long,
        anchor: com.example.domain.model.ReadingAnchor,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): Pair<Long, Long> {
        val solarBounds = SolarCalculator.getActiveSolarDayBounds(epochMillis, latitude, longitude, timeZone)
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = solarBounds.sunriseMillis }
        val (hYearRaw, _, _) = gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )

        var activeHYear = hYearRaw
        var startMillis = muharram1AnchorMillis(activeHYear, anchor, latitude, longitude, timeZone)
        if (epochMillis < startMillis) {
            activeHYear -= 1
            startMillis = muharram1AnchorMillis(activeHYear, anchor, latitude, longitude, timeZone)
        }
        var endMillis = muharram1AnchorMillis(activeHYear + 1, anchor, latitude, longitude, timeZone)
        if (epochMillis >= endMillis) {
            activeHYear += 1
            startMillis = endMillis
            endMillis = muharram1AnchorMillis(activeHYear + 1, anchor, latitude, longitude, timeZone)
        }
        return startMillis to endMillis
    }

    private fun muharram1AnchorMillis(
        hYear: Int,
        anchor: com.example.domain.model.ReadingAnchor,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): Long {
        val g = hijriToGregorian(hYear, 1, 1)
        return PlanetaryRiseCalculator.findFirstRiseOnOrAfter(
            anchor = anchor,
            localYear = g.year,
            localMonthZeroBased = g.monthOneBased - 1,
            localDay = g.day,
            latitude = latitude,
            longitude = longitude,
            timeZone = timeZone
        )
    }

    /**
     * Computes the active item [1..totalCount] and all items' start/end windows across [periodStartMillis, periodEndMillis].
     */
    fun computeCurrentMovement(
        epochMillis: Long,
        periodStartMillis: Long,
        periodEndMillis: Long,
        totalCount: Int
    ): MovementWindow {
        val totalDuration = (periodEndMillis - periodStartMillis).coerceAtLeast(totalCount.toLong())
        val elapsed = (epochMillis - periodStartMillis).coerceIn(0L, totalDuration - 1L)
        val rawIndex = ((elapsed.toDouble() / totalDuration.toDouble()) * totalCount).toInt()
            .coerceIn(0, totalCount - 1)
        return buildWindow(rawIndex, epochMillis, periodStartMillis, periodEndMillis, totalCount)
    }

    fun computeAllWindows(
        epochMillis: Long,
        periodStartMillis: Long,
        periodEndMillis: Long,
        totalCount: Int
    ): List<MovementWindow> {
        return (0 until totalCount).map { idx ->
            buildWindow(idx, epochMillis, periodStartMillis, periodEndMillis, totalCount)
        }
    }

    private fun buildWindow(
        zeroBasedIndex: Int,
        epochMillis: Long,
        periodStartMillis: Long,
        periodEndMillis: Long,
        totalCount: Int
    ): MovementWindow {
        val totalDuration = (periodEndMillis - periodStartMillis).coerceAtLeast(totalCount.toLong())
        val start = periodStartMillis + ((totalDuration.toDouble() * zeroBasedIndex) / totalCount).toLong()
        val end = periodStartMillis + ((totalDuration.toDouble() * (zeroBasedIndex + 1)) / totalCount).toLong()
        val span = (end - start).coerceAtLeast(1L)
        val remaining = (end - epochMillis).coerceAtLeast(0L)
        val progress = ((epochMillis - start).toDouble() / span.toDouble()).toFloat().coerceIn(0f, 1f)
        return MovementWindow(
            number = zeroBasedIndex + 1,
            startMillis = start,
            endMillis = end,
            remainingMillis = remaining,
            progressFraction = progress
        )
    }

    private fun gregorianToJdInt(year: Int, month: Int, day: Int): Int {
        return if (year > 1582 || (year == 1582 && month > 10) || (year == 1582 && month == 10 && day > 14)) {
            ((1461 * (year + 4800 + (month - 14) / 12)) / 4) +
                ((367 * (month - 2 - 12 * ((month - 14) / 12))) / 12) -
                ((3 * ((year + 4900 + (month - 14) / 12) / 100)) / 4) +
                day - 32075
        } else {
            367 * year - (7 * (year + 5001 + (month - 9) / 7)) / 4 + (275 * month) / 9 + day + 1729777
        }
    }

    private fun jdIntToGregorian(jd: Int): SimpleYmd {
        var l = jd + 68569
        val n = (4 * l) / 146097
        l -= (146097 * n + 3) / 4
        val i = (4000 * (l + 1)) / 1461001
        l = l - (1461 * i) / 4 + 31
        val j = (80 * l) / 2447
        val day = l - (2447 * j) / 80
        l = j / 11
        val month = j + 2 - 12 * l
        val year = 100 * (n - 49) + i + l
        return SimpleYmd(year, month, day)
    }
}
