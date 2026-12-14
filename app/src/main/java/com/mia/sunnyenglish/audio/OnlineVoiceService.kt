package com.mia.sunnyenglish.audio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

/**
 * Fetches natural free online TTS audio when Wi-Fi is available and caches it permanently
 * under filesDir/tts_cache/ so repeated plays are instant 0ms.
 * Seamlessly falls back to bundled offline .ogg assets if offline or on any network error.
 */
class OnlineVoiceService(private val context: Context) {

    private val cacheDir: File by lazy {
        File(context.filesDir, "tts_cache").apply { mkdirs() }
    }

    /**
     * Returns a local cached file path if online TTS is enabled and succeeded/cached,
     * or null to fall back to the bundled offline asset.
     */
    suspend fun resolveOnlineOrNull(
        text: String,
        langCode: String, // "vi" or "en"
        enabled: Boolean
    ): String? = withContext(Dispatchers.IO) {
        if (!enabled || text.isBlank()) return@withContext null

        val key = sha256("${langCode}_${text}")
        val cached = File(cacheDir, "$key.mp3")
        if (cached.exists() && cached.length() > 512) {
            return@withContext cached.absolutePath
        }

        runCatching {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val endpoint =
                "https://translate.googleapis.com/translate_tts?ie=UTF-8&client=tw-ob&tl=$langCode&q=$encoded"
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2200
                readTimeout = 3000
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val tmp = File(cacheDir, "$key.tmp")
                conn.inputStream.use { input ->
                    tmp.outputStream().use { output -> input.copyTo(output) }
                }
                conn.disconnect()
                if (tmp.length() > 512) {
                    tmp.renameTo(cached)
                    return@withContext cached.absolutePath
                } else {
                    tmp.delete()
                }
            } else {
                conn.disconnect()
            }
            null
        }.getOrNull()
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }
}
