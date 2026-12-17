package com.example.domain.engine

import com.example.domain.model.LunarDayBounds
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Computes Moonrise and Moonset timestamps for any geographic coordinate using
 * Meeus lunar ecliptic coordinates (longitude + latitude), equatorial conversion,
 * and local sidereal time horizon crossing root-finding.
 */
object LunarRiseCalculator {

    // Standard Moonrise/Moonset geometric altitude (+0.125 deg accounts for ~57' parallax - 34' refraction - 15' semidiameter)
    private const val MOON_HORIZON_ALT_DEG = 0.125
    private const val STEP_MILLIS = 20L * 60_000L // 20 minutes

    fun getActiveLunarDayBounds(
        epochMillis: Long,
        latitude: Double,
        longitude: Double
    ): LunarDayBounds {
        val moonrise = findMoonriseBeforeOrAt(epochMillis, latitude, longitude)
        val nextMoonrise = findMoonriseAfter(moonrise + 2L * 3600_000L, latitude, longitude)
        val moonset = findMoonsetBetween(moonrise, nextMoonrise, latitude, longitude)
        return LunarDayBounds(
            moonriseMillis = moonrise,
            moonsetMillis = moonset,
            nextMoonriseMillis = nextMoonrise
        )
    }

    fun findFirstMoonriseOnOrAfter(
        startMillis: Long,
        latitude: Double,
        longitude: Double
    ): Long {
        return findMoonriseAfter(startMillis, latitude, longitude)
    }

    private fun findMoonriseBeforeOrAt(
        anchorMillis: Long,
        latitude: Double,
        longitude: Double
    ): Long {
        val maxSteps = 120 // 40 hours back
        var tCurr = anchorMillis
        var altCurr = moonAltitudeDegrees(tCurr, latitude, longitude) - MOON_HORIZON_ALT_DEG

        for (i in 1..maxSteps) {
            val tPrev = anchorMillis - i * STEP_MILLIS
            val altPrev = moonAltitudeDegrees(tPrev, latitude, longitude) - MOON_HORIZON_ALT_DEG
            // Rising crossing going forward in time: altPrev < 0 && altCurr >= 0
            if (altPrev < 0.0 && altCurr >= 0.0) {
                return bisectCrossing(tPrev, tCurr, latitude, longitude, rising = true)
            }
            tCurr = tPrev
            altCurr = altPrev
        }
        return anchorMillis - 12L * 3600_000L
    }

    private fun findMoonriseAfter(
        startMillis: Long,
        latitude: Double,
        longitude: Double
    ): Long {
        val maxSteps = 120 // 40 hours forward
        var tPrev = startMillis
        var altPrev = moonAltitudeDegrees(tPrev, latitude, longitude) - MOON_HORIZON_ALT_DEG

        for (i in 1..maxSteps) {
            val tCurr = startMillis + i * STEP_MILLIS
            val altCurr = moonAltitudeDegrees(tCurr, latitude, longitude) - MOON_HORIZON_ALT_DEG
            if (altPrev < 0.0 && altCurr >= 0.0) {
                return bisectCrossing(tPrev, tCurr, latitude, longitude, rising = true)
            }
            tPrev = tCurr
            altPrev = altCurr
        }
        return startMillis + 24L * 3600_000L + 50L * 60_000L
    }

    private fun findMoonsetBetween(
        startMillis: Long,
        endMillis: Long,
        latitude: Double,
        longitude: Double
    ): Long? {
        var tPrev = startMillis
        var altPrev = moonAltitudeDegrees(tPrev, latitude, longitude) - MOON_HORIZON_ALT_DEG
        var t = startMillis + STEP_MILLIS
        while (t <= endMillis) {
            val altCurr = moonAltitudeDegrees(t, latitude, longitude) - MOON_HORIZON_ALT_DEG
            if (altPrev >= 0.0 && altCurr < 0.0) {
                return bisectCrossing(tPrev, t, latitude, longitude, rising = false)
            }
            tPrev = t
            altPrev = altCurr
            t += STEP_MILLIS
        }
        return null
    }

