package com.mia.sunnyenglish.speech

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.k2fsa.sherpa.onnx.SileroVadModelConfig
import com.k2fsa.sherpa.onnx.Vad
import com.k2fsa.sherpa.onnx.VadModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

data class RecordedAudioResult(
    val samples: FloatArray,
    val wavFilePath: String
)

/**
 * Records 16kHz Mono PCM audio, emits 50ms RMS levels for UI waveform,
 * uses Silero VAD to auto-stop after 900ms of silence (with 4.5s max timeout),
 * and saves a WAV file for playback ("Nghe lại giọng con").
 */
class AudioRecorderManager(private val context: Context) {

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private var vad: Vad? = null

    fun initVadIfNeeded() {
        if (vad != null) return
        runCatching {
            val config = VadModelConfig(
                sileroVadModelConfig = SileroVadModelConfig(
                    model = "models/silero_vad.onnx",
                    threshold = 0.45f,
                    minSilenceDuration = 0.9f,
                    minSpeechDuration = 0.15f,
                    windowSize = 512
                ),
                sampleRate = SAMPLE_RATE,
                numThreads = 1,
                provider = "cpu"
            )
            vad = Vad(assetManager = context.assets, config = config)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun recordUntilSilence(maxDurationMs: Long = 4500L): RecordedAudioResult =
        withContext(Dispatchers.IO) {
            initVadIfNeeded()
            vad?.reset()

            val minBuf = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(3200)

            val recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2
            )

            val allFloats = ArrayList<Float>(SAMPLE_RATE * 5)
            val pcmBytes = ByteArrayOutputStream()
            val frameShorts = ShortArray(800) // 50ms at 16kHz
            val frameFloats = FloatArray(800)

            _isRecording.value = true
            _rmsLevel.value = 0f

            var hasSpoken = false
            var silenceMs = 0L
            val startMs = System.currentTimeMillis()

            try {
                recorder.startRecording()
                while (System.currentTimeMillis() - startMs < maxDurationMs) {
                    val read = recorder.read(frameShorts, 0, frameShorts.size)
                    if (read <= 0) continue

                    var sumSq = 0.0
                    val byteBuf = ByteBuffer.allocate(read * 2).order(ByteOrder.LITTLE_ENDIAN)
                    for (i in 0 until read) {
                        val s = frameShorts[i]
                        byteBuf.putShort(s)
                        val f = s / 32768.0f
                        frameFloats[i] = f
                        allFloats.add(f)
                        sumSq += f * f
                    }
                    pcmBytes.write(byteBuf.array())

                    val rms = sqrt(sumSq / read).toFloat().coerceIn(0f, 1f)
                    _rmsLevel.value = rms

                    val speechDetected = checkVadOrEnergy(frameFloats, read, rms)
                    if (speechDetected) {
                        hasSpoken = true
                        silenceMs = 0L
                    } else if (hasSpoken) {
                        silenceMs += 50L
                        if (silenceMs >= 900L) {
                            break
                        }
                    }
                }
            } finally {
                runCatching {
                    recorder.stop()
                    recorder.release()
                }
                _isRecording.value = false
                _rmsLevel.value = 0f
            }

            val wavFile = saveWav(pcmBytes.toByteArray())
            RecordedAudioResult(
                samples = allFloats.toFloatArray(),
                wavFilePath = wavFile.absolutePath
            )
        }

    private fun checkVadOrEnergy(samples: FloatArray, count: Int, rms: Float): Boolean {
        val currentVad = vad
        if (currentVad != null && count >= 512) {
            return runCatching {
                currentVad.acceptWaveform(samples.copyOf(512))
                currentVad.isSpeechDetected()
            }.getOrElse { rms > 0.035f }
        }
        return rms > 0.035f
    }

    private fun saveWav(pcmData: ByteArray): File {
        val dir = File(context.filesDir, "recordings").apply { mkdirs() }
        val outFile = File(dir, "attempt_${System.currentTimeMillis()}.wav")
        val lastFile = File(dir, "last_attempt.wav")

        writeWavFile(outFile, pcmData)
        writeWavFile(lastFile, pcmData)
        cleanupOldRecordings(dir, maxKeep = 25)
        return outFile
    }

    private fun cleanupOldRecordings(dir: File, maxKeep: Int) {
        runCatching {
            val attempts = dir.listFiles { f ->
                f.isFile && f.name.startsWith("attempt_") && f.name.endsWith(".wav")
            } ?: return
            if (attempts.size > maxKeep) {
                attempts.sortedByDescending { it.lastModified() }
                    .drop(maxKeep)
                    .forEach { it.delete() }
            }
        }
    }

    private fun writeWavFile(file: File, pcmData: ByteArray) {
        val totalAudioLen = pcmData.size
        val totalDataLen = totalAudioLen + 36
        val byteRate = SAMPLE_RATE * 2

        FileOutputStream(file).use { fos ->
            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            header.put("RIFF".toByteArray())
            header.putInt(totalDataLen)
            header.put("WAVE".toByteArray())
            header.put("fmt ".toByteArray())
            header.putInt(16)
            header.putShort(1) // PCM
            header.putShort(1) // Mono
            header.putInt(SAMPLE_RATE)
            header.putInt(byteRate)
            header.putShort(2)
            header.putShort(16)
            header.put("data".toByteArray())
            header.putInt(totalAudioLen)
            fos.write(header.array())
            fos.write(pcmData)
        }
    }

    fun release() {
        vad?.release()
        vad = null
    }

    companion object {
        const val SAMPLE_RATE = 16000
    }
}
