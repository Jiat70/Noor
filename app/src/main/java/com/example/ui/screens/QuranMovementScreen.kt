package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLocalization
import com.example.data.QuranSurahCatalog
import com.example.data.SurahInfo
import com.example.data.SurahTextState
import com.example.domain.engine.AspectTableEngine
import com.example.domain.model.CelestialAspectType
import com.example.domain.model.ReadingAnchor
import com.example.ui.MovementMode
import com.example.ui.NoorFalakUiState
import com.example.ui.components.AspectItemDescriptor
import com.example.ui.components.RiseAnchorSelectorRow
import com.example.ui.components.celestialAspectTableItems
import com.example.ui.components.rememberAspectPdfActions
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.text.style.TextOverflow
import com.example.domain.engine.ElectionalHousesEngine
import com.example.domain.engine.NormalHouseAspectEngine
import com.example.ui.components.electionalHousesTableItems
import com.example.ui.components.normalVsHouseAspectItems
import com.example.ui.components.rememberCrossAspectPdfActions
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.util.AspectPdfRequest
import com.example.ui.util.CrossAspectPdfRequest
import com.example.ui.util.FormatUtils

private enum class QuranSectionView {
    MOVEMENT,
    ELECTIONAL_HOUSES,
    NORMAL_VS_HOUSES_ASPECT,
    ASPECT_TABLE
}