    private fun bisectCrossing(
        loInit: Long,
        hiInit: Long,
        latitude: Double,
        longitude: Double,
        rising: Boolean
    ): Long {
        var lo = loInit
        var hi = hiInit
        repeat(16) {
            val mid = (lo + hi) / 2L
            val fMid = moonAltitudeDegrees(mid, latitude, longitude) - MOON_HORIZON_ALT_DEG
            if (rising) {
                if (fMid < 0.0) lo = mid else hi = mid
            } else {
                if (fMid >= 0.0) lo = mid else hi = mid
            }
        }
        return (lo + hi) / 2L
    }

    fun moonAltitudeDegrees(epochMillis: Long, latitude: Double, longitude: Double): Double {
        val jd = (epochMillis / 86_400_000.0) + 2440587.5
        val jde = jd + (69.184 / 86400.0)
        val t = (jde - 2451545.0) / 36525.0

        val lPrime = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t)
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t)
        val mPrime = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t)
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t)

        val dR = Math.toRadians(d)
        val mR = Math.toRadians(m)
        val mpR = Math.toRadians(mPrime)
        val fR = Math.toRadians(f)
        val e = 1.0 - 0.002516 * t

        val sigmaL = 6.288774 * sin(mpR) +
            1.274027 * sin(2 * dR - mpR) +
            0.658314 * sin(2 * dR) +
            0.213618 * sin(2 * mpR) -
            0.185116 * e * sin(mR) -
            0.114332 * sin(2 * fR) +
            0.058793 * sin(2 * dR - 2 * mpR) +
            0.057066 * e * sin(2 * dR - mR - mpR) +
            0.053322 * sin(2 * dR + mpR) +
            0.045758 * e * sin(2 * dR - mR)

        val sigmaB = 5.128122 * sin(fR) +
            0.280602 * sin(mpR + fR) +
            0.277693 * sin(mpR - fR) +
            0.173237 * sin(2 * dR - fR) +
            0.055413 * sin(2 * dR - mpR + fR) +
            0.046271 * sin(2 * dR - mpR - fR)

        val lambdaRad = Math.toRadians(normalizeDeg(lPrime + sigmaL))
        val betaRad = Math.toRadians(sigmaB)
        val epsRad = Math.toRadians(23.439291 - 0.013004 * t)

        // Ecliptic to Equatorial (RA alpha, Declination delta)
        val sinDecl = (sin(betaRad) * cos(epsRad) + cos(betaRad) * sin(epsRad) * sin(lambdaRad))
            .coerceIn(-1.0, 1.0)
        val declRad = asin(sinDecl)

        val y = sin(lambdaRad) * cos(epsRad) - tan(betaRad) * sin(epsRad)
        val x = cos(lambdaRad)
        val raDeg = normalizeDeg(Math.toDegrees(atan2(y, x)))

        // Greenwich Mean Sidereal Time -> Local Sidereal Time
        val tUt = (jd - 2451545.0) / 36525.0
        val gmstDeg = normalizeDeg(
            280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * tUt * tUt
        )
        val lstDeg = normalizeDeg(gmstDeg + longitude)
        val hourAngleRad = Math.toRadians(normalizeDeg(lstDeg - raDeg))

        val latRad = Math.toRadians(latitude.coerceIn(-89.5, 89.5))
        val sinAlt = (sin(latRad) * sin(declRad) + cos(latRad) * cos(declRad) * cos(hourAngleRad))
            .coerceIn(-1.0, 1.0)
        return Math.toDegrees(asin(sinAlt))
    }

    private fun normalizeDeg(deg: Double): Double {
        val m = deg % 360.0
        return if (m < 0.0) m + 360.0 else m
    }
}
