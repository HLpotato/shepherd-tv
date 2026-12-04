package com.shepherdtv.launcher.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private val Context.dataStore by preferencesDataStore(name = "shepherd_tv_settings")

@Serializable
data class LauncherSettings(
    // Psalm 23 settings
    val psalmTranslation: String = "KJV", // KJV, WEB, CUSTOM
    val psalmIntervalSeconds: Int = 15,
    val psalmShowReference: Boolean = true,
    val psalmCustomVerses: String = "",

    // Scheduled PG / Family mode settings
    val pgScheduleEnabled: Boolean = true,
    val pgStartHour: Int = 6,
    val pgStartMinute: Int = 0,
    val pgEndHour: Int = 21,
    val pgEndMinute: Int = 0,
    val manualModeOverride: String = "AUTO", // AUTO, FAMILY, EVENING

    // Weather (Open-Meteo, zero API key; user configures their city/coords on-device)
    val weatherCityLabel: String = "",
    val weatherLatitude: Double = 0.0,
    val weatherLongitude: Double = 0.0,
    val weatherUseFahrenheit: Boolean = true,

    // Household Hub (all stored strictly on-device)
    val icalUrl: String = "",
    val householdNotes: String = "Welcome home! Open the phone config URL in Settings to add your family calendar, weather location, and notes.",
    val dailyDevotionalText: String = "Be still, and know that I am God. — Psalm 46:10",

    // App & Visual Theme preferences
    val preferSmartTube: Boolean = true,
    val visualTheme: String = "AURORA" // AURORA, CINEMA, HEARTH, MIDNIGHT
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val PSALM_TRANSLATION = stringPreferencesKey("psalm_translation")
        val PSALM_INTERVAL = intPreferencesKey("psalm_interval_seconds")
        val PSALM_SHOW_REF = booleanPreferencesKey("psalm_show_ref")
        val PSALM_CUSTOM = stringPreferencesKey("psalm_custom_verses")

        val PG_SCHEDULE_ENABLED = booleanPreferencesKey("pg_schedule_enabled")
        val PG_START_HOUR = intPreferencesKey("pg_start_hour")
        val PG_START_MINUTE = intPreferencesKey("pg_start_minute")
        val PG_END_HOUR = intPreferencesKey("pg_end_hour")
        val PG_END_MINUTE = intPreferencesKey("pg_end_minute")
        val MANUAL_MODE_OVERRIDE = stringPreferencesKey("manual_mode_override")

        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_LAT = doublePreferencesKey("weather_lat")
        val WEATHER_LON = doublePreferencesKey("weather_lon")
        val WEATHER_FAHRENHEIT = booleanPreferencesKey("weather_fahrenheit")

        val ICAL_URL = stringPreferencesKey("ical_url")
        val HOUSEHOLD_NOTES = stringPreferencesKey("household_notes")
        val DAILY_DEVOTIONAL = stringPreferencesKey("daily_devotional")
        val PREFER_SMARTTUBE = booleanPreferencesKey("prefer_smarttube")
        val VISUAL_THEME = stringPreferencesKey("visual_theme")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { prefs ->
        LauncherSettings(
            psalmTranslation = prefs[Keys.PSALM_TRANSLATION] ?: "KJV",
            psalmIntervalSeconds = (prefs[Keys.PSALM_INTERVAL] ?: 15).coerceIn(5, 120),
            psalmShowReference = prefs[Keys.PSALM_SHOW_REF] ?: true,
            psalmCustomVerses = prefs[Keys.PSALM_CUSTOM] ?: "",
            pgScheduleEnabled = prefs[Keys.PG_SCHEDULE_ENABLED] ?: true,
            pgStartHour = (prefs[Keys.PG_START_HOUR] ?: 6).coerceIn(0, 23),
            pgStartMinute = (prefs[Keys.PG_START_MINUTE] ?: 0).coerceIn(0, 59),
            pgEndHour = (prefs[Keys.PG_END_HOUR] ?: 21).coerceIn(0, 23),
            pgEndMinute = (prefs[Keys.PG_END_MINUTE] ?: 0).coerceIn(0, 59),
            manualModeOverride = prefs[Keys.MANUAL_MODE_OVERRIDE] ?: "AUTO",
            weatherCityLabel = prefs[Keys.WEATHER_CITY] ?: "",
            weatherLatitude = prefs[Keys.WEATHER_LAT] ?: 0.0,
            weatherLongitude = prefs[Keys.WEATHER_LON] ?: 0.0,
            weatherUseFahrenheit = prefs[Keys.WEATHER_FAHRENHEIT] ?: true,
            icalUrl = prefs[Keys.ICAL_URL] ?: "",
            householdNotes = prefs[Keys.HOUSEHOLD_NOTES]
                ?: "Welcome home! Open the phone config URL in Settings to add your family calendar, weather location, and notes.",
            dailyDevotionalText = prefs[Keys.DAILY_DEVOTIONAL]
                ?: "Be still, and know that I am God. — Psalm 46:10",
            preferSmartTube = prefs[Keys.PREFER_SMARTTUBE] ?: true,
            visualTheme = prefs[Keys.VISUAL_THEME] ?: "AURORA"
        )
    }

    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        context.dataStore.edit { prefs ->
            val current = LauncherSettings(
                psalmTranslation = prefs[Keys.PSALM_TRANSLATION] ?: "KJV",
                psalmIntervalSeconds = prefs[Keys.PSALM_INTERVAL] ?: 15,
                psalmShowReference = prefs[Keys.PSALM_SHOW_REF] ?: true,
                psalmCustomVerses = prefs[Keys.PSALM_CUSTOM] ?: "",
                pgScheduleEnabled = prefs[Keys.PG_SCHEDULE_ENABLED] ?: true,
                pgStartHour = prefs[Keys.PG_START_HOUR] ?: 6,
                pgStartMinute = prefs[Keys.PG_START_MINUTE] ?: 0,
                pgEndHour = prefs[Keys.PG_END_HOUR] ?: 21,
                pgEndMinute = prefs[Keys.PG_END_MINUTE] ?: 0,
                manualModeOverride = prefs[Keys.MANUAL_MODE_OVERRIDE] ?: "AUTO",
                weatherCityLabel = prefs[Keys.WEATHER_CITY] ?: "",
                weatherLatitude = prefs[Keys.WEATHER_LAT] ?: 0.0,
                weatherLongitude = prefs[Keys.WEATHER_LON] ?: 0.0,
                weatherUseFahrenheit = prefs[Keys.WEATHER_FAHRENHEIT] ?: true,
                icalUrl = prefs[Keys.ICAL_URL] ?: "",
                householdNotes = prefs[Keys.HOUSEHOLD_NOTES] ?: "",
                dailyDevotionalText = prefs[Keys.DAILY_DEVOTIONAL] ?: "",
                preferSmartTube = prefs[Keys.PREFER_SMARTTUBE] ?: true,
                visualTheme = prefs[Keys.VISUAL_THEME] ?: "AURORA"
            )
            val updated = transform(current)
            prefs[Keys.PSALM_TRANSLATION] = updated.psalmTranslation
            prefs[Keys.PSALM_INTERVAL] = updated.psalmIntervalSeconds.coerceIn(5, 120)
            prefs[Keys.PSALM_SHOW_REF] = updated.psalmShowReference
            prefs[Keys.PSALM_CUSTOM] = updated.psalmCustomVerses
            prefs[Keys.PG_SCHEDULE_ENABLED] = updated.pgScheduleEnabled
            prefs[Keys.PG_START_HOUR] = updated.pgStartHour.coerceIn(0, 23)
            prefs[Keys.PG_START_MINUTE] = updated.pgStartMinute.coerceIn(0, 59)
            prefs[Keys.PG_END_HOUR] = updated.pgEndHour.coerceIn(0, 23)
            prefs[Keys.PG_END_MINUTE] = updated.pgEndMinute.coerceIn(0, 59)
            prefs[Keys.MANUAL_MODE_OVERRIDE] = updated.manualModeOverride
            prefs[Keys.WEATHER_CITY] = updated.weatherCityLabel
            prefs[Keys.WEATHER_LAT] = updated.weatherLatitude
            prefs[Keys.WEATHER_LON] = updated.weatherLongitude
            prefs[Keys.WEATHER_FAHRENHEIT] = updated.weatherUseFahrenheit
            prefs[Keys.ICAL_URL] = updated.icalUrl
            prefs[Keys.HOUSEHOLD_NOTES] = updated.householdNotes
            prefs[Keys.DAILY_DEVOTIONAL] = updated.dailyDevotionalText
            prefs[Keys.PREFER_SMARTTUBE] = updated.preferSmartTube
            prefs[Keys.VISUAL_THEME] = updated.visualTheme
        }
    }
}
