package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.NoorFalakViewModel
import com.example.ui.components.CelestialHeader
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.CelestialSettingsTab
import com.example.ui.screens.DateTimePickerFlowDialog
import com.example.ui.screens.LanguagePickerDialog
import com.example.ui.screens.LocationPickerDialog
import com.example.ui.screens.QuranMovementScreen
import com.example.ui.theme.NoorFalakTheme
import kotlinx.coroutines.launch

enum class MainTab {
    QURAN,
    NAMES_99,
    CELESTIAL_SETUP
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoorFalakApp()
        }
    }
}

@Composable
fun NoorFalakApp(
    viewModel: NoorFalakViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.QURAN) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showDateTimeDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.detectLocationSilently()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Location permission denied. You can choose any country & city manually.")
            }
        }
    }

    val requestAutoLocation: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.detectLocationSilently()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    LaunchedEffect(state.locationNotice) {
        val notice = state.locationNotice
        if (notice != null) {
            snackbarHostState.showSnackbar("Location: $notice")
            viewModel.clearLocationNotice()
        }
    }

    if (currentTab != MainTab.QURAN) {
        BackHandler { currentTab = MainTab.QURAN }
    }

    val layoutDirection = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    NoorFalakTheme(darkTheme = state.darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 700.dp
                val strings = state.strings

                val headerComposable: @Composable () -> Unit = {
                    CelestialHeader(
                        state = state,
                        onOpenLanguagePicker = { showLanguageDialog = true },
                        onOpenLocationPicker = { showLocationDialog = true },
                        onOpenDateTimePicker = { showDateTimeDialog = true },
                        onSelectReadingAnchor = viewModel::setReadingAnchor,
                        onToggleTheme = viewModel::toggleTheme,
                        onResetToLive = viewModel::resetToLive
                    )
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == MainTab.QURAN,
                                    onClick = { currentTab = MainTab.QURAN },
                                    icon = {
                                        Icon(
                                            if (currentTab == MainTab.QURAN) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                            contentDescription = strings.quranMovementTab
                                        )
                                    },
                                    label = { Text(strings.quranMovementTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("nav_quran_tab")
                                )
                                NavigationBarItem(
                                    selected = currentTab == MainTab.NAMES_99,
                                    onClick = { currentTab = MainTab.NAMES_99 },
                                    icon = {
                                        Icon(
                                            if (currentTab == MainTab.NAMES_99) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                            contentDescription = strings.names99Tab
                                        )
                                    },
                                    label = { Text(strings.names99Tab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("nav_names_tab")
                                )
                                NavigationBarItem(
                                    selected = currentTab == MainTab.CELESTIAL_SETUP,
                                    onClick = { currentTab = MainTab.CELESTIAL_SETUP },
                                    icon = {
                                        Icon(
                                            if (currentTab == MainTab.CELESTIAL_SETUP) Icons.Filled.Public else Icons.Outlined.Public,
                                            contentDescription = strings.celestialScheduleTab
                                        )
                                    },
                                    label = { Text(strings.celestialScheduleTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("nav_settings_tab")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                NavigationRailItem(
                                    selected = currentTab == MainTab.QURAN,
                                    onClick = { currentTab = MainTab.QURAN },
                                    icon = {
                                        Icon(
                                            if (currentTab == MainTab.QURAN) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                            contentDescription = strings.quranMovementTab
                                        )
                                    },
                                    label = { Text(strings.quranMovementTab) },
                                    modifier = Modifier.testTag("rail_quran_tab")
                                )
                                NavigationRailItem(
                                    selected = currentTab == MainTab.NAMES_99,
                                    onClick = { currentTab = MainTab.NAMES_99 },
                                    icon = {
                                        Icon(
                                            if (currentTab == MainTab.NAMES_99) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                            contentDescription = strings.names99Tab
                                        )
                                    },
                                    label = { Text(strings.names99Tab) },
                                    modifier = Modifier.testTag("rail_names_tab")
                                )
                                NavigationRailItem(
                                    selected = currentTab == MainTab.CELESTIAL_SETUP,
                                    onClick = { currentTab = MainTab.CELESTIAL_SETUP },
                                    icon = {
                                        Icon(
                                            if (currentTab == MainTab.CELESTIAL_SETUP) Icons.Filled.Public else Icons.Outlined.Public,
                                            contentDescription = strings.celestialScheduleTab
                                        )
                                    },
                                    label = { Text(strings.celestialScheduleTab) },
                                    modifier = Modifier.testTag("rail_settings_tab")
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            val contentModifier = Modifier
                                .widthIn(max = 840.dp)
                                .fillMaxSize()

                            when (currentTab) {
                                MainTab.QURAN -> QuranMovementScreen(
                                    state = state,
                                    headerContent = headerComposable,
                                    onModeChange = viewModel::setQuranMode,
                                    onAnchorChange = viewModel::setReadingAnchor,
                                    onToggleSurahExpanded = viewModel::toggleSurahExpanded,
                                    onRetrySurah = viewModel::retrySurahText,
                                    onDownloadAllOffline = viewModel::downloadAllSurahsOffline,
                                    onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    modifier = contentModifier
                                )
                                MainTab.NAMES_99 -> AsmaUlHusnaScreen(
                                    state = state,
                                    headerContent = headerComposable,
                                    onModeChange = viewModel::setAsmaMode,
                                    onAnchorChange = viewModel::setReadingAnchor,
                                    onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                    modifier = contentModifier
                                )
                                MainTab.CELESTIAL_SETUP -> CelestialSettingsTab(
                                    state = state,
                                    headerContent = headerComposable,
                                    onOpenLanguagePicker = { showLanguageDialog = true },
                                    onOpenLocationPicker = { showLocationDialog = true },
                                    onOpenDateTimePicker = { showDateTimeDialog = true },
                                    onAutoDetectLocation = requestAutoLocation,
                                    onSelectReadingAnchor = viewModel::setReadingAnchor,
                                    onJumpToActiveAnchor = viewModel::jumpToActiveAnchor,
                                    onJumpToMuharram1 = viewModel::jumpToMuharram1,
                                    onResetToLive = viewModel::resetToLive,
                                    onDownloadAllOffline = viewModel::downloadAllSurahsOffline,
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }

                if (showLanguageDialog) {
                    LanguagePickerDialog(
                        currentLanguage = state.language,
                        onSelect = viewModel::setLanguage,
                        onDismiss = { showLanguageDialog = false }
                    )
                }

                if (showLocationDialog) {
                    LocationPickerDialog(
                        currentLocation = state.location,
                        isDetecting = state.isDetectingLocation,
                        locationNotice = state.locationNotice,
                        onAutoDetect = requestAutoLocation,
                        onSelectCity = viewModel::selectCity,
                        onDismiss = { showLocationDialog = false }
                    )
                }

                if (showDateTimeDialog) {
                    DateTimePickerFlowDialog(
                        initialEpochMillis = state.activeEpochMillis,
                        timeZoneId = state.location.timeZoneId,
                        onApplyDateTime = viewModel::setCustomDateTime,
                        onDismiss = { showDateTimeDialog = false }
                    )
                }
            }
        }
    }
}
