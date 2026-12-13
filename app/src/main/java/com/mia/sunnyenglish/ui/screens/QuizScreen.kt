package com.mia.sunnyenglish.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.data.content.LessonItem
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyCoral
import com.mia.sunnyenglish.ui.theme.SunnyGreen
import com.mia.sunnyenglish.ui.theme.SunnySky
import kotlin.random.Random

/**
 * 2x2 Picture Quiz mode:
 * Follows strict audio flow: [Praise VI] -> pause -> [Lead VI] -> pause -> [Where is/Find] -> 300ms -> [Word].
 * Never shows red X; gives gentle retry encouragement.
 */
@Composable
fun QuizScreen(
    allItems: List<LessonItem>,
    queue: List<LessonItem>,
    stage: AgeStage,
    onAskQuestionAudio: (LessonItem) -> Unit,
    onCorrectAnswer: (LessonItem) -> Unit,
    onWrongAnswer: (LessonItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (queue.isEmpty() || allItems.size < 4) return

    var questionIndex by remember { mutableIntStateOf(0) }
    var showConfetti by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(false) }

    val target = queue[questionIndex % queue.size]
    val options = remember(questionIndex, target.id) {
        val distractors = allItems.filter { it.id != target.id }.shuffled().take(3)
        (distractors + target).shuffled()
    }

    LaunchedEffect(questionIndex) {
        showConfetti = false
        locked = false
        if (questionIndex == 0) {
            onAskQuestionAudio(target)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Replay question button
            Button(
                onClick = { onAskQuestionAudio(target) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                modifier = Modifier.height(58.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Nghe lại",
                    tint = SunnyBrown,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (stage == AgeStage.STAGE_4_5) "Nghe lại" else "Nghe lại: ${target.en}?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SunnyBrown
                )
            }

            // 2x2 Picture Cards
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
                            Card(
                                onClick = {
                                    if (locked) return@Card
                                    if (option.id == target.id) {
                                        locked = true
                                        showConfetti = true
                                        onCorrectAnswer(target)
                                        questionIndex++
                                    } else {
                                        onWrongAnswer(target)
                                    }
                                },
                                shape = RoundedCornerShape(30.dp),
                                colors = CardDefaults.cardColors(containerColor = parseHexColor(option.bgColor)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = option.iconEmoji, fontSize = 74.sp)
                                    if (stage == AgeStage.STAGE_8_10) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = option.en,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SunnyBrown
                                        )
                                    }
                                }
                            }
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
        List(36) {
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
