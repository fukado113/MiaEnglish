package com.mia.sunnyenglish.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.BuildConfig
import com.mia.sunnyenglish.data.db.SpeechAttemptEntity
import com.mia.sunnyenglish.data.db.UserProfileEntity
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyGreen
import com.mia.sunnyenglish.ui.theme.SunnySky
import com.mia.sunnyenglish.update.AppUpdater
import com.mia.sunnyenglish.update.UpdateCheckResult
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ParentDashboardScreen(
    profile: UserProfileEntity,
    familiarCount: Int,
    todayDurationSec: Int,
    recentAttempts: List<SpeechAttemptEntity>,
    onUpdateProfile: (UserProfileEntity) -> Unit,
    onPlaySampleSequence: () -> Unit,
    onTestSleepMode: () -> Unit,
    onPlayAttemptWav: (String) -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: suspend (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var backupStatus by remember { mutableStateOf<String?>(null) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isCheckingUpdate = true
        updateResult = AppUpdater.checkLatestRelease()
        isCheckingUpdate = false
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    backupStatus = "Đã xuất file sao lưu thành công!"
                }.onFailure {
                    backupStatus = "Lỗi xuất file: ${it.message}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Không đọc được file")
                    onImportBackupJson(raw)
                    backupStatus = "Đã khôi phục dữ liệu học tập thành công!"
                }.onFailure {
                    backupStatus = "Lỗi nhập file: ${it.message}"
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 4 KPI Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiCard("Từ đã quen", "$familiarCount / 230", "📚", Modifier.weight(1f))
                KpiCard("Học hôm nay", "${todayDurationSec / 60} phút", "⏱️", Modifier.weight(1f))
                KpiCard("Chuỗi ngày", "${profile.streakDays} ngày", "🔥", Modifier.weight(1f))
                KpiCard("Tổng sao", "${profile.stars} ⭐", "🌟", Modifier.weight(1f))
            }
        }

        // Age Stage & Sleep Timer
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "🎯 Chặng tuổi & Bảo vệ mắt",
                        style = MaterialTheme.typography.titleLarge,
                        color = SunnyBrown
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AgeStage.entries.forEach { st ->
                            FilterChip(
                                selected = profile.stage == st.code,
                                onClick = { onUpdateProfile(profile.copy(stage = st.code)) },
                                label = { Text(st.labelVi, fontWeight = FontWeight.SemiBold) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Giới hạn thời gian (Gấu đi ngủ):", fontWeight = FontWeight.SemiBold, color = SunnyBrown)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(15 to "15 phút", 20 to "20 phút", 30 to "30 phút", 0 to "Tắt").forEach { (mins, label) ->
                            FilterChip(
                                selected = profile.sleepTimerMinutes == mins,
                                onClick = { onUpdateProfile(profile.copy(sleepTimerMinutes = mins)) },
                                label = { Text(label) }
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = onTestSleepMode) {
                            Text("🌙 Test Gấu đi ngủ")
                        }
                    }
                }
            }
        }

        // Audio Speed, BGM Volume, Online Voice & Pause Sliders
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔊 Giọng nói, Nhạc nền & Khoảng nghỉ",
                            style = MaterialTheme.typography.titleLarge,
                            color = SunnyBrown
                        )
                        Button(
                            onClick = onPlaySampleSequence,
                            colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber)
                        ) {
                            Text("▶ Nghe thử chuỗi mẫu", color = SunnyBrown, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = profile.useOnlineVoice,
                            onClick = { onUpdateProfile(profile.copy(useOnlineVoice = true)) },
                            label = { Text("🌐 Giọng tự nhiên Online + Offline") }
                        )
                        FilterChip(
                            selected = !profile.useOnlineVoice,
                            onClick = { onUpdateProfile(profile.copy(useOnlineVoice = false)) },
                            label = { Text("📴 Chỉ giọng Offline") }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Tốc độ tiếng Anh: ${String.format("%.2fx", profile.enSpeed)}")
                    Slider(
                        value = profile.enSpeed,
                        onValueChange = { onUpdateProfile(profile.copy(enSpeed = (it * 20).roundToInt() / 20f)) },
                        valueRange = 0.7f..1.2f
                    )

                    Text("Tốc độ tiếng Việt: ${String.format("%.2fx", profile.viSpeed)}")
                    Slider(
                        value = profile.viSpeed,
                        onValueChange = { onUpdateProfile(profile.copy(viSpeed = (it * 20).roundToInt() / 20f)) },
                        valueRange = 0.75f..1.2f
                    )

                    Text("Âm lượng nhạc nền: ${(profile.bgmVolume * 200).roundToInt()}%")
                    Slider(
                        value = profile.bgmVolume,
                        onValueChange = { onUpdateProfile(profile.copy(bgmVolume = (it * 20).roundToInt() / 20f)) },
                        valueRange = 0f..0.4f
                    )

                    Text("Khoảng nghỉ giữa câu: ${profile.pauseMs} ms")
                    Slider(
                        value = profile.pauseMs.toFloat(),
                        onValueChange = {
                            val rounded = ((it / 50f).roundToInt() * 50L).coerceIn(400L, 1200L)
                            onUpdateProfile(profile.copy(pauseMs = rounded))
                        },
                        valueRange = 400f..1200f
                    )
                }
            }
        }

        // Backup Export / Import
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "💾 Sao lưu tiến độ học tập (6 năm)",
                        style = MaterialTheme.typography.titleLarge,
                        color = SunnyBrown
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("mia_progress_backup.json") },
                            colors = ButtonDefaults.buttonColors(containerColor = SunnyGreen)
                        ) {
                            Text("📤 Xuất file sao lưu JSON", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json")) }
                        ) {
                            Text("📥 Nhập file sao lưu JSON")
                        }
                    }
                    if (backupStatus != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(backupStatus!!, color = SunnyGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // GitHub Release Auto-Updater
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🔄 Cập nhật ứng dụng (GitHub)",
                                style = MaterialTheme.typography.titleLarge,
                                color = SunnyBrown
                            )
                            Text(
                                text = "Phiên bản hiện tại: v${BuildConfig.VERSION_NAME}",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (!isCheckingUpdate && !isDownloadingUpdate) {
                                    scope.launch {
                                        isCheckingUpdate = true
                                        downloadError = null
                                        updateResult = AppUpdater.checkLatestRelease()
                                        isCheckingUpdate = false
                                    }
                                }
                            }
                        ) {
                            Text(if (isCheckingUpdate) "Đang kiểm tra..." else "🔍 Kiểm tra bản mới")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (val res = updateResult) {
                        is UpdateCheckResult.UpdateAvailable -> {
                            Text(
                                text = "✨ Đã có bản mới ${res.latestTag}!",
                                fontWeight = FontWeight.Bold,
                                color = SunnyGreen,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (isDownloadingUpdate) {
                                LinearProgressIndicator(
                                    progress = { downloadProgress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Đang tải bản cập nhật: ${(downloadProgress * 100).toInt()}%",
                                    fontSize = 14.sp,
                                    color = SunnyBrown
                                )
                            } else {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            isDownloadingUpdate = true
                                            downloadProgress = 0f
                                            downloadError = null
                                            val result = AppUpdater.downloadAndInstall(
                                                context = context,
                                                downloadUrl = res.downloadUrl,
                                                onProgress = { p -> downloadProgress = p }
                                            )
                                            isDownloadingUpdate = false
                                            result.onFailure {
                                                downloadError = "Lỗi tải bản cập nhật: ${it.message}"
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber)
                                ) {
                                    Text("⬇️ Tải & Cài đặt bản ${res.latestTag}", color = SunnyBrown, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        is UpdateCheckResult.UpToDate -> {
                            Text("✅ Ứng dụng đang ở phiên bản mới nhất (${res.currentVersion}).", color = SunnyGreen)
                        }

                        is UpdateCheckResult.Error -> {
                            Text("ℹ️ ${res.message}", color = Color.Gray, fontSize = 14.sp)
                        }

                        null -> {}
                    }

                    if (downloadError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(downloadError!!, color = Color.Red, fontSize = 14.sp)
                    }
                }
            }
        }

        // Recent Speech Attempts
        item {
            Text(
                text = "🎙️ Nhật ký Tập nói gần đây",
                style = MaterialTheme.typography.titleLarge,
                color = SunnyBrown
            )
        }

        if (recentAttempts.isEmpty()) {
            item {
                Text("Chưa có lượt tập nói nào.", color = Color.Gray)
            }
        } else {
            items(recentAttempts, key = { it.id }) { attempt ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Từ: ${attempt.itemId} — Điểm: ${attempt.score}% ${if (attempt.passed) "✅" else "⭐"}",
                                fontWeight = FontWeight.Bold,
                                color = SunnyBrown
                            )
                            Text(
                                text = "Máy nghe: \"${attempt.recognizedText.ifBlank { "(im lặng)" }}\"",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        if (!attempt.wavFilePath.isNullOrBlank()) {
                            Button(
                                onClick = { onPlayAttemptWav(attempt.wavFilePath) },
                                colors = ButtonDefaults.buttonColors(containerColor = SunnySky)
                            ) {
                                Text("▶ Nghe lại giọng MiA", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    emoji: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = SunnyBrown)
            Text(text = label, fontSize = 13.sp, color = Color.Gray)
        }
    }
}
