package com.example.domain.engine

import com.example.domain.model.AspectGroup
import com.example.domain.model.AspectMatch
import com.example.domain.model.AspectMatrixRow
import com.example.domain.model.CelestialAspectType
import kotlin.math.abs

/**
 * Computes astrological aspects (Conjunction 0°, Sextile 60°, Square 90°, Trine 120°, Opposition 180°)
 * separately on the 360° circle of the 114 Qur'an Surahs and the 360° circle of the 99 Names of Allah.
 */
object AspectTableEngine {

    const val QURAN_COUNT = 114
    const val ASMA_COUNT = 99

    fun degreeForNumber(number: Int, totalCount: Int): Double {
        val clamped = number.coerceIn(1, totalCount)
        return ((clamped - 1).toDouble() / totalCount.toDouble()) * 360.0
    }

    /**
     * Shortest signed angular separation from [fromDeg] to [toDeg] in [-180.0, +180.0].
     */
    fun signedDelta(fromDeg: Double, toDeg: Double): Double {
        var diff = (toDeg - fromDeg) % 360.0
        if (diff > 180.0) diff -= 360.0
        if (diff <= -180.0) diff += 360.0
        return diff
    }

    fun computeAspectsForItem(referenceNumber: Int, totalCount: Int): List<AspectGroup> {
        val refNum = referenceNumber.coerceIn(1, totalCount)
        val refDeg = degreeForNumber(refNum, totalCount)

        return CelestialAspectType.entries.map { aspectType ->
            val matches = findMatchesForAspect(refNum, refDeg, totalCount, aspectType)
            AspectGroup(type = aspectType, matches = matches)
        }
    }

    fun buildMatrix(totalCount: Int): List<AspectMatrixRow> {
        return (1..totalCount).map { num ->
            val deg = degreeForNumber(num, totalCount)
            AspectMatrixRow(
                number = num,
                degree = deg,
                conjunction = findMatchesForAspect(num, deg, totalCount, CelestialAspectType.CONJUNCTION),
                sextile = findMatchesForAspect(num, deg, totalCount, CelestialAspectType.SEXTILE),
                square = findMatchesForAspect(num, deg, totalCount, CelestialAspectType.SQUARE),
                trine = findMatchesForAspect(num, deg, totalCount, CelestialAspectType.TRINE),
                opposition = findMatchesForAspect(num, deg, totalCount, CelestialAspectType.OPPOSITION)
            )
        }
    }

    private fun findMatchesForAspect(
        refNumber: Int,
        refDeg: Double,
        totalCount: Int,
        aspectType: CelestialAspectType
    ): List<AspectMatch> {
        val stepDeg = 360.0 / totalCount.toDouble()
        val halfStepTolerance = (stepDeg / 2.0) + 0.05

        return when (aspectType) {
            CelestialAspectType.CONJUNCTION -> {
                // Exact 0° conjunction is the reference item itself
                listOf(
                    AspectMatch(
                        number = refNumber,
                        degree = refDeg,
                        signedDelta = 0.0,
                        orbDegrees = 0.0
                    )
                )
            }
            CelestialAspectType.OPPOSITION -> {
                val targetPlus = 180.0
                findClosestOnDirection(refDeg, totalCount, targetPlus, halfStepTolerance)
            }
            CelestialAspectType.SEXTILE,
            CelestialAspectType.SQUARE,
            CelestialAspectType.TRINE -> {
                val target = aspectType.targetAngle
                val waxing = findClosestOnDirection(refDeg, totalCount, target, halfStepTolerance)
                val waning = findClosestOnDirection(refDeg, totalCount, -target, halfStepTolerance)
                (waxing + waning).distinctBy { it.number }
            }
        }
    }

    private fun findClosestOnDirection(
        refDeg: Double,
        totalCount: Int,
        signedTargetDeg: Double,
        toleranceDeg: Double
    ): List<AspectMatch> {
        val candidates = (1..totalCount).map { candidate ->
            val candDeg = degreeForNumber(candidate, totalCount)
            val delta = signedDelta(refDeg, candDeg)
            val orb = if (abs(signedTargetDeg) == 180.0) {
                abs(180.0 - abs(delta))
            } else {
                abs(delta - signedTargetDeg)
            }
            AspectMatch(
                number = candidate,
                degree = candDeg,
                signedDelta = delta,
                orbDegrees = orb
            )
        }
        val minOrb = candidates.minOf { it.orbDegrees }
        val cutoff = (minOrb + 0.05).coerceAtMost(toleranceDeg)
        return candidates
            .filter { it.orbDegrees <= cutoff }
            .sortedWith(compareBy<AspectMatch> { it.orbDegrees }.thenBy { it.number })
    }
}
