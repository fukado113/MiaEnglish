package com.mia.sunnyenglish.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class BearMood {
    IDLE,
    TALKING,
    CELEBRATING,
    LISTENING,
    SLEEPY
}

/**
 * Custom Canvas Vector mascot for Sunny Bear with animated moods and equippable accessories.
 */
@Composable
fun SunnyBearMascot(
    mood: BearMood,
    equippedAccessories: Set<String> = emptySet(),
    size: Dp = 175.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bear_anim")
    val bounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = when (mood) {
            BearMood.CELEBRATING -> -14f
            BearMood.TALKING -> -5f
            BearMood.SLEEPY -> 2f
            else -> -3f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    BearMood.CELEBRATING -> 350
                    BearMood.TALKING -> 260
                    BearMood.SLEEPY -> 1400
                    else -> 1000
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bear_bounce"
    )

    val mouthOpen by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 220),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bear_mouth"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f + bounce

            val furMain = Color(0xFFD98E4E)
            val furDark = Color(0xFFB56E34)
            val furCream = Color(0xFFFFE5C2)
            val cheekPink = Color(0xFFFF9AA2)
            val eyeColor = Color(0xFF3E2723)

            // Body
            drawOval(
                color = furMain,
                topLeft = Offset(cx - w * 0.26f, cy + h * 0.14f),
                size = Size(w * 0.52f, h * 0.34f)
            )
            // Belly
            drawOval(
                color = furCream,
                topLeft = Offset(cx - w * 0.16f, cy + h * 0.18f),
                size = Size(w * 0.32f, h * 0.24f)
            )

            // Ears
            val earRadius = w * 0.12f
            drawCircle(furMain, radius = earRadius, center = Offset(cx - w * 0.24f, cy - h * 0.26f))
            drawCircle(furCream, radius = earRadius * 0.58f, center = Offset(cx - w * 0.24f, cy - h * 0.26f))
            drawCircle(furMain, radius = earRadius, center = Offset(cx + w * 0.24f, cy - h * 0.26f))
            drawCircle(furCream, radius = earRadius * 0.58f, center = Offset(cx + w * 0.24f, cy - h * 0.26f))

            // Head
            drawOval(
                color = furMain,
                topLeft = Offset(cx - w * 0.30f, cy - h * 0.27f),
                size = Size(w * 0.60f, h * 0.50f)
            )

            // Snout
            drawOval(
                color = furCream,
                topLeft = Offset(cx - w * 0.14f, cy - h * 0.03f),
                size = Size(w * 0.28f, h * 0.20f)
            )

            // Nose
            drawOval(
                color = eyeColor,
                topLeft = Offset(cx - w * 0.055f, cy - h * 0.01f),
                size = Size(w * 0.11f, h * 0.07f)
            )

            // Cheeks
            drawCircle(cheekPink.copy(alpha = 0.7f), radius = w * 0.055f, center = Offset(cx - w * 0.18f, cy + h * 0.04f))
            drawCircle(cheekPink.copy(alpha = 0.7f), radius = w * 0.055f, center = Offset(cx + w * 0.18f, cy + h * 0.04f))

            // Eyes
            val leftEyeX = cx - w * 0.12f
            val rightEyeX = cx + w * 0.12f
            val eyeY = cy - h * 0.08f
            if (mood == BearMood.SLEEPY) {
                drawArc(
                    color = eyeColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(leftEyeX - w * 0.04f, eyeY - w * 0.02f),
                    size = Size(w * 0.08f, w * 0.05f),
                    style = Stroke(width = w * 0.02f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = eyeColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(rightEyeX - w * 0.04f, eyeY - w * 0.02f),
                    size = Size(w * 0.08f, w * 0.05f),
                    style = Stroke(width = w * 0.02f, cap = StrokeCap.Round)
                )
            } else {
                val eyeR = if (mood == BearMood.LISTENING) w * 0.042f else w * 0.036f
                drawCircle(eyeColor, radius = eyeR, center = Offset(leftEyeX, eyeY))
                drawCircle(eyeColor, radius = eyeR, center = Offset(rightEyeX, eyeY))
                // Eye sparkles
                drawCircle(Color.White, radius = eyeR * 0.35f, center = Offset(leftEyeX - eyeR * 0.3f, eyeY - eyeR * 0.3f))
                drawCircle(Color.White, radius = eyeR * 0.35f, center = Offset(rightEyeX - eyeR * 0.3f, eyeY - eyeR * 0.3f))
            }

            // Mouth
            if (mood == BearMood.TALKING) {
                val mh = h * 0.055f * mouthOpen
                drawOval(
                    color = Color(0xFFD84315),
                    topLeft = Offset(cx - w * 0.045f, cy + h * 0.08f),
                    size = Size(w * 0.09f, mh.coerceAtLeast(6f))
                )
            } else if (mood == BearMood.CELEBRATING) {
                drawArc(
                    color = Color(0xFFD84315),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.07f, cy + h * 0.06f),
                    size = Size(w * 0.14f, h * 0.08f)
                )
            } else {
                drawArc(
                    color = eyeColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.06f, cy + h * 0.06f),
                    size = Size(w * 0.12f, h * 0.06f),
                    style = Stroke(width = w * 0.018f, cap = StrokeCap.Round)
                )
            }

            // Paws
            val pawY = if (mood == BearMood.CELEBRATING) cy + h * 0.05f else cy + h * 0.25f
            drawCircle(furDark, radius = w * 0.07f, center = Offset(cx - w * 0.27f, pawY))
            drawCircle(furDark, radius = w * 0.07f, center = Offset(cx + w * 0.27f, pawY))

            // Accessories!
            if ("bow_pink" in equippedAccessories) {
                val bowColor = Color(0xFFFF6F91)
                drawOval(bowColor, Offset(cx - w * 0.09f, cy + h * 0.15f), Size(w * 0.08f, h * 0.05f))
                drawOval(bowColor, Offset(cx + w * 0.01f, cy + h * 0.15f), Size(w * 0.08f, h * 0.05f))
                drawCircle(Color(0xFFFFC75F), radius = w * 0.025f, center = Offset(cx, cy + h * 0.175f))
            }

            if ("glasses_cool" in equippedAccessories) {
                val frameColor = Color(0xFF263238)
                drawRoundRect(
                    color = frameColor,
                    topLeft = Offset(leftEyeX - w * 0.07f, eyeY - h * 0.04f),
                    size = Size(w * 0.14f, h * 0.08f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = w * 0.018f)
                )
                drawRoundRect(
                    color = frameColor,
                    topLeft = Offset(rightEyeX - w * 0.07f, eyeY - h * 0.04f),
                    size = Size(w * 0.14f, h * 0.08f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = w * 0.018f)
                )
                drawLine(
                    color = frameColor,
                    start = Offset(leftEyeX + w * 0.07f, eyeY),
                    end = Offset(rightEyeX - w * 0.07f, eyeY),
                    strokeWidth = w * 0.018f
                )
            }

            if ("hat_sunny" in equippedAccessories) {
                val hatColor = Color(0xFFFFB703)
                drawOval(hatColor, Offset(cx - w * 0.22f, cy - h * 0.28f), Size(w * 0.44f, h * 0.07f))
                drawRoundRect(
                    color = Color(0xFFFB8500),
                    topLeft = Offset(cx - w * 0.13f, cy - h * 0.38f),
                    size = Size(w * 0.26f, h * 0.12f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }

            if ("crown_gold" in equippedAccessories) {
                val crownPath = Path().apply {
                    moveTo(cx - w * 0.13f, cy - h * 0.27f)
                    lineTo(cx - w * 0.15f, cy - h * 0.39f)
                    lineTo(cx - w * 0.05f, cy - h * 0.32f)
                    lineTo(cx, cy - h * 0.42f)
                    lineTo(cx + w * 0.05f, cy - h * 0.32f)
                    lineTo(cx + w * 0.15f, cy - h * 0.39f)
                    lineTo(cx + w * 0.13f, cy - h * 0.27f)
                    close()
                }
                drawPath(crownPath, color = Color(0xFFFFD54F))
            }
        }
    }
}
