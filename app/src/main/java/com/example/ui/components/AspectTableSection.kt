package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MyLocation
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.AppLocalization
import com.example.domain.engine.AspectTableEngine
import com.example.domain.model.AppLanguage
import com.example.domain.model.AspectGroup
import com.example.domain.model.AspectMatch
import com.example.domain.model.AspectMatrixRow
import com.example.domain.model.CelestialAspectType
import com.example.domain.model.MovementWindow
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.WarmAmber
import com.example.ui.util.AspectPdfGenerator
import com.example.ui.util.AspectPdfRequest
import com.example.ui.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class AspectPdfActions(
    val isExporting: Boolean,
    val downloadPdf: () -> Unit,
    val sharePdf: () -> Unit
)

@Composable
fun rememberAspectPdfActions(
    requestProvider: () -> AspectPdfRequest,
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
                    os.use { AspectPdfGenerator.writeAspectPdfToStream(context, req, it) }
                }
            }
            isExporting = false
            result.onSuccess {
                latestOnMessage("Aspect Result PDF saved")
            }.onFailure { err ->
                latestOnMessage("PDF export failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    val downloadPdf: () -> Unit = {
        val req = latestRequest()
        val fileName = AspectPdfGenerator.buildSuggestedFileName(
            isQuran = req.isQuran,
            referenceNumber = req.referenceNumber,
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
                    AspectPdfGenerator.writeAspectPdfToCacheFile(context, req)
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

data class AspectItemDescriptor(
    val number: Int,
    val arabicTitle: String,
    val latinTitle: String,
    val subtitle: String,
    val badgeText: String? = null
)

@Composable
fun aspectAccentColor(type: CelestialAspectType): Color = when (type) {
    CelestialAspectType.CONJUNCTION -> MaterialTheme.colorScheme.primary
    CelestialAspectType.SEXTILE -> MaterialTheme.colorScheme.secondary
    CelestialAspectType.SQUARE -> WarmAmber
    CelestialAspectType.TRINE -> MaterialTheme.colorScheme.tertiary
    CelestialAspectType.OPPOSITION -> MaterialTheme.colorScheme.error
}

fun LazyListScope.celestialAspectTableItems(
    keyPrefix: String,
    title: String,
    subtitle: String,
    items: List<AspectItemDescriptor>,
    activeNumber: Int,
    selectedRefNumber: Int,
    selectedAspectFilter: CelestialAspectType?,
    searchQuery: String,
    aspectGroups: List<AspectGroup>,
    matrixRows: List<AspectMatrixRow>,
    windows: List<MovementWindow>,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage,
    searchPlaceholder: String,
    isExportingPdf: Boolean,
    onSelectReference: (Int) -> Unit,
    onSelectAspectFilter: (CelestialAspectType?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit
) {
    val strings = AppLocalization.strings(language)
    val totalCount = items.size
    val refItem = items.getOrNull(selectedRefNumber - 1) ?: items.first()
    val refDegree = AspectTableEngine.degreeForNumber(refItem.number, totalCount)
    val refWin = windows.getOrNull(refItem.number - 1)

    // 1. Reference Selector & 5-Aspect Breakdown Card
    item(key = "${keyPrefix}_aspect_summary") {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (selectedRefNumber != activeNumber) {
                        OutlinedButton(
                            onClick = { onSelectReference(activeNumber) },
                            modifier = Modifier.testTag("${keyPrefix}_use_active_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("#$activeNumber", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Reference Item Switcher Row (Prev / Current / Next)
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val prev = if (refItem.number <= 1) totalCount else refItem.number - 1
                                onSelectReference(prev)
                            },
                            modifier = Modifier.testTag("${keyPrefix}_aspect_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous"
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "#${refItem.number}",
                                    fontFamily = CinzelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = refItem.arabicTitle,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = buildString {
                                    append(refItem.latinTitle)
                                    append(" • ")
                                    append(String.format(Locale.US, "%.2f°", refDegree))
                                    if (refItem.badgeText != null) {
                                        append(" • ")
                                        append(refItem.badgeText)
                                    }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (refWin != null) {
                                val strings = AppLocalization.strings(language)
                                val startStr = if (isYearly) {
                                    FormatUtils.formatDateTime(refWin.startMillis, timeZoneId)
                                } else {
                                    FormatUtils.formatTime(refWin.startMillis, timeZoneId, true)
                                }
                                val endStr = if (isYearly) {
                                    FormatUtils.formatDateTime(refWin.endMillis, timeZoneId)
                                } else {
                                    FormatUtils.formatTime(refWin.endMillis, timeZoneId, true)
                                }
                                Text(
                                    text = "${strings.startTime}: $startStr • ${strings.endTime}: $endStr",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val next = if (refItem.number >= totalCount) 1 else refItem.number + 1
                                onSelectReference(next)
                            },
                            modifier = Modifier.testTag("${keyPrefix}_aspect_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next"
                            )
                        }
                    }
                }

                // 5-Row Aspect Table for the Selected Reference Item
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    aspectGroups.forEach { group ->
                        AspectGroupRowCard(
                            group = group,
                            items = items,
                            windows = windows,
                            isYearly = isYearly,
                            timeZoneId = timeZoneId,
                            language = language,
                            onSelectMatch = onSelectReference,
                            testTagPrefix = keyPrefix
                        )
                    }
                }

                // Download & Share Aspect Result PDF Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDownloadPdf,
                        enabled = !isExportingPdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${keyPrefix}_download_pdf_button")
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = strings.downloadPdf,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.downloadPdf, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = onSharePdf,
                        enabled = !isExportingPdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${keyPrefix}_share_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = strings.sharePdf,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sharePdf, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }

    // 2. Full Matrix Header + Aspect Filter Chips + Search
    item(key = "${keyPrefix}_matrix_controls") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Full Aspect Table (1–$totalCount)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item(key = "filter_all") {
                    FilterChip(
                        selected = selectedAspectFilter == null,
                        onClick = { onSelectAspectFilter(null) },
                        label = { Text("All 5 Aspects") },
                        modifier = Modifier.testTag("${keyPrefix}_filter_all")
                    )
                }
                items(CelestialAspectType.entries, key = { it.name }) { aspect ->
                    val accent = aspectAccentColor(aspect)
                    FilterChip(
                        selected = selectedAspectFilter == aspect,
                        onClick = {
                            onSelectAspectFilter(if (selectedAspectFilter == aspect) null else aspect)
                        },
                        label = {
                            Text("${aspect.symbol} ${AppLocalization.aspectLabel(aspect, language)} (${aspect.targetAngle.toInt()}°)")
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = accent
                        ),
                        modifier = Modifier.testTag("${keyPrefix}_filter_${aspect.name.lowercase()}")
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
                    .testTag("${keyPrefix}_aspect_search")
            )
        }
    }

    // 3. Matrix Table Rows (Filtered)
    val q = searchQuery.trim()
    val filteredRows = if (q.isEmpty()) {
        matrixRows
    } else {
        matrixRows.filter { row ->
            val desc = items.getOrNull(row.number - 1) ?: return@filter false
            desc.number.toString() == q ||
                desc.latinTitle.contains(q, ignoreCase = true) ||
                desc.arabicTitle.contains(q) ||
                desc.subtitle.contains(q, ignoreCase = true) ||
                (desc.badgeText?.contains(q, ignoreCase = true) == true)
        }
    }

    items(filteredRows.size, key = { idx -> "${keyPrefix}_matrix_${filteredRows[idx].number}" }) { idx ->
        val row = filteredRows[idx]
        val desc = items[row.number - 1]
        val isRef = row.number == selectedRefNumber
        val isActive = row.number == activeNumber

        AspectMatrixRowCard(
            row = row,
            descriptor = desc,
            allDescriptors = items,
            windows = windows,
            isYearly = isYearly,
            timeZoneId = timeZoneId,
            isReference = isRef,
            isActive = isActive,
            aspectFilter = selectedAspectFilter,
            language = language,
            onSelectNumber = onSelectReference,
            testTag = "${keyPrefix}_matrix_row_${row.number}"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AspectGroupRowCard(
    group: AspectGroup,
    items: List<AspectItemDescriptor>,
    windows: List<MovementWindow>,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage,
    onSelectMatch: (Int) -> Unit,
    testTagPrefix: String
) {
    val accent = aspectAccentColor(group.type)
    val label = AppLocalization.aspectLabel(group.type, language)

    Surface(
        color = accent.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_group_${group.type.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = group.type.symbol,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$label (${group.type.arabicName})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }

                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${group.type.targetAngle.toInt()}°",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                group.matches.forEach { match ->
                    val target = items.getOrNull(match.number - 1) ?: return@forEach
                    val win = windows.getOrNull(match.number - 1)
                    val strings = AppLocalization.strings(language)
                    val deltaStr = when {
                        match.signedDelta > 0.05 -> "+${String.format(Locale.US, "%.1f°", match.signedDelta)}"
                        match.signedDelta < -0.05 -> "${String.format(Locale.US, "%.1f°", match.signedDelta)}"
                        else -> "0.0°"
                    }
                    val orbStr = String.format(Locale.US, "orb %.2f°", match.orbDegrees)
                    val startStr = win?.let {
                        if (isYearly) FormatUtils.formatDateTime(it.startMillis, timeZoneId)
                        else FormatUtils.formatTime(it.startMillis, timeZoneId, true)
                    }
                    val endStr = win?.let {
                        if (isYearly) FormatUtils.formatDateTime(it.endMillis, timeZoneId)
                        else FormatUtils.formatTime(it.endMillis, timeZoneId, true)
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectMatch(match.number) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "#${target.number}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = target.arabicTitle,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = target.latinTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = buildString {
                                    append("${String.format(Locale.US, "%.1f°", match.degree)} ($deltaStr • $orbStr)")
                                    if (target.badgeText != null) {
                                        append(" • ${target.badgeText}")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (startStr != null && endStr != null) {
                                Text(
                                    text = "${strings.startTime}: $startStr  →  ${strings.endTime}: $endStr",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.secondary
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
private fun AspectMatrixRowCard(
    row: AspectMatrixRow,
    descriptor: AspectItemDescriptor,
    allDescriptors: List<AspectItemDescriptor>,
    windows: List<MovementWindow>,
    isYearly: Boolean,
    timeZoneId: String,
    isReference: Boolean,
    isActive: Boolean,
    aspectFilter: CelestialAspectType?,
    language: AppLanguage,
    onSelectNumber: (Int) -> Unit,
    testTag: String
) {
    val strings = AppLocalization.strings(language)
    val rowWin = windows.getOrNull(row.number - 1)
    val visibleTypes = if (aspectFilter != null) {
        listOf(aspectFilter)
    } else {
        CelestialAspectType.entries
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSelectNumber(row.number) }
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isReference -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                isActive -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.30f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            1.dp,
            when {
                isReference -> MaterialTheme.colorScheme.primary
                isActive -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (isReference) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${row.number}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isReference) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = descriptor.arabicTitle,
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = descriptor.latinTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = buildString {
                            append(String.format(Locale.US, "%.2f°", row.degree))
                            append(" • ")
                            append(descriptor.subtitle)
                            if (descriptor.badgeText != null) {
                                append(" • ${descriptor.badgeText}")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (rowWin != null) {
                        val rowStart = if (isYearly) {
                            FormatUtils.formatDateTime(rowWin.startMillis, timeZoneId)
                        } else {
                            FormatUtils.formatTime(rowWin.startMillis, timeZoneId, true)
                        }
                        val rowEnd = if (isYearly) {
                            FormatUtils.formatDateTime(rowWin.endMillis, timeZoneId)
                        } else {
                            FormatUtils.formatTime(rowWin.endMillis, timeZoneId, true)
                        }
                        Text(
                            text = "${strings.startTime}: $rowStart  →  ${strings.endTime}: $rowEnd",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                visibleTypes.forEach { aspectType ->
                    val matches: List<AspectMatch> = when (aspectType) {
                        CelestialAspectType.CONJUNCTION -> row.conjunction
                        CelestialAspectType.SEXTILE -> row.sextile
                        CelestialAspectType.SQUARE -> row.square
                        CelestialAspectType.TRINE -> row.trine
                        CelestialAspectType.OPPOSITION -> row.opposition
                    }
                    val accent = aspectAccentColor(aspectType)
                    Surface(
                        color = accent.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${aspectType.symbol} ${AppLocalization.aspectLabel(aspectType, language)} (${aspectType.targetAngle.toInt()}°)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            matches.forEach { m ->
                                val item = allDescriptors.getOrNull(m.number - 1)
                                val mWin = windows.getOrNull(m.number - 1)
                                val label = if (item != null) {
                                    "#${m.number} ${item.latinTitle}"
                                } else {
                                    "#${m.number}"
                                }
                                val mStart = mWin?.let {
                                    if (isYearly) FormatUtils.formatDateTime(it.startMillis, timeZoneId)
                                    else FormatUtils.formatTime(it.startMillis, timeZoneId, false)
                                }
                                val mEnd = mWin?.let {
                                    if (isYearly) FormatUtils.formatDateTime(it.endMillis, timeZoneId)
                                    else FormatUtils.formatTime(it.endMillis, timeZoneId, false)
                                }
                                Column(
                                    modifier = Modifier
                                        .clickable { onSelectNumber(m.number) }
                                        .padding(vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "$label (${String.format(Locale.US, "%.1f°", m.orbDegrees)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (mStart != null && mEnd != null) {
                                        Text(
                                            text = "$mStart → $mEnd",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
