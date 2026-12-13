package com.mia.sunnyenglish.speech

import android.content.Context
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Offline Whisper tiny.en (int8) speech recognizer powered by Sherpa-ONNX.
 * Initialized once in the background when the app launches.
 */
class SherpaSpeechEngine(private val context: Context) {

    private var recognizer: OfflineRecognizer? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    suspend fun initInBackground() = withContext(Dispatchers.IO) {
        if (recognizer != null) {
            _isReady.value = true
            return@withContext
        }
        runCatching {
            val whisperConfig = OfflineWhisperModelConfig(
                encoder = "models/whisper-tiny-en/tiny.en-encoder.int8.onnx",
                decoder = "models/whisper-tiny-en/tiny.en-decoder.int8.onnx",
                language = "en",
                task = "transcribe",
                tailPaddings = 1000
            )
            val modelConfig = OfflineModelConfig(
                whisper = whisperConfig,
                tokens = "models/whisper-tiny-en/tiny.en-tokens.txt",
                numThreads = 2,
                debug = false,
                provider = "cpu"
            )
            val config = OfflineRecognizerConfig(
                modelConfig = modelConfig,
                decodingMethod = "greedy_search"
            )
            recognizer = OfflineRecognizer(
                assetManager = context.assets,
                config = config
            )
            _isReady.value = true
        }.onFailure {
            _isReady.value = false
        }
    }

    suspend fun transcribe(samples: FloatArray, sampleRate: Int = 16000): String =
        withContext(Dispatchers.Default) {
            val rec = recognizer ?: return@withContext ""
            if (samples.isEmpty()) return@withContext ""

            val stream = rec.createStream()
            try {
                stream.acceptWaveform(samples, sampleRate)
                rec.decode(stream)
                rec.getResult(stream).text.trim()
            } finally {
                stream.release()
            }
        }

    fun release() {
        recognizer?.release()
        recognizer = null
        _isReady.value = false
    }
}
