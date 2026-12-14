package com.mia.sunnyenglish.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

enum class BearMood {
    IDLE,
    TALKING,
    CELEBRATING,
    LISTENING,
    ENCOURAGING,
    SLEEPY
}

private data class PoseAnchor(
    val headCenterX: Float,
    val headTopY: Float,
    val eyeY: Float,
    val eyeHalfSpan: Float,
    val neckY: Float,
    val earRightX: Float,
    val earRightY: Float,
    val bodyCenterX: Float,
    val bodyY: Float,
    val showGlasses: Boolean = true,
    val showAccessories: Boolean = true
)

private fun anchorForMood(mood: BearMood): PoseAnchor = when (mood) {
    BearMood.IDLE -> PoseAnchor(
        headCenterX = 0.50f, headTopY = 0.27f, eyeY = 0.43f, eyeHalfSpan = 0.065f,
        neckY = 0.56f, earRightX = 0.62f, earRightY = 0.30f, bodyCenterX = 0.50f, bodyY = 0.63f
    )
    BearMood.TALKING -> PoseAnchor(
        headCenterX = 0.48f, headTopY = 0.31f, eyeY = 0.47f, eyeHalfSpan = 0.065f,
        neckY = 0.59f, earRightX = 0.61f, earRightY = 0.34f, bodyCenterX = 0.48f, bodyY = 0.65f,
        showGlasses = false // bear_learn already wears cute round reading glasses
    )
    BearMood.LISTENING -> PoseAnchor(
        headCenterX = 0.38f, headTopY = 0.30f, eyeY = 0.46f, eyeHalfSpan = 0.060f,
        neckY = 0.59f, earRightX = 0.53f, earRightY = 0.37f, bodyCenterX = 0.38f, bodyY = 0.65f
    )
    BearMood.CELEBRATING -> PoseAnchor(
        headCenterX = 0.53f, headTopY = 0.22f, eyeY = 0.37f, eyeHalfSpan = 0.065f,
        neckY = 0.50f, earRightX = 0.64f, earRightY = 0.25f, bodyCenterX = 0.53f, bodyY = 0.58f
    )
    BearMood.ENCOURAGING -> PoseAnchor(
        headCenterX = 0.47f, headTopY = 0.24f, eyeY = 0.40f, eyeHalfSpan = 0.065f,
        neckY = 0.53f, earRightX = 0.60f, earRightY = 0.28f, bodyCenterX = 0.47f, bodyY = 0.62f
    )
    BearMood.SLEEPY -> PoseAnchor(
        headCenterX = 0.45f, headTopY = 0.35f, eyeY = 0.50f, eyeHalfSpan = 0.06f,
        neckY = 0.60f, earRightX = 0.55f, earRightY = 0.38f, bodyCenterX = 0.50f, bodyY = 0.60f,
        showAccessories = false // bear_sleep wears a cozy striped nightcap on a pillow
    )
}

/**
 * 2.5D Layered Sprite Rigging mascot for Sunny Bear:
 * - Uses the 6 storybook transparent WebP poses + pixel-aligned blinking frame
 * - Squash-and-stretch breathing + subtle 2.5D rotationY/rotationZ tilt + tap bounce
 * - Flower-shooting burst particles on CELEBRATING
 * - Back-layer & front-layer 8 equippable accessories anchored per pose
 */
