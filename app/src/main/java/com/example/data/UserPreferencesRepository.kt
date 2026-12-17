package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.CityLocation
import com.example.domain.model.ReadingAnchor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "noor_falak_prefs")

data class PersistedSettings(
    val language: AppLanguage,
    val location: CityLocation,
    val darkTheme: Boolean,
    val readingAnchor: ReadingAnchor
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val AUTO_DETECTED = booleanPreferencesKey("auto_detected")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val READING_ANCHOR = stringPreferencesKey("reading_anchor")
    }

    val settingsFlow: Flow<PersistedSettings> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE_CODE] ?: AppLanguage.EN.code
        val lang = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.EN

        val defaultCity = WorldCitiesCatalog.CITIES.first { it.id == "ng_lagos" }
        val city = CityLocation(
            id = prefs[Keys.CITY_ID] ?: defaultCity.id,
            city = prefs[Keys.CITY_NAME] ?: defaultCity.city,
            country = prefs[Keys.COUNTRY_NAME] ?: defaultCity.country,
            latitude = prefs[Keys.LATITUDE] ?: defaultCity.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: defaultCity.longitude,
            timeZoneId = prefs[Keys.TIMEZONE_ID] ?: defaultCity.timeZoneId,
            isAutoDetected = prefs[Keys.AUTO_DETECTED] ?: false
        )

        val anchorName = prefs[Keys.READING_ANCHOR] ?: ReadingAnchor.SUNRISE.name
        val anchor = ReadingAnchor.entries.firstOrNull { it.name == anchorName } ?: ReadingAnchor.SUNRISE

        PersistedSettings(
            language = lang,
            location = city,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            readingAnchor = anchor
        )
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun saveLocation(location: CityLocation) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = location.id
            prefs[Keys.CITY_NAME] = location.city
            prefs[Keys.COUNTRY_NAME] = location.country
            prefs[Keys.LATITUDE] = location.latitude
            prefs[Keys.LONGITUDE] = location.longitude
            prefs[Keys.TIMEZONE_ID] = location.timeZoneId
            prefs[Keys.AUTO_DETECTED] = location.isAutoDetected
        }
    }

    suspend fun saveDarkTheme(darkTheme: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = darkTheme
        }
    }

    suspend fun saveReadingAnchor(anchor: ReadingAnchor) {
        context.dataStore.edit { prefs ->
            prefs[Keys.READING_ANCHOR] = anchor.name
        }
    }
}
