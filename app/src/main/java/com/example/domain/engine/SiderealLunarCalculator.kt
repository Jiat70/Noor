package com.example.domain.engine

import com.example.domain.model.LunarMansion
import com.example.domain.model.LunarMansionState
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

object SiderealLunarCalculator {

    const val START_OFFSET_DEG = 35.0 // 5° Taurus (30° Aries + 5° = 35°)
    private const val MANSION_SPAN_DEG = 360.0 / 28.0 // 12.857142857...

    private val SIDEREAL_SIGNS = listOf(
        "الحمل" to "Aries",
        "الثور" to "Taurus",
        "الجوزاء" to "Gemini",
        "السرطان" to "Cancer",
        "الأسد" to "Leo",
        "العذراء" to "Virgo",
        "الميزان" to "Libra",
        "العقرب" to "Scorpio",
        "القوس" to "Sagittarius",
        "الجدي" to "Capricorn",
        "الدلو" to "Aquarius",
        "الحوت" to "Pisces"
    )

    val ALL_MANSIONS: List<LunarMansion> = listOf(
        Triple("الشرطين", "Al-Sharatain", "The Two Signs"),
        Triple("البطين", "Al-Butayn", "The Belly of the Ram"),
        Triple("الثريا", "Al-Thurayya", "The Pleiades"),
        Triple("الدبران", "Al-Dabaran", "The Follower (Aldebaran)"),
        Triple("الهقعة", "Al-Haq'ah", "The White Spot"),
        Triple("الهنعة", "Al-Han'ah", "The Brand Mark"),
        Triple("الذراع", "Al-Dhira'", "The Outstretched Arm"),
        Triple("النثرة", "Al-Nathrah", "The Gap / Beehive"),
        Triple("الطرف", "Al-Tarf", "The Glance of the Lion"),
        Triple("الجبهة", "Al-Jabhah", "The Forehead"),
        Triple("الزبرة", "Al-Zubrah", "The Mane of the Lion"),
        Triple("الصرفة", "Al-Sarfah", "The Changer"),
        Triple("العواء", "Al-'Awwa", "The Barker"),
        Triple("السماك", "Al-Simak", "The Unarmed (Spica)"),
        Triple("الغفر", "Al-Ghafr", "The Covering"),
        Triple("الزبانى", "Al-Zubana", "The Claws"),
        Triple("الإكليل", "Al-Iklil", "The Crown"),
        Triple("القلب", "Al-Qalb", "The Heart (Antares)"),
        Triple("الشولة", "Al-Shawlah", "The Sting"),
        Triple("النعائم", "Al-Na'a'im", "The Ostriches"),
        Triple("البلدة", "Al-Baldah", "The City / Vacant Place"),
        Triple("سعد الذابح", "Sa'd al-Dhabih", "Luck of the Slaughterer"),
        Triple("سعد بلع", "Sa'd Bula'", "Luck of the Swallower"),
        Triple("سعد السعود", "Sa'd al-Su'ud", "Luck of Lucks"),
        Triple("سعد الأخبية", "Sa'd al-Akhbiyah", "Luck of the Tents"),
        Triple("المقدم", "Al-Fargh al-Muqaddam", "The First Spout"),
        Triple("المؤخر", "Al-Fargh al-Mu'akhkhar", "The Second Spout"),
        Triple("الرشاء / بطن الحوت", "Batn al-Hut (Ar-Risha)", "Belly of the Fish")
    ).mapIndexed { idx, (ar, tr, en) ->
        val startDeg = normalizeDeg(START_OFFSET_DEG + idx * MANSION_SPAN_DEG)
        val endDeg = normalizeDeg(START_OFFSET_DEG + (idx + 1) * MANSION_SPAN_DEG)
        val midDeg = normalizeDeg(START_OFFSET_DEG + (idx + 0.5) * MANSION_SPAN_DEG)
        val signIdx = ((midDeg / 30.0).toInt()).coerceIn(0, 11)
        val (signAr, signEn) = SIDEREAL_SIGNS[signIdx]
        val nature = when (idx % 4) {
            0 -> "Fire • Active"
            1 -> "Earth • Steady"
            2 -> "Air • Harmonic"
            else -> "Water • Reflective"
        }
        LunarMansion(
            number = idx + 1,
            arabicName = ar,
            transliteration = tr,
            meaning = en,
            startDegree = startDeg,
            endDegree = endDeg,
            siderealSignArabic = signAr,
            siderealSignEnglish = signEn,
            nature = nature
        )
    }

    data class MoonCoordinates(
        val tropicalLon: Double,
        val siderealLon: Double,
        val ayanamsa: Double,
        val illuminationPercent: Int
    )

