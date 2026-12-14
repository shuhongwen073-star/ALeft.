package com.aleft.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleft.app.core.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AllowlistViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val allowlist: StateFlow<Set<String>> = settingsRepository.settings
        .map { it.allowlist }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    fun toggle(packageName: String) {
        val updated = if (packageName in allowlist.value) allowlist.value - packageName else allowlist.value + packageName
        viewModelScope.launch { settingsRepository.setAllowlist(updated) }
    }
}
