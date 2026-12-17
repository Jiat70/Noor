package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLocalization
import com.example.domain.model.AppLanguage
import com.example.domain.model.ElectionalHouseSchedule
import com.example.domain.model.HouseReadingSlot
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.util.FormatUtils

fun LazyListScope.electionalHousesTableItems(
    keyPrefix: String,
    title: String,
    subtitle: String,
    correspondenceHeader: String,
    schedules: List<ElectionalHouseSchedule>,
    items: List<AspectItemDescriptor>,
    selectedHouseFilter: Int?,
    searchQuery: String,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage,
    searchPlaceholder: String,
    onSelectHouseFilter: (Int?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    expandedItemKey: String? = null,
    onToggleItemExpanded: ((String, Int) -> Unit)? = null,
    activeActionLabel: ((Boolean) -> String)? = null,
    expandedItemContent: (@Composable (Int) -> Unit)? = null
) {
    val strings = AppLocalization.strings(language)
    val activeHouse = schedules.firstOrNull { it.isActiveHouse }
    val activeSlot = activeHouse?.activeItemSlot
    val activeDescriptor = activeSlot?.let { items.getOrNull(it.itemNumber - 1) }

    // 1. Live Active 12-Houses Sequence Reading Hero Card (completely separate from Normal Reading)
    if (activeHouse != null && activeSlot != null && activeDescriptor != null) {
        item(key = "${keyPrefix}_houses_active_hero") {
            ActiveHouseReadingHeroCard(
                keyPrefix = keyPrefix,
                schedule = activeHouse,
                slot = activeSlot,
                descriptor = activeDescriptor,
                isYearly = isYearly,
                timeZoneId = timeZoneId,
                language = language,
                isExpanded = expandedItemKey == "hero_${activeHouse.house.number}_${activeSlot.itemNumber}",
                actionLabelProvider = activeActionLabel,
                onToggleExpand = if (onToggleItemExpanded != null) {
                    { onToggleItemExpanded("hero_${activeHouse.house.number}_${activeSlot.itemNumber}", activeSlot.itemNumber) }
                } else {
                    null
                },
                expandedContent = expandedItemContent
            )
        }
    }

    // 2. Electional 12 Houses Filter & Search Header
    item(key = "${keyPrefix}_houses_header") {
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

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "house_filter_all") {
                        FilterChip(
                            selected = selectedHouseFilter == null,
                            onClick = { onSelectHouseFilter(null) },
                            label = { Text("All 12 Houses") },
                            modifier = Modifier.testTag("${keyPrefix}_house_filter_all")
                        )
                    }
                    items(schedules, key = { it.house.number }) { sched ->
                        val hNum = sched.house.number
                        FilterChip(
                            selected = selectedHouseFilter == hNum,
                            onClick = {
                                onSelectHouseFilter(if (selectedHouseFilter == hNum) null else hNum)
                            },
                            label = {
                                Text(if (sched.isActiveHouse) "★ House $hNum" else "House $hNum")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.testTag("${keyPrefix}_house_filter_$hNum")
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
                        .testTag("${keyPrefix}_houses_search")
                )
            }
        }
    }

    // 3. Filtered 12 Houses Sequence Reading Cards
    val q = searchQuery.trim()
    val filteredSchedules = schedules.filter { sched ->
        val houseMatch = selectedHouseFilter == null || sched.house.number == selectedHouseFilter
        if (!houseMatch) return@filter false
        if (q.isEmpty()) return@filter true

        val h = sched.house
        val houseTextMatch = h.number.toString() == q ||
            h.englishTitle.contains(q, ignoreCase = true) ||
            h.arabicName.contains(q) ||
            h.electionalFocus.contains(q, ignoreCase = true) ||
            h.description.contains(q, ignoreCase = true)

        val itemTextMatch = sched.correspondingNumbers.any { num ->
            val desc = items.getOrNull(num - 1) ?: return@any false
            desc.number.toString() == q ||
                desc.latinTitle.contains(q, ignoreCase = true) ||
                desc.arabicTitle.contains(q) ||
                desc.subtitle.contains(q, ignoreCase = true) ||
                (desc.badgeText?.contains(q, ignoreCase = true) == true)
        }
        houseTextMatch || itemTextMatch
    }

    items(filteredSchedules.size, key = { idx -> "${keyPrefix}_house_card_${filteredSchedules[idx].house.number}" }) { idx ->
        val sched = filteredSchedules[idx]
        ElectionalHouseCard(
            keyPrefix = keyPrefix,
            schedule = sched,
            correspondenceHeader = correspondenceHeader,
            items = items,
            isYearly = isYearly,
            timeZoneId = timeZoneId,
            language = language,
            expandedItemKey = expandedItemKey,
            onToggleItemExpanded = onToggleItemExpanded,
            expandedItemContent = expandedItemContent,
            testTag = "${keyPrefix}_house_card_${sched.house.number}"
        )
    }
}

