package com.example.ui.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AppLocalization
import com.example.domain.engine.AspectTableEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.AspectGroup
import com.example.domain.model.AspectMatch
import com.example.domain.model.AspectMatrixRow
import com.example.domain.model.CelestialAspectType
import com.example.domain.model.CrossReadingAspectEvent
import com.example.domain.model.LiveCrossReadingComparison
import com.example.domain.model.MovementWindow
import com.example.ui.NoorFalakUiState
import com.example.ui.components.AspectItemDescriptor
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Locale

data class AspectPdfRequest(
    val title: String,
    val isQuran: Boolean,
    val items: List<AspectItemDescriptor>,
    val referenceNumber: Int,
    val aspectGroups: List<AspectGroup>,
    val matrixRows: List<AspectMatrixRow>,
    val windows: List<MovementWindow>,
    val isYearly: Boolean,
    val aspectFilter: CelestialAspectType?,
    val state: NoorFalakUiState
)

data class CrossAspectPdfRequest(
    val title: String,
    val isQuran: Boolean,
    val items: List<AspectItemDescriptor>,
    val liveComparison: LiveCrossReadingComparison?,
    val events: List<CrossReadingAspectEvent>,
    val isYearly: Boolean,
    val aspectFilter: CelestialAspectType?,
    val houseFilter: Int?,
    val state: NoorFalakUiState
)

data class AspectReportGroupLine(
    val aspectType: CelestialAspectType,
    val targetNumber: Int,
    val descriptionLine: String,
    val timeRangeLine: String
)

data class AspectReportData(
    val fileName: String,
    val bismillahHeader: String,
    val salawatHeader: String,
    val seawayCredit: String,
    val contextLines: List<String>,
    val referenceHeading: String,
    val referenceTimeRange: String,
    val groupLines: List<AspectReportGroupLine>,
    val matrixRowCount: Int
)

object AspectPdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in pt
    private const val PAGE_HEIGHT = 842 // A4 height in pt
    private const val MARGIN = 32f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2f)

    fun buildSuggestedFileName(
        isQuran: Boolean,
        referenceNumber: Int,
        isYearly: Boolean
    ): String {
        val domain = if (isQuran) "Quran_Surahs" else "99_Names"
        val mode = if (isYearly) "Yearly" else "Daily"
        return "NoorFalak_${domain}_Aspect_${mode}_Ref_${referenceNumber}.pdf"
    }

    fun buildReportData(request: AspectPdfRequest): AspectReportData {
        val tzId = request.state.location.timeZoneId
        val lang = request.state.language
        val strings = request.state.strings
        val loc = request.state.location
        val hijri = request.state.hijriDate
        val anchorLabel = AppLocalization.anchorShortLabel(request.state.readingAnchor, lang)
        val anchorRise = FormatUtils.formatTime(request.state.activeAnchorBounds.riseMillis, tzId, true)
        val modeText = if (request.isYearly) strings.yearlyMovement else strings.dailyMovement
        val planetDay = AppLocalization.planetName(request.state.planetaryState.dayRuler, lang)
        val planetHour = AppLocalization.planetName(request.state.planetaryState.currentSlot.planet, lang)
        val mansion = request.state.lunarMansionState.currentMansion

        val refItem = request.items.getOrNull(request.referenceNumber - 1) ?: request.items.first()
        val refWin = request.windows.getOrNull(refItem.number - 1)
        val formatTimeFn: (Long) -> String = { millis ->
            if (request.isYearly) FormatUtils.formatDateTime(millis, tzId)
            else FormatUtils.formatTime(millis, tzId, true)
        }
        val refStart = refWin?.let { formatTimeFn(it.startMillis) } ?: "--"
        val refEnd = refWin?.let { formatTimeFn(it.endMillis) } ?: "--"

        val groupLines = request.aspectGroups.flatMap { group ->
            group.matches.map { m ->
                val target = request.items.getOrNull(m.number - 1)
                val win = request.windows.getOrNull(m.number - 1)
                val mStart = win?.let { formatTimeFn(it.startMillis) } ?: "--"
                val mEnd = win?.let { formatTimeFn(it.endMillis) } ?: "--"
                AspectReportGroupLine(
                    aspectType = group.type,
                    targetNumber = m.number,
                    descriptionLine = "#${m.number} ${target?.latinTitle ?: ""} (${String.format(Locale.US, "%.2f°", m.orbDegrees)})",
                    timeRangeLine = "${strings.startTime}: $mStart  →  ${strings.endTime}: $mEnd"
                )
            }
        }

        return AspectReportData(
            fileName = buildSuggestedFileName(request.isQuran, request.referenceNumber, request.isYearly),
            bismillahHeader = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            salawatHeader = "اللهم صل على سيدنا محمد واله وسلم رفيع درجة ودود",
            seawayCredit = "Seaway Technology (07065072691) • seawayreal@gmail.com",
            contextLines = listOf(
                "Location: ${loc.city}, ${loc.country} ($tzId)  •  Date/Time: ${FormatUtils.formatDateTime(request.state.activeEpochMillis, tzId)}",
                "Hijri: ${hijri.day} ${hijri.monthNameEnglish} ${hijri.year} AH  •  Mode: $modeText  •  Anchor: $anchorLabel ($anchorRise)",
                "Day Ruler: $planetDay  •  Hour Ruler: $planetHour  •  Lunar Mansion: #${mansion.number} ${mansion.transliteration}"
            ),
            referenceHeading = "Reference #${refItem.number}: ${refItem.arabicTitle} — ${refItem.latinTitle}",
            referenceTimeRange = "${strings.startTime}: $refStart  →  ${strings.endTime}: $refEnd",
            groupLines = groupLines,
            matrixRowCount = request.matrixRows.size
        )
    }

    fun writeAspectPdfToCacheFile(context: Context, request: AspectPdfRequest): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val fileName = buildSuggestedFileName(
            isQuran = request.isQuran,
            referenceNumber = request.referenceNumber,
            isYearly = request.isYearly
        )
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { fos ->
            writeAspectPdfToStream(context, request, fos)
        }
        return outFile
    }

    fun buildCrossSuggestedFileName(
        isQuran: Boolean,
        isYearly: Boolean
    ): String {
        val domain = if (isQuran) "Quran_Surahs" else "99_Names"
        val mode = if (isYearly) "Yearly" else "Daily"
        return "NoorFalak_${domain}_Normal_vs_12Houses_Aspect_${mode}.pdf"
    }

    fun writeCrossAspectPdfToCacheFile(context: Context, request: CrossAspectPdfRequest): File {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val fileName = buildCrossSuggestedFileName(
            isQuran = request.isQuran,
            isYearly = request.isYearly
        )
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { fos ->
            writeCrossAspectPdfToStream(context, request, fos)
        }
        return outFile
    }

    fun writeCrossAspectPdfToStream(
        context: Context,
        request: CrossAspectPdfRequest,
        outputStream: OutputStream
    ) {
        val amiriTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.amiri)
        }.getOrNull() ?: Typeface.DEFAULT

        val pdf = PdfDocument()
        try {
            val renderer = CrossAspectPdfRenderer(amiriTypeface, request)
            renderer.renderAll(pdf)
            pdf.writeTo(outputStream)
            outputStream.flush()
        } finally {
            pdf.close()
        }
    }

    fun writeAspectPdfToStream(
        context: Context,
        request: AspectPdfRequest,
        outputStream: OutputStream
    ) {
        val amiriTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.amiri)
        }.getOrNull() ?: Typeface.DEFAULT

        val pdf = PdfDocument()
        try {
            val renderer = PdfRenderer(amiriTypeface, request)
            renderer.renderAll(pdf)
            pdf.writeTo(outputStream)
            outputStream.flush()
        } finally {
            pdf.close()
        }
    }

    private class PdfRenderer(
        amiriTypeface: Typeface,
        private val req: AspectPdfRequest
    ) {
        private val tzId = req.state.location.timeZoneId
        private val lang = req.state.language
        private val strings = req.state.strings
        private val totalCount = req.items.size
        private val refItem = req.items.getOrNull(req.referenceNumber - 1) ?: req.items.first()
        private val refDegree = AspectTableEngine.degreeForNumber(refItem.number, totalCount)
        private val refWin = req.windows.getOrNull(refItem.number - 1)

        private val headerBgPaint = Paint().apply {
            color = Color.rgb(14, 27, 43)
            style = Paint.Style.FILL
        }
        private val accentBarPaint = Paint().apply {
            color = Color.rgb(224, 184, 76)
            style = Paint.Style.FILL
        }
        private val cardBgPaint = Paint().apply {
            color = Color.rgb(245, 241, 232)
            style = Paint.Style.FILL
        }
        private val altRowPaint = Paint().apply {
            color = Color.rgb(248, 249, 251)
            style = Paint.Style.FILL
        }
        private val borderPaint = Paint().apply {
            color = Color.rgb(205, 196, 178)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        private val goldTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(246, 227, 161)
            typeface = amiriTypeface
            textSize = 13f
        }
        private val headerSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(210, 222, 235)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 8.5f
        }
        private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 94, 72)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 13f
        }
        private val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(14, 27, 43)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 10.5f
        }
        private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(28, 35, 45)
            typeface = amiriTypeface
            textSize = 9f
        }
        private val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 26, 36)
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textSize = 9.2f
        }
        private val smallPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(80, 92, 108)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 7.8f
        }
        private val timePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 94, 72)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.8f
        }

        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var y = MARGIN

        fun renderAll(pdf: PdfDocument) {
            startNewPage(pdf, drawFullHeader = true)
            drawContextBanner(pdf)
            drawReferenceSummaryCard(pdf)
            drawAspectGroupsSection(pdf)
            drawMatrixSection(pdf)
            finishCurrentPage(pdf)
        }

        private fun startNewPage(pdf: PdfDocument, drawFullHeader: Boolean) {
            finishCurrentPage(pdf)
            pageNumber += 1
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = pdf.startPage(info)
            currentPage = page
            val c = page.canvas
            canvas = c
            c.drawColor(Color.WHITE)

            if (drawFullHeader) {
                val headerHeight = 82f
                c.drawRect(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + headerHeight, headerBgPaint)
                c.drawRect(MARGIN, MARGIN + headerHeight, PAGE_WIDTH - MARGIN, MARGIN + headerHeight + 2.5f, accentBarPaint)

                drawCenteredText(c, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", goldTextPaint, MARGIN + 6f)
                drawCenteredText(c, "اللهم صل على سيدنا محمد واله وسلم رفيع درجة ودود", goldTextPaint.apply { textSize = 11f }, MARGIN + 26f)
                goldTextPaint.textSize = 13f
                drawCenteredText(
                    c,
                    "Noor Falak • Seaway Technology (07065072691) • seawayreal@gmail.com",
                    headerSubPaint,
                    MARGIN + 47f
                )
                drawCenteredText(
                    c,
                    req.title,
                    headerSubPaint.apply {
                        color = Color.WHITE
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 10f
                    },
                    MARGIN + 62f
                )
                headerSubPaint.color = Color.rgb(210, 222, 235)
                headerSubPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                headerSubPaint.textSize = 8.5f

                y = MARGIN + headerHeight + 12f
            } else {
                val cText = "${req.title}  —  Page $pageNumber"
                c.drawText(cText, MARGIN, MARGIN + 10f, smallPaint)
                c.drawLine(MARGIN, MARGIN + 15f, PAGE_WIDTH - MARGIN, MARGIN + 15f, borderPaint)
                y = MARGIN + 24f
            }
        }

        private fun finishCurrentPage(pdf: PdfDocument) {
            val page = currentPage ?: return
            val c = canvas ?: return
            val footerY = PAGE_HEIGHT - 18f
            c.drawLine(MARGIN, footerY - 10f, PAGE_WIDTH - MARGIN, footerY - 10f, borderPaint)
            c.drawText(
                "Seaway Technology (07065072691) • seawayreal@gmail.com",
                MARGIN,
                footerY,
                smallPaint
            )
            val pgLabel = "Page $pageNumber"
            val pgWidth = smallPaint.measureText(pgLabel)
            c.drawText(pgLabel, PAGE_WIDTH - MARGIN - pgWidth, footerY, smallPaint)
            pdf.finishPage(page)
            currentPage = null
            canvas = null
        }

        private fun ensureSpace(pdf: PdfDocument, neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 36f) {
                startNewPage(pdf, drawFullHeader = false)
            }
        }

        private fun drawContextBanner(pdf: PdfDocument) {
            val loc = req.state.location
            val hijri = req.state.hijriDate
            val anchorLabel = AppLocalization.anchorShortLabel(req.state.readingAnchor, lang)
            val anchorRise = FormatUtils.formatTime(req.state.activeAnchorBounds.riseMillis, tzId, true)
            val modeText = if (req.isYearly) strings.yearlyMovement else strings.dailyMovement
            val planetDay = AppLocalization.planetName(req.state.planetaryState.dayRuler, lang)
            val planetHour = AppLocalization.planetName(req.state.planetaryState.currentSlot.planet, lang)
            val mansion = req.state.lunarMansionState.currentMansion

            val line1 = "Location: ${loc.city}, ${loc.country} ($tzId)  •  Date/Time: ${FormatUtils.formatDateTime(req.state.activeEpochMillis, tzId)}"
            val line2 = "Hijri: ${hijri.day} ${hijri.monthNameEnglish} ${hijri.year} AH  •  Mode: $modeText  •  Anchor: $anchorLabel ($anchorRise)"
            val line3 = "Day Ruler: $planetDay  •  Hour Ruler: $planetHour  •  Lunar Mansion: #${mansion.number} ${mansion.transliteration} (${mansion.arabicName})"

            val boxH = 48f
            ensureSpace(pdf, boxH + 8f)
            val c = canvas!!
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, cardBgPaint)
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, borderPaint)

            drawClippedText(c, line1, smallPaint, MARGIN + 8f, y + 13f, CONTENT_WIDTH - 16f)
            drawClippedText(c, line2, smallPaint, MARGIN + 8f, y + 26f, CONTENT_WIDTH - 16f)
            drawClippedText(c, line3, smallPaint, MARGIN + 8f, y + 39f, CONTENT_WIDTH - 16f)
            y += boxH + 10f
        }

        private fun drawReferenceSummaryCard(pdf: PdfDocument) {
            val startStr = refWin?.let { formatWindowEndpoint(it.startMillis) } ?: "--"
            val endStr = refWin?.let { formatWindowEndpoint(it.endMillis) } ?: "--"
            val boxH = 54f
            ensureSpace(pdf, boxH + 8f)
            val c = canvas!!

            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, altRowPaint)
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, borderPaint)

            val heading = "Reference #${refItem.number}: ${refItem.arabicTitle}  —  ${refItem.latinTitle}"
            drawClippedText(c, heading, titlePaint, MARGIN + 8f, y + 16f, CONTENT_WIDTH - 16f)

            val meta = buildString {
                append("Circle Angle: ${String.format(Locale.US, "%.2f°", refDegree)}")
                append("  •  ${refItem.subtitle}")
                if (refItem.badgeText != null) {
                    append("  •  ${refItem.badgeText}")
                }
            }
            drawClippedText(c, meta, bodyPaint, MARGIN + 8f, y + 32f, CONTENT_WIDTH - 16f)
            drawClippedText(
                c,
                "${strings.startTime}: $startStr    →    ${strings.endTime}: $endStr",
                timePaint,
                MARGIN + 8f,
                y + 45f,
                CONTENT_WIDTH - 16f
            )
            y += boxH + 10f
        }

        private fun drawAspectGroupsSection(pdf: PdfDocument) {
            ensureSpace(pdf, 24f)
            val cHeading = canvas!!
            cHeading.drawText(
                "5-Aspect Breakdown for #${refItem.number} ${refItem.latinTitle} (Conjunction, Sextile, Square, Trine, Opposition)",
                MARGIN,
                y + 10f,
                sectionPaint
            )
            y += 18f

            req.aspectGroups.forEach { group ->
                val matchLines = group.matches.map { m ->
                    val target = req.items.getOrNull(m.number - 1)
                    val win = req.windows.getOrNull(m.number - 1)
                    val mStart = win?.let { formatWindowEndpoint(it.startMillis) } ?: "--"
                    val mEnd = win?.let { formatWindowEndpoint(it.endMillis) } ?: "--"
                    val deltaStr = when {
                        m.signedDelta > 0.05 -> "+${String.format(Locale.US, "%.1f°", m.signedDelta)}"
                        m.signedDelta < -0.05 -> "${String.format(Locale.US, "%.1f°", m.signedDelta)}"
                        else -> "0.0°"
                    }
                    val badge = target?.badgeText?.let { " • $it" } ?: ""
                    val title = target?.let { "${it.arabicTitle} ${it.latinTitle}" } ?: "#${m.number}"
                    "#${m.number} $title  (${String.format(Locale.US, "%.1f°", m.degree)}, $deltaStr, orb ${String.format(Locale.US, "%.2f°", m.orbDegrees)}$badge)" to
                        "${strings.startTime}: $mStart  →  ${strings.endTime}: $mEnd"
                }

                val rowHeight = 20f + (matchLines.size * 24f)
                ensureSpace(pdf, rowHeight + 6f)
                val c = canvas!!

                c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight, cardBgPaint)
                c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight, borderPaint)

                val aspectColor = aspectRgbColor(group.type)
                val aspectHeaderPaint = TextPaint(boldBodyPaint).apply {
                    color = aspectColor
                    textSize = 9.5f
                }
                val aspectLabel = AppLocalization.aspectLabel(group.type, lang)
                c.drawText(
                    "${group.type.symbol}  $aspectLabel (${group.type.arabicName}) — ${group.type.targetAngle.toInt()}°",
                    MARGIN + 8f,
                    y + 14f,
                    aspectHeaderPaint
                )

                var innerY = y + 27f
                matchLines.forEach { (lineMain, lineTime) ->
                    drawClippedText(c, lineMain, bodyPaint, MARGIN + 14f, innerY, CONTENT_WIDTH - 22f)
                    drawClippedText(c, lineTime, timePaint, MARGIN + 14f, innerY + 10.5f, CONTENT_WIDTH - 22f)
                    innerY += 24f
                }
                y += rowHeight + 6f
            }

            y += 6f
        }

        private fun drawMatrixSection(pdf: PdfDocument) {
            val filterLabel = req.aspectFilter?.let {
                " — Filtered: ${it.symbol} ${AppLocalization.aspectLabel(it, lang)} (${it.targetAngle.toInt()}°)"
            } ?: ""

            ensureSpace(pdf, 42f)
            val c0 = canvas!!
            c0.drawText(
                "Complete Aspect Table (1–$totalCount)$filterLabel",
                MARGIN,
                y + 10f,
                sectionPaint
            )
            y += 16f
            drawMatrixTableHeader()

            val visibleTypes = if (req.aspectFilter != null) {
                listOf(req.aspectFilter)
            } else {
                CelestialAspectType.entries
            }

            req.matrixRows.forEachIndexed { idx, row ->
                val desc = req.items.getOrNull(row.number - 1) ?: return@forEachIndexed
                val rowWin = req.windows.getOrNull(row.number - 1)
                val rowStart = rowWin?.let { formatWindowEndpoint(it.startMillis) } ?: "--"
                val rowEnd = rowWin?.let { formatWindowEndpoint(it.endMillis) } ?: "--"

                val aspectLines = visibleTypes.flatMap { aspectType ->
                    val matches: List<AspectMatch> = when (aspectType) {
                        CelestialAspectType.CONJUNCTION -> row.conjunction
                        CelestialAspectType.SEXTILE -> row.sextile
                        CelestialAspectType.SQUARE -> row.square
                        CelestialAspectType.TRINE -> row.trine
                        CelestialAspectType.OPPOSITION -> row.opposition
                    }
                    matches.map { m ->
                        val target = req.items.getOrNull(m.number - 1)
                        val mWin = req.windows.getOrNull(m.number - 1)
                        val mStart = mWin?.let { formatWindowEndpoint(it.startMillis, short = true) } ?: "--"
                        val mEnd = mWin?.let { formatWindowEndpoint(it.endMillis, short = true) } ?: "--"
                        val mName = target?.latinTitle ?: "#${m.number}"
                        Triple(
                            aspectType,
                            "${aspectType.symbol} ${aspectType.targetAngle.toInt()}° → #${m.number} $mName (orb ${String.format(Locale.US, "%.1f°", m.orbDegrees)})",
                            "$mStart → $mEnd"
                        )
                    }
                }

                val cardHeight = 28f + (aspectLines.size * 12f) + 6f
                if (y + cardHeight > PAGE_HEIGHT - 36f) {
                    startNewPage(pdf, drawFullHeader = false)
                    drawMatrixTableHeader()
                }

                val c = canvas!!
                if (idx % 2 == 1) {
                    c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + cardHeight, altRowPaint)
                }
                c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + cardHeight, borderPaint)

                val itemHead = "#${row.number} ${desc.arabicTitle} (${desc.latinTitle}) • ${String.format(Locale.US, "%.2f°", row.degree)}" +
                    (desc.badgeText?.let { " • $it" } ?: "")
                drawClippedText(c, itemHead, boldBodyPaint, MARGIN + 6f, y + 12f, CONTENT_WIDTH - 12f)
                drawClippedText(
                    c,
                    "${strings.startTime}: $rowStart  →  ${strings.endTime}: $rowEnd",
                    timePaint,
                    MARGIN + 6f,
                    y + 23f,
                    CONTENT_WIDTH - 12f
                )

                var lineY = y + 35f
                aspectLines.forEach { (aspectType, leftText, rightTime) ->
                    val linePaint = TextPaint(smallPaint).apply {
                        color = aspectRgbColor(aspectType)
                    }
                    drawClippedText(c, leftText, linePaint, MARGIN + 10f, lineY, 295f)
                    drawClippedText(c, rightTime, smallPaint, MARGIN + 310f, lineY, CONTENT_WIDTH - 318f)
                    lineY += 12f
                }

                y += cardHeight
            }
        }

        private fun drawMatrixTableHeader() {
            val h = 18f
            val c = canvas!!
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + h, headerBgPaint)
            val thPaint = TextPaint(smallPaint).apply {
                color = Color.WHITE
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            c.drawText("# / Item / Degree / Start → End", MARGIN + 6f, y + 12f, thPaint)
            c.drawText("Aspect Match (Start → End)", MARGIN + 310f, y + 12f, thPaint)
            y += h
        }

        private fun formatWindowEndpoint(millis: Long, short: Boolean = false): String {
            return if (req.isYearly) {
                FormatUtils.formatDateTime(millis, tzId)
            } else {
                FormatUtils.formatTime(millis, tzId, withSeconds = !short)
            }
        }

        private fun aspectRgbColor(type: CelestialAspectType): Int = when (type) {
            CelestialAspectType.CONJUNCTION -> Color.rgb(168, 120, 12)
            CelestialAspectType.SEXTILE -> Color.rgb(15, 118, 90)
            CelestialAspectType.SQUARE -> Color.rgb(194, 92, 16)
            CelestialAspectType.TRINE -> Color.rgb(28, 93, 153)
            CelestialAspectType.OPPOSITION -> Color.rgb(179, 38, 30)
        }

        private fun drawCenteredText(c: Canvas, text: String, paint: TextPaint, topY: Float) {
            val layout = StaticLayout.Builder.obtain(
                text, 0, text.length, paint, CONTENT_WIDTH.toInt()
            ).setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(1).build()
            c.save()
            c.translate(MARGIN, topY)
            layout.draw(c)
            c.restore()
        }

        private fun drawClippedText(
            c: Canvas,
            text: String,
            paint: TextPaint,
            leftX: Float,
            baselineY: Float,
            maxWidth: Float
        ) {
            val safeText = if (paint.measureText(text) <= maxWidth) {
                text
            } else {
                val count = paint.breakText(text, true, (maxWidth - 10f).coerceAtLeast(20f), null)
                text.substring(0, count.coerceAtLeast(0)) + "…"
            }
            c.drawText(safeText, leftX, baselineY, paint)
        }
    }

    private class CrossAspectPdfRenderer(
        amiriTypeface: Typeface,
        private val req: CrossAspectPdfRequest
    ) {
        private val tzId = req.state.location.timeZoneId
        private val lang = req.state.language
        private val strings = req.state.strings

        private val headerBgPaint = Paint().apply {
            color = Color.rgb(14, 27, 43)
            style = Paint.Style.FILL
        }
        private val accentBarPaint = Paint().apply {
            color = Color.rgb(224, 184, 76)
            style = Paint.Style.FILL
        }
        private val cardBgPaint = Paint().apply {
            color = Color.rgb(245, 241, 232)
            style = Paint.Style.FILL
        }
        private val altRowPaint = Paint().apply {
            color = Color.rgb(248, 249, 251)
            style = Paint.Style.FILL
        }
        private val borderPaint = Paint().apply {
            color = Color.rgb(205, 196, 178)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        private val goldTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(246, 227, 161)
            typeface = amiriTypeface
            textSize = 13f
        }
        private val headerSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(210, 222, 235)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 8.5f
        }
        private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 94, 72)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 12f
        }
        private val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(14, 27, 43)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 10.5f
        }
        private val boldBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 26, 36)
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textSize = 9f
        }
        private val smallPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(80, 92, 108)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 7.8f
        }
        private val timePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 94, 72)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 7.8f
        }

        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var y = MARGIN

        fun renderAll(pdf: PdfDocument) {
            startNewPage(pdf, drawFullHeader = true)
            drawContextBanner(pdf)
            drawLiveComparisonCard(pdf)
            drawEventsList(pdf)
            finishCurrentPage(pdf)
        }

        private fun startNewPage(pdf: PdfDocument, drawFullHeader: Boolean) {
            finishCurrentPage(pdf)
            pageNumber += 1
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = pdf.startPage(info)
            currentPage = page
            val c = page.canvas
            canvas = c
            c.drawColor(Color.WHITE)

            if (drawFullHeader) {
                val headerHeight = 82f
                c.drawRect(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + headerHeight, headerBgPaint)
                c.drawRect(MARGIN, MARGIN + headerHeight, PAGE_WIDTH - MARGIN, MARGIN + headerHeight + 2.5f, accentBarPaint)

                drawCenteredText(c, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", goldTextPaint, MARGIN + 6f)
                drawCenteredText(c, "اللهم صل على سيدنا محمد واله وسلم رفيع درجة ودود", goldTextPaint.apply { textSize = 11f }, MARGIN + 26f)
                goldTextPaint.textSize = 13f
                drawCenteredText(
                    c,
                    "Noor Falak • Seaway Technology (07065072691) • seawayreal@gmail.com",
                    headerSubPaint,
                    MARGIN + 47f
                )
                drawCenteredText(
                    c,
                    req.title,
                    headerSubPaint.apply {
                        color = Color.WHITE
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textSize = 10f
                    },
                    MARGIN + 62f
                )
                headerSubPaint.color = Color.rgb(210, 222, 235)
                headerSubPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                headerSubPaint.textSize = 8.5f
                y = MARGIN + headerHeight + 12f
            } else {
                c.drawText("${req.title}  —  Page $pageNumber", MARGIN, MARGIN + 10f, smallPaint)
                c.drawLine(MARGIN, MARGIN + 15f, PAGE_WIDTH - MARGIN, MARGIN + 15f, borderPaint)
                y = MARGIN + 24f
            }
        }

        private fun finishCurrentPage(pdf: PdfDocument) {
            val page = currentPage ?: return
            val c = canvas ?: return
            val footerY = PAGE_HEIGHT - 18f
            c.drawLine(MARGIN, footerY - 10f, PAGE_WIDTH - MARGIN, footerY - 10f, borderPaint)
            c.drawText("Seaway Technology (07065072691) • seawayreal@gmail.com", MARGIN, footerY, smallPaint)
            val pgLabel = "Page $pageNumber"
            c.drawText(pgLabel, PAGE_WIDTH - MARGIN - smallPaint.measureText(pgLabel), footerY, smallPaint)
            pdf.finishPage(page)
            currentPage = null
            canvas = null
        }

        private fun ensureSpace(pdf: PdfDocument, neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 36f) {
                startNewPage(pdf, drawFullHeader = false)
            }
        }

        private fun drawContextBanner(pdf: PdfDocument) {
            val loc = req.state.location
            val hijri = req.state.hijriDate
            val anchorLabel = AppLocalization.anchorShortLabel(req.state.readingAnchor, lang)
            val anchorRise = FormatUtils.formatTime(req.state.activeAnchorBounds.riseMillis, tzId, true)
            val modeText = if (req.isYearly) strings.yearlyMovement else strings.dailyMovement
            val planetDay = AppLocalization.planetName(req.state.planetaryState.dayRuler, lang)
            val planetHour = AppLocalization.planetName(req.state.planetaryState.currentSlot.planet, lang)
            val mansion = req.state.lunarMansionState.currentMansion

            val boxH = 48f
            ensureSpace(pdf, boxH + 8f)
            val c = canvas!!
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, cardBgPaint)
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, borderPaint)

            drawClippedText(c, "Location: ${loc.city}, ${loc.country} ($tzId)  •  Date/Time: ${FormatUtils.formatDateTime(req.state.activeEpochMillis, tzId)}", smallPaint, MARGIN + 8f, y + 13f, CONTENT_WIDTH - 16f)
            drawClippedText(c, "Hijri: ${hijri.day} ${hijri.monthNameEnglish} ${hijri.year} AH  •  Mode: $modeText  •  Anchor: $anchorLabel ($anchorRise)", smallPaint, MARGIN + 8f, y + 26f, CONTENT_WIDTH - 16f)
            drawClippedText(c, "Day Ruler: $planetDay  •  Hour Ruler: $planetHour  •  Lunar Mansion: #${mansion.number} ${mansion.transliteration}", smallPaint, MARGIN + 8f, y + 39f, CONTENT_WIDTH - 16f)
            y += boxH + 10f
        }

        private fun drawLiveComparisonCard(pdf: PdfDocument) {
            val live = req.liveComparison ?: return
            val nDesc = req.items.getOrNull(live.normalItemNumber - 1) ?: return
            val hDesc = req.items.getOrNull(live.houseSlot.itemNumber - 1) ?: return
            val boxH = 56f
            ensureSpace(pdf, boxH + 8f)
            val c = canvas!!
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, altRowPaint)
            c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH, borderPaint)

            val aspectStr = "${live.nearestAspectType.symbol} ${AppLocalization.aspectLabel(live.nearestAspectType, lang)} (orb ${String.format(Locale.US, "%.2f°", live.orbToNearestAspect)})"
            val statusStr = if (live.isInAspectOrb) "IN ASPECT ORB NOW" else "Current Separation: ${String.format(Locale.US, "%.1f°", live.signedDeltaDegrees)}"
            drawClippedText(c, "Live Normal ↔ 12 Houses Aspect: $aspectStr  •  $statusStr", titlePaint, MARGIN + 8f, y + 15f, CONTENT_WIDTH - 16f)
            drawClippedText(c, "Normal: #${nDesc.number} ${nDesc.arabicTitle} (${nDesc.latinTitle}) • ${String.format(Locale.US, "%.1f°", live.normalDegree)}   ↔   House ${live.houseNumber} (Step ${live.houseSlot.stepIndexInHouse + 1}/${live.houseSlot.totalStepsInHouse}): #${hDesc.number} ${hDesc.arabicTitle} (${hDesc.latinTitle}) • ${String.format(Locale.US, "%.1f°", live.houseItemDegree)}", boldBodyPaint, MARGIN + 8f, y + 31f, CONTENT_WIDTH - 16f)
            drawClippedText(c, "Simultaneous Overlap: ${formatEndpoint(live.overlapStartMillis)}  →  ${formatEndpoint(live.overlapEndMillis)}", timePaint, MARGIN + 8f, y + 45f, CONTENT_WIDTH - 16f)
            y += boxH + 10f
        }

        private fun drawEventsList(pdf: PdfDocument) {
            val filtered = req.events.filter { ev ->
                (req.aspectFilter == null || ev.aspectType == req.aspectFilter) &&
                    (req.houseFilter == null || ev.houseNumber == req.houseFilter)
            }
            ensureSpace(pdf, 24f)
            canvas!!.drawText(
                "Normal Reading ↔ 12 Houses Simultaneous Aspects (${filtered.size} windows)",
                MARGIN,
                y + 10f,
                sectionPaint
            )
            y += 18f

            filtered.forEachIndexed { idx, ev ->
                val nDesc = req.items.getOrNull(ev.normalItemNumber - 1) ?: return@forEachIndexed
                val hDesc = req.items.getOrNull(ev.houseSlot.itemNumber - 1) ?: return@forEachIndexed
                val rowH = 44f
                ensureSpace(pdf, rowH + 4f)
                val c = canvas!!
                c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, if (idx % 2 == 0) cardBgPaint else altRowPaint)
                c.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, borderPaint)

                val aspectPaint = TextPaint(boldBodyPaint).apply {
                    color = when (ev.aspectType) {
                        CelestialAspectType.CONJUNCTION -> Color.rgb(168, 120, 12)
                        CelestialAspectType.SEXTILE -> Color.rgb(15, 118, 90)
                        CelestialAspectType.SQUARE -> Color.rgb(194, 92, 16)
                        CelestialAspectType.TRINE -> Color.rgb(28, 93, 153)
                        CelestialAspectType.OPPOSITION -> Color.rgb(179, 38, 30)
                    }
                }
                val liveTag = if (ev.isLiveNow) " [LIVE]" else ""
                drawClippedText(
                    c,
                    "${ev.aspectType.symbol} ${AppLocalization.aspectLabel(ev.aspectType, lang)} (${ev.aspectType.targetAngle.toInt()}°) • orb ${String.format(Locale.US, "%.2f°", ev.orbDegrees)}$liveTag",
                    aspectPaint,
                    MARGIN + 8f,
                    y + 12f,
                    290f
                )
                drawClippedText(
                    c,
                    "${formatEndpoint(ev.overlapStartMillis)} → ${formatEndpoint(ev.overlapEndMillis)}",
                    timePaint,
                    MARGIN + 302f,
                    y + 12f,
                    CONTENT_WIDTH - 310f
                )
                drawClippedText(
                    c,
                    "Normal: #${nDesc.number} ${nDesc.arabicTitle} ${nDesc.latinTitle} (${String.format(Locale.US, "%.1f°", ev.normalDegree)})",
                    boldBodyPaint,
                    MARGIN + 8f,
                    y + 25f,
                    CONTENT_WIDTH - 16f
                )
                drawClippedText(
                    c,
                    "12-House (H${ev.houseNumber} Step ${ev.houseSlot.stepIndexInHouse + 1}/${ev.houseSlot.totalStepsInHouse}): #${hDesc.number} ${hDesc.arabicTitle} ${hDesc.latinTitle} (${String.format(Locale.US, "%.1f°", ev.houseItemDegree)})",
                    smallPaint,
                    MARGIN + 8f,
                    y + 37f,
                    CONTENT_WIDTH - 16f
                )
                y += rowH + 4f
            }
        }

        private fun formatEndpoint(millis: Long): String {
            return if (req.isYearly) {
                FormatUtils.formatDateTime(millis, tzId)
            } else {
                FormatUtils.formatTime(millis, tzId, withSeconds = true)
            }
        }

        private fun drawCenteredText(c: Canvas, text: String, paint: TextPaint, topY: Float) {
            val layout = StaticLayout.Builder.obtain(
                text, 0, text.length, paint, CONTENT_WIDTH.toInt()
            ).setAlignment(Layout.Alignment.ALIGN_CENTER).setMaxLines(1).build()
            c.save()
            c.translate(MARGIN, topY)
            layout.draw(c)
            c.restore()
        }

        private fun drawClippedText(
            c: Canvas,
            text: String,
            paint: TextPaint,
            leftX: Float,
            baselineY: Float,
            maxWidth: Float
        ) {
            val safeText = if (paint.measureText(text) <= maxWidth) {
                text
            } else {
                val count = paint.breakText(text, true, (maxWidth - 10f).coerceAtLeast(20f), null)
                text.substring(0, count.coerceAtLeast(0)) + "…"
            }
            c.drawText(safeText, leftX, baselineY, paint)
        }
    }
}
