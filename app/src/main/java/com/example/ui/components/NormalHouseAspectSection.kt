package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.AppLocalization
import com.example.domain.model.AppLanguage
import com.example.domain.model.CelestialAspectType
import com.example.domain.model.CrossReadingAspectEvent
import com.example.domain.model.LiveCrossReadingComparison
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.util.AspectPdfGenerator
import com.example.ui.util.CrossAspectPdfRequest
import com.example.ui.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun rememberCrossAspectPdfActions(
    requestProvider: () -> CrossAspectPdfRequest,
    onMessage: (String) -> Unit
): AspectPdfActions {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestRequest by rememberUpdatedState(requestProvider)
    val latestOnMessage by rememberUpdatedState(onMessage)
    var isExporting by remember { mutableStateOf(false) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val req = latestRequest()
        isExporting = true
        scope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val os = context.contentResolver.openOutputStream(uri)
                        ?: error("Unable to open destination file")
                    os.use { AspectPdfGenerator.writeCrossAspectPdfToStream(context, req, it) }
                }
            }
            isExporting = false
            result.onSuccess {
                latestOnMessage("Normal ↔ 12 Houses Aspect PDF saved")
            }.onFailure { err ->
                latestOnMessage("PDF export failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    val downloadPdf: () -> Unit = {
        val req = latestRequest()
        val fileName = AspectPdfGenerator.buildCrossSuggestedFileName(
            isQuran = req.isQuran,
            isYearly = req.isYearly
        )
        createDocumentLauncher.launch(fileName)
    }

    val sharePdf: () -> Unit = {
        val req = latestRequest()
        isExporting = true
        scope.launch {
            val result = runCatching {
                val file = withContext(Dispatchers.IO) {
                    AspectPdfGenerator.writeCrossAspectPdfToCacheFile(context, req)
                }
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_SUBJECT, req.title)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, req.title))
            }
            isExporting = false
            result.onFailure { err ->
                latestOnMessage("Unable to share PDF: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    return AspectPdfActions(
        isExporting = isExporting,
        downloadPdf = downloadPdf,
        sharePdf = sharePdf
    )
}

