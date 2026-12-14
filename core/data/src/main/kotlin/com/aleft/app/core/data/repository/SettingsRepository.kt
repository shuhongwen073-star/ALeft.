package com.aleft.app.core.data.repository

import com.aleft.app.core.common.settings.AppSettings
import com.aleft.app.core.common.settings.ThemeMode
import com.aleft.app.core.common.settings.MapTheme
import com.aleft.app.core.common.settings.AircraftTheme
import com.aleft.app.core.common.settings.AppLanguage
import com.aleft.app.core.common.model.BoardingPassTheme
import com.aleft.app.core.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: SettingsDataStore,
) {
    val settings: Flow<AppSettings> = dataStore.settings

    suspend fun setThemeMode(mode: ThemeMode) = dataStore.setThemeMode(mode)
    suspend fun setMapTheme(theme: MapTheme) = dataStore.setMapTheme(theme)
    suspend fun setAircraftTheme(theme: AircraftTheme) = dataStore.setAircraftTheme(theme)
    suspend fun setBoardingPassTheme(theme: BoardingPassTheme) = dataStore.setBoardingPassTheme(theme)
    suspend fun setLanguage(language: AppLanguage) = dataStore.setLanguage(language)
    suspend fun setVibrationEnabled(enabled: Boolean) = dataStore.setVibrationEnabled(enabled)
    suspend fun setAudioEnabled(enabled: Boolean) = dataStore.setAudioEnabled(enabled)
    suspend fun setNotificationsEnabled(enabled: Boolean) = dataStore.setNotificationsEnabled(enabled)
    suspend fun setFocusReminderEnabled(enabled: Boolean) = dataStore.setFocusReminderEnabled(enabled)
    suspend fun setAllowlist(packages: Set<String>) = dataStore.setAllowlist(packages)
}
