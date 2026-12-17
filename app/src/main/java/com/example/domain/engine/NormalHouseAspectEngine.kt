package com.example.domain.engine

import com.example.domain.model.CelestialAspectType
import com.example.domain.model.CrossReadingAspectEvent
import com.example.domain.model.ElectionalHouseSchedule
import com.example.domain.model.LiveCrossReadingComparison
import com.example.domain.model.MovementWindow
import kotlin.math.abs

/**
 * Computes astrological aspects (Conjunction 0°, Sextile 60°, Square 90°, Trine 120°, Opposition 180°)
 * formed between Normal Reading (sequential 1..N) and 12-Houses Reading (Houses 1..12, +9 sequence)
 * during their simultaneous overlapping reading windows across a Daily or Yearly cycle.
 */
object NormalHouseAspectEngine {

    fun orbToleranceDegrees(totalCount: Int): Double {
        return (360.0 / totalCount.coerceAtLeast(1).toDouble()) + 0.05
    }

    fun orbForAspect(signedDeltaDegrees: Double, aspectType: CelestialAspectType): Double {
        return abs(abs(signedDeltaDegrees) - aspectType.targetAngle)
    }

    fun nearestAspect(signedDeltaDegrees: Double): Pair<CelestialAspectType, Double> {
        var bestType = CelestialAspectType.CONJUNCTION
        var bestOrb = Double.MAX_VALUE
        for (type in CelestialAspectType.entries) {
            val orb = orbForAspect(signedDeltaDegrees, type)
            if (orb < bestOrb) {
                bestOrb = orb
                bestType = type
            }
        }
        return bestType to bestOrb
    }

    fun computeLiveComparison(
        epochMillis: Long,
        totalCount: Int,
        activeNormalWindow: MovementWindow,
        houseSchedules: List<ElectionalHouseSchedule>
    ): LiveCrossReadingComparison? {
        val activeHouse = houseSchedules.firstOrNull { it.isActiveHouse } ?: return null
        val activeSlot = activeHouse.activeItemSlot ?: return null

        val normalDeg = AspectTableEngine.degreeForNumber(activeNormalWindow.number, totalCount)
        val houseItemDeg = AspectTableEngine.degreeForNumber(activeSlot.itemNumber, totalCount)
        val delta = AspectTableEngine.signedDelta(normalDeg, houseItemDeg)
        val (nearestType, orb) = nearestAspect(delta)
        val tol = orbToleranceDegrees(totalCount)

        val overlapStart = maxOf(activeNormalWindow.startMillis, activeSlot.window.startMillis)
        val overlapEnd = minOf(activeNormalWindow.endMillis, activeSlot.window.endMillis)
        val safeEnd = overlapEnd.coerceAtLeast(overlapStart)
        val rem = (safeEnd - epochMillis).coerceAtLeast(0L)

        return LiveCrossReadingComparison(
            normalItemNumber = activeNormalWindow.number,
            normalDegree = normalDeg,
            normalWindow = activeNormalWindow,
            houseNumber = activeHouse.house.number,
            houseSlot = activeSlot,
            houseItemDegree = houseItemDeg,
            signedDeltaDegrees = delta,
            nearestAspectType = nearestType,
            orbToNearestAspect = orb,
            isInAspectOrb = orb <= tol,
            overlapStartMillis = overlapStart,
            overlapEndMillis = safeEnd,
            overlapRemainingMillis = rem
        )
    }

    fun computeSimultaneousAspects(
        epochMillis: Long,
        totalCount: Int,
        normalWindows: List<MovementWindow>,
        houseSchedules: List<ElectionalHouseSchedule>
    ): List<CrossReadingAspectEvent> {
        val houseSlots = houseSchedules.flatMap { it.itemSlots }
        if (normalWindows.isEmpty() || houseSlots.isEmpty()) return emptyList()

        val tol = orbToleranceDegrees(totalCount)
        val results = mutableListOf<CrossReadingAspectEvent>()

        var nIdx = 0
        var hIdx = 0
        while (nIdx < normalWindows.size && hIdx < houseSlots.size) {
            val nWin = normalWindows[nIdx]
            val hSlot = houseSlots[hIdx]
            val hWin = hSlot.window

            val overlapStart = maxOf(nWin.startMillis, hWin.startMillis)
            val overlapEnd = minOf(nWin.endMillis, hWin.endMillis)
            if (overlapStart < overlapEnd) {
                val nDeg = AspectTableEngine.degreeForNumber(nWin.number, totalCount)
                val hDeg = AspectTableEngine.degreeForNumber(hSlot.itemNumber, totalCount)
                val delta = AspectTableEngine.signedDelta(nDeg, hDeg)
                val (aspectType, orb) = nearestAspect(delta)
                if (orb <= tol) {
                    val isLive = epochMillis >= overlapStart && epochMillis < overlapEnd
                    results += CrossReadingAspectEvent(
                        aspectType = aspectType,
                        orbDegrees = orb,
                        signedDeltaDegrees = delta,
                        normalItemNumber = nWin.number,
                        normalDegree = nDeg,
                        normalWindow = nWin,
                        houseNumber = hSlot.houseNumber,
                        houseSlot = hSlot,
                        houseItemDegree = hDeg,
                        overlapStartMillis = overlapStart,
                        overlapEndMillis = overlapEnd,
                        isLiveNow = isLive
                    )
                }
            }

            if (nWin.endMillis <= hWin.endMillis) {
                nIdx++
            } else {
                hIdx++
            }
        }

        return results
    }
}
