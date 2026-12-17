package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLocalization
import com.example.data.WorldCitiesCatalog
import com.example.domain.model.AppLanguage
import com.example.domain.model.CityLocation
import com.example.domain.model.ReadingAnchor
import com.example.ui.NoorFalakUiState
import com.example.ui.components.RiseAnchorSelectorGrid
import com.example.ui.util.FormatUtils
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun CelestialSettingsTab(
    state: NoorFalakUiState,
    headerContent: @Composable () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onOpenDateTimePicker: () -> Unit,
    onAutoDetectLocation: () -> Unit,
    onSelectReadingAnchor: (ReadingAnchor) -> Unit,
    onJumpToActiveAnchor: () -> Unit,
    onJumpToMuharram1: () -> Unit,
    onResetToLive: () -> Unit,
    onDownloadAllOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = state.strings
    val tzId = state.location.timeZoneId
    val lunar = state.lunarMansionState
    val hijri = state.hijriDate

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            headerContent()
        }

        item(key = "controls_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.celestialScheduleTab,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Universal Language Option
                    OutlinedButton(
                        onClick = onOpenLanguagePicker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_language_button")
                    ) {
                        Icon(Icons.Filled.Language, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.languageLabel}: ${state.language.nativeName}")
                    }

                    // Auto-Detect Location + Universal Countries & Cities
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onAutoDetectLocation,
                            enabled = !state.isDetectingLocation,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_autodetect_button")
                        ) {
                            if (state.isDetectingLocation) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.autoDetectLocation, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onOpenLocationPicker,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_city_button")
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.selectCountryCity, maxLines = 1)
                        }
                    }

                    // Selectable Date & Time + Quick Jumps
                    OutlinedButton(
                        onClick = onOpenDateTimePicker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_datetime_button")
                    ) {
                        Icon(Icons.Filled.AccessTime, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.selectDateTime}: ${FormatUtils.formatDateTime(state.activeEpochMillis, tzId)}")
                    }

                    // Reading Rise Anchor Selection (Sun, Moon, Jupiter, Venus, Mercury, Mars, Saturn)
                    RiseAnchorSelectorGrid(
                        selectedAnchor = state.readingAnchor,
                        language = state.language,
                        allRiseBounds = state.allRiseBounds,
                        timeZoneId = tzId,
                        onSelectAnchor = onSelectReadingAnchor
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onJumpToActiveAnchor,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = AppLocalization.anchorShortLabel(state.readingAnchor, state.language),
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onJumpToMuharram1,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(strings.jumpToMuharram1, maxLines = 1)
                        }
                        Button(
                            onClick = onResetToLive,
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(strings.liveNow, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Astronomical Telemetry Card
        item(key = "telemetry_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Astronomical Telemetry (${state.location.city})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TelemetryRow("Coordinates", String.format(Locale.US, "%.4f°, %.4f° (%s)", state.location.latitude, state.location.longitude, tzId))
                    ReadingAnchor.entries.forEach { anchor ->
                        val bounds = state.allRiseBounds[anchor]
                        if (bounds != null) {
                            val riseStr = FormatUtils.formatTime(bounds.riseMillis, tzId, false)
                            val setStr = bounds.setMillis?.let { FormatUtils.formatTime(it, tzId, false) } ?: "--:--"
                            TelemetryRow(
                                "${anchor.symbol} ${AppLocalization.anchorShortLabel(anchor, state.language)}",
                                "Rise $riseStr • Set $setStr"
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TelemetryRow("Sidereal Moon Lon", String.format(Locale.US, "%.3f° (Lahiri Ayanamsa %.2f°)", lunar.siderealLongitude, lunar.ayanamsa))
                    TelemetryRow("Tropical Moon Lon", String.format(Locale.US, "%.3f°", lunar.tropicalLongitude))
                    TelemetryRow("Hijri Date", "${hijri.day} ${hijri.monthNameEnglish} (${hijri.monthNameArabic}) ${hijri.year} AH")
                    TelemetryRow("Active 1st Al-Muharram", FormatUtils.formatDateTime(state.activeYearlyStartMillis, tzId))
                }
            }
        }

        // Offline Qur'an & Seaway Tech Card
        item(key = "offline_and_credit_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${state.cachedSurahCount} / 114 ${strings.cachedSurahsCount}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val progress = state.prefetchProgress
                    if (progress != null) {
                        Text(
                            text = "Caching Surah ${progress.first} of ${progress.second}...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else if (state.cachedSurahCount < 114) {
                        Button(
                            onClick = onDownloadAllOffline,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.downloadOfflineQuran)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Seaway Technology",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Phone: 07065072691 • Email: seawayreal@gmail.com",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LanguagePickerDialog(
    currentLanguage: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Universal Language / اللغة") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(AppLanguage.entries, key = { it.code }) { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelect(lang)
                                onDismiss()
                            }
                            .testTag("lang_option_${lang.code}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = lang.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun LocationPickerDialog(
    currentLocation: CityLocation,
    isDetecting: Boolean,
    locationNotice: String?,
    onAutoDetect: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf<String?>(null) }

    val filteredCities = remember(search, selectedCountry) {
        WorldCitiesCatalog.CITIES.filter { city ->
            val countryMatch = selectedCountry == null || city.country == selectedCountry
            val queryMatch = search.isBlank() ||
                city.city.contains(search, ignoreCase = true) ||
                city.country.contains(search, ignoreCase = true)
            countryMatch && queryMatch
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Countries & Cities") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onAutoDetect,
                    enabled = !isDetecting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_autodetect_button")
                ) {
                    if (isDetecting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auto-Detect My Location")
                }

                if (locationNotice != null) {
                    Text(
                        text = locationNotice,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search country or city...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCountry == null,
                            onClick = { selectedCountry = null },
                            label = { Text("All (${WorldCitiesCatalog.COUNTRIES.size})") }
                        )
                    }
                    items(WorldCitiesCatalog.COUNTRIES, key = { it }) { country ->
                        FilterChip(
                            selected = selectedCountry == country,
                            onClick = { selectedCountry = if (selectedCountry == country) null else country },
                            label = { Text(country) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredCities, key = { it.id }) { city ->
                        val isCurrent = city.id == currentLocation.id
                        Surface(
                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectCity(city)
                                    onDismiss()
                                }
                                .testTag("city_option_${city.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(city.city, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${city.country} • ${city.timeZoneId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isCurrent) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerFlowDialog(
    initialEpochMillis: Long,
    timeZoneId: String,
    onApplyDateTime: (year: Int, monthZeroBased: Int, dayOfMonth: Int, hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val tz = TimeZone.getTimeZone(timeZoneId)
    val cal = remember(initialEpochMillis, timeZoneId) {
        Calendar.getInstance(tz).apply { timeInMillis = initialEpochMillis }
    }
    var showTimeStep by remember { mutableStateOf(false) }

    // DatePicker expects UTC midnight millis for initialSelectedDateMillis
    val utcCal = remember(cal) {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
        }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = utcCal.timeInMillis)
    val timePickerState = rememberTimePickerState(
        initialHour = cal.get(Calendar.HOUR_OF_DAY),
        initialMinute = cal.get(Calendar.MINUTE),
        is24Hour = true
    )

    if (!showTimeStep) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = { showTimeStep = true },
                    modifier = Modifier.testTag("date_picker_next_button")
                ) {
                    Text("Next: Time")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Select Time ($timeZoneId)") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedUtc = datePickerState.selectedDateMillis ?: utcCal.timeInMillis
                        val pickedCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = selectedUtc
                        }
                        onApplyDateTime(
                            pickedCal.get(Calendar.YEAR),
                            pickedCal.get(Calendar.MONTH),
                            pickedCal.get(Calendar.DAY_OF_MONTH),
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        onDismiss()
                    },
                    modifier = Modifier.testTag("time_picker_apply_button")
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimeStep = false }) { Text("Back") }
            }
        )
    }
}
