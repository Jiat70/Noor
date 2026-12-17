package com.example.domain.engine

import com.example.domain.model.Planet
import com.example.domain.model.ReadingAnchor
import com.example.domain.model.RiseBounds
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Computes astronomical Rise and Set timestamps for Jupiter, Venus, Mercury, Mars, Saturn,
 * Uranus, Neptune, and Pluto using NASA JPL J2000.0 Keplerian orbital elements and horizon-crossing
 * root-finding, and unifies all 11 ReadingAnchor calculations including 12am rise.
 */
object PlanetaryRiseCalculator {

    private const val PLANET_HORIZON_ALT_DEG = -0.5667 // Standard 34' atmospheric refraction
    private const val STEP_MILLIS = 20L * 60_000L

    private data class KeplerElements(
        val a0: Double, val aDot: Double,
        val e0: Double, val eDot: Double,
        val i0: Double, val iDot: Double,
        val l0: Double, val lDot: Double,
        val wBar0: Double, val wBarDot: Double,
        val node0: Double, val nodeDot: Double,
        val bTerm: Double = 0.0,
        val cTerm: Double = 0.0,
        val sTerm: Double = 0.0,
        val fTerm: Double = 0.0
    )

    private val EARTH_ELEMENTS = KeplerElements(
        a0 = 1.00000261, aDot = 0.00000562,
        e0 = 0.01671123, eDot = -0.00004392,
        i0 = -0.00001531, iDot = -0.01294668,
        l0 = 100.46457166, lDot = 35999.37244981,
        wBar0 = 102.93768193, wBarDot = 0.32327364,
        node0 = 0.0, nodeDot = 0.0
    )

    private val PLANET_ELEMENTS: Map<Planet, KeplerElements> = mapOf(
        Planet.MERCURY to KeplerElements(
            0.38709927, 0.00000037,
            0.20563593, 0.00001906,
            7.00497902, -0.00594749,
            252.25032350, 149472.67411175,
            77.45779628, 0.16047689,
            48.33076593, -0.12534081
        ),
        Planet.VENUS to KeplerElements(
            0.72333566, 0.00000390,
            0.00677672, -0.00004107,
            3.39467605, -0.00078890,
            181.97909950, 58517.81538729,
            131.60246718, 0.00268329,
            76.67984255, -0.27769418
        ),
        Planet.MARS to KeplerElements(
            1.52371034, 0.00001847,
            0.09339410, 0.00007882,
            1.84969142, -0.00813131,
            -4.55343205, 19140.30268499,
            -23.94362959, 0.44441088,
            49.55953891, -0.29257343
        ),
        Planet.JUPITER to KeplerElements(
            5.20288700, -0.00011607,
            0.04838624, -0.00013253,
            1.30439695, -0.00183714,
            34.39644051, 3034.74612775,
            14.72847983, 0.21252668,
            100.47390909, 0.20469106,
            bTerm = -0.00012452, cTerm = 0.06064060, sTerm = -0.35635438, fTerm = 38.35125000
        ),
        Planet.SATURN to KeplerElements(
            9.53667594, -0.00125060,
            0.05386179, -0.00050991,
            2.48599187, 0.00193609,
            49.95424423, 1222.49362201,
            92.59887831, -0.41897216,
            113.66242448, -0.28867794,
            bTerm = 0.00025899, cTerm = -0.13434469, sTerm = 0.87320147, fTerm = 38.35125000
        ),
        Planet.URANUS to KeplerElements(
            19.19126393, 0.00152025,
            0.04716771, -0.00019150,
            0.76986, -0.00058056,
            313.23218, 428.48549722,
            170.96424, 0.36460000,
            74.22988, -0.46705556
        ),
        Planet.NEPTUNE to KeplerElements(
            30.06896348, -0.00125196,
            0.00858587, 0.00002510,
            1.76917, -0.00101111,
            304.88003, 218.45811389,
            44.97135, -0.23456389,
            131.72169, -0.04201389
        ),
        Planet.PLUTO to KeplerElements(
            39.48168677, -0.00076912,
            0.24880766, 0.00006465,
            17.14175, 0.00307500,
            238.92881, 145.20775000,
            224.06676, -0.03673611,
            110.30347, -0.01036944
        )
    )