fun LazyListScope.normalVsHouseAspectItems(
    keyPrefix: String,
    title: String,
    subtitle: String,
    items: List<AspectItemDescriptor>,
    liveComparison: LiveCrossReadingComparison?,
    events: List<CrossReadingAspectEvent>,
    selectedAspectFilter: CelestialAspectType?,
    selectedHouseFilter: Int?,
    searchQuery: String,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage,
    searchPlaceholder: String,
    isExportingPdf: Boolean,
    onSelectAspectFilter: (CelestialAspectType?) -> Unit,
    onSelectHouseFilter: (Int?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit
) {
    val strings = AppLocalization.strings(language)

    // 1. Live Comparison Card (Active Normal Reading vs Active 12 Houses Reading Now)
    if (liveComparison != null) {
        val nDesc = items.getOrNull(liveComparison.normalItemNumber - 1)
        val hDesc = items.getOrNull(liveComparison.houseSlot.itemNumber - 1)
        if (nDesc != null && hDesc != null) {
            item(key = "${keyPrefix}_cross_live_card") {
                LiveCrossAspectHeroCard(
                    keyPrefix = keyPrefix,
                    live = liveComparison,
                    normalDesc = nDesc,
                    houseDesc = hDesc,
                    isYearly = isYearly,
                    timeZoneId = timeZoneId,
                    language = language
                )
            }
        }
    }

    // 2. Filter & Export Header Card
    item(key = "${keyPrefix}_cross_controls") {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDownloadPdf,
                        enabled = !isExportingPdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${keyPrefix}_cross_download_pdf_btn")
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.downloadPdf, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = onSharePdf,
                        enabled = !isExportingPdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${keyPrefix}_cross_share_pdf_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sharePdf, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                // Aspect Type Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "cross_aspect_all") {
                        FilterChip(
                            selected = selectedAspectFilter == null,
                            onClick = { onSelectAspectFilter(null) },
                            label = { Text("All Aspects (${events.size})") },
                            modifier = Modifier.testTag("${keyPrefix}_cross_filter_all")
                        )
                    }
                    items(CelestialAspectType.entries, key = { it.name }) { type ->
                        val count = events.count { it.aspectType == type }
                        val accent = aspectAccentColor(type)
                        FilterChip(
                            selected = selectedAspectFilter == type,
                            onClick = {
                                onSelectAspectFilter(if (selectedAspectFilter == type) null else type)
                            },
                            label = {
                                Text("${type.symbol} ${AppLocalization.aspectLabel(type, language)} ($count)")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.22f),
                                selectedLabelColor = accent
                            ),
                            modifier = Modifier.testTag("${keyPrefix}_cross_filter_${type.name}")
                        )
                    }
                }

                // House Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "cross_house_all") {
                        FilterChip(
                            selected = selectedHouseFilter == null,
                            onClick = { onSelectHouseFilter(null) },
                            label = { Text("All 12 Houses") }
                        )
                    }
                    items((1..12).toList(), key = { it }) { hNum ->
                        val activeH = liveComparison?.houseNumber == hNum
                        FilterChip(
                            selected = selectedHouseFilter == hNum,
                            onClick = {
                                onSelectHouseFilter(if (selectedHouseFilter == hNum) null else hNum)
                            },
                            label = { Text(if (activeH) "★ House $hNum" else "House $hNum") }
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(searchPlaceholder) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${keyPrefix}_cross_search")
                )
            }
        }
    }

    // 3. Simultaneous Aspect Windows List
    val q = searchQuery.trim()
    val filteredEvents = events.filter { ev ->
        val aspectMatch = selectedAspectFilter == null || ev.aspectType == selectedAspectFilter
        val houseMatch = selectedHouseFilter == null || ev.houseNumber == selectedHouseFilter
        if (!aspectMatch || !houseMatch) return@filter false
        if (q.isEmpty()) return@filter true

        val nDesc = items.getOrNull(ev.normalItemNumber - 1)
        val hDesc = items.getOrNull(ev.houseSlot.itemNumber - 1)
        ev.houseNumber.toString() == q ||
            ev.normalItemNumber.toString() == q ||
            ev.houseSlot.itemNumber.toString() == q ||
            (nDesc?.latinTitle?.contains(q, ignoreCase = true) == true) ||
            (nDesc?.arabicTitle?.contains(q) == true) ||
            (nDesc?.badgeText?.contains(q, ignoreCase = true) == true) ||
            (hDesc?.latinTitle?.contains(q, ignoreCase = true) == true) ||
            (hDesc?.arabicTitle?.contains(q) == true) ||
            (hDesc?.badgeText?.contains(q, ignoreCase = true) == true)
    }

    if (filteredEvents.isEmpty()) {
        item(key = "${keyPrefix}_cross_empty") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Text(
                    text = "No simultaneous Normal ↔ 12 Houses aspects match the current filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    } else {
        items(
            count = filteredEvents.size,
            key = { idx ->
                val ev = filteredEvents[idx]
                "${keyPrefix}_cross_ev_${ev.aspectType.name}_${ev.normalItemNumber}_${ev.houseNumber}_${ev.houseSlot.stepIndexInHouse}"
            }
        ) { idx ->
            val ev = filteredEvents[idx]
            val nDesc = items.getOrNull(ev.normalItemNumber - 1) ?: return@items
            val hDesc = items.getOrNull(ev.houseSlot.itemNumber - 1) ?: return@items
            CrossAspectEventCard(
                event = ev,
                normalDesc = nDesc,
                houseDesc = hDesc,
                isYearly = isYearly,
                timeZoneId = timeZoneId,
                language = language,
                testTag = "${keyPrefix}_cross_card_$idx"
            )
        }
    }
}

