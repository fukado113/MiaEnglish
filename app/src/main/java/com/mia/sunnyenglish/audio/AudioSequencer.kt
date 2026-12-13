package com.mia.sunnyenglish.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

data class AudioStep(
    val assetPath: String,
    val pauseAfterMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isLocalFile: Boolean = false
)

/**
 * Single-threaded audio sequencer ensuring zero overlap and 0ms interruption
 * whenever the child taps a new button.
 */
class AudioSequencer(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var currentJob: Job? = null
    private var activePlayer: MediaPlayer? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun playSingle(
        assetPath: String,
        speed: Float = 1.0f,
        pauseAfterMs: Long = 0L,
        isLocalFile: Boolean = false,
        onComplete: (() -> Unit)? = null
    ) {
        playSequence(
            steps = listOf(AudioStep(assetPath, pauseAfterMs, speed, isLocalFile)),
            onComplete = onComplete
        )
    }

    fun playSequence(
        steps: List<AudioStep>,
        onComplete: (() -> Unit)? = null
    ) {
        val previousJob = currentJob
        releaseActivePlayer()
        currentJob = scope.launch {
            previousJob?.cancelAndJoin()
            _isPlaying.value = true
            try {
                for (step in steps) {
                    playStepBlocking(step)
                    if (step.pauseAfterMs > 0) {
                        delay(step.pauseAfterMs)
                    }
                }
                onComplete?.invoke()
            } finally {
                _isPlaying.value = false
            }
        }
    }

    fun stop() {
        currentJob?.cancel()
        currentJob = null
        releaseActivePlayer()
        _isPlaying.value = false
    }

    private suspend fun playStepBlocking(step: AudioStep) = withContext(Dispatchers.IO) {
        suspendCancellableCoroutine<Unit> { cont ->
            val player = MediaPlayer()
            activePlayer = player
            var resumed = false

            fun safeResume() {
                if (!resumed && cont.isActive) {
                    resumed = true
                    cont.resume(Unit)
                }
            }

            try {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                if (step.isLocalFile) {
                    val f = File(step.assetPath)
                    if (!f.exists()) {
                        player.release()
                        activePlayer = null
                        safeResume()
                        return@suspendCancellableCoroutine
                    }
                    player.setDataSource(f.absolutePath)
                } else {
                    context.assets.openFd(step.assetPath).use { afd ->
                        player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                }

                player.setOnCompletionListener { mp ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                    safeResume()
                }
                player.setOnErrorListener { mp, _, _ ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                    safeResume()
                    true
                }
                player.prepare()
                val clampedSpeed = step.playbackSpeed.coerceIn(0.5f, 1.5f)
                if (clampedSpeed != 1.0f) {
                    player.playbackParams = PlaybackParams().setSpeed(clampedSpeed)
                }
                player.start()
            } catch (_: Exception) {
                runCatching { player.release() }
                if (activePlayer === player) activePlayer = null
                safeResume()
            }

            cont.invokeOnCancellation {
                runCatching {
                    if (player.isPlaying) player.stop()
                    player.release()
                }
                if (activePlayer === player) activePlayer = null
            }
        }
    }

    private fun releaseActivePlayer() {
        val p = activePlayer
        activePlayer = null
        if (p != null) {
            runCatching {
                if (p.isPlaying) p.stop()
                p.release()
            }
        }
    }

    fun release() {
        stop()
    }
}