@Composable
fun QuranMovementScreen(
    state: NoorFalakUiState,
    headerContent: @Composable () -> Unit,
    onModeChange: (MovementMode) -> Unit,
    onAnchorChange: (ReadingAnchor) -> Unit,
    onToggleSurahExpanded: (Int) -> Unit,
    onRetrySurah: (Int) -> Unit,
    onDownloadAllOffline: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = state.strings
    val tzId = state.location.timeZoneId
    val isYearly = state.quranMode == MovementMode.YEARLY
    val activeWindow = state.activeSurahWindow
    val activeSurah = state.activeSurahInfo
    val allWindows = if (isYearly) state.allYearlySurahWindows else state.allDailySurahWindows

    var searchQuery by remember { mutableStateOf("") }
    var arabicFontSizeSp by remember { mutableFloatStateOf(24f) }
    var sectionView by rememberSaveable { mutableStateOf(QuranSectionView.MOVEMENT) }
    var aspectRefSurah by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedAspectFilter by remember { mutableStateOf<CelestialAspectType?>(null) }
    var aspectSearchQuery by remember { mutableStateOf("") }
    var selectedHouseFilter by rememberSaveable { mutableStateOf<Int?>(null) }
    var housesSearchQuery by remember { mutableStateOf("") }
    var expandedHouseItemKey by rememberSaveable { mutableStateOf<String?>(null) }
    var crossAspectFilter by remember { mutableStateOf<CelestialAspectType?>(null) }
    var crossHouseFilter by rememberSaveable { mutableStateOf<Int?>(null) }
    var crossSearchQuery by remember { mutableStateOf("") }

    val effectiveAspectRef = aspectRefSurah ?: activeSurah.number
    val surahDescriptors = remember(state.language) {
        QuranSurahCatalog.ALL_SURAHS.map {
            AspectItemDescriptor(
                number = it.number,
                arabicTitle = it.arabicName,
                latinTitle = it.transliteration,
                subtitle = it.meaning(state.language),
                badgeText = "${it.ayahCount} Ayat"
            )
        }
    }
    val surahMatrix = remember { AspectTableEngine.buildMatrix(AspectTableEngine.QURAN_COUNT) }
    val surahAspectGroups = remember(effectiveAspectRef) {
        AspectTableEngine.computeAspectsForItem(effectiveAspectRef, AspectTableEngine.QURAN_COUNT)
    }
    val periodStart = if (isYearly) state.activeYearlyStartMillis else state.activeAnchorBounds.riseMillis
    val periodEnd = if (isYearly) state.activeYearlyEndMillis else state.activeAnchorBounds.nextRiseMillis
    val quranHouseSchedules = remember(state.activeEpochMillis, periodStart, periodEnd) {
        ElectionalHousesEngine.buildSchedule(
            epochMillis = state.activeEpochMillis,
            periodStartMillis = periodStart,
            periodEndMillis = periodEnd,
            totalItemCount = AspectTableEngine.QURAN_COUNT
        )
    }
    val liveCrossComparison = remember(state.activeEpochMillis, activeWindow, quranHouseSchedules) {
        NormalHouseAspectEngine.computeLiveComparison(
            epochMillis = state.activeEpochMillis,
            totalCount = AspectTableEngine.QURAN_COUNT,
            activeNormalWindow = activeWindow,
            houseSchedules = quranHouseSchedules
        )
    }
    val crossAspectEvents = remember(state.activeEpochMillis, allWindows, quranHouseSchedules) {
        NormalHouseAspectEngine.computeSimultaneousAspects(
            epochMillis = state.activeEpochMillis,
            totalCount = AspectTableEngine.QURAN_COUNT,
            normalWindows = allWindows,
            houseSchedules = quranHouseSchedules
        )
    }
    val pdfActions = rememberAspectPdfActions(
        requestProvider = {
            AspectPdfRequest(
                title = "${strings.quranMovementTab} — ${strings.aspectTableTab} (114 Surahs)",
                isQuran = true,
                items = surahDescriptors,
                referenceNumber = effectiveAspectRef,
                aspectGroups = surahAspectGroups,
                matrixRows = surahMatrix,
                windows = allWindows,
                isYearly = isYearly,
                aspectFilter = selectedAspectFilter,
                state = state
            )
        },
        onMessage = onShowMessage
    )
    val crossPdfActions = rememberCrossAspectPdfActions(
        requestProvider = {
            CrossAspectPdfRequest(
                title = "${strings.quranMovementTab} — ${strings.normalVsHousesAspectTab} (114 Surahs)",
                isQuran = true,
                items = surahDescriptors,
                liveComparison = liveCrossComparison,
                events = crossAspectEvents,
                isYearly = isYearly,
                aspectFilter = crossAspectFilter,
                houseFilter = crossHouseFilter,
                state = state
            )
        },
        onMessage = onShowMessage
    )

    val filteredSurahs = remember(searchQuery, state.language) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            QuranSurahCatalog.ALL_SURAHS
        } else {
            QuranSurahCatalog.ALL_SURAHS.filter {
                it.number.toString() == q ||
                    it.transliteration.contains(q, ignoreCase = true) ||
                    it.englishMeaning.contains(q, ignoreCase = true) ||
                    it.meaning(state.language).contains(q, ignoreCase = true) ||
                    it.arabicName.contains(q)
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "header") {
            headerContent()
        }

        item(key = "quran_mode_selector") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isYearly,
                        onClick = { onModeChange(MovementMode.DAILY) },
                        label = {
                            Text(
                                text = strings.dailyMovement,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_daily_chip")
                    )
                    FilterChip(
                        selected = isYearly,
                        onClick = { onModeChange(MovementMode.YEARLY) },
                        label = {
                            Text(
                                text = strings.yearlyMovement,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_yearly_chip")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                RiseAnchorSelectorRow(
                    selectedAnchor = state.readingAnchor,
                    language = state.language,
                    allRiseBounds = state.allRiseBounds,
                    timeZoneId = tzId,
                    onSelectAnchor = onAnchorChange,
                    testTagPrefix = "quran_anchor"
                )

                val anchorDesc = AppLocalization.anchorStartDescription(
                    state.readingAnchor, isYearly, state.language
                )
                val anchorTimeText = if (isYearly) {
                    FormatUtils.formatDateTime(state.activeYearlyStartMillis, tzId)
                } else {
                    FormatUtils.formatTime(state.activeAnchorBounds.riseMillis, tzId)
                }
                Text(
                    text = "$anchorDesc • $anchorTimeText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "view_movement") {
                        FilterChip(
                            selected = sectionView == QuranSectionView.MOVEMENT,
                            onClick = { sectionView = QuranSectionView.MOVEMENT },
                            label = { Text(strings.movementListTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("quran_view_movement_chip")
                        )
                    }
                    item(key = "view_houses") {
                        FilterChip(
                            selected = sectionView == QuranSectionView.ELECTIONAL_HOUSES,
                            onClick = { sectionView = QuranSectionView.ELECTIONAL_HOUSES },
                            label = { Text(strings.electionalHousesTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("quran_view_houses_chip")
                        )
                    }
                    item(key = "view_cross_aspect") {
                        FilterChip(
                            selected = sectionView == QuranSectionView.NORMAL_VS_HOUSES_ASPECT,
                            onClick = { sectionView = QuranSectionView.NORMAL_VS_HOUSES_ASPECT },
                            label = { Text(strings.normalVsHousesAspectTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.testTag("quran_view_cross_aspect_chip")
                        )
                    }
                    item(key = "view_aspect") {
                        FilterChip(
                            selected = sectionView == QuranSectionView.ASPECT_TABLE,
                            onClick = { sectionView = QuranSectionView.ASPECT_TABLE },
                            label = { Text("${strings.aspectTableTab} (☌ ⚹ □ △ ☍)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f),
                                selectedLabelColor = MaterialTheme.colorScheme.tertiary
                            ),
                            modifier = Modifier.testTag("quran_view_aspect_chip")
                        )
                    }
                }
            }
        }

        when (sectionView) {
            QuranSectionView.NORMAL_VS_HOUSES_ASPECT -> {
                normalVsHouseAspectItems(
                    keyPrefix = "quran",
                    title = "${strings.quranMovementTab} — ${strings.normalVsHousesAspectTab}",
                    subtitle = "Conjunction 0°, Sextile 60°, Square 90°, Trine 120°, Opposition 180° between Normal Reading (1–114) & 12 Houses Reading (+9 sequence)",
                    items = surahDescriptors,
                    liveComparison = liveCrossComparison,
                    events = crossAspectEvents,
                    selectedAspectFilter = crossAspectFilter,
                    selectedHouseFilter = crossHouseFilter,
                    searchQuery = crossSearchQuery,
                    isYearly = isYearly,
                    timeZoneId = tzId,
                    language = state.language,
                    searchPlaceholder = "${strings.searchPlaceholder} (Surah 1–114 or House 1–12)",
                    isExportingPdf = crossPdfActions.isExporting,
                    onSelectAspectFilter = { crossAspectFilter = it },
                    onSelectHouseFilter = { crossHouseFilter = it },
                    onSearchQueryChange = { crossSearchQuery = it },
                    onDownloadPdf = crossPdfActions.downloadPdf,
                    onSharePdf = crossPdfActions.sharePdf
                )
            }

            QuranSectionView.ASPECT_TABLE -> {
                celestialAspectTableItems(
                    keyPrefix = "quran",
                    title = "${strings.quranMovementTab} — ${strings.aspectTableTab}",
                    subtitle = "114 Surahs (360° Cycle) • Conjunction 0°, Sextile 60°, Square 90°, Trine 120°, Opposition 180°",
                    items = surahDescriptors,
                    activeNumber = activeSurah.number,
                    selectedRefNumber = effectiveAspectRef,
                    selectedAspectFilter = selectedAspectFilter,
                    searchQuery = aspectSearchQuery,
                    aspectGroups = surahAspectGroups,
                    matrixRows = surahMatrix,
                    windows = allWindows,
                    isYearly = isYearly,
                    timeZoneId = tzId,
                    language = state.language,
                    searchPlaceholder = "${strings.searchPlaceholder} (Surah 1–114)",
                    isExportingPdf = pdfActions.isExporting,
                    onSelectReference = { aspectRefSurah = it },
                    onSelectAspectFilter = { selectedAspectFilter = it },
                    onSearchQueryChange = { aspectSearchQuery = it },
                    onDownloadPdf = pdfActions.downloadPdf,
                    onSharePdf = pdfActions.sharePdf
                )
            }

            QuranSectionView.ELECTIONAL_HOUSES -> {
                electionalHousesTableItems(
                    keyPrefix = "quran",
                    title = "${strings.quranMovementTab} — ${strings.electionalHousesTab}",
                    subtitle = "12 Houses Sequence Reading (House 1: 1, 10, 19… 109 • Step +9) • Separate from Normal Reading",
                    correspondenceHeader = "12-House Qur'an Sequence",
                    schedules = quranHouseSchedules,
                    items = surahDescriptors,
                    selectedHouseFilter = selectedHouseFilter,
                    searchQuery = housesSearchQuery,
                    isYearly = isYearly,
                    timeZoneId = tzId,
                    language = state.language,
                    searchPlaceholder = "${strings.searchPlaceholder} (House 1–12, topic, or Surah)",
                    onSelectHouseFilter = { selectedHouseFilter = it },
                    onSearchQueryChange = { housesSearchQuery = it },
                    expandedItemKey = expandedHouseItemKey,
                    onToggleItemExpanded = { key, surahNum ->
                        val nextKey = if (expandedHouseItemKey == key) null else key
                        expandedHouseItemKey = nextKey
                        if (nextKey != null && state.surahTexts[surahNum] == null) {
                            onRetrySurah(surahNum)
                        }
                    },
                    activeActionLabel = { expanded ->
                        if (expanded) strings.hideSurahText else strings.readFullSurah
                    },
                    expandedItemContent = { surahNum ->
                        val surah = QuranSurahCatalog.ALL_SURAHS.getOrNull(surahNum - 1)
                        if (surah != null) {
                            SurahArabicTextPanel(
                                surah = surah,
                                textState = state.surahTexts[surahNum],
                                arabicFontSizeSp = arabicFontSizeSp,
                                onFontSizeDelta = { delta ->
                                    arabicFontSizeSp = (arabicFontSizeSp + delta).coerceIn(18f, 36f)
                                },
                                onRetry = { onRetrySurah(surahNum) }
                            )
                        }
                    }
                )
            }

            QuranSectionView.MOVEMENT -> {
        // Featured Active Surah Hero Card
        item(key = "active_surah_card") {
            val isHeroExpanded = state.expandedSurahNumber == activeSurah.number
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${strings.movementListTab} • Surah ${activeSurah.number} / 114 • ${if (activeSurah.isMakki) "Makki" else "Madani"} • ${activeSurah.ayahCount} Ayat",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = FormatUtils.formatCountdown(activeWindow.remainingMillis),
                            fontFamily = CinzelFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = activeSurah.arabicName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${activeSurah.transliteration} — ${activeSurah.meaning(state.language)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { activeWindow.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = strings.startTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isYearly) {
                                    FormatUtils.formatDateTime(activeWindow.startMillis, tzId)
                                } else {
                                    FormatUtils.formatTime(activeWindow.startMillis, tzId, withSeconds = true)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = strings.endTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isYearly) {
                                    FormatUtils.formatDateTime(activeWindow.endMillis, tzId)
                                } else {
                                    FormatUtils.formatTime(activeWindow.endMillis, tzId, withSeconds = true)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onToggleSurahExpanded(activeSurah.number) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("active_surah_read_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isHeroExpanded) strings.hideSurahText else strings.readFullSurah)
                    }

                    AnimatedVisibility(
                        visible = isHeroExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        SurahArabicTextPanel(
                            surah = activeSurah,
                            textState = state.surahTexts[activeSurah.number],
                            arabicFontSizeSp = arabicFontSizeSp,
                            onFontSizeDelta = { delta ->
                                arabicFontSizeSp = (arabicFontSizeSp + delta).coerceIn(18f, 36f)
                            },
                            onRetry = { onRetrySurah(activeSurah.number) }
                        )
                    }
                }
            }
        }

        // Search & Offline Cache Control
        item(key = "surah_search_bar") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("${strings.searchPlaceholder} (1–114, Al-Fatihah, Yasin...)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("surah_search_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.cachedSurahCount} / 114 ${strings.cachedSurahsCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val progress = state.prefetchProgress
                    if (progress != null) {
                        Text(
                            text = "Downloading ${progress.first}/114...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (state.cachedSurahCount < 114) {
                        OutlinedButton(
                            onClick = onDownloadAllOffline,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("cache_all_surahs_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.downloadOfflineQuran, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // All 114 Surahs Touchable Drop-Down List with Start & End Time
        itemsIndexed(filteredSurahs, key = { _, item -> item.number }) { _, surah ->
            val win = allWindows.getOrNull(surah.number - 1)
            val isActive = surah.number == activeSurah.number
            val isExpanded = state.expandedSurahNumber == surah.number

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onToggleSurahExpanded(surah.number) }
                    .testTag("surah_row_${surah.number}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${surah.number}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = surah.arabicName,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = surah.transliteration,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = surah.meaning(state.language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (win != null) {
                                val timeSpan = if (isYearly) {
                                    "${FormatUtils.formatDateTime(win.startMillis, tzId)} → ${FormatUtils.formatDateTime(win.endMillis, tzId)}"
                                } else {
                                    "${FormatUtils.formatTime(win.startMillis, tzId, true)} → ${FormatUtils.formatTime(win.endMillis, tzId, true)}"
                                }
                                Text(
                                    text = "$timeSpan • ${surah.ayahCount} Ayat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = strings.readFullSurah,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        SurahArabicTextPanel(
                            surah = surah,
                            textState = state.surahTexts[surah.number],
                            arabicFontSizeSp = arabicFontSizeSp,
                            onFontSizeDelta = { delta ->
                                arabicFontSizeSp = (arabicFontSizeSp + delta).coerceIn(18f, 36f)
                            },
                            onRetry = { onRetrySurah(surah.number) }
                        )
                    }
                }
            }
        }
            }
        }
    }
}

@Composable
fun SurahArabicTextPanel(
    surah: SurahInfo,
    textState: SurahTextState?,
    arabicFontSizeSp: Float,
    onFontSizeDelta: (Float) -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.padding(top = 12.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(8.dp))

        // Arabic text size controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${surah.transliteration} (${surah.ayahCount} Ayat)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onFontSizeDelta(-2f) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease Arabic font size", modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "${arabicFontSizeSp.toInt()}sp",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = { onFontSizeDelta(2f) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase Arabic font size", modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (textState) {
            null, is SurahTextState.Loading -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Loading full Arabic Surah...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            is SurahTextState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = textState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onRetry) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retry")
                    }
                }
            }

            is SurahTextState.Ready -> {
                Surface(
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (surah.number != 1 && surah.number != 9) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (arabicFontSizeSp + 2f).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val fullJoined = buildString {
                                textState.ayahs.forEachIndexed { idx, ayah ->
                                    append(ayah)
                                    append(" ﴿")
                                    append(FormatUtils.toArabicIndicDigits(idx + 1))
                                    append("﴾ ")
                                }
                            }

                            Text(
                                text = fullJoined,
                                fontFamily = AmiriFontFamily,
                                fontSize = arabicFontSizeSp.sp,
                                lineHeight = (arabicFontSizeSp * 1.75f).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
