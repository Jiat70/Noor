package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLocalization
import com.example.domain.model.AppLanguage
import com.example.domain.model.ReadingAnchor
import com.example.domain.model.RiseBounds
import com.example.ui.util.FormatUtils

@Composable
fun RiseAnchorSelectorRow(
    selectedAnchor: ReadingAnchor,
    language: AppLanguage,
    allRiseBounds: Map<ReadingAnchor, RiseBounds>,
    timeZoneId: String,
    onSelectAnchor: (ReadingAnchor) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "rise_anchor"
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ReadingAnchor.entries, key = { it.name }) { anchor ->
            val selected = anchor == selectedAnchor
            val bounds = allRiseBounds[anchor]
            val timeStr = bounds?.let { FormatUtils.formatTime(it.riseMillis, timeZoneId) }
            val label = AppLocalization.anchorShortLabel(anchor, language)

            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectAnchor(anchor) }
                    .testTag("${testTagPrefix}_${anchor.name.lowercase()}"),
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = anchor.symbol,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (timeStr != null) "$label • $timeStr" else label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiseAnchorSelectorGrid(
    selectedAnchor: ReadingAnchor,
    language: AppLanguage,
    allRiseBounds: Map<ReadingAnchor, RiseBounds>,
    timeZoneId: String,
    onSelectAnchor: (ReadingAnchor) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ReadingAnchor.entries.forEach { anchor ->
            val selected = anchor == selectedAnchor
            val bounds = allRiseBounds[anchor]
            val timeStr = bounds?.let { FormatUtils.formatTime(it.riseMillis, timeZoneId) }
            val label = AppLocalization.anchorShortLabel(anchor, language)
            FilterChip(
                selected = selected,
                onClick = { onSelectAnchor(anchor) },
                label = {
                    Text(
                        text = if (timeStr != null) "${anchor.symbol} $label ($timeStr)" else "${anchor.symbol} $label",
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("settings_anchor_${anchor.name.lowercase()}")
            )
        }
    }
}
