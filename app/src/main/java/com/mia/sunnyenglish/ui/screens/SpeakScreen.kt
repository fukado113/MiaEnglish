package com.mia.sunnyenglish.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mia.sunnyenglish.data.content.LessonItem
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.speech.GradeOutcome
import com.mia.sunnyenglish.speech.GradeResult
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyCoral
import com.mia.sunnyenglish.ui.theme.SunnyGreen
import com.mia.sunnyenglish.ui.theme.SunnySky
import kotlinx.coroutines.launch

@Composable
fun SpeakScreen(
    queue: List<LessonItem>,
    stage: AgeStage,
    isRecognizerReady: Boolean,
    isRecording: Boolean,
    rmsLevel: Float,
    lastWavPath: String?,
    onPlayTargetAudio: (LessonItem, Float) -> Unit,
    onPlayRecordedWav: (String) -> Unit,
    onRecordAndScore: suspend (LessonItem) -> Pair<String, GradeResult>,
    onMoveNextWord: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (queue.isEmpty()) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
    }

    var wordIndex by remember { mutableIntStateOf(0) }
    var lastRecognized by remember { mutableStateOf<String?>(null) }
    var lastGrade by remember { mutableStateOf<GradeResult?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val currentItem = queue[wordIndex % queue.size]

    LaunchedEffect(wordIndex) {
        lastRecognized = null
        lastGrade = null
        onPlayTargetAudio(currentItem, 1.0f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = parseHexColor(currentItem.bgColor),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top word/sentence card
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val imgPath = currentItem.localImage.ifBlank { "images/${currentItem.id}.webp" }
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data("file:///android_asset/$imgPath")
                            .crossfade(true)
                            .build(),
                        contentDescription = currentItem.en,
                        modifier = Modifier.size(116.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (stage == AgeStage.STAGE_8_10) currentItem.sentence else currentItem.en,
                        fontSize = if (stage == AgeStage.STAGE_8_10) 28.sp else 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyBrown,
                        textAlign = TextAlign.Center
                    )
                    if (stage == AgeStage.STAGE_6_7) {
                        Spacer(modifier = Modifier.height(6.dp))
                        PhonicsRow(phonics = currentItem.phonics)
                    }
                }

                // Live RMS Waveform when recording, or feedback pill
                if (isRecording) {
                    WaveformBar(rms = rmsLevel)
                } else if (lastGrade != null) {
                    val grade = lastGrade!!
                    val feedbackText = when (grade.outcome) {
                        GradeOutcome.GREAT -> "🌟 Tuyệt vời! (${grade.score}%)"
                        GradeOutcome.TRY_AGAIN -> "💛 Gần đúng rồi! Bấm micro thử lại nhé!"
                        GradeOutcome.EFFORT_STAR -> "⭐ Tặng con 1 Sao Cố Gắng! Mình sang từ mới nha!"
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.9f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = feedbackText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = SunnyBrown
                            )
                            if (!lastRecognized.isNullOrBlank() && stage != AgeStage.STAGE_4_5) {
                                Text(
                                    text = "Máy nghe được: \"$lastRecognized\"",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = if (isRecognizerReady) "Chạm nút micro để nói cùng Gấu!" else "Đang khởi động tai nghe của Gấu...",
                        fontSize = 18.sp,
                        color = SunnyBrown.copy(alpha = 0.8f)
                    )
                }

                // Action controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onPlayTargetAudio(currentItem, 0.85f) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                        modifier = Modifier.height(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Nghe mẫu",
                            tint = SunnyBrown
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nghe mẫu", fontWeight = FontWeight.Bold, color = SunnyBrown, fontSize = 18.sp)
                    }

                    Button(
                        onClick = {
                            if (!hasMicPermission) {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                return@Button
                            }
                            if (isRecording || isProcessing) return@Button
                            scope.launch {
                                isProcessing = true
                                val (text, grade) = onRecordAndScore(currentItem)
                                lastRecognized = text
                                lastGrade = grade
                                isProcessing = false
                                if (grade.outcome == GradeOutcome.GREAT || grade.outcome == GradeOutcome.EFFORT_STAR) {
                                    kotlinx.coroutines.delay(1800)
                                    wordIndex++
                                    onMoveNextWord()
                                }
                            }
                        },
                        enabled = !isProcessing && isRecognizerReady,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecording) SunnyCoral else SunnyGreen
                        ),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Nói",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    if (lastWavPath != null) {
                        Button(
                            onClick = { onPlayRecordedWav(lastWavPath) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = SunnySky),
                            modifier = Modifier.height(64.dp)
                        ) {
                            Text("🔊 Nghe lại giọng con", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        if (lastGrade?.outcome == GradeOutcome.GREAT) {
            ConfettiOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun WaveformBar(rms: Float) {
    val barMultipliers = listOf(0.4f, 0.7f, 1.0f, 0.85f, 0.6f, 0.95f, 0.75f, 0.5f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(54.dp)
            .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .padding(horizontal = 24.dp)
    ) {
        barMultipliers.forEach { mult ->
            val h = (12f + rms * 140f * mult).coerceIn(12f, 44f)
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(h.dp)
                    .background(SunnyCoral, CircleShape)
            )
        }
    }
}