    fun computeMoonCoordinates(epochMillis: Long): MoonCoordinates {
        val jde = (epochMillis / 86_400_000.0) + 2440587.5 + (69.184 / 86400.0)
        val t = (jde - 2451545.0) / 36525.0

        // Mean longitude L', mean elongation D, Sun mean anomaly M, Moon mean anomaly M', argument of latitude F
        val lPrime = normalizeDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t + t * t * t / 538841.0)
        val d = normalizeDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t + t * t * t / 545868.0)
        val m = normalizeDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t)
        val mPrime = normalizeDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t + t * t * t / 69699.0)
        val f = normalizeDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t)

        val dR = Math.toRadians(d)
        val mR = Math.toRadians(m)
        val mpR = Math.toRadians(mPrime)
        val fR = Math.toRadians(f)

        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t

        // Principal Meeus Chapter 47 longitude perturbations (degrees)
        val sigmaL = 6.288774 * sin(mpR) +
            1.274027 * sin(2 * dR - mpR) +
            0.658314 * sin(2 * dR) +
            0.213618 * sin(2 * mpR) -
            0.185116 * e * sin(mR) -
            0.114332 * sin(2 * fR) +
            0.058793 * sin(2 * dR - 2 * mpR) +
            0.057066 * e * sin(2 * dR - mR - mpR) +
            0.053322 * sin(2 * dR + mpR) +
            0.045758 * e * sin(2 * dR - mR) -
            0.040923 * e * sin(mR - mpR) -
            0.034720 * sin(dR) -
            0.030383 * e * sin(mR + mpR) +
            0.015327 * sin(2 * dR - 2 * fR) -
            0.012528 * sin(mpR + 2 * fR) +
            0.010980 * sin(mpR - 2 * fR) +
            0.010675 * sin(4 * dR - mpR) +
            0.010034 * sin(3 * mpR) +
            0.008548 * sin(4 * dR - 2 * mpR)

        val tropicalLon = normalizeDeg(lPrime + sigmaL)

        // Lahiri (Chitrapaksha) Ayanamsa: 23°51'25.5" at J2000.0 + precession 50.29"/yr
        val yearsSince2000 = (jde - 2451545.0) / 365.25
        val ayanamsa = 23.85708 + 0.013969 * yearsSince2000

        val siderealLon = normalizeDeg(tropicalLon - ayanamsa)

        // Phase / illumination
        val sunTrueLon = normalizeDeg(280.46646 + 36000.76983 * t + 1.914602 * sin(mR))
        val phaseAngle = normalizeDeg(tropicalLon - sunTrueLon)
        val illumination = ((1.0 - cos(Math.toRadians(phaseAngle))) * 50.0).roundToInt().coerceIn(0, 100)

        return MoonCoordinates(
            tropicalLon = tropicalLon,
            siderealLon = siderealLon,
            ayanamsa = ayanamsa,
            illuminationPercent = illumination
        )
    }

    fun calculate(epochMillis: Long): LunarMansionState {
        val coords = computeMoonCoordinates(epochMillis)
        val shiftedLon = normalizeDeg(coords.siderealLon - START_OFFSET_DEG)
        val mansionIdx = floor(shiftedLon / MANSION_SPAN_DEG).toInt().coerceIn(0, 27)
        val mansion = ALL_MANSIONS[mansionIdx]
        val degInMansion = normalizeDeg(coords.siderealLon - mansion.startDegree).coerceIn(0.0, MANSION_SPAN_DEG)
        val progress = (degInMansion / MANSION_SPAN_DEG).toFloat().coerceIn(0f, 1f)

        val entryMillis = findBoundaryTime(epochMillis, mansion.startDegree, forward = false)
        val exitMillis = findBoundaryTime(epochMillis, mansion.endDegree % 360.0, forward = true)

        return LunarMansionState(
            siderealLongitude = coords.siderealLon,
            tropicalLongitude = coords.tropicalLon,
            ayanamsa = coords.ayanamsa,
            currentMansion = mansion,
            degreeInMansion = degInMansion,
            progressFraction = progress,
            entryMillis = entryMillis,
            exitMillis = exitMillis,
            illuminationPercent = coords.illuminationPercent,
            allMansions = ALL_MANSIONS
        )
    }

    private fun findBoundaryTime(anchorMillis: Long, targetDeg: Double, forward: Boolean): Long {
        val stepMillis = 2L * 3600_000L // 2 hours
        val dir = if (forward) 1L else -1L
        var tPrev = anchorMillis
        var lonPrev = computeMoonCoordinates(tPrev).siderealLon

        for (step in 1..20) {
            val tCurr = anchorMillis + dir * step * stepMillis
            val lonCurr = computeMoonCoordinates(tCurr).siderealLon
            if (crossedTarget(lonPrev, lonCurr, targetDeg, forward)) {
                var lo = minOf(tPrev, tCurr)
                var hi = maxOf(tPrev, tCurr)
                repeat(18) {
                    val mid = (lo + hi) / 2L
                    val lonMid = computeMoonCoordinates(mid).siderealLon
                    val diff = signedAngularDiff(lonMid, targetDeg)
                    if ((forward && diff >= 0.0) || (!forward && diff <= 0.0)) {
                        if (forward) hi = mid else lo = mid
                    } else {
                        if (forward) lo = mid else hi = mid
                    }
                }
                return (lo + hi) / 2L
            }
            tPrev = tCurr
            lonPrev = lonCurr
        }
        // Fallback linear estimate (~13.176 deg/day)
        val deltaDeg = if (forward) {
            normalizeDeg(targetDeg - computeMoonCoordinates(anchorMillis).siderealLon)
        } else {
            normalizeDeg(computeMoonCoordinates(anchorMillis).siderealLon - targetDeg)
        }
        val millis = (deltaDeg / 13.176358 * 86_400_000.0).toLong()
        return if (forward) anchorMillis + millis else anchorMillis - millis
    }

    private fun crossedTarget(lonA: Double, lonB: Double, target: Double, forward: Boolean): Boolean {
        return if (forward) {
            val span = normalizeDeg(lonB - lonA)
            val dist = normalizeDeg(target - lonA)
            dist in 0.0..span && span < 45.0
        } else {
            val span = normalizeDeg(lonA - lonB)
            val dist = normalizeDeg(lonA - target)
            dist in 0.0..span && span < 45.0
        }
    }

    private fun signedAngularDiff(from: Double, to: Double): Double {
        var diff = (from - to) % 360.0
        if (diff > 180.0) diff -= 360.0
        if (diff < -180.0) diff += 360.0
        return diff
    }

    private fun normalizeDeg(deg: Double): Double {
        val m = deg % 360.0
        return if (m < 0.0) m + 360.0 else m
    }
}
