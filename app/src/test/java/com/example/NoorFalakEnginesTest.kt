package com.example

import com.example.data.AppLocalization
import com.example.data.AsmaUlHusnaRepository
import com.example.data.QuranSurahCatalog
import com.example.domain.engine.AbjadCalculator
import com.example.domain.engine.AspectTableEngine
import com.example.domain.engine.ElectionalHousesEngine
import com.example.domain.engine.HijriCalendarEngine
import com.example.domain.engine.LunarRiseCalculator
import com.example.domain.engine.NormalHouseAspectEngine
import com.example.domain.engine.PlanetaryCalculator
import com.example.domain.engine.PlanetaryRiseCalculator
import com.example.domain.engine.SiderealLunarCalculator
import com.example.domain.engine.SolarCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.CelestialAspectType
import com.example.domain.model.Planet
import com.example.domain.model.ReadingAnchor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NoorFalakEnginesTest {

    @Test
    fun abjadExcludesAlCorrectly() {
        // الرحمن -> رحمن = ر(200) + ح(8) + م(40) + ن(50) = 298
        assertEquals(298, AbjadCalculator.calculateWithoutAl("الرَّحْمٰنُ").totalValue)
        // الرحيم -> رحيم = ر(200) + ح(8) + ي(10) + م(40) = 258
        assertEquals(258, AbjadCalculator.calculateWithoutAl("الرَّحِيمُ").totalValue)
        // الودود -> ودود = و(6) + د(4) + و(6) + د(4) = 20
        assertEquals(20, AbjadCalculator.calculateWithoutAl("الْوَدُودُ").totalValue)
        // اللطيف -> لطيف = ل(30) + ط(9) + ي(10) + ف(80) = 129
        assertEquals(129, AbjadCalculator.calculateWithoutAl("اللَّطِيفُ").totalValue)
        // مالك الملك -> مالك(91) + ملك(90) = 181
        assertEquals(181, AbjadCalculator.calculateWithoutAl("مَالِكُ الْمُلْكِ").totalValue)
        // All 99 names present, starting from الرحمن (#1) to الصبور (#99), and positive
        assertEquals(99, AsmaUlHusnaRepository.ALL_NAMES.size)
        assertEquals("الرَّحْمٰنُ", AsmaUlHusnaRepository.ALL_NAMES.first().arabic)
        assertEquals("الصَّبُورُ", AsmaUlHusnaRepository.ALL_NAMES.last().arabic)
        assertTrue(AsmaUlHusnaRepository.ALL_NAMES.all { it.abjadWithoutAl.totalValue > 0 })
    }

    @Test
    fun quranCatalogHas114Surahs() {
        assertEquals(114, QuranSurahCatalog.ALL_SURAHS.size)
        assertEquals(1, QuranSurahCatalog.ALL_SURAHS.first().number)
        assertEquals(114, QuranSurahCatalog.ALL_SURAHS.last().number)
    }

    @Test
    fun siderealLunarMansionsSpanFullCircle() {
        assertEquals(28, SiderealLunarCalculator.ALL_MANSIONS.size)
        assertEquals(35.0, SiderealLunarCalculator.START_OFFSET_DEG, 1e-6)
        val firstMansion = SiderealLunarCalculator.ALL_MANSIONS.first()
        val lastMansion = SiderealLunarCalculator.ALL_MANSIONS.last()
        assertEquals(35.0, firstMansion.startDegree, 1e-6)
        assertEquals("Taurus", firstMansion.siderealSignEnglish)
        assertEquals(35.0, lastMansion.endDegree, 1e-6)

        // Check consecutive alignment across all 28 mansions including 360°/0° wrap-around
        val mansions = SiderealLunarCalculator.ALL_MANSIONS
        for (i in mansions.indices) {
            val curr = mansions[i]
            val next = mansions[(i + 1) % mansions.size]
            assertEquals(curr.endDegree, next.startDegree, 1e-6)
        }

        val now = 1797193800000L // Dec 2026
        val state = SiderealLunarCalculator.calculate(now)
        assertTrue(state.siderealLongitude in 0.0..360.0)
        assertTrue(state.ayanamsa in 24.0..24.5)
        assertTrue(state.entryMillis <= now)
        assertTrue(state.exitMillis >= now)
        assertTrue(state.currentMansion.number in 1..28)

        // Verify exact mapping against shifted 5° Taurus (35°) origin
        val expectedSpan = 360.0 / 28.0
        val shifted = ((state.siderealLongitude - 35.0) % 360.0 + 360.0) % 360.0
        val expectedNum = (shifted / expectedSpan).toInt() + 1
        assertEquals(expectedNum, state.currentMansion.number)
    }

    @Test
    fun planetaryHoursAnchorToSunriseAndSunset() {
        val tz = TimeZone.getTimeZone("Africa/Lagos")
        val noonCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 13, 12, 0, 0) // Sunday
            set(Calendar.MILLISECOND, 0)
        }
        val state = PlanetaryCalculator.calculate(noonCal.timeInMillis, 6.5244, 3.3792, tz)
        assertEquals(Planet.SUN, state.dayRuler)
        assertEquals(24, state.allSlots.size)
        assertEquals(state.solarBounds.sunriseMillis, state.allSlots.first().startMillis)
        assertEquals(state.solarBounds.nextSunriseMillis, state.allSlots.last().endMillis)

        // 02:00 AM Sunday (before Sunday sunrise) still belongs to Saturday (Saturn)
        val preDawnCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 13, 2, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val preDawnState = PlanetaryCalculator.calculate(preDawnCal.timeInMillis, 6.5244, 3.3792, tz)
        assertEquals(Planet.SATURN, preDawnState.dayRuler)
    }

    @Test
    fun hijriAndMovementWindowsPartitionCleanly() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 13, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val hijri = HijriCalendarEngine.getHijriState(cal.timeInMillis, 21.4225, 39.8262, tz)
        assertTrue(hijri.muharram1SunriseMillis <= cal.timeInMillis)
        assertTrue(hijri.nextMuharram1SunriseMillis > cal.timeInMillis)

        val solar = SolarCalculator.getActiveSolarDayBounds(cal.timeInMillis, 21.4225, 39.8262, tz)
        val surahWindows = HijriCalendarEngine.computeAllWindows(
            cal.timeInMillis, solar.sunriseMillis, solar.nextSunriseMillis, 114
        )
        assertEquals(114, surahWindows.size)
        assertEquals(solar.sunriseMillis, surahWindows.first().startMillis)
        assertEquals(solar.nextSunriseMillis, surahWindows.last().endMillis)
    }

    @Test
    fun moonriseReadingBoundsAreValid() {
        val tz = TimeZone.getTimeZone("Africa/Lagos")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 15, 13, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val bounds = LunarRiseCalculator.getActiveLunarDayBounds(cal.timeInMillis, 6.5244, 3.3792)
        assertTrue(bounds.moonriseMillis <= cal.timeInMillis)
        assertTrue(bounds.nextMoonriseMillis > cal.timeInMillis)
        val lunarDayHours = (bounds.nextMoonriseMillis - bounds.moonriseMillis) / 3600_000.0
        assertTrue(lunarDayHours in 23.0..26.5)

        val hijri = HijriCalendarEngine.getHijriState(cal.timeInMillis, 6.5244, 3.3792, tz)
        assertTrue(hijri.muharram1MoonriseMillis <= cal.timeInMillis)
        assertTrue(hijri.nextMuharram1MoonriseMillis > cal.timeInMillis)

        val asmaWindows = HijriCalendarEngine.computeAllWindows(
            cal.timeInMillis, bounds.moonriseMillis, bounds.nextMoonriseMillis, 99
        )
        assertEquals(99, asmaWindows.size)
        assertEquals(bounds.moonriseMillis, asmaWindows.first().startMillis)
        assertEquals(bounds.nextMoonriseMillis, asmaWindows.last().endMillis)
    }

    @Test
    fun planetaryRiseBoundsAndYearlyAnchorsAreValid() {
        assertEquals(11, ReadingAnchor.entries.size)
        val tz = TimeZone.getTimeZone("Africa/Lagos")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 15, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epoch = cal.timeInMillis
        val lat = 6.5244
        val lon = 3.3792

        val planetaryAnchors = listOf(
            ReadingAnchor.JUPITER_RISE,
            ReadingAnchor.VENUS_RISE,
            ReadingAnchor.MERCURY_RISE,
            ReadingAnchor.MARS_RISE,
            ReadingAnchor.SATURN_RISE,
            ReadingAnchor.URANUS_RISE,
            ReadingAnchor.NEPTUNE_RISE,
            ReadingAnchor.PLUTO_RISE
        )

        for (anchor in planetaryAnchors) {
            val bounds = PlanetaryRiseCalculator.getActiveRiseBounds(anchor, epoch, lat, lon, tz)
            assertTrue("Expected ${anchor.name} rise <= epoch", bounds.riseMillis <= epoch)
            assertTrue("Expected ${anchor.name} nextRise > epoch", bounds.nextRiseMillis > epoch)
            val spanHours = (bounds.nextRiseMillis - bounds.riseMillis) / 3600_000.0
            assertTrue("Unexpected span for ${anchor.name}: $spanHours h", spanHours in 22.5..25.5)

            val (yearStart, yearEnd) = HijriCalendarEngine.getYearlyRangeForAnchor(epoch, anchor, lat, lon, tz)
            assertTrue("Expected ${anchor.name} yearly start <= epoch", yearStart <= epoch)
            assertTrue("Expected ${anchor.name} yearly end > epoch", yearEnd > epoch)
        }
    }

    @Test
    fun midnightRiseAnchorBoundsAndLocalizationAreValid() {
        val tz = TimeZone.getTimeZone("Africa/Lagos")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 15, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epoch = cal.timeInMillis
        val bounds = PlanetaryRiseCalculator.getActiveRiseBounds(
            ReadingAnchor.MIDNIGHT_RISE, epoch, 6.5244, 3.3792, tz
        )

        val expectedStart = Calendar.getInstance(tz).apply {
            clear()
            set(2026, Calendar.DECEMBER, 15, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val expectedEnd = Calendar.getInstance(tz).apply {
            clear()
            set(2026, Calendar.DECEMBER, 16, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals(expectedStart, bounds.riseMillis)
        assertEquals(null, bounds.setMillis)
        assertEquals(expectedEnd, bounds.nextRiseMillis)

        // Yearly bounds at 12:00 AM anchor, including pre-sunrise (01:00 AM) on 1st Al-Muharram
        val (yStart, yEnd) = HijriCalendarEngine.getYearlyRangeForAnchor(
            epoch, ReadingAnchor.MIDNIGHT_RISE, 6.5244, 3.3792, tz
        )
        assertTrue(yStart <= epoch && epoch < yEnd)

        val preSunriseMuharram1 = yEnd + 3600_000L // 01:00 AM on next 1st Al-Muharram
        val (nextYStart, nextYEnd) = HijriCalendarEngine.getYearlyRangeForAnchor(
            preSunriseMuharram1, ReadingAnchor.MIDNIGHT_RISE, 6.5244, 3.3792, tz
        )
        assertTrue(nextYStart <= preSunriseMuharram1 && preSunriseMuharram1 < nextYEnd)
        assertEquals(yEnd, nextYStart)

        for (lang in AppLanguage.entries) {
            val label = AppLocalization.anchorShortLabel(ReadingAnchor.MIDNIGHT_RISE, lang)
            assertTrue("Expected non-blank 12am rise label for ${lang.name}", label.isNotBlank())
        }
    }

    @Test
    fun quranAndAsmaAspectTablesAreComputedSeparatelyAndAccurately() {
        // 1. Qur'an Surahs (114-circle): Surah #1 Al-Fatihah (0°)
        val quranMatrix = AspectTableEngine.buildMatrix(AspectTableEngine.QURAN_COUNT)
        assertEquals(114, quranMatrix.size)
        val fatihahAspects = AspectTableEngine.computeAspectsForItem(1, AspectTableEngine.QURAN_COUNT)
        assertEquals(5, fatihahAspects.size)

        val qConj = fatihahAspects.first { it.type == CelestialAspectType.CONJUNCTION }.matches
        assertEquals(listOf(1), qConj.map { it.number })

        val qSextile = fatihahAspects.first { it.type == CelestialAspectType.SEXTILE }.matches
        // Exact 60° = Surah 20, Exact -60° (300°) = Surah 96
        assertTrue(qSextile.any { it.number == 20 && it.orbDegrees < 0.01 })
        assertTrue(qSextile.any { it.number == 96 && it.orbDegrees < 0.01 })

        val qSquare = fatihahAspects.first { it.type == CelestialAspectType.SQUARE }.matches
        assertTrue(qSquare.isNotEmpty())
        assertTrue(qSquare.all { it.orbDegrees <= 2.0 })

        val qTrine = fatihahAspects.first { it.type == CelestialAspectType.TRINE }.matches
        // Exact 120° = Surah 39, Exact -120° (240°) = Surah 77
        assertTrue(qTrine.any { it.number == 39 && it.orbDegrees < 0.01 })
        assertTrue(qTrine.any { it.number == 77 && it.orbDegrees < 0.01 })

        val qOpp = fatihahAspects.first { it.type == CelestialAspectType.OPPOSITION }.matches
        // Exact 180° = Surah 58
        assertTrue(qOpp.any { it.number == 58 && it.orbDegrees < 0.01 })

        // 2. 99 Names of Allah (99-circle): Name #1 Ar-Rahman (0°)
        val asmaMatrix = AspectTableEngine.buildMatrix(AspectTableEngine.ASMA_COUNT)
        assertEquals(99, asmaMatrix.size)
        val rahmanAspects = AspectTableEngine.computeAspectsForItem(1, AspectTableEngine.ASMA_COUNT)
        assertEquals(5, rahmanAspects.size)

        val aConj = rahmanAspects.first { it.type == CelestialAspectType.CONJUNCTION }.matches
        assertEquals(listOf(1), aConj.map { it.number })

        val aTrine = rahmanAspects.first { it.type == CelestialAspectType.TRINE }.matches
        // Exact 120° = Name #34, Exact -120° (240°) = Name #67
        assertTrue(aTrine.any { it.number == 34 && it.orbDegrees < 0.01 })
        assertTrue(aTrine.any { it.number == 67 && it.orbDegrees < 0.01 })

        val aSextile = rahmanAspects.first { it.type == CelestialAspectType.SEXTILE }.matches
        val aSquare = rahmanAspects.first { it.type == CelestialAspectType.SQUARE }.matches
        val aOpp = rahmanAspects.first { it.type == CelestialAspectType.OPPOSITION }.matches
        assertTrue(aSextile.isNotEmpty() && aSextile.all { it.orbDegrees <= 2.0 })
        assertTrue(aSquare.isNotEmpty() && aSquare.all { it.orbDegrees <= 2.0 })
        assertTrue(aOpp.isNotEmpty() && aOpp.all { it.orbDegrees <= 2.0 })
    }

    @Test
    fun electional12HousesMapQuranAndAsmaSeparately() {
        assertEquals(12, ElectionalHousesEngine.ALL_HOUSES.size)
        assertTrue(ElectionalHousesEngine.ALL_HOUSES.all {
            it.arabicName.isNotBlank() &&
                it.englishTitle.isNotBlank() &&
                it.electionalFocus.isNotBlank() &&
                it.description.isNotBlank()
        })

        val tz = TimeZone.getTimeZone("Africa/Lagos")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 15, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epoch = cal.timeInMillis
        val solar = SolarCalculator.getActiveSolarDayBounds(epoch, 6.5244, 3.3792, tz)

        val quranHouses = ElectionalHousesEngine.buildSchedule(
            epochMillis = epoch,
            periodStartMillis = solar.sunriseMillis,
            periodEndMillis = solar.nextSunriseMillis,
            totalItemCount = AspectTableEngine.QURAN_COUNT
        )
        assertEquals(12, quranHouses.size)
        assertEquals(1, quranHouses.count { it.isActiveHouse })
        // House 1 exact sequence: 1,10,19,28,37,46,55,64,73,82,91,100,109
        assertEquals(
            listOf(1, 10, 19, 28, 37, 46, 55, 64, 73, 82, 91, 100, 109),
            quranHouses[0].correspondingNumbers
        )
        // House 2: 2,11,20,...,110 ; House 6 reaches 114 ; House 12: 12,21,...,111
        assertEquals(listOf(2, 11, 20, 29, 38, 47, 56, 65, 74, 83, 92, 101, 110), quranHouses[1].correspondingNumbers)
        assertEquals(114, quranHouses[5].correspondingNumbers.last())
        assertEquals(listOf(12, 21, 30, 39, 48, 57, 66, 75, 84, 93, 102, 111), quranHouses[11].correspondingNumbers)
        assertTrue((1..114).all { num -> quranHouses.any { num in it.correspondingNumbers } })
        assertTrue(quranHouses.all { it.correspondingNumbers.isNotEmpty() })

        val asmaHouses = ElectionalHousesEngine.buildSchedule(
            epochMillis = epoch,
            periodStartMillis = solar.sunriseMillis,
            periodEndMillis = solar.nextSunriseMillis,
            totalItemCount = AspectTableEngine.ASMA_COUNT
        )
        assertEquals(12, asmaHouses.size)
        assertEquals(1, asmaHouses.count { it.isActiveHouse })
        // House 1 exact sequence for 99 Names: 1,10,19,28,37,46,55,64,73,82,91
        assertEquals(
            listOf(1, 10, 19, 28, 37, 46, 55, 64, 73, 82, 91),
            asmaHouses[0].correspondingNumbers
        )
        // House 9 ends at 99; House 12: 12,21,30,39,48,57,66,75,84,93
        assertEquals(99, asmaHouses[8].correspondingNumbers.last())
        assertEquals(listOf(12, 21, 30, 39, 48, 57, 66, 75, 84, 93), asmaHouses[11].correspondingNumbers)
        assertTrue((1..99).all { num -> asmaHouses.any { num in it.correspondingNumbers } })
        assertTrue(asmaHouses.all { it.correspondingNumbers.isNotEmpty() })

        // Verify 12-Houses Reading time partitioning follows each house's +9 sequence cleanly
        val activeQuranHouse = quranHouses.first { it.isActiveHouse }
        val qActiveSlot = activeQuranHouse.activeItemSlot!!
        assertTrue(qActiveSlot.itemNumber in activeQuranHouse.correspondingNumbers)
        assertTrue(epoch >= qActiveSlot.window.startMillis && epoch <= qActiveSlot.window.endMillis)
        assertEquals(activeQuranHouse.houseWindow.startMillis, activeQuranHouse.itemSlots.first().window.startMillis)
        assertEquals(activeQuranHouse.houseWindow.endMillis, activeQuranHouse.itemSlots.last().window.endMillis)
        assertEquals(activeQuranHouse.correspondingNumbers, activeQuranHouse.itemSlots.map { it.itemNumber })

        val activeAsmaHouse = asmaHouses.first { it.isActiveHouse }
        val aActiveSlot = activeAsmaHouse.activeItemSlot!!
        assertTrue(aActiveSlot.itemNumber in activeAsmaHouse.correspondingNumbers)
        assertTrue(epoch >= aActiveSlot.window.startMillis && epoch <= aActiveSlot.window.endMillis)
        assertEquals(activeAsmaHouse.houseWindow.startMillis, activeAsmaHouse.itemSlots.first().window.startMillis)
        assertEquals(activeAsmaHouse.houseWindow.endMillis, activeAsmaHouse.itemSlots.last().window.endMillis)
        assertEquals(activeAsmaHouse.correspondingNumbers, activeAsmaHouse.itemSlots.map { it.itemNumber })
    }

    @Test
    fun crossReadingAspectsBetweenNormalAnd12HousesAreComputed() {
        val tz = TimeZone.getTimeZone("Africa/Lagos")
        val cal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 15, 14, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val epoch = cal.timeInMillis
        val solar = SolarCalculator.getActiveSolarDayBounds(epoch, 6.5244, 3.3792, tz)

        // 1. Qur'an Surahs (114)
        val qNormalWindows = HijriCalendarEngine.computeAllWindows(
            epoch, solar.sunriseMillis, solar.nextSunriseMillis, AspectTableEngine.QURAN_COUNT
        )
        val qActiveNormal = HijriCalendarEngine.computeCurrentMovement(
            epoch, solar.sunriseMillis, solar.nextSunriseMillis, AspectTableEngine.QURAN_COUNT
        )
        val qHouseSchedules = ElectionalHousesEngine.buildSchedule(
            epoch, solar.sunriseMillis, solar.nextSunriseMillis, AspectTableEngine.QURAN_COUNT
        )

        val qLive = NormalHouseAspectEngine.computeLiveComparison(
            epoch, AspectTableEngine.QURAN_COUNT, qActiveNormal, qHouseSchedules
        )!!
        assertTrue(qLive.overlapStartMillis <= epoch && epoch <= qLive.overlapEndMillis)

        val qEvents = NormalHouseAspectEngine.computeSimultaneousAspects(
            epoch, AspectTableEngine.QURAN_COUNT, qNormalWindows, qHouseSchedules
        )
        assertTrue("Expected simultaneous Normal ↔ 12H aspects for Qur'an", qEvents.isNotEmpty())
        // At Sunrise (first window), Surah 1 in Normal overlaps Surah 1 in House 1 -> exact 0.0° Conjunction
        assertTrue(
            qEvents.any {
                it.aspectType == CelestialAspectType.CONJUNCTION &&
                    it.normalItemNumber == 1 &&
                    it.houseNumber == 1 &&
                    it.houseSlot.itemNumber == 1 &&
                    it.orbDegrees < 0.01
            }
        )
        assertTrue(qEvents.all { it.overlapStartMillis < it.overlapEndMillis })

        // 2. 99 Names of Allah (99)
        val aNormalWindows = HijriCalendarEngine.computeAllWindows(
            epoch, solar.sunriseMillis, solar.nextSunriseMillis, AspectTableEngine.ASMA_COUNT
        )
        val aActiveNormal = HijriCalendarEngine.computeCurrentMovement(
            epoch, solar.sunriseMillis, solar.nextSunriseMillis, AspectTableEngine.ASMA_COUNT
        )
        val aHouseSchedules = ElectionalHousesEngine.buildSchedule(
            epoch, solar.sunriseMillis, solar.nextSunriseMillis, AspectTableEngine.ASMA_COUNT
        )

        val aLive = NormalHouseAspectEngine.computeLiveComparison(
            epoch, AspectTableEngine.ASMA_COUNT, aActiveNormal, aHouseSchedules
        )!!
        assertTrue(aLive.overlapStartMillis <= epoch && epoch <= aLive.overlapEndMillis)

        val aEvents = NormalHouseAspectEngine.computeSimultaneousAspects(
            epoch, AspectTableEngine.ASMA_COUNT, aNormalWindows, aHouseSchedules
        )
        assertTrue("Expected simultaneous Normal ↔ 12H aspects for 99 Names", aEvents.isNotEmpty())
        assertTrue(
            aEvents.any {
                it.aspectType == CelestialAspectType.CONJUNCTION &&
                    it.normalItemNumber == 1 &&
                    it.houseNumber == 1 &&
                    it.houseSlot.itemNumber == 1 &&
                    it.orbDegrees < 0.01
            }
        )
    }

    @Test
    fun allLanguagesProvideCompleteAsmaAndSurahMeanings() {
        assertEquals(12, AppLanguage.entries.size)
        val allNames = AsmaUlHusnaRepository.ALL_NAMES
        val allSurahs = QuranSurahCatalog.ALL_SURAHS
        assertEquals(99, allNames.size)
        assertEquals(114, allSurahs.size)

        for (lang in AppLanguage.entries) {
            val asmaMeanings = allNames.map { it.meaning(lang) }
            assertTrue(
                "Blank Asma meaning in ${lang.name}",
                asmaMeanings.all { it.isNotBlank() }
            )
            assertTrue(
                "Expected distinct Asma meanings in ${lang.name}",
                asmaMeanings.distinct().size >= 90
            )
            assertEquals(
                asmaMeanings.first(),
                AsmaUlHusnaRepository.localizedMeaning(1, lang)
            )

            val surahMeanings = allSurahs.map { it.meaning(lang) }
            assertTrue(
                "Blank Surah meaning in ${lang.name}",
                surahMeanings.all { it.isNotBlank() }
            )
            assertTrue(
                "Expected distinct Surah meanings in ${lang.name}",
                surahMeanings.distinct().size >= 105
            )
            assertEquals(
                surahMeanings.first(),
                QuranSurahCatalog.localizedMeaning(1, lang)
            )

            if (lang != AppLanguage.EN) {
                // Verify key entries are genuinely translated rather than falling back to English
                assertNotEquals(
                    "Asma #1 should be localized for ${lang.name}",
                    allNames.first().englishMeaning,
                    allNames.first().meaning(lang)
                )
                assertNotEquals(
                    "Asma #99 should be localized for ${lang.name}",
                    allNames.last().englishMeaning,
                    allNames.last().meaning(lang)
                )
                assertNotEquals(
                    "Surah #1 should be localized for ${lang.name}",
                    allSurahs.first().englishMeaning,
                    allSurahs.first().meaning(lang)
                )
                assertNotEquals(
                    "Surah #114 should be localized for ${lang.name}",
                    allSurahs.last().englishMeaning,
                    allSurahs.last().meaning(lang)
                )
            }
        }
    }
}