@Composable
private fun LiveCrossAspectHeroCard(
    keyPrefix: String,
    live: LiveCrossReadingComparison,
    normalDesc: AspectItemDescriptor,
    houseDesc: AspectItemDescriptor,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage
) {
    val strings = AppLocalization.strings(language)
    val accent = aspectAccentColor(live.nearestAspectType)
    val deltaStr = when {
        live.signedDeltaDegrees > 0.05 -> "+${String.format(Locale.US, "%.1f°", live.signedDeltaDegrees)}"
        live.signedDeltaDegrees < -0.05 -> "${String.format(Locale.US, "%.1f°", live.signedDeltaDegrees)}"
        else -> "0.0°"
    }
    val overlapStart = formatEndpoint(live.overlapStartMillis, isYearly, timeZoneId)
    val overlapEnd = formatEndpoint(live.overlapEndMillis, isYearly, timeZoneId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("${keyPrefix}_cross_live_hero"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${live.nearestAspectType.symbol} ${AppLocalization.aspectLabel(live.nearestAspectType, language)} (${live.nearestAspectType.targetAngle.toInt()}°)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = if (live.isInAspectOrb) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (live.isInAspectOrb) {
                            "IN ASPECT NOW • orb ${String.format(Locale.US, "%.2f°", live.orbToNearestAspect)}"
                        } else {
                            "Δ $deltaStr • orb ${String.format(Locale.US, "%.1f°", live.orbToNearestAspect)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (live.isInAspectOrb) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Normal Reading Side
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${strings.movementListTab} • ${String.format(Locale.US, "%.1f°", live.normalDegree)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = normalDesc.arabicTitle,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "#${normalDesc.number} ${normalDesc.latinTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatEndpoint(live.normalWindow.startMillis, isYearly, timeZoneId)} → ${formatEndpoint(live.normalWindow.endMillis, isYearly, timeZoneId)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 12 Houses Reading Side
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "House ${live.houseNumber} (${live.houseSlot.stepIndexInHouse + 1}/${live.houseSlot.totalStepsInHouse}) • ${String.format(Locale.US, "%.1f°", live.houseItemDegree)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = houseDesc.arabicTitle,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "#${houseDesc.number} ${houseDesc.latinTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatEndpoint(live.houseSlot.window.startMillis, isYearly, timeZoneId)} → ${formatEndpoint(live.houseSlot.window.endMillis, isYearly, timeZoneId)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Overlap: $overlapStart → $overlapEnd",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = FormatUtils.formatCountdown(live.overlapRemainingMillis),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun CrossAspectEventCard(
    event: CrossReadingAspectEvent,
    normalDesc: AspectItemDescriptor,
    houseDesc: AspectItemDescriptor,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage,
    testTag: String
) {
    val strings = AppLocalization.strings(language)
    val accent = aspectAccentColor(event.aspectType)
    val deltaStr = when {
        event.signedDeltaDegrees > 0.05 -> "+${String.format(Locale.US, "%.1f°", event.signedDeltaDegrees)}"
        event.signedDeltaDegrees < -0.05 -> "${String.format(Locale.US, "%.1f°", event.signedDeltaDegrees)}"
        else -> "0.0°"
    }
    val oStart = formatEndpoint(event.overlapStartMillis, isYearly, timeZoneId)
    val oEnd = formatEndpoint(event.overlapEndMillis, isYearly, timeZoneId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = if (event.isLiveNow) {
                accent.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            if (event.isLiveNow) 1.5.dp else 1.dp,
            if (event.isLiveNow) accent else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${event.aspectType.symbol} ${AppLocalization.aspectLabel(event.aspectType, language)} (${event.aspectType.targetAngle.toInt()}°)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (event.isLiveNow) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = strings.liveNow,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "$deltaStr • orb ${String.format(Locale.US, "%.2f°", event.orbDegrees)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Simultaneous Overlap Start -> End
            Text(
                text = "${strings.startTime}: $oStart  →  ${strings.endTime}: $oEnd",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Normal Reading vs 12 Houses Reading Pairing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.movementListTab} • ${String.format(Locale.US, "%.1f°", event.normalDegree)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "#${normalDesc.number} ${normalDesc.arabicTitle} (${normalDesc.latinTitle})",
                        fontFamily = AmiriFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "House ${event.houseNumber} (${event.houseSlot.stepIndexInHouse + 1}/${event.houseSlot.totalStepsInHouse}) • ${String.format(Locale.US, "%.1f°", event.houseItemDegree)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "#${houseDesc.number} ${houseDesc.arabicTitle} (${houseDesc.latinTitle})",
                        fontFamily = AmiriFontFamily,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun formatEndpoint(millis: Long, isYearly: Boolean, timeZoneId: String): String {
    return if (isYearly) {
        FormatUtils.formatDateTime(millis, timeZoneId)
    } else {
        FormatUtils.formatTime(millis, timeZoneId, true)
    }
}