@Composable
private fun ActiveHouseReadingHeroCard(
    keyPrefix: String,
    schedule: ElectionalHouseSchedule,
    slot: HouseReadingSlot,
    descriptor: AspectItemDescriptor,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage,
    isExpanded: Boolean,
    actionLabelProvider: ((Boolean) -> String)?,
    onToggleExpand: (() -> Unit)?,
    expandedContent: (@Composable (Int) -> Unit)?
) {
    val strings = AppLocalization.strings(language)
    val house = schedule.house
    val hWin = schedule.houseWindow
    val itemWin = slot.window
    val hStart = formatEndpoint(hWin.startMillis, isYearly, timeZoneId)
    val hEnd = formatEndpoint(hWin.endMillis, isYearly, timeZoneId)
    val iStart = formatEndpoint(itemWin.startMillis, isYearly, timeZoneId)
    val iEnd = formatEndpoint(itemWin.endMillis, isYearly, timeZoneId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("${keyPrefix}_houses_active_hero_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                        text = "${strings.electionalHousesTab} • House ${house.number}/12",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Step ${slot.stepIndexInHouse + 1} / ${slot.totalStepsInHouse} • #${descriptor.number}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "${house.arabicName} — ${house.englishTitle}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "House Window: $hStart → $hEnd (${FormatUtils.formatCountdown(hWin.remainingMillis)})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = descriptor.arabicTitle,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "#${descriptor.number} ${descriptor.latinTitle} — ${descriptor.subtitle}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (descriptor.badgeText != null) {
                        Text(
                            text = descriptor.badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = strings.countdownRemaining,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FormatUtils.formatCountdown(itemWin.remainingMillis),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("${keyPrefix}_houses_active_countdown")
                    )
                }
            }

            LinearProgressIndicator(
                progress = { itemWin.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.startTime}: $iStart",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${strings.endTime}: $iEnd",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "House ${house.number} Sequence: ${schedule.correspondingNumbers.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            if (onToggleExpand != null && expandedContent != null) {
                Button(
                    onClick = onToggleExpand,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${keyPrefix}_houses_active_expand_btn")
                ) {
                    Text(
                        text = actionLabelProvider?.invoke(isExpanded)
                            ?: if (isExpanded) "Hide Details" else "Open Reading"
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    expandedContent(slot.itemNumber)
                }
            }
        }
    }
}

@Composable
private fun ElectionalHouseCard(
    keyPrefix: String,
    schedule: ElectionalHouseSchedule,
    correspondenceHeader: String,
    items: List<AspectItemDescriptor>,
    isYearly: Boolean,
    timeZoneId: String,
    language: AppLanguage,
    expandedItemKey: String?,
    onToggleItemExpanded: ((String, Int) -> Unit)?,
    expandedItemContent: (@Composable (Int) -> Unit)?,
    testTag: String
) {
    val strings = AppLocalization.strings(language)
    val house = schedule.house
    val hWin = schedule.houseWindow
    val hStart = formatEndpoint(hWin.startMillis, isYearly, timeZoneId)
    val hEnd = formatEndpoint(hWin.endMillis, isYearly, timeZoneId)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = if (schedule.isActiveHouse) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            if (schedule.isActiveHouse) 1.5.dp else 1.dp,
            if (schedule.isActiveHouse) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // House Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (schedule.isActiveHouse) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${house.number}",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (schedule.isActiveHouse) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = house.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = if (schedule.isActiveHouse) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (schedule.isActiveHouse) {
                                    "ACTIVE • ${house.startDegree.toInt()}°–${house.endDegree.toInt()}°"
                                } else {
                                    "${house.startDegree.toInt()}°–${house.endDegree.toInt()}°"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (schedule.isActiveHouse) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = house.englishTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // House Electional Focus & Description
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = house.electionalFocus,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = house.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${strings.startTime}: $hStart  →  ${strings.endTime}: $hEnd",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Corresponding Surahs OR 99 Names 12-House Sequence Reading Rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$correspondenceHeader (${schedule.correspondingNumbers.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "12-House Time (${strings.startTime} → ${strings.endTime})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = schedule.correspondingNumbers.joinToString(", "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                schedule.itemSlots.forEach { slot ->
                    val itemNumber = slot.itemNumber
                    val desc = items.getOrNull(itemNumber - 1) ?: return@forEach
                    val isActiveSlot = schedule.isActiveHouse && schedule.activeItemSlot?.itemNumber == itemNumber
                    val iStart = formatEndpoint(slot.window.startMillis, isYearly, timeZoneId)
                    val iEnd = formatEndpoint(slot.window.endMillis, isYearly, timeZoneId)
                    val rowKey = "house_${house.number}_item_$itemNumber"
                    val isExpanded = expandedItemKey == rowKey

                    val rowModifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .let { base ->
                            if (onToggleItemExpanded != null) {
                                base
                                    .clickable { onToggleItemExpanded(rowKey, itemNumber) }
                                    .testTag("${keyPrefix}_$rowKey")
                            } else {
                                base
                            }
                        }

                    Surface(
                        color = if (isActiveSlot) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.background.copy(alpha = 0.45f)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            if (isActiveSlot) 1.5.dp else 1.dp,
                            if (isActiveSlot) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = rowModifier
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#${desc.number}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActiveSlot) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = desc.arabicTitle,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = desc.latinTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isActiveSlot) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondary,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "NOW • ${FormatUtils.formatCountdown(slot.window.remainingMillis)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                    } else if (desc.badgeText != null) {
                                        Text(
                                            text = desc.badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (onToggleItemExpanded != null) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Step ${slot.stepIndexInHouse + 1}/${slot.totalStepsInHouse} • ${desc.subtitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$iStart → $iEnd",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isActiveSlot) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                            }

                            AnimatedVisibility(
                                visible = isExpanded && expandedItemContent != null,
                                enter = expandVertically(),
                                exit = shrinkVertically()
                            ) {
                                expandedItemContent?.invoke(itemNumber)
                            }
                        }
                    }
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
