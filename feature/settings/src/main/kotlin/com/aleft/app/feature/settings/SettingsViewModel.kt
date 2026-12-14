package com.aleft.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.common.model.BoardingPassTheme
import com.aleft.app.core.common.settings.AircraftTheme
import com.aleft.app.core.common.settings.AppLanguage
import com.aleft.app.core.common.settings.AppSettings
import com.aleft.app.core.common.settings.MapTheme
import com.aleft.app.core.common.settings.ThemeMode
import com.aleft.app.core.data.repository.FocusAssistRepository
import com.aleft.app.core.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val focusAssistRepository: FocusAssistRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val interruptionCount: StateFlow<Int> = focusAssistRepository.observeInterruptions()
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setMapTheme(theme: MapTheme) = viewModelScope.launch { settingsRepository.setMapTheme(theme) }
    fun setAircraftTheme(theme: AircraftTheme) = viewModelScope.launch { settingsRepository.setAircraftTheme(theme) }
    fun setBoardingPassTheme(theme: BoardingPassTheme) = viewModelScope.launch { settingsRepository.setBoardingPassTheme(theme) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { settingsRepository.setLanguage(language) }
    fun setVibrationEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setVibrationEnabled(enabled) }
    fun setAudioEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setAudioEnabled(enabled) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setNotificationsEnabled(enabled) }
    fun setFocusReminderEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setFocusReminderEnabled(enabled) }

    fun clearInterruptions() = viewModelScope.launch { focusAssistRepository.clearInterruptions() }
}
