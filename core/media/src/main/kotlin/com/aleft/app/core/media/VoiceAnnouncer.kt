package com.aleft.app.core.media

import android.content.Context
import android.speech.tts.TextToSpeech
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 语音播报（Android TextToSpeech 封装）。
 */
@Singleton
class VoiceAnnouncer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private var tts: TextToSpeech? = null
    private var ready = false

    private fun ensureTts() {
        if (tts == null) {
            tts = TextToSpeech(context) { status ->
                ready = status == TextToSpeech.SUCCESS
                tts?.language = Locale.CHINA
            }
        }
    }

    fun speak(text: String) {
        ensureTts()
        if (ready) {
            tts?.speak(text, TextToSpeech.QUEUE_ADD, null, "aleft-announcement")
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
        ready = false
    }
}