    fun getActiveRiseBounds(
        anchor: ReadingAnchor,
        epochMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): RiseBounds {
        return when (anchor) {
            ReadingAnchor.SUNRISE -> {
                val s = SolarCalculator.getActiveSolarDayBounds(epochMillis, latitude, longitude, timeZone)
                RiseBounds(s.sunriseMillis, s.sunsetMillis, s.nextSunriseMillis)
            }
            ReadingAnchor.MOONRISE -> {
                val m = LunarRiseCalculator.getActiveLunarDayBounds(epochMillis, latitude, longitude)
                RiseBounds(m.moonriseMillis, m.moonsetMillis, m.nextMoonriseMillis)
            }
            ReadingAnchor.MIDNIGHT_RISE -> {
                val cal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = epochMillis
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startMidnight = cal.timeInMillis
                cal.add(Calendar.DAY_OF_MONTH, 1)
                val nextMidnight = cal.timeInMillis
                RiseBounds(
                    riseMillis = startMidnight,
                    setMillis = null,
                    nextRiseMillis = nextMidnight
                )
            }
            ReadingAnchor.JUPITER_RISE,
            ReadingAnchor.VENUS_RISE,
            ReadingAnchor.MERCURY_RISE,
            ReadingAnchor.MARS_RISE,
            ReadingAnchor.SATURN_RISE,
            ReadingAnchor.URANUS_RISE,
            ReadingAnchor.NEPTUNE_RISE,
            ReadingAnchor.PLUTO_RISE -> {
                val planet = requireNotNull(anchor.planet)
                getActivePlanetRiseBounds(planet, epochMillis, latitude, longitude)
            }
        }
    }

