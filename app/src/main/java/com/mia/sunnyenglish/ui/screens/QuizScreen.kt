package com.mia.sunnyenglish.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.data.content.LessonItem
import com.mia.sunnyenglish.data.content.SmartQuestionMixer
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.ui.components.CardFeedbackState
import com.mia.sunnyenglish.ui.components.VocabVisualCard
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyCoral
import com.mia.sunnyenglish.ui.theme.SunnyGreen
import com.mia.sunnyenglish.ui.theme.SunnySky
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * 2x2 Picture Quiz mode:
 * - Uses SmartQuestionMixer (10-15 turn cooldown on correct answers, 2-turn retry on missed words)
 * - Highlights correct card with +1 Star & confetti for ~1.1s before advancing
 * - Gentle wobble on miss (never a red X)
 */
@Composable
fun QuizScreen(
    allItems: List<LessonItem>,
    mixer: SmartQuestionMixer,
    stage: AgeStage,
    onAskQuestionAudio: (LessonItem) -> Unit,
    onCorrectAnswer: (LessonItem, LessonItem) -> Unit,
    onWrongAnswer: (LessonItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (allItems.size < 4) return

    val scope = rememberCoroutineScope()
    var questionIndex by remember { mutableIntStateOf(0) }
    var currentTarget by remember { mutableStateOf(mixer.nextQuestion()) }
    var showConfetti by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(false) }
    var celebratingId by remember { mutableStateOf<String?>(null) }
    var retryId by remember { mutableStateOf<String?>(null) }
    var retryCounter by remember { mutableIntStateOf(0) }

    val options = remember(questionIndex, currentTarget.id) {
        val distractors = allItems.filter { it.id != currentTarget.id }.shuffled().take(3)
        (distractors + currentTarget).shuffled()
    }

    LaunchedEffect(questionIndex) {
        showConfetti = false
        locked = false
        celebratingId = null
        retryId = null
        if (questionIndex == 0) {
            onAskQuestionAudio(currentTarget)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Star progress dots + Replay question button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val totalDots = 8
                    val filled = questionIndex % totalDots
                    for (i in 0 until totalDots) {
                        Box(
                            modifier = Modifier
                                .size(if (i == filled) 16.dp else 11.dp)
                                .background(
                                    color = when {
                                        i < filled -> SunnyGreen
                                        i == filled -> SunnyAmber
                                        else -> Color(0xFFE0D7C6)
                                    },
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Button(
                    onClick = { onAskQuestionAudio(currentTarget) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Nghe lại",
                        tint = SunnyBrown,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (stage == AgeStage.STAGE_4_5) "Nghe lại" else "Nghe lại: ${currentTarget.en}?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SunnyBrown
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFF3E0)
                ) {
                    Text(
                        text = "Câu ${questionIndex + 1}",
                        fontWeight = FontWeight.Bold,
                        color = SunnyBrown,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // 2x2 Rich Visual Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        for (col in 0..1) {
                            val option = options[row * 2 + col]
                            val fbState = when {
                                celebratingId == option.id -> CardFeedbackState.CORRECT_CELEBRATE
                                retryId == option.id -> CardFeedbackState.GENTLE_RETRY
                                else -> CardFeedbackState.NORMAL
                            }
                            VocabVisualCard(
                                emoji = option.iconEmoji,
                                imageAssetPath = option.localImage.ifBlank { "images/${option.id}.webp" },
                                baseColor = parseHexColor(option.bgColor),
                                title = if (stage == AgeStage.STAGE_8_10) option.en else null,
                                emojiSize = 76.sp,
                                glowCircleSize = 124.dp,
                                cornerRadius = 30.dp,
                                feedbackState = fbState,
                                retryTrigger = if (retryId == option.id) retryCounter else 0,
                                onClick = {
                                    if (locked) return@VocabVisualCard
                                    if (option.id == currentTarget.id) {
                                        locked = true
                                        celebratingId = option.id
                                        showConfetti = true
                                        mixer.recordCorrect(currentTarget.id)
                                        val nextTarget = mixer.nextQuestion()
                                        onCorrectAnswer(currentTarget, nextTarget)
                                        scope.launch {
                                            delay(1100L)
                                            currentTarget = nextTarget
                                            questionIndex++
                                        }
                                    } else {
                                        retryId = option.id
                                        retryCounter++
                                        mixer.recordIncorrect(currentTarget.id)
                                        onWrongAnswer(currentTarget)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        if (showConfetti) {
            ConfettiOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val colors = listOf(SunnyAmber, SunnyGreen, SunnyCoral, SunnySky, Color(0xFFE91E63))
        List(42) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat(),
                colors[it % colors.size]
            )
        }
    }
    Canvas(modifier = modifier) {
        particles.forEach { (rx, ry, color) ->
            drawCircle(
                color = color.copy(alpha = 0.85f),
                radius = 12f,
                center = Offset(size.width * rx, size.height * ry)
            )
        }
    }
}
