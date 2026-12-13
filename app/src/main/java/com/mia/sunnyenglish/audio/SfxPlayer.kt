package com.mia.sunnyenglish.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.util.concurrent.ConcurrentHashMap

/**
 * Zero-latency SoundPool player for tactile UI feedback (pop, chime, gentle, lullaby).
 */
class SfxPlayer(private val context: Context) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = ConcurrentHashMap<String, Int>()

    init {
        preload("audio/sfx/pop.ogg")
        preload("audio/sfx/chime.ogg")
        preload("audio/sfx/gentle.ogg")
        preload("audio/sfx/lullaby.ogg")
    }

    private fun preload(assetPath: String) {
        runCatching {
            context.assets.openFd(assetPath).use { afd ->
                val id = soundPool.load(afd, 1)
                soundIds[assetPath] = id
            }
        }
    }

    fun playPop() = play("audio/sfx/pop.ogg", 0.7f)
    fun playChime() = play("audio/sfx/chime.ogg", 0.85f)
    fun playGentle() = play("audio/sfx/gentle.ogg", 0.75f)
    fun playLullaby() = play("audio/sfx/lullaby.ogg", 0.75f)

    fun play(assetPath: String, volume: Float = 0.8f) {
        val id = soundIds[assetPath] ?: return
        soundPool.play(id, volume, volume, 1, 0, 1.0f)
    }

    fun release() {
        soundPool.release()
    }
}
