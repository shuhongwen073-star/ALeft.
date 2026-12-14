package com.aleft.app.core.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aleft.app.core.common.model.BoardingPassTheme
import com.aleft.app.core.common.settings.AircraftTheme
import com.aleft.app.core.common.settings.AppLanguage
import com.aleft.app.core.common.settings.AppSettings
import com.aleft.app.core.common.settings.MapTheme
import com.aleft.app.core.common.settings.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "aleft_settings")

/**
 * 应用设置（DataStore 持久化）。
 */
@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = enumValueOrDefault(prefs[KEY_THEME_MODE], ThemeMode.SYSTEM),
            mapTheme = enumValueOrDefault(prefs[KEY_MAP_THEME], MapTheme.DARK),
            aircraftTheme = enumValueOrDefault(prefs[KEY_AIRCRAFT_THEME], AircraftTheme.DEFAULT),
            boardingPassTheme = enumValueOrDefault(prefs[KEY_BOARDING_THEME], BoardingPassTheme.STANDARD),
            language = enumValueOrDefault(prefs[KEY_LANGUAGE], AppLanguage.FOLLOW_SYSTEM),
            vibrationEnabled = prefs[KEY_VIBRATION] ?: true,
            audioEnabled = prefs[KEY_AUDIO] ?: true,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS] ?: true,
            focusReminderEnabled = prefs[KEY_FOCUS_REMINDER] ?: true,
            allowlist = prefs[KEY_ALLOWLIST] ?: emptySet(),
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) = edit { it[KEY_THEME_MODE] = mode.name }

    suspend fun setMapTheme(theme: MapTheme) = edit { it[KEY_MAP_THEME] = theme.name }

    suspend fun setAircraftTheme(theme: AircraftTheme) = edit { it[KEY_AIRCRAFT_THEME] = theme.name }

    suspend fun setBoardingPassTheme(theme: BoardingPassTheme) = edit { it[KEY_BOARDING_THEME] = theme.name }

    suspend fun setLanguage(language: AppLanguage) = edit { it[KEY_LANGUAGE] = language.name }

    suspend fun setVibrationEnabled(enabled: Boolean) = edit { it[KEY_VIBRATION] = enabled }

    suspend fun setAudioEnabled(enabled: Boolean) = edit { it[KEY_AUDIO] = enabled }

    suspend fun setNotificationsEnabled(enabled: Boolean) = edit { it[KEY_NOTIFICATIONS] = enabled }

    suspend fun setFocusReminderEnabled(enabled: Boolean) = edit { it[KEY_FOCUS_REMINDER] = enabled }

    suspend fun setAllowlist(packages: Set<String>) = edit { it[KEY_ALLOWLIST] = packages }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.settingsDataStore.edit(block)
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_MAP_THEME = stringPreferencesKey("map_theme")
        val KEY_AIRCRAFT_THEME = stringPreferencesKey("aircraft_theme")
        val KEY_BOARDING_THEME = stringPreferencesKey("boarding_theme")
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_VIBRATION = booleanPreferencesKey("vibration")
        val KEY_AUDIO = booleanPreferencesKey("audio")
        val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications")
        val KEY_FOCUS_REMINDER = booleanPreferencesKey("focus_reminder")
        val KEY_ALLOWLIST = stringSetPreferencesKey("allowlist")

        inline fun <reified T : Enum<T>> enumValueOrDefault(value: String?, default: T): T =
            value?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
    }
}
