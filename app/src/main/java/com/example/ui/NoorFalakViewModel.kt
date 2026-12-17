package com.example.ui

import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLocalization
import com.example.data.AsmaName
import com.example.data.AsmaUlHusnaRepository
import com.example.data.LocalizedStrings
import com.example.data.LocationDetector
import com.example.data.QuranSurahCatalog
import com.example.data.QuranTextRepository
import com.example.data.SurahInfo
import com.example.data.SurahTextState
import com.example.data.UserPreferencesRepository
import com.example.data.WorldCitiesCatalog
import com.example.domain.engine.HijriCalendarEngine
import com.example.domain.engine.LunarRiseCalculator
import com.example.domain.engine.PlanetaryCalculator
import com.example.domain.engine.PlanetaryRiseCalculator
import com.example.domain.engine.SiderealLunarCalculator
import com.example.domain.model.AppLanguage
import com.example.domain.model.CityLocation
import com.example.domain.model.HijriDate
import com.example.domain.model.LunarDayBounds
import com.example.domain.model.LunarMansionState
import com.example.domain.model.MovementWindow
import com.example.domain.model.PlanetaryState
import com.example.domain.model.ReadingAnchor
import com.example.domain.model.RiseBounds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

enum class MovementMode {
    DAILY,
    YEARLY
}

data class NoorFalakUiState(
    val language: AppLanguage = AppLanguage.EN,
    val strings: LocalizedStrings = AppLocalization.strings(AppLanguage.EN),
    val location: CityLocation = WorldCitiesCatalog.CITIES.first { it.id == "ng_lagos" },
    val darkTheme: Boolean = true,
    val isLiveMode: Boolean = true,
    val activeEpochMillis: Long = System.currentTimeMillis(),
    val planetaryState: PlanetaryState = PlanetaryCalculator.calculate(
        System.currentTimeMillis(), 6.5244, 3.3792, TimeZone.getTimeZone("Africa/Lagos")
    ),
    val lunarMansionState: LunarMansionState = SiderealLunarCalculator.calculate(System.currentTimeMillis()),
    val lunarDayBounds: LunarDayBounds = LunarRiseCalculator.getActiveLunarDayBounds(
        System.currentTimeMillis(), 6.5244, 3.3792
    ),
    val activeAnchorBounds: RiseBounds = RiseBounds(0L, null, 0L),
    val allRiseBounds: Map<ReadingAnchor, RiseBounds> = emptyMap(),
    val activeYearlyStartMillis: Long = 0L,
    val activeYearlyEndMillis: Long = 0L,
    val hijriDate: HijriDate = HijriCalendarEngine.getHijriState(
        System.currentTimeMillis(), 6.5244, 3.3792, TimeZone.getTimeZone("Africa/Lagos")
    ),
    val readingAnchor: ReadingAnchor = ReadingAnchor.SUNRISE,
    val quranMode: MovementMode = MovementMode.DAILY,
    val asmaMode: MovementMode = MovementMode.DAILY,
    val dailySurahWindow: MovementWindow = MovementWindow(1, 0L, 0L, 0L, 0f),
    val yearlySurahWindow: MovementWindow = MovementWindow(1, 0L, 0L, 0L, 0f),
    val allDailySurahWindows: List<MovementWindow> = emptyList(),
    val allYearlySurahWindows: List<MovementWindow> = emptyList(),
    val dailyAsmaWindow: MovementWindow = MovementWindow(1, 0L, 0L, 0L, 0f),
    val yearlyAsmaWindow: MovementWindow = MovementWindow(1, 0L, 0L, 0L, 0f),
    val allDailyAsmaWindows: List<MovementWindow> = emptyList(),
    val allYearlyAsmaWindows: List<MovementWindow> = emptyList(),
    val expandedSurahNumber: Int? = null,
    val surahTexts: Map<Int, SurahTextState> = emptyMap(),
    val cachedSurahCount: Int = 0,
    val prefetchProgress: Pair<Int, Int>? = null,
    val isDetectingLocation: Boolean = false,
    val locationNotice: String? = null
) {
    val activeSurahWindow: MovementWindow
        get() = if (quranMode == MovementMode.DAILY) dailySurahWindow else yearlySurahWindow

    val activeSurahInfo: SurahInfo
        get() = QuranSurahCatalog.byNumber(activeSurahWindow.number)

    val activeAsmaWindow: MovementWindow
        get() = if (asmaMode == MovementMode.DAILY) dailyAsmaWindow else yearlyAsmaWindow

    val activeAsmaName: AsmaName
        get() = AsmaUlHusnaRepository.byNumber(activeAsmaWindow.number)
}

class NoorFalakViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application)
    private val quranRepo = QuranTextRepository(application)

    private val _uiState = MutableStateFlow(NoorFalakUiState())
    val uiState: StateFlow<NoorFalakUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { saved ->
                _uiState.update { curr ->
                    recomputeCelestial(
                        curr.copy(
                            language = saved.language,
                            strings = AppLocalization.strings(saved.language),
                            location = saved.location,
                            darkTheme = saved.darkTheme,
                            readingAnchor = saved.readingAnchor
                        )
                    )
                }
            }
        }

        // Real-time ticker (1s) when in Live Mode
        viewModelScope.launch {
            while (isActive) {
                if (_uiState.value.isLiveMode) {
                    val now = System.currentTimeMillis()
                    _uiState.update { curr ->
                        recomputeCelestial(curr.copy(activeEpochMillis = now))
                    }
                }
                delay(1000L)
            }
        }

        // Load initial cached Surah count and automatically load current active Surah text
        viewModelScope.launch {
            val count = quranRepo.getCachedSurahCount()
            _uiState.update { it.copy(cachedSurahCount = count) }
            val activeNum = _uiState.value.activeSurahWindow.number
            loadSurahText(activeNum)
        }

        // If location permission is already granted, auto-detect once cleanly
        val hasCoarse = ContextCompat.checkSelfPermission(
            application,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCoarse) {
            detectLocationSilently()
        }
    }

    private fun recomputeCelestial(state: NoorFalakUiState): NoorFalakUiState {
        val loc = state.location
        val tz = TimeZone.getTimeZone(loc.timeZoneId)
        val epoch = state.activeEpochMillis

        val planetary = PlanetaryCalculator.calculate(epoch, loc.latitude, loc.longitude, tz)
        val lunar = SiderealLunarCalculator.calculate(epoch)
        val lunarBounds = LunarRiseCalculator.getActiveLunarDayBounds(epoch, loc.latitude, loc.longitude)
        val hijri = HijriCalendarEngine.getHijriState(epoch, loc.latitude, loc.longitude, tz)

        val riseMap = ReadingAnchor.entries.associateWith { anchor ->
            when (anchor) {
                ReadingAnchor.SUNRISE -> RiseBounds(
                    planetary.solarBounds.sunriseMillis,
                    planetary.solarBounds.sunsetMillis,
                    planetary.solarBounds.nextSunriseMillis
                )
                ReadingAnchor.MOONRISE -> RiseBounds(
                    lunarBounds.moonriseMillis,
                    lunarBounds.moonsetMillis,
                    lunarBounds.nextMoonriseMillis
                )
                else -> PlanetaryRiseCalculator.getActiveRiseBounds(
                    anchor, epoch, loc.latitude, loc.longitude, tz
                )
            }
        }
        val activeBounds = riseMap[state.readingAnchor] ?: RiseBounds(
            planetary.solarBounds.sunriseMillis,
            planetary.solarBounds.sunsetMillis,
            planetary.solarBounds.nextSunriseMillis
        )
        val (yearStart, yearEnd) = when (state.readingAnchor) {
            ReadingAnchor.SUNRISE -> hijri.muharram1SunriseMillis to hijri.nextMuharram1SunriseMillis
            ReadingAnchor.MOONRISE -> hijri.muharram1MoonriseMillis to hijri.nextMuharram1MoonriseMillis
            else -> HijriCalendarEngine.getYearlyRangeForAnchor(
                epoch, state.readingAnchor, loc.latitude, loc.longitude, tz
            )
        }

        val dayStart = activeBounds.riseMillis
        val dayEnd = activeBounds.nextRiseMillis

        val dailySurahWin = HijriCalendarEngine.computeCurrentMovement(epoch, dayStart, dayEnd, 114)
        val yearlySurahWin = HijriCalendarEngine.computeCurrentMovement(epoch, yearStart, yearEnd, 114)
        val allDailySurah = HijriCalendarEngine.computeAllWindows(epoch, dayStart, dayEnd, 114)
        val allYearlySurah = HijriCalendarEngine.computeAllWindows(epoch, yearStart, yearEnd, 114)

        val dailyAsmaWin = HijriCalendarEngine.computeCurrentMovement(epoch, dayStart, dayEnd, 99)
        val yearlyAsmaWin = HijriCalendarEngine.computeCurrentMovement(epoch, yearStart, yearEnd, 99)
        val allDailyAsma = HijriCalendarEngine.computeAllWindows(epoch, dayStart, dayEnd, 99)
        val allYearlyAsma = HijriCalendarEngine.computeAllWindows(epoch, yearStart, yearEnd, 99)

        return state.copy(
            planetaryState = planetary,
            lunarMansionState = lunar,
            lunarDayBounds = lunarBounds,
            activeAnchorBounds = activeBounds,
            allRiseBounds = riseMap,
            activeYearlyStartMillis = yearStart,
            activeYearlyEndMillis = yearEnd,
            hijriDate = hijri,
            dailySurahWindow = dailySurahWin,
            yearlySurahWindow = yearlySurahWin,
            allDailySurahWindows = allDailySurah,
            allYearlySurahWindows = allYearlySurah,
            dailyAsmaWindow = dailyAsmaWin,
            yearlyAsmaWindow = yearlyAsmaWin,
            allDailyAsmaWindows = allDailyAsma,
            allYearlyAsmaWindows = allYearlyAsma
        )
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.saveLanguage(language)
        }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            prefsRepo.saveLocation(city)
        }
    }

    fun toggleTheme() {
        val next = !_uiState.value.darkTheme
        viewModelScope.launch {
            prefsRepo.saveDarkTheme(next)
        }
    }

    fun setReadingAnchor(anchor: ReadingAnchor) {
        _uiState.update { curr ->
            recomputeCelestial(curr.copy(readingAnchor = anchor))
        }
        loadSurahText(_uiState.value.activeSurahWindow.number)
        viewModelScope.launch {
            prefsRepo.saveReadingAnchor(anchor)
        }
    }

    fun setQuranMode(mode: MovementMode) {
        _uiState.update { it.copy(quranMode = mode) }
        loadSurahText(_uiState.value.activeSurahWindow.number)
    }

    fun setAsmaMode(mode: MovementMode) {
        _uiState.update { it.copy(asmaMode = mode) }
    }

    fun setCustomDateTime(year: Int, monthZeroBased: Int, dayOfMonth: Int, hourOfDay: Int, minute: Int) {
        val tz = TimeZone.getTimeZone(_uiState.value.location.timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(year, monthZeroBased, dayOfMonth, hourOfDay, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val customMillis = cal.timeInMillis
        _uiState.update { curr ->
            recomputeCelestial(
                curr.copy(
                    isLiveMode = false,
                    activeEpochMillis = customMillis
                )
            )
        }
    }

    fun jumpToSunrise() {
        val sunrise = _uiState.value.planetaryState.solarBounds.sunriseMillis
        _uiState.update { curr ->
            recomputeCelestial(curr.copy(isLiveMode = false, activeEpochMillis = sunrise))
        }
    }

    fun jumpToMoonrise() {
        val moonrise = _uiState.value.lunarDayBounds.moonriseMillis
        _uiState.update { curr ->
            recomputeCelestial(curr.copy(isLiveMode = false, activeEpochMillis = moonrise))
        }
    }

    fun jumpToActiveAnchor() {
        val rise = _uiState.value.activeAnchorBounds.riseMillis
        if (rise > 0L) {
            _uiState.update { curr ->
                recomputeCelestial(curr.copy(isLiveMode = false, activeEpochMillis = rise))
            }
        }
    }

    fun jumpToMuharram1() {
        val currState = _uiState.value
        val m1 = if (currState.activeYearlyStartMillis > 0L) {
            currState.activeYearlyStartMillis
        } else {
            currState.hijriDate.muharram1SunriseMillis
        }
        _uiState.update { curr ->
            recomputeCelestial(curr.copy(isLiveMode = false, activeEpochMillis = m1))
        }
    }

    fun resetToLive() {
        val now = System.currentTimeMillis()
        _uiState.update { curr ->
            recomputeCelestial(curr.copy(isLiveMode = true, activeEpochMillis = now))
        }
    }

    fun toggleSurahExpanded(surahNumber: Int) {
        val currentExpanded = _uiState.value.expandedSurahNumber
        if (currentExpanded == surahNumber) {
            _uiState.update { it.copy(expandedSurahNumber = null) }
        } else {
            _uiState.update { it.copy(expandedSurahNumber = surahNumber) }
            loadSurahText(surahNumber)
        }
    }

    fun loadSurahText(surahNumber: Int) {
        val existing = _uiState.value.surahTexts[surahNumber]
        if (existing is SurahTextState.Ready || existing is SurahTextState.Loading) return

        _uiState.update {
            it.copy(surahTexts = it.surahTexts + (surahNumber to SurahTextState.Loading))
        }

        viewModelScope.launch {
            val result = quranRepo.getSurahAyahs(surahNumber)
            val count = quranRepo.getCachedSurahCount()
            _uiState.update {
                it.copy(
                    surahTexts = it.surahTexts + (surahNumber to result),
                    cachedSurahCount = count
                )
            }
        }
    }

    fun retrySurahText(surahNumber: Int) {
        _uiState.update {
            it.copy(surahTexts = it.surahTexts - surahNumber)
        }
        loadSurahText(surahNumber)
    }

    fun downloadAllSurahsOffline() {
        if (_uiState.value.prefetchProgress != null) return
        viewModelScope.launch {
            quranRepo.prefetchAllSurahs { done, total ->
                _uiState.update { it.copy(prefetchProgress = done to total, cachedSurahCount = done) }
            }
            val finalCount = quranRepo.getCachedSurahCount()
            _uiState.update { it.copy(prefetchProgress = null, cachedSurahCount = finalCount) }
        }
    }

    fun detectLocationSilently() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingLocation = true, locationNotice = null) }
            val detected = LocationDetector.detectCurrentLocation(getApplication())
            if (detected != null) {
                prefsRepo.saveLocation(detected)
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        locationNotice = "${detected.city}, ${detected.country}"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        locationNotice = "Could not detect GPS fix; select city manually"
                    )
                }
            }
        }
    }

    fun clearLocationNotice() {
        _uiState.update { it.copy(locationNotice = null) }
    }
}
