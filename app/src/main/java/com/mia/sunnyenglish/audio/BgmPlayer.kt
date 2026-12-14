package com.mia.sunnyenglish.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Gentle looping music-box background music player with automatic ducking
 * when Sunny Bear speaks.
 */
class BgmPlayer(private val context: Context) {

    private var player: MediaPlayer? = null
    private var baseVolume: Float = 0.15f
    private var isDucked: Boolean = false

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    fun startIfNeeded() {
        if (player != null) return
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                context.assets.openFd("audio/bgm/sunny_loop.ogg").use { afd ->
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                isLooping = true
                prepare()
                start()
            }
            player = mp
            applyVolume()
        }
    }

    fun setMuted(muted: Boolean) {
        _isMuted.value = muted
        applyVolume()
    }

    fun toggleMute() {
        setMuted(!_isMuted.value)
    }

    fun setBaseVolume(volume: Float) {
        baseVolume = volume.coerceIn(0f, 0.5f)
        applyVolume()
    }

    fun setDucked(ducked: Boolean) {
        if (isDucked != ducked) {
            isDucked = ducked
            applyVolume()
        }
    }

    private fun applyVolume() {
        val v = when {
            _isMuted.value -> 0f
            isDucked -> (baseVolume * 0.28f).coerceAtMost(0.05f)
            else -> baseVolume
        }
        runCatching { player?.setVolume(v, v) }
    }

    fun pause() {
        runCatching { if (player?.isPlaying == true) player?.pause() }
    }

    fun resume() {
        runCatching {
            if (player == null) startIfNeeded() else if (player?.isPlaying == false) player?.start()
        }
    }

    fun release() {
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
    }
}
