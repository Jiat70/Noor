package com.example.domain.engine

import com.example.domain.model.SolarDayBounds
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object SolarCalculator {

    private const val ZENITH_DEGREES = 90.833

    data class DaySunTimes(
        val sunriseMillis: Long,
        val sunsetMillis: Long,
        val dayOfWeek: Int
    )

    fun computeSunriseSunsetForLocalDate(
        year: Int,
        monthZeroBased: Int, // 0..11
        dayOfMonth: Int,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): DaySunTimes {
        val localMidnight = Calendar.getInstance(timeZone).apply {
            clear()
            set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayOfWeek = localMidnight.get(Calendar.DAY_OF_WEEK)

        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val utcMidnightMillis = utcCal.timeInMillis

        val jdNoon = gregorianToJulianDay(year, monthZeroBased + 1, dayOfMonth) + 0.5
        val t = (jdNoon - 2451545.0) / 36525.0

        val l0 = normalizeDeg(280.46646 + t * (36000.76983 + t * 0.0003032))
        val m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)

        val mRad = Math.toRadians(m)
        val c = sin(mRad) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sin(2.0 * mRad) * (0.019993 - 0.000101 * t) +
            sin(3.0 * mRad) * 0.000289

        val trueLong = l0 + c
        val omega = 125.04 - 1934.136 * t
        val lambda = trueLong - 0.00569 - 0.00478 * sin(Math.toRadians(omega))

        val obliq0 = 23.0 + (26.0 + ((21.448 - t * (46.8150 + t * (0.00059 - t * 0.001813))) / 60.0)) / 60.0
        val obliqCorr = obliq0 + 0.00256 * cos(Math.toRadians(omega))

        val sinDecl = sin(Math.toRadians(obliqCorr)) * sin(Math.toRadians(lambda))
        val declRad = asin(sinDecl.coerceIn(-1.0, 1.0))

        val y = tan(Math.toRadians(obliqCorr / 2.0)).let { it * it }
        val l0Rad = Math.toRadians(l0)
        val eqTimeMin = 4.0 * Math.toDegrees(
            y * sin(2.0 * l0Rad) -
                2.0 * e * sin(mRad) +
                4.0 * e * y * sin(mRad) * cos(2.0 * l0Rad) -
                0.5 * y * y * sin(4.0 * l0Rad) -
                1.25 * e * e * sin(2.0 * mRad)
        )

        val latRad = Math.toRadians(latitude.coerceIn(-89.5, 89.5))
        val cosHa = (cos(Math.toRadians(ZENITH_DEGREES)) / (cos(latRad) * cos(declRad))) -
            (tan(latRad) * tan(declRad))

        val (sunriseUtcMin, sunsetUtcMin) = if (cosHa > 1.0 || cosHa < -1.0) {
            // Polar edge fallback: 06:00 and 18:00 local solar time
            val offsetMin = timeZone.getOffset(localMidnight.timeInMillis) / 60000.0
            (360.0 - offsetMin) to (1080.0 - offsetMin)
        } else {
            val haDeg = Math.toDegrees(acos(cosHa))
            val sr = 720.0 - 4.0 * (longitude + haDeg) - eqTimeMin
            val ss = 720.0 - 4.0 * (longitude - haDeg) - eqTimeMin
            sr to ss
        }

        val sunriseMillis = utcMidnightMillis + (sunriseUtcMin * 60_000.0).toLong()
        val sunsetMillis = utcMidnightMillis + (sunsetUtcMin * 60_000.0).toLong()

        return DaySunTimes(
            sunriseMillis = sunriseMillis,
            sunsetMillis = sunsetMillis,
            dayOfWeek = dayOfWeek
        )
    }

    /**
     * Returns the active solar day (Sunrise -> Next Sunrise) containing [epochMillis].
     * Because Islamic & planetary days and daily readings begin at Sunrise, times after
     * midnight and before today's Sunrise belong to yesterday's solar day.
     */
    fun getActiveSolarDayBounds(
        epochMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): SolarDayBounds {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        val todaySun = computeSunriseSunsetForLocalDate(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            timeZone = timeZone
        )

        return if (epochMillis >= todaySun.sunriseMillis) {
            val tomorrow = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tomorrowSun = computeSunriseSunsetForLocalDate(
                year = tomorrow.get(Calendar.YEAR),
                monthZeroBased = tomorrow.get(Calendar.MONTH),
                dayOfMonth = tomorrow.get(Calendar.DAY_OF_MONTH),
                latitude = latitude,
                longitude = longitude,
                timeZone = timeZone
            )
            SolarDayBounds(
                sunriseMillis = todaySun.sunriseMillis,
                sunsetMillis = todaySun.sunsetMillis,
                nextSunriseMillis = tomorrowSun.sunriseMillis,
                planetaryDayOfWeek = todaySun.dayOfWeek
            )
        } else {
            val yesterday = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
            val yesterdaySun = computeSunriseSunsetForLocalDate(
                year = yesterday.get(Calendar.YEAR),
                monthZeroBased = yesterday.get(Calendar.MONTH),
                dayOfMonth = yesterday.get(Calendar.DAY_OF_MONTH),
                latitude = latitude,
                longitude = longitude,
                timeZone = timeZone
            )
            SolarDayBounds(
                sunriseMillis = yesterdaySun.sunriseMillis,
                sunsetMillis = yesterdaySun.sunsetMillis,
                nextSunriseMillis = todaySun.sunriseMillis,
                planetaryDayOfWeek = yesterdaySun.dayOfWeek
            )
        }
    }

    fun gregorianToJulianDay(year: Int, monthOneBased: Int, day: Int): Double {
        var y = year
        var m = monthOneBased
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun normalizeDeg(deg: Double): Double {
        val mod = deg % 360.0
        return if (mod < 0) mod + 360.0 else mod
    }
}
