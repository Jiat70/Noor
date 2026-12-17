package com.example.domain.engine

import com.example.domain.model.Planet
import com.example.domain.model.PlanetaryHourSlot
import com.example.domain.model.PlanetaryState
import java.util.Calendar
import java.util.TimeZone

object PlanetaryCalculator {

    // Chaldean descending planetary order (slowest to fastest)
    private val CHALDEAN_ORDER = listOf(
        Planet.SATURN,
        Planet.JUPITER,
        Planet.MARS,
        Planet.SUN,
        Planet.VENUS,
        Planet.MERCURY,
        Planet.MOON
    )

    fun dayRulerForDayOfWeek(dayOfWeek: Int): Planet = when (dayOfWeek) {
        Calendar.SUNDAY -> Planet.SUN
        Calendar.MONDAY -> Planet.MOON
        Calendar.TUESDAY -> Planet.MARS
        Calendar.WEDNESDAY -> Planet.MERCURY
        Calendar.THURSDAY -> Planet.JUPITER
        Calendar.FRIDAY -> Planet.VENUS
        Calendar.SATURDAY -> Planet.SATURN
        else -> Planet.SUN
    }

    fun calculate(
        epochMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone
    ): PlanetaryState {
        val bounds = SolarCalculator.getActiveSolarDayBounds(
            epochMillis = epochMillis,
            latitude = latitude,
            longitude = longitude,
            timeZone = timeZone
        )
        val dayRuler = dayRulerForDayOfWeek(bounds.planetaryDayOfWeek)
        val startIdx = CHALDEAN_ORDER.indexOf(dayRuler)

        val dayLen = (bounds.sunsetMillis - bounds.sunriseMillis).coerceAtLeast(12_000L)
        val nightLen = (bounds.nextSunriseMillis - bounds.sunsetMillis).coerceAtLeast(12_000L)

        val slots = ArrayList<PlanetaryHourSlot>(24)

        for (i in 0 until 12) {
            val s = bounds.sunriseMillis + (dayLen * i) / 12L
            val e = bounds.sunriseMillis + (dayLen * (i + 1)) / 12L
            val planet = CHALDEAN_ORDER[(startIdx + i) % 7]
            slots.add(
                PlanetaryHourSlot(
                    globalIndex = i + 1,
                    periodHourNumber = i + 1,
                    isDayHour = true,
                    planet = planet,
                    startMillis = s,
                    endMillis = e
                )
            )
        }

        for (i in 0 until 12) {
            val s = bounds.sunsetMillis + (nightLen * i) / 12L
            val e = bounds.sunsetMillis + (nightLen * (i + 1)) / 12L
            val planet = CHALDEAN_ORDER[(startIdx + 12 + i) % 7]
            slots.add(
                PlanetaryHourSlot(
                    globalIndex = 13 + i,
                    periodHourNumber = i + 1,
                    isDayHour = false,
                    planet = planet,
                    startMillis = s,
                    endMillis = e
                )
            )
        }

        val currentSlot = slots.firstOrNull { epochMillis >= it.startMillis && epochMillis < it.endMillis }
            ?: if (epochMillis < slots.first().startMillis) slots.first() else slots.last()

        return PlanetaryState(
            dayRuler = dayRuler,
            currentSlot = currentSlot,
            allSlots = slots,
            solarBounds = bounds
        )
    }
}