    fun findFirstRiseOnOrAfter(
        anchor: ReadingAnchor,
        localYear: Int,
        localMonthZeroBased: Int,
        localDay: Int,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): Long {
        if (anchor == ReadingAnchor.SUNRISE) {
            return SolarCalculator.computeSunriseSunsetForLocalDate(
                localYear, localMonthZeroBased, localDay, latitude, longitude, timeZone
            ).sunriseMillis
        }
        val localMidnight = Calendar.getInstance(timeZone).apply {
            clear()
            set(localYear, localMonthZeroBased, localDay, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        return when (anchor) {
            ReadingAnchor.MIDNIGHT_RISE -> localMidnight
            ReadingAnchor.MOONRISE -> LunarRiseCalculator.findFirstMoonriseOnOrAfter(localMidnight, latitude, longitude)
            else -> findPlanetRiseAfter(requireNotNull(anchor.planet), localMidnight, latitude, longitude)
        }
    }

    fun getActivePlanetRiseBounds(
        planet: Planet,
        epochMillis: Long,
        latitude: Double,
        longitude: Double
    ): RiseBounds {
        val rise = findPlanetRiseBeforeOrAt(planet, epochMillis, latitude, longitude)
        val nextRise = findPlanetRiseAfter(planet, rise + 2L * 3600_000L, latitude, longitude)
        val set = findPlanetSetBetween(planet, rise, nextRise, latitude, longitude)
        return RiseBounds(
            riseMillis = rise,
            setMillis = set,
            nextRiseMillis = nextRise
        )
    }

    private fun findPlanetRiseBeforeOrAt(
        planet: Planet,
        anchorMillis: Long,
        latitude: Double,
        longitude: Double
    ): Long {
        val maxSteps = 120 // 40 hours back
        var tCurr = anchorMillis
        var altCurr = planetAltitudeDegrees(planet, tCurr, latitude, longitude) - PLANET_HORIZON_ALT_DEG

        for (i in 1..maxSteps) {
            val tPrev = anchorMillis - i * STEP_MILLIS
            val altPrev = planetAltitudeDegrees(planet, tPrev, latitude, longitude) - PLANET_HORIZON_ALT_DEG
            if (altPrev < 0.0 && altCurr >= 0.0) {
                return bisectCrossing(planet, tPrev, tCurr, latitude, longitude, rising = true)
            }
            tCurr = tPrev
            altCurr = altPrev
        }
        return anchorMillis - 12L * 3600_000L
    }

    private fun findPlanetRiseAfter(
        planet: Planet,
        startMillis: Long,
        latitude: Double,
        longitude: Double
    ): Long {
        val maxSteps = 120
        var tPrev = startMillis
        var altPrev = planetAltitudeDegrees(planet, tPrev, latitude, longitude) - PLANET_HORIZON_ALT_DEG

        for (i in 1..maxSteps) {
            val tCurr = startMillis + i * STEP_MILLIS
            val altCurr = planetAltitudeDegrees(planet, tCurr, latitude, longitude) - PLANET_HORIZON_ALT_DEG
            if (altPrev < 0.0 && altCurr >= 0.0) {
                return bisectCrossing(planet, tPrev, tCurr, latitude, longitude, rising = true)
            }
            tPrev = tCurr
            altPrev = altCurr
        }
        return startMillis + 24L * 3600_000L
    }

    private fun findPlanetSetBetween(
        planet: Planet,
        startMillis: Long,
        endMillis: Long,
        latitude: Double,
        longitude: Double
    ): Long? {
        var tPrev = startMillis
        var altPrev = planetAltitudeDegrees(planet, tPrev, latitude, longitude) - PLANET_HORIZON_ALT_DEG
        var t = startMillis + STEP_MILLIS
        while (t <= endMillis) {
            val altCurr = planetAltitudeDegrees(planet, t, latitude, longitude) - PLANET_HORIZON_ALT_DEG
            if (altPrev >= 0.0 && altCurr < 0.0) {
                return bisectCrossing(planet, tPrev, t, latitude, longitude, rising = false)
            }
            tPrev = t
            altPrev = altCurr
            t += STEP_MILLIS
        }
        return null
    }

    private fun bisectCrossing(
        planet: Planet,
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
            val fMid = planetAltitudeDegrees(planet, mid, latitude, longitude) - PLANET_HORIZON_ALT_DEG
            if (rising) {
                if (fMid < 0.0) lo = mid else hi = mid
            } else {
                if (fMid >= 0.0) lo = mid else hi = mid
            }
        }
        return (lo + hi) / 2L
    }

    fun planetAltitudeDegrees(
        planet: Planet,
        epochMillis: Long,
        latitude: Double,
        longitude: Double
    ): Double {
        val el = PLANET_ELEMENTS[planet] ?: return 0.0
        val jd = (epochMillis / 86_400_000.0) + 2440587.5
        val jde = jd + (69.184 / 86400.0)
        val t = (jde - 2451545.0) / 36525.0

        val (xp, yp, zp) = heliocentricEclipticXYZ(el, t)
        val (xe, ye, ze) = heliocentricEclipticXYZ(EARTH_ELEMENTS, t)

        val dx = xp - xe
        val dy = yp - ye
        val dz = zp - ze

        // Rotate geocentric ecliptic rectangular -> equatorial rectangular by obliquity epsilon
        val epsRad = Math.toRadians(23.439291 - 0.013004 * t)
        val xEq = dx
        val yEq = dy * cos(epsRad) - dz * sin(epsRad)
        val zEq = dy * sin(epsRad) + dz * cos(epsRad)

        val r = sqrt(xEq * xEq + yEq * yEq + zEq * zEq).coerceAtLeast(1e-9)
        val raDeg = normalizeDeg(Math.toDegrees(atan2(yEq, xEq)))
        val declRad = asin((zEq / r).coerceIn(-1.0, 1.0))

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

    private fun heliocentricEclipticXYZ(el: KeplerElements, t: Double): Triple<Double, Double, Double> {
        val a = el.a0 + el.aDot * t
        val e = el.e0 + el.eDot * t
        val iRad = Math.toRadians(el.i0 + el.iDot * t)
        val l = el.l0 + el.lDot * t
        val wBar = el.wBar0 + el.wBarDot * t
        val nodeRad = Math.toRadians(el.node0 + el.nodeDot * t)
        val omegaRad = Math.toRadians(wBar - (el.node0 + el.nodeDot * t))

        val fArgRad = Math.toRadians(el.fTerm * t)
        val mDeg = normalizeSignedDeg(
            l - wBar + el.bTerm * t * t + el.cTerm * cos(fArgRad) + el.sTerm * sin(fArgRad)
        )
        val mRad = Math.toRadians(mDeg)

        // Solve Kepler's Equation: E - e*sin(E) = M
        var eAnom = mRad + e * sin(mRad)
        repeat(6) {
            val dE = (eAnom - e * sin(eAnom) - mRad) / (1.0 - e * cos(eAnom))
            eAnom -= dE
        }

        val xOrb = a * (cos(eAnom) - e)
        val yOrb = a * sqrt((1.0 - e * e).coerceAtLeast(0.0)) * sin(eAnom)

        val cosW = cos(omegaRad)
        val sinW = sin(omegaRad)
        val cosO = cos(nodeRad)
        val sinO = sin(nodeRad)
        val cosI = cos(iRad)
        val sinI = sin(iRad)

        val x = (cosW * cosO - sinW * sinO * cosI) * xOrb + (-sinW * cosO - cosW * sinO * cosI) * yOrb
        val y = (cosW * sinO + sinW * cosO * cosI) * xOrb + (-sinW * sinO + cosW * cosO * cosI) * yOrb
        val z = (sinW * sinI) * xOrb + (cosW * sinI) * yOrb
        return Triple(x, y, z)
    }

    private fun normalizeDeg(deg: Double): Double {
        val m = deg % 360.0
        return if (m < 0.0) m + 360.0 else m
    }

    private fun normalizeSignedDeg(deg: Double): Double {
        var m = normalizeDeg(deg)
        if (m > 180.0) m -= 360.0
        return m
    }
}
