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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLocalization
import com.example.data.AsmaName
import com.example.data.AsmaUlHusnaRepository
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

private enum class AsmaSectionView {
    MOVEMENT,
    ELECTIONAL_HOUSES,
    NORMAL_VS_HOUSES_ASPECT,
    ASPECT_TABLE
}

@Composable
fun AsmaUlHusnaScreen(
    state: NoorFalakUiState,
    headerContent: @Composable () -> Unit,
    onModeChange: (MovementMode) -> Unit,
    onAnchorChange: (ReadingAnchor) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = state.strings
    val tzId = state.location.timeZoneId
    val isYearly = state.asmaMode == MovementMode.YEARLY
    val activeWindow = state.activeAsmaWindow
    val activeName = state.activeAsmaName
    val allWindows = if (isYearly) state.allYearlyAsmaWindows else state.allDailyAsmaWindows

    var searchQuery by remember { mutableStateOf("") }
    var expandedNameNumber by remember { mutableStateOf<Int?>(null) }
    var sectionView by rememberSaveable { mutableStateOf(AsmaSectionView.MOVEMENT) }
    var aspectRefName by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedAspectFilter by remember { mutableStateOf<CelestialAspectType?>(null) }
    var aspectSearchQuery by remember { mutableStateOf("") }
    var selectedHouseFilter by rememberSaveable { mutableStateOf<Int?>(null) }
    var housesSearchQuery by remember { mutableStateOf("") }
    var expandedHouseItemKey by rememberSaveable { mutableStateOf<String?>(null) }
    var crossAspectFilter by remember { mutableStateOf<CelestialAspectType?>(null) }
    var crossHouseFilter by rememberSaveable { mutableStateOf<Int?>(null) }
    var crossSearchQuery by remember { mutableStateOf("") }

    val effectiveAspectRef = aspectRefName ?: activeName.number
    val asmaDescriptors = remember(state.language) {
        AsmaUlHusnaRepository.ALL_NAMES.map {
            AspectItemDescriptor(
                number = it.number,
                arabicTitle = it.arabic,
                latinTitle = it.transliteration,
                subtitle = it.meaning(state.language),
                badgeText = "Abjad ${it.abjadWithoutAl.totalValue}"
            )
        }
    }
    val asmaMatrix = remember { AspectTableEngine.buildMatrix(AspectTableEngine.ASMA_COUNT) }
    val asmaAspectGroups = remember(effectiveAspectRef) {
        AspectTableEngine.computeAspectsForItem(effectiveAspectRef, AspectTableEngine.ASMA_COUNT)
    }
    val periodStart = if (isYearly) state.activeYearlyStartMillis else state.activeAnchorBounds.riseMillis
    val periodEnd = if (isYearly) state.activeYearlyEndMillis else state.activeAnchorBounds.nextRiseMillis
    val asmaHouseSchedules = remember(state.activeEpochMillis, periodStart, periodEnd) {
        ElectionalHousesEngine.buildSchedule(
            epochMillis = state.activeEpochMillis,
            periodStartMillis = periodStart,
            periodEndMillis = periodEnd,
            totalItemCount = AspectTableEngine.ASMA_COUNT
        )
    }
    val liveCrossComparison = remember(state.activeEpochMillis, activeWindow, asmaHouseSchedules) {
        NormalHouseAspectEngine.computeLiveComparison(
            epochMillis = state.activeEpochMillis,
            totalCount = AspectTableEngine.ASMA_COUNT,
            activeNormalWindow = activeWindow,
            houseSchedules = asmaHouseSchedules
        )
    }
    val crossAspectEvents = remember(state.activeEpochMillis, allWindows, asmaHouseSchedules) {
        NormalHouseAspectEngine.computeSimultaneousAspects(
            epochMillis = state.activeEpochMillis,
            totalCount = AspectTableEngine.ASMA_COUNT,
            normalWindows = allWindows,
            houseSchedules = asmaHouseSchedules
        )
    }
    val pdfActions = rememberAspectPdfActions(
        requestProvider = {
            AspectPdfRequest(
                title = "${strings.names99Tab} — ${strings.aspectTableTab} (99 Names)",
                isQuran = false,
                items = asmaDescriptors,
                referenceNumber = effectiveAspectRef,
                aspectGroups = asmaAspectGroups,
                matrixRows = asmaMatrix,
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
                title = "${strings.names99Tab} — ${strings.normalVsHousesAspectTab} (99 Names)",
                isQuran = false,
                items = asmaDescriptors,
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

    val filteredNames = remember(searchQuery, state.language) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            AsmaUlHusnaRepository.ALL_NAMES
        } else {
            AsmaUlHusnaRepository.ALL_NAMES.filter {
                it.number.toString() == q ||
                    it.transliteration.contains(q, ignoreCase = true) ||
                    it.englishMeaning.contains(q, ignoreCase = true) ||
                    it.meaning(state.language).contains(q, ignoreCase = true) ||
                    it.arabic.contains(q) ||
                    it.abjadWithoutAl.totalValue.toString() == q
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

        item(key = "asma_mode_selector") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isYearly,
                        onClick = { onModeChange(MovementMode.DAILY) },
                        label = { Text(strings.dailyMovement, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("asma_daily_chip")
                    )
                    FilterChip(
                        selected = isYearly,
                        onClick = { onModeChange(MovementMode.YEARLY) },
                        label = { Text(strings.yearlyMovement, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("asma_yearly_chip")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                RiseAnchorSelectorRow(
                    selectedAnchor = state.readingAnchor,
                    language = state.language,
                    allRiseBounds = state.allRiseBounds,
                    timeZoneId = tzId,
                    onSelectAnchor = onAnchorChange,
                    testTagPrefix = "asma_anchor"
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
                            selected = sectionView == AsmaSectionView.MOVEMENT,
                            onClick = { sectionView = AsmaSectionView.MOVEMENT },
                            label = { Text(strings.movementListTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("asma_view_movement_chip")
                        )
                    }
                    item(key = "view_houses") {
                        FilterChip(
                            selected = sectionView == AsmaSectionView.ELECTIONAL_HOUSES,
                            onClick = { sectionView = AsmaSectionView.ELECTIONAL_HOUSES },
                            label = { Text(strings.electionalHousesTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.testTag("asma_view_houses_chip")
                        )
                    }
                    item(key = "view_cross_aspect") {
                        FilterChip(
                            selected = sectionView == AsmaSectionView.NORMAL_VS_HOUSES_ASPECT,
                            onClick = { sectionView = AsmaSectionView.NORMAL_VS_HOUSES_ASPECT },
                            label = { Text(strings.normalVsHousesAspectTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("asma_view_cross_aspect_chip")
                        )
                    }
                    item(key = "view_aspect") {
                        FilterChip(
                            selected = sectionView == AsmaSectionView.ASPECT_TABLE,
                            onClick = { sectionView = AsmaSectionView.ASPECT_TABLE },
                            label = { Text("${strings.aspectTableTab} (☌ ⚹ □ △ ☍)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f),
                                selectedLabelColor = MaterialTheme.colorScheme.tertiary
                            ),
                            modifier = Modifier.testTag("asma_view_aspect_chip")
                        )
                    }
                }
            }
        }

        when (sectionView) {
            AsmaSectionView.NORMAL_VS_HOUSES_ASPECT -> {
                normalVsHouseAspectItems(
                    keyPrefix = "asma",
                    title = "${strings.names99Tab} — ${strings.normalVsHousesAspectTab}",
                    subtitle = "Conjunction 0°, Sextile 60°, Square 90°, Trine 120°, Opposition 180° between Normal Reading (1–99) & 12 Houses Reading (+9 sequence)",
                    items = asmaDescriptors,
                    liveComparison = liveCrossComparison,
                    events = crossAspectEvents,
                    selectedAspectFilter = crossAspectFilter,
                    selectedHouseFilter = crossHouseFilter,
                    searchQuery = crossSearchQuery,
                    isYearly = isYearly,
                    timeZoneId = tzId,
                    language = state.language,
                    searchPlaceholder = "${strings.searchPlaceholder} (Name 1–99, House 1–12, or Abjad)",
                    isExportingPdf = crossPdfActions.isExporting,
                    onSelectAspectFilter = { crossAspectFilter = it },
                    onSelectHouseFilter = { crossHouseFilter = it },
                    onSearchQueryChange = { crossSearchQuery = it },
                    onDownloadPdf = crossPdfActions.downloadPdf,
                    onSharePdf = crossPdfActions.sharePdf
                )
            }

            AsmaSectionView.ASPECT_TABLE -> {
                celestialAspectTableItems(
                    keyPrefix = "asma",
                    title = "${strings.names99Tab} — ${strings.aspectTableTab}",
                    subtitle = "99 Names (360° Cycle) • Conjunction 0°, Sextile 60°, Square 90°, Trine 120°, Opposition 180°",
                    items = asmaDescriptors,
                    activeNumber = activeName.number,
                    selectedRefNumber = effectiveAspectRef,
                    selectedAspectFilter = selectedAspectFilter,
                    searchQuery = aspectSearchQuery,
                    aspectGroups = asmaAspectGroups,
                    matrixRows = asmaMatrix,
                    windows = allWindows,
                    isYearly = isYearly,
                    timeZoneId = tzId,
                    language = state.language,
                    searchPlaceholder = "${strings.searchPlaceholder} (Name 1–99 or Abjad)",
                    isExportingPdf = pdfActions.isExporting,
                    onSelectReference = { aspectRefName = it },
                    onSelectAspectFilter = { selectedAspectFilter = it },
                    onSearchQueryChange = { aspectSearchQuery = it },
                    onDownloadPdf = pdfActions.downloadPdf,
                    onSharePdf = pdfActions.sharePdf
                )
            }

            AsmaSectionView.ELECTIONAL_HOUSES -> {
                electionalHousesTableItems(
                    keyPrefix = "asma",
                    title = "${strings.names99Tab} — ${strings.electionalHousesTab}",
                    subtitle = "12 Houses Sequence Reading (House 1: 1, 10, 19… 91 • Step +9) • Separate from Normal Reading",
                    correspondenceHeader = "12-House 99 Names Sequence",
                    schedules = asmaHouseSchedules,
                    items = asmaDescriptors,
                    selectedHouseFilter = selectedHouseFilter,
                    searchQuery = housesSearchQuery,
                    isYearly = isYearly,
                    timeZoneId = tzId,
                    language = state.language,
                    searchPlaceholder = "${strings.searchPlaceholder} (House 1–12, topic, Name, or Abjad)",
                    onSelectHouseFilter = { selectedHouseFilter = it },
                    onSearchQueryChange = { housesSearchQuery = it },
                    expandedItemKey = expandedHouseItemKey,
                    onToggleItemExpanded = { key, _ ->
                        expandedHouseItemKey = if (expandedHouseItemKey == key) null else key
                    },
                    activeActionLabel = { expanded ->
                        if (expanded) "Hide ${strings.abjadValueWithoutAl}" else strings.abjadValueWithoutAl
                    },
                    expandedItemContent = { nameNum ->
                        val name = AsmaUlHusnaRepository.ALL_NAMES.getOrNull(nameNum - 1)
                        if (name != null) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${strings.abjadValueWithoutAl}: ${name.abjadWithoutAl.totalValue} (${name.abjadWithoutAl.countedArabicWithoutAl})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                AbjadBreakdownChips(name = name)
                            }
                        }
                    }
                )
            }

            AsmaSectionView.MOVEMENT -> {
        // Active Name Hero Card with Abjad Value (without ال)
        item(key = "active_asma_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${strings.movementListTab} • Name ${activeName.number} / 99",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = FormatUtils.formatCountdown(activeWindow.remainingMillis),
                            fontFamily = CinzelFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = activeName.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${activeName.transliteration} — ${activeName.meaning(state.language)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Abjad badge excluding ال
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${strings.abjadValueWithoutAl}: ${activeName.abjadWithoutAl.totalValue}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            AbjadBreakdownChips(name = activeName)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { activeWindow.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.secondary,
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
                }
            }
        }

        // Search Box for 99 Names / Abjad number
        item(key = "asma_search_bar") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("${strings.searchPlaceholder} (Name, #, or Abjad value)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("asma_search_input")
            )
        }

        // All 99 Names List
        itemsIndexed(filteredNames, key = { _, item -> item.number }) { _, name ->
            val win = allWindows.getOrNull(name.number - 1)
            val isActive = name.number == activeName.number
            val isExpanded = expandedNameNumber == name.number

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        expandedNameNumber = if (isExpanded) null else name.number
                    }
                    .testTag("asma_row_${name.number}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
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
                                    if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${name.number}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = name.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = name.transliteration,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = name.meaning(state.language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (win != null) {
                                val spanText = if (isYearly) {
                                    "${FormatUtils.formatDateTime(win.startMillis, tzId)} → ${FormatUtils.formatDateTime(win.endMillis, tzId)}"
                                } else {
                                    "${FormatUtils.formatTime(win.startMillis, tzId, true)} → ${FormatUtils.formatTime(win.endMillis, tzId, true)}"
                                }
                                Text(
                                    text = spanText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${name.abjadWithoutAl.totalValue}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Abjad",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = strings.abjadValueWithoutAl,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${strings.countedLetters} (${strings.abjadValueWithoutAl}): ${name.abjadWithoutAl.countedArabicWithoutAl}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            AbjadBreakdownChips(name = name)
                        }
                    }
                }
            }
        }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AbjadBreakdownChips(name: AsmaName) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        name.abjadWithoutAl.breakdown.forEach { item ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${item.letter} = ${item.value}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
