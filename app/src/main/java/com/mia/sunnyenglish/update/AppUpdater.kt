package com.mia.sunnyenglish.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.mia.sunnyenglish.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class GitHubAssetDto(
    val name: String,
    @SerialName("browser_download_url") val browserDownloadUrl: String
)

@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String,
    val name: String = "",
    val body: String = "",
    val assets: List<GitHubAssetDto> = emptyList()
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val latestTag: String,
        val notes: String,
        val downloadUrl: String
    ) : UpdateCheckResult()

    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

/**
 * Checks GitHub Releases (fukado113/MiaEnglish) for newer APK versions
 * and downloads + triggers the Android package installer when requested by a parent.
 */
object AppUpdater {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/fukado113/MiaEnglish/releases/latest"
    private const val APK_ASSET_NAME = "MiaSunnyEnglish-arm64-v8a.apk"

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Automatically deletes any previously downloaded update APK inside app cache
     * after the new version launches so zero extra APK files remain on the device.
     */
    fun cleanupCachedUpdates(context: Context) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates")
            if (updatesDir.exists()) {
                updatesDir.listFiles()?.forEach { it.delete() }
            }
        }
    }

    suspend fun checkLatestRelease(): UpdateCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return@withContext UpdateCheckResult.Error("Không kết nối được GitHub (HTTP $code)")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val release = json.decodeFromString(GitHubReleaseDto.serializer(), body)
            val apkAsset = release.assets.firstOrNull { it.name == APK_ASSET_NAME }
                ?: release.assets.firstOrNull { it.name.endsWith(".apk") }
                ?: return@withContext UpdateCheckResult.Error("Chưa tìm thấy file APK trong Release ${release.tagName}")

            if (isNewerVersion(release.tagName, BuildConfig.VERSION_NAME)) {
                UpdateCheckResult.UpdateAvailable(
                    latestTag = release.tagName,
                    notes = release.body,
                    downloadUrl = apkAsset.browserDownloadUrl
                )
            } else {
                UpdateCheckResult.UpToDate("v${BuildConfig.VERSION_NAME}")
            }
        }.getOrElse {
            UpdateCheckResult.Error("Cần Wi-Fi để kiểm tra cập nhật (${it.message ?: "lỗi mạng"})")
        }
    }

    fun isNewerVersion(remoteTag: String, currentVersionName: String): Boolean {
        val remoteParts = remoteTag.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val localParts = currentVersionName.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }

    suspend fun downloadAndInstall(
        context: Context,
        downloadUrl: String,
        onProgress: (Float) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, APK_ASSET_NAME)

            val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15000
                readTimeout = 30000
            }
            conn.connect()
            val totalBytes = conn.contentLengthLong.coerceAtLeast(1L)

            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress((downloaded.toFloat() / totalBytes).coerceIn(0f, 1f))
                    }
                }
            }
            conn.disconnect()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            withContext(Dispatchers.Main) {
                context.startActivity(intent)
            }
        }
    }
}
