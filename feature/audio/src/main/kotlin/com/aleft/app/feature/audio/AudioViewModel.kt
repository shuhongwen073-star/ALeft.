package com.aleft.app.feature.audio

import androidx.lifecycle.ViewModel
import com.aleft.app.core.media.AmbientAudioPlayer
import com.aleft.app.core.media.AmbientSound
import com.aleft.app.core.media.AnnouncementText
import com.aleft.app.core.media.VoiceAnnouncer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AudioViewModel @Inject constructor(
    private val player: AmbientAudioPlayer,
    private val announcer: VoiceAnnouncer,
) : ViewModel() {

    val sounds: List<AmbientSound> = AmbientSound.entries

    private val _current = MutableStateFlow<AmbientSound?>(null)
    val current: StateFlow<AmbientSound?> = _current.asStateFlow()

    private val _playing = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = _playing.asStateFlow()

    private val _volume = MutableStateFlow(0.5f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    fun toggle(sound: AmbientSound) {
        if (_current.value == sound && _playing.value) {
            player.pause()
            _playing.value = false
        } else {
            player.play(sound)
            _current.value = sound
            _playing.value = true
        }
    }

    fun setVolume(v: Float) {
        _volume.value = v
        player.setVolume(v)
    }

    fun testBoarding() {
        announcer.speak(AnnouncementText.boarding("AL1214-08", "纽约"))
    }

    fun testLanding() {
        announcer.speak(AnnouncementText.landing())
    }
}