@Composable
fun SunnyBearMascot(
    mood: BearMood,
    equippedAccessories: Set<String> = emptySet(),
    overrideAssetPath: String? = null,
    size: Dp = 188.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val infiniteTransition = rememberInfiniteTransition(label = "bear_25d")

    // Vertical breathing / jumping motion
    val bounceY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = when (mood) {
            BearMood.CELEBRATING -> -16f
            BearMood.TALKING -> -5f
            BearMood.ENCOURAGING -> -6f
            BearMood.SLEEPY -> 2f
            else -> -3f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    BearMood.CELEBRATING -> 300
                    BearMood.TALKING -> 340
                    BearMood.SLEEPY -> 1600
                    else -> 1150
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bear_bounce_y"
    )

    // Soft squash & stretch breathing
    val breathScaleY by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = when (mood) {
            BearMood.CELEBRATING -> 1.05f
            BearMood.TALKING -> 1.025f
            else -> 1.015f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == BearMood.CELEBRATING) 300 else 1150,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bear_breath_sy"
    )

    // Subtle 2.5D tilt (rotationZ & rotationY)
    val tiltZ by infiniteTransition.animateFloat(
        initialValue = when (mood) {
            BearMood.CELEBRATING -> -4.5f
            BearMood.TALKING -> -2.5f
            BearMood.LISTENING -> -3f
            else -> -1.2f
        },
        targetValue = when (mood) {
            BearMood.CELEBRATING -> 4.5f
            BearMood.TALKING -> 2.5f
            BearMood.LISTENING -> 1.5f
            else -> 1.2f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == BearMood.CELEBRATING) 420 else 1500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bear_tilt_z"
    )

    val tiltY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bear_tilt_y"
    )

    val flowerBurstProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flower_burst"
    )

    // Tap spring pop
    var tapCount by remember { mutableIntStateOf(0) }
    val tapScale = remember { Animatable(1f) }
    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            tapScale.animateTo(1.12f, animationSpec = tween(90))
            tapScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    // Natural periodic blinking on IDLE pose (switches to pixel-aligned bear_idle_blink.webp)
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(mood) {
        if (mood != BearMood.IDLE) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(3000L)
            isBlinking = true
            delay(170L)
            isBlinking = false
        }
    }

    val assetPath = overrideAssetPath ?: when (mood) {
        BearMood.IDLE -> if (isBlinking) "bear/bear_idle_blink.webp" else "bear/bear_idle.webp"
        BearMood.TALKING -> "bear/bear_learn.webp"
        BearMood.LISTENING -> "bear/bear_think.webp"
        BearMood.CELEBRATING -> "bear/bear_celebrate.webp"
        BearMood.ENCOURAGING -> "bear/bear_encourage.webp"
        BearMood.SLEEPY -> "bear/bear_sleep.webp"
    }

    val baseAnchor = anchorForMood(mood)
    val anchor = if (overrideAssetPath != null) baseAnchor.copy(showAccessories = false) else baseAnchor
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            tapCount++
                            onClick()
                        }
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Flower-shooting burst particles behind/around Bear on CELEBRATING
        if (mood == BearMood.CELEBRATING) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height
                val cx = w / 2f
                val cy = h / 2f
                val petalColors = listOf(
                    Color(0xFFFF6F91),
                    Color(0xFFFFB703),
                    Color(0xFF4CAF7A),
                    Color(0xFF4FC3F7),
                    Color(0xFFBA68C8)
                )
                val count = 12
                for (i in 0 until count) {
                    val angle = (i * (360f / count)) * (Math.PI / 180.0)
                    val radius = (w * 0.30f) + (w * 0.22f * flowerBurstProgress)
                    val px = cx + (cos(angle) * radius).toFloat()
                    val py = cy + (sin(angle) * radius).toFloat() - (14f * flowerBurstProgress)
                    val alpha = (1f - flowerBurstProgress * 0.72f).coerceIn(0f, 1f)
                    val color = petalColors[i % petalColors.size].copy(alpha = alpha)
                    for (p in 0 until 5) {
                        val pa = p * (72.0 * Math.PI / 180.0)
                        drawCircle(
                            color = color,
                            radius = w * 0.022f,
                            center = Offset(
                                px + (cos(pa) * w * 0.022f).toFloat(),
                                py + (sin(pa) * w * 0.022f).toFloat()
                            )
                        )
                    }
                    drawCircle(
                        color = Color(0xFFFFEB3B).copy(alpha = alpha),
                        radius = w * 0.015f,
                        center = Offset(px, py)
                    )
                }
            }
        }

        // Animated 2.5D Rig container (Back Accessories + Bear Sprite + Front Accessories move together)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = bounceY
                    scaleX = (2f - breathScaleY) * tapScale.value
                    scaleY = breathScaleY * tapScale.value
                    rotationZ = if (mood == BearMood.SLEEPY) 0f else tiltZ
                    rotationY = if (mood == BearMood.SLEEPY) 0f else tiltY
                    cameraDistance = 14f * density
                },
            contentAlignment = Alignment.Center
        ) {
            // Layer 2: Back-layer Accessories (Wings & Hero Cape)
            if (anchor.showAccessories && ("wings_angel" in equippedAccessories || "cape_hero" in equippedAccessories)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val bx = w * anchor.bodyCenterX
                    val by = h * anchor.bodyY

                    if ("wings_angel" in equippedAccessories) {
                        val wingColor = Color(0xFFE3F2FD)
                        val wingEdge = Color(0xFF64B5F6)
                        drawOval(wingColor, Offset(bx - w * 0.38f, by - h * 0.14f), Size(w * 0.24f, h * 0.24f))
                        drawOval(wingEdge, Offset(bx - w * 0.38f, by - h * 0.14f), Size(w * 0.24f, h * 0.24f), style = Stroke(width = 3.5f))
                        drawOval(wingColor, Offset(bx + w * 0.14f, by - h * 0.14f), Size(w * 0.24f, h * 0.24f))
                        drawOval(wingEdge, Offset(bx + w * 0.14f, by - h * 0.14f), Size(w * 0.24f, h * 0.24f), style = Stroke(width = 3.5f))
                    }

                    if ("cape_hero" in equippedAccessories) {
                        val capePath = Path().apply {
                            moveTo(bx - w * 0.16f, by - h * 0.08f)
                            lineTo(bx - w * 0.32f, by + h * 0.24f)
                            lineTo(bx + w * 0.32f, by + h * 0.24f)
                            lineTo(bx + w * 0.16f, by - h * 0.08f)
                            close()
                        }
                        drawPath(capePath, color = Color(0xFFFF5252))
                    }
                }
            }

            // Layer 3: High-res transparent Storybook Bear Sprite
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data("file:///android_asset/$assetPath")
                    .crossfade(false) // Instant swap for crisp blinking
                    .build(),
                contentDescription = "Gấu Sunny",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

            // Layer 4: Front-layer Accessories anchored to head/ears/eyes/neck
            if (anchor.showAccessories) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val hx = w * anchor.headCenterX
                    val headTop = h * anchor.headTopY
                    val eyeY = h * anchor.eyeY
                    val eyeSpan = w * anchor.eyeHalfSpan
                    val neckY = h * anchor.neckY

                    if ("bow_pink" in equippedAccessories) {
                        val bowColor = Color(0xFFFF6F91)
                        drawOval(bowColor, Offset(hx - w * 0.085f, neckY - h * 0.02f), Size(w * 0.075f, h * 0.048f))
                        drawOval(bowColor, Offset(hx + w * 0.01f, neckY - h * 0.02f), Size(w * 0.075f, h * 0.048f))
                        drawCircle(Color(0xFFFFC75F), radius = w * 0.024f, center = Offset(hx, neckY + h * 0.004f))
                    }

                    if ("scarf_red" in equippedAccessories) {
                        drawRoundRect(
                            color = Color(0xFFFF5252),
                            topLeft = Offset(hx - w * 0.15f, neckY - h * 0.025f),
                            size = Size(w * 0.30f, h * 0.06f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawRoundRect(
                            color = Color(0xFFD32F2F),
                            topLeft = Offset(hx + w * 0.03f, neckY + h * 0.01f),
                            size = Size(w * 0.075f, h * 0.13f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }

                    if ("glasses_cool" in equippedAccessories && anchor.showGlasses) {
                        val frameColor = Color(0xFF263238)
                        val lensColor = Color(0x661E88E5)
                        val lx = hx - eyeSpan
                        val rx = hx + eyeSpan
                        drawRoundRect(lensColor, Offset(lx - w * 0.055f, eyeY - h * 0.035f), Size(w * 0.11f, h * 0.07f), CornerRadius(10f, 10f))
                        drawRoundRect(frameColor, Offset(lx - w * 0.055f, eyeY - h * 0.035f), Size(w * 0.11f, h * 0.07f), CornerRadius(10f, 10f), style = Stroke(width = 4f))
                        drawRoundRect(lensColor, Offset(rx - w * 0.055f, eyeY - h * 0.035f), Size(w * 0.11f, h * 0.07f), CornerRadius(10f, 10f))
                        drawRoundRect(frameColor, Offset(rx - w * 0.055f, eyeY - h * 0.035f), Size(w * 0.11f, h * 0.07f), CornerRadius(10f, 10f), style = Stroke(width = 4f))
                        drawLine(frameColor, Offset(lx + w * 0.055f, eyeY), Offset(rx - w * 0.055f, eyeY), strokeWidth = 4f)
                    }

                    if ("hat_sunny" in equippedAccessories) {
                        drawOval(Color(0xFFFFB703), Offset(hx - w * 0.20f, headTop - h * 0.03f), Size(w * 0.40f, h * 0.065f))
                        drawRoundRect(
                            color = Color(0xFFFB8500),
                            topLeft = Offset(hx - w * 0.12f, headTop - h * 0.12f),
                            size = Size(w * 0.24f, h * 0.105f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                    }

                    if ("crown_gold" in equippedAccessories) {
                        val crownPath = Path().apply {
                            moveTo(hx - w * 0.11f, headTop + h * 0.01f)
                            lineTo(hx - w * 0.13f, headTop - h * 0.10f)
                            lineTo(hx - w * 0.045f, headTop - h * 0.04f)
                            lineTo(hx, headTop - h * 0.13f)
                            lineTo(hx + w * 0.045f, headTop - h * 0.04f)
                            lineTo(hx + w * 0.13f, headTop - h * 0.10f)
                            lineTo(hx + w * 0.11f, headTop + h * 0.01f)
                            close()
                        }
                        drawPath(crownPath, color = Color(0xFFFFD54F))
                        drawPath(crownPath, color = Color(0xFFF57F17), style = Stroke(width = 3f))
                    }

                    if ("flower_hair" in equippedAccessories) {
                        val fx = w * anchor.earRightX
                        val fy = h * anchor.earRightY
                        val petalC = Color(0xFFFF80AB)
                        for (p in 0 until 5) {
                            val pa = p * (72.0 * Math.PI / 180.0)
                            drawCircle(
                                color = petalC,
                                radius = w * 0.028f,
                                center = Offset(
                                    fx + (cos(pa) * w * 0.028f).toFloat(),
                                    fy + (sin(pa) * w * 0.028f).toFloat()
                                )
                            )
                        }
                        drawCircle(Color(0xFFFFEB3B), radius = w * 0.02f, center = Offset(fx, fy))
                    }
                }
            }
        }
    }
}
