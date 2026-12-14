package com.mia.sunnyenglish.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyGreen
import kotlin.math.roundToInt

enum class CardFeedbackState {
    NORMAL,
    CORRECT_CELEBRATE,
    GENTLE_RETRY
}

/**
 * Rich, layered visual card for vocabulary items with:
 * - Crisp bundled Chibi/Cartoon WebP illustration loaded via Coil (with emoji fallback)
 * - Soft pastel vertical gradient + glowing backdrop circle
 * - Spring bounce scale on touch
 * - Celebration highlight (+1 Star badge & glowing green/amber border)
 * - Gentle wobble on retry (never a harsh red X)
 */
@Composable
fun VocabVisualCard(
    emoji: String,
    baseColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageAssetPath: String? = null,
    title: String? = null,
    subtitle: String? = null,
    emojiSize: TextUnit = 68.sp,
    glowCircleSize: Dp = 104.dp,
    cornerRadius: Dp = 28.dp,
    feedbackState: CardFeedbackState = CardFeedbackState.NORMAL,
    isMastered: Boolean = false,
    retryTrigger: Int = 0
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var imageFailed by remember(imageAssetPath) { mutableStateOf(false) }

    val pressScale by animateFloatAsState(
        targetValue = when {
            feedbackState == CardFeedbackState.CORRECT_CELEBRATE -> 1.05f
            isPressed -> 0.94f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_scale"
    )

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(retryTrigger) {
        if (retryTrigger > 0 && feedbackState == CardFeedbackState.GENTLE_RETRY) {
            val offsets = listOf(-12f, 12f, -8f, 8f, -4f, 0f)
            for (x in offsets) {
                shakeOffset.animateTo(x, animationSpec = tween(durationMillis = 45))
            }
        }
    }

    val border = when (feedbackState) {
        CardFeedbackState.CORRECT_CELEBRATE -> BorderStroke(4.dp, SunnyGreen)
        CardFeedbackState.GENTLE_RETRY -> BorderStroke(3.dp, SunnyAmber)
        CardFeedbackState.NORMAL -> BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f))
    }

    val gradientColors = when (feedbackState) {
        CardFeedbackState.CORRECT_CELEBRATE -> listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9))
        else -> listOf(baseColor, Color.White.copy(alpha = 0.95f))
    }

    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(cornerRadius),
        border = border,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (feedbackState == CardFeedbackState.CORRECT_CELEBRATE) 8.dp else 4.dp
        ),
        modifier = modifier
            .scale(pressScale)
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(gradientColors))
                .padding(10.dp)
        ) {
            Text(
                text = if (feedbackState == CardFeedbackState.CORRECT_CELEBRATE) "✨" else "•",
                fontSize = if (feedbackState == CardFeedbackState.CORRECT_CELEBRATE) 22.sp else 16.sp,
                color = SunnyAmber.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            )

            if (feedbackState == CardFeedbackState.CORRECT_CELEBRATE) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SunnyAmber,
                    shadowElevation = 2.dp,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "+1 ⭐",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyBrown,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else if (isMastered) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "⭐",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(glowCircleSize)
                        .background(
                            brush = Brush.radialGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.92f),
                                    Color.White.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                ) {
                    if (!imageAssetPath.isNullOrBlank() && !imageFailed) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data("file:///android_asset/$imageAssetPath")
                                .crossfade(true)
                                .build(),
                            contentDescription = title ?: emoji,
                            contentScale = ContentScale.Fit,
                            onError = { imageFailed = true },
                            modifier = Modifier
                                .size(glowCircleSize * 0.80f)
                                .padding(4.dp)
                        )
                    } else {
                        Text(text = emoji, fontSize = emojiSize)
                    }
                }

                if (!title.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyBrown,
                        textAlign = TextAlign.Center
                    )
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = SunnyBrown.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
