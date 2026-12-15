package com.mia.sunnyenglish.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 2x2 Picture Quiz mode:
 * - Cross-topic distractor filtering so all 4 images are visually distinct
 * - Smart Gentle Hint (💡 button + auto-hint after 1 miss: dims 2 distractors & glows correct card)
 * - 5-Question Mini Treasure Chest (+3 ⭐ bonus) & Combo Streak badge to keep 4-5yo excited
 */
@Composable
fun QuizScreen(
    allItems: List<LessonItem>,
    mixer: SmartQuestionMixer,
    stage: AgeStage,
    onAskQuestionAudio: (LessonItem) -> Unit,
    onCorrectAnswer: (LessonItem, LessonItem) -> Unit,
    onWrongAnswer: (LessonItem) -> Unit,
    onTreasureChestBonus: () -> Unit,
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

    // Motivation & Smart Hint states
    var hintActive by remember { mutableStateOf(false) }
    var dimmedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var chestProgress by remember { mutableIntStateOf(0) }
    var showChestReward by remember { mutableStateOf(false) }

    // Cross-topic distractors so the 4 pictures look clearly different for a 4-year-old
    val options = remember(questionIndex, currentTarget.id) {
        val otherTopics = allItems.filter { it.id != currentTarget.id && it.topicId != currentTarget.topicId }
        val pool = if (otherTopics.size >= 3) otherTopics else allItems.filter { it.id != currentTarget.id }
        val distractors = pool.shuffled().take(3)
        (distractors + currentTarget).shuffled()
    }

    fun activateHint() {
        if (hintActive || locked) return
        hintActive = true
        val wrongTwo = options.filter { it.id != currentTarget.id }.shuffled().take(2).map { it.id }.toSet()
        dimmedIds = wrongTwo
        onAskQuestionAudio(currentTarget)
    }

    LaunchedEffect(questionIndex) {
        showConfetti = false
        locked = false
        celebratingId = null
        retryId = null
        hintActive = false
        dimmedIds = emptySet()
        if (questionIndex == 0) {
            onAskQuestionAudio(currentTarget)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: 5-Star Treasure Chest progress + Replay & Hint buttons + Combo badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 5-Star Mini Treasure Chest Progress Bar
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFFFFF8E1),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 5) {
                            Text(
                                text = if (i < chestProgress) "⭐" else "⚪",
                                fontSize = if (i < chestProgress) 18.sp else 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "🎁", fontSize = 22.sp)
                    }
                }

                // Center controls: Replay Audio + Smart Hint button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onAskQuestionAudio(currentTarget) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Nghe lại",
                            tint = SunnyBrown,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (stage == AgeStage.STAGE_4_5) "Nghe lại" else "Nghe: ${currentTarget.en}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SunnyBrown
                        )
                    }

                    FilledTonalButton(
                        onClick = { activateHint() },
                        enabled = !hintActive && !locked,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color(0xFFFFF3CD),
                            contentColor = SunnyBrown
                        ),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Gợi ý",
                            tint = Color(0xFFF57F17),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Gợi ý",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Right pill: Combo streak badge or Question counter
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (comboStreak >= 3) Color(0xFFFFE0B2) else Color(0xFFFFF3E0)
                ) {
                    Text(
                        text = if (comboStreak >= 3) "🔥 Siêu sao x$comboStreak" else "Câu ${questionIndex + 1}",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (comboStreak >= 3) Color(0xFFE65100) else SunnyBrown,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            // 2x2 Larger Rich Visual Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        for (col in 0..1) {
                            val option = options[row * 2 + col]
                            val fbState = when {
                                celebratingId == option.id -> CardFeedbackState.CORRECT_CELEBRATE
                                retryId == option.id -> CardFeedbackState.GENTLE_RETRY
                                hintActive && option.id == currentTarget.id -> CardFeedbackState.HINT_HIGHLIGHT
                                hintActive && option.id in dimmedIds -> CardFeedbackState.DIMMED
                                else -> CardFeedbackState.NORMAL
                            }
                            VocabVisualCard(
                                emoji = option.iconEmoji,
                                imageAssetPath = option.localImage.ifBlank { "images/${option.id}.webp" },
                                baseColor = parseHexColor(option.bgColor),
                                title = if (stage == AgeStage.STAGE_8_10) option.en else null,
                                emojiSize = 80.sp,
                                glowCircleSize = 142.dp,
                                cornerRadius = 30.dp,
                                feedbackState = fbState,
                                retryTrigger = if (retryId == option.id) retryCounter else 0,
                                onClick = {
                                    if (locked) return@VocabVisualCard
                                    if (option.id == currentTarget.id) {
                                        locked = true
                                        celebratingId = option.id
                                        showConfetti = true
                                        comboStreak++
                                        chestProgress++
                                        mixer.recordCorrect(currentTarget.id)
                                        val nextTarget = mixer.nextQuestion()

                                        if (chestProgress >= 5) {
                                            onTreasureChestBonus()
                                            showChestReward = true
                                            scope.launch {
                                                delay(2100L)
                                                showChestReward = false
                                                chestProgress = 0
                                                currentTarget = nextTarget
                                                questionIndex++
                                                onAskQuestionAudio(nextTarget)
                                            }
                                        } else {
                                            onCorrectAnswer(currentTarget, nextTarget)
                                            scope.launch {
                                                delay(1100L)
                                                currentTarget = nextTarget
                                                questionIndex++
                                            }
                                        }
                                    } else {
                                        retryId = option.id
                                        retryCounter++
                                        comboStreak = 0
                                        mixer.recordIncorrect(currentTarget.id)
                                        onWrongAnswer(currentTarget)
                                        // Automatically activate gentle visual hint after 1 miss
                                        if (!hintActive) {
                                            hintActive = true
                                            val wrongTwo = options
                                                .filter { it.id != currentTarget.id }
                                                .sortedByDescending { it.id == option.id }
                                                .take(2)
                                                .map { it.id }
                                                .toSet()
                                            dimmedIds = wrongTwo
                                        }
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

        if (showChestReward) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color(0xFFFFF8E1),
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 36.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🎁✨", fontSize = 72.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "MỞ RƯƠNG KHO BÁU!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SunnyBrown
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "MiA siêu giỏi! Tặng thưởng +3 ⭐ lấp lánh!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SunnyCoral,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val startX: Float,
    val velocityX: Float,
    val velocityY: Float,
    val size: Float,
    val color: Color,
    val isRect: Boolean,
    val spinSpeed: Float
)

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1250,
                easing = LinearEasing
            )
        )
    }

    val pieces = remember {
        val colors = listOf(
            SunnyAmber,
            SunnyGreen,
            SunnyCoral,
            SunnySky,
            Color(0xFFE91E63),
            Color(0xFFAB47BC)
        )
        List(56) { idx ->
            val angle = Random.nextDouble(-Math.PI * 0.92, -Math.PI * 0.08)
            val speed = Random.nextFloat() * 0.65f + 0.35f
            ConfettiPiece(
                startX = 0.5f + (Random.nextFloat() - 0.5f) * 0.25f,
                velocityX = (cos(angle) * speed).toFloat(),
                velocityY = (sin(angle) * speed * 1.15f).toFloat(),
                size = Random.nextFloat() * 10f + 8f,
                color = colors[idx % colors.size],
                isRect = idx % 2 == 0,
                spinSpeed = (Random.nextFloat() - 0.5f) * 540f
            )
        }
    }

    val t = progress.value
    val alpha = (1f - (t * t * 0.85f)).coerceIn(0f, 1f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gravity = 1.45f

        pieces.forEach { p ->
            val cx = (p.startX + p.velocityX * t) * w
            val cy = (0.55f + p.velocityY * t + 0.5f * gravity * t * t) * h
            if (cy in -40f..(h + 40f)) {
                if (p.isRect) {
                    withTransform({
                        translate(left = cx, top = cy)
                        rotate(degrees = p.spinSpeed * t, pivot = Offset.Zero)
                    }) {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(-p.size / 2f, -p.size * 0.35f),
                            size = Size(p.size, p.size * 0.7f)
                        )
                    }
                } else {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = p.size * 0.45f,
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}
