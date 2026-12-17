package com.example

import com.example.data.AsmaUlHusnaRepository
import com.example.data.QuranSurahCatalog
import com.example.domain.engine.AspectTableEngine
import com.example.domain.engine.HijriCalendarEngine
import com.example.domain.model.CelestialAspectType
import com.example.ui.NoorFalakUiState
import com.example.ui.components.AspectItemDescriptor
import com.example.ui.util.AspectPdfGenerator
import com.example.ui.util.AspectPdfRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AspectPdfGeneratorTest {

    @Test
    fun buildsCompleteAspectReportDataForQuranAndAsma() {
        val state = NoorFalakUiState()
        val now = state.activeEpochMillis
        val end = now + 86_400_000L

        // 1. Qur'an Surahs Aspect Report
        val quranItems = QuranSurahCatalog.ALL_SURAHS.map {
            AspectItemDescriptor(it.number, it.arabicName, it.transliteration, it.englishMeaning, "${it.ayahCount} Ayat")
        }
        val quranWindows = HijriCalendarEngine.computeAllWindows(now, now, end, 114)
        val quranReq = AspectPdfRequest(
            title = "Qur'an Surahs Aspect Table",
            isQuran = true,
            items = quranItems,
            referenceNumber = 1,
            aspectGroups = AspectTableEngine.computeAspectsForItem(1, 114),
            matrixRows = AspectTableEngine.buildMatrix(114),
            windows = quranWindows,
            isYearly = false,
            aspectFilter = null,
            state = state
        )

        val quranReport = AspectPdfGenerator.buildReportData(quranReq)
        assertEquals("NoorFalak_Quran_Surahs_Aspect_Daily_Ref_1.pdf", quranReport.fileName)
        assertEquals(114, quranReport.matrixRowCount)
        assertTrue(quranReport.referenceTimeRange.contains("Start Time"))
        assertTrue(quranReport.referenceTimeRange.contains("End Time"))
        assertTrue(quranReport.groupLines.any { it.aspectType == CelestialAspectType.CONJUNCTION })
        assertTrue(quranReport.groupLines.any { it.aspectType == CelestialAspectType.SEXTILE })
        assertTrue(quranReport.groupLines.any { it.aspectType == CelestialAspectType.SQUARE })
        assertTrue(quranReport.groupLines.any { it.aspectType == CelestialAspectType.TRINE })
        assertTrue(quranReport.groupLines.any { it.aspectType == CelestialAspectType.OPPOSITION })
        assertTrue(quranReport.groupLines.all { it.timeRangeLine.contains("→") })

        // 2. 99 Names of Allah Aspect Report
        val asmaItems = AsmaUlHusnaRepository.ALL_NAMES.map {
            AspectItemDescriptor(it.number, it.arabic, it.transliteration, it.englishMeaning, "Abjad ${it.abjadWithoutAl.totalValue}")
        }
        val asmaWindows = HijriCalendarEngine.computeAllWindows(now, now, end, 99)
        val asmaReq = AspectPdfRequest(
            title = "99 Names Aspect Table",
            isQuran = false,
            items = asmaItems,
            referenceNumber = 1,
            aspectGroups = AspectTableEngine.computeAspectsForItem(1, 99),
            matrixRows = AspectTableEngine.buildMatrix(99),
            windows = asmaWindows,
            isYearly = true,
            aspectFilter = null,
            state = state
        )
        val asmaReport = AspectPdfGenerator.buildReportData(asmaReq)
        assertEquals("NoorFalak_99_Names_Aspect_Yearly_Ref_1.pdf", asmaReport.fileName)
        assertEquals(99, asmaReport.matrixRowCount)
        assertTrue(asmaReport.seawayCredit.contains("07065072691"))
        assertTrue(asmaReport.groupLines.all { it.timeRangeLine.contains("Start Time") && it.timeRangeLine.contains("End Time") })
    }
}
