package com.aleft.app.core.media

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.RawResourceDataSource
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 环境音播放器（Media3 ExoPlayer 封装）。
 * 支持播放/暂停/音量/循环；单例常驻，飞行期间由前台服务保持进程从而后台播放。
 */
@Singleton
class AmbientAudioPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private var player: ExoPlayer? = null
    private var currentSound: AmbientSound? = null

    private fun ensurePlayer(): ExoPlayer {
        var p = player
        if (p == null) {
            p = ExoPlayer.Builder(context).build().also {
                it.repeatMode = Player.REPEAT_MODE_ONE
            }
            player = p
        }
        return p
    }

    fun play(sound: AmbientSound) {
        val p = ensurePlayer()
        if (currentSound != sound) {
            p.setMediaItem(MediaItem.fromUri(RawResourceDataSource.buildRawResourceUri(sound.rawResId)))
            currentSound = sound
        }
        p.prepare()
        p.play()
    }

    fun pause() {
        player?.pause()
    }

    fun resume() {
        player?.play()
    }

    fun stop() {
        player?.stop()
        currentSound = null
    }

    fun setVolume(volume: Float) {
        player?.volume = volume.coerceIn(0f, 1f)
    }

    fun isPlaying(): Boolean = player?.isPlaying == true

    fun current(): AmbientSound? = currentSound

    fun release() {
        player?.release()
        player = null
        currentSound = null
    }
}
