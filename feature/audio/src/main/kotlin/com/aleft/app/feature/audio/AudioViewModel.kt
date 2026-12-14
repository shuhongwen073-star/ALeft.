package com.aleft.app.feature.audio

import androidx.lifecycle.ViewModel
import com.aleft.app.core.common.model.AudioPreset
import com.aleft.app.core.data.repository.CatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AudioViewModel @Inject constructor(
    catalog: CatalogRepository,
) : ViewModel() {

    private val _presets = MutableStateFlow(catalog.audioPresets())
    val presets: StateFlow<List<AudioPreset>> = _presets.asStateFlow()

    private val _voiceEnabled = MutableStateFlow(true)
    val voiceEnabled: StateFlow<Boolean> = _voiceEnabled.asStateFlow()

    fun toggle(id: String) {
        _presets.value = _presets.value.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
    }

    fun setVolume(id: String, volume: Float) {
        _presets.value = _presets.value.map { if (it.id == id) it.copy(volume = volume) else it }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        _voiceEnabled.value = enabled
    }
}
