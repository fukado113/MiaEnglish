package com.mia.sunnyenglish.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.ui.components.Toy3DButton
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyCoral
import com.mia.sunnyenglish.ui.theme.SunnyGreen

data class BearAccessory(
    val id: String,
    val emoji: String,
    val titleVi: String,
    val costStars: Int
)

val BEAR_ACCESSORIES = listOf(
    BearAccessory("bow_pink", "🎀", "Nơ hồng", 0),
    BearAccessory("flower_hair", "🌸", "Kẹp hoa", 4),
    BearAccessory("glasses_cool", "🕶️", "Kính ngầu", 5),
    BearAccessory("scarf_red", "🧣", "Khăn quàng", 6),
    BearAccessory("hat_sunny", "👒", "Mũ nắng", 8),
    BearAccessory("crown_gold", "👑", "Vương miện", 15),
    BearAccessory("cape_hero", "🦸", "Áo choàng", 18),
    BearAccessory("wings_angel", "🪽", "Cánh thiên thần", 20)
)

data class StickerReward(
    val id: String,
    val emoji: String,
    val titleVi: String
)

val MYSTERY_STICKERS = listOf(
    StickerReward("unicorn", "🦄", "Kỳ lân"),
    StickerReward("fairy", "🧚‍♀️", "Nàng tiên"),
    StickerReward("mermaid", "🧜‍♀️", "Nàng tiên cá"),
    StickerReward("butterfly", "🦋", "Bướm xinh"),
    StickerReward("rainbow", "🌈", "Cầu vồng"),
    StickerReward("strawberry", "🍓", "Dâu ngọt"),
    StickerReward("teddy", "🧸", "Gấu nhỏ"),
    StickerReward("crown", "👑", "Công chúa"),
    StickerReward("rocket", "🚀", "Tên lửa"),
    StickerReward("palette", "🎨", "Họa sĩ"),
    StickerReward("sunflower", "🌻", "Hướng dương"),
    StickerReward("dolphin", "🐬", "Cá heo")
)

@Composable
fun GardenScreen(
    stars: Int,
    familiarCount: Int,
    plantedFlowers: Int,
    unlockedAccessories: Set<String>,
    equippedAccessories: Set<String>,
    unlockedStickers: Set<String>,
    lastOpenedSticker: StickerReward?,
    onPlantFlower: () -> Unit,
    onUnlockOrToggleAccessory: (BearAccessory) -> Unit,
    onOpenMysteryGiftBox: () -> Unit,
    onFlowerTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val flowerEmojis = listOf("🌸", "🌻", "🌷", "🌼", "🌺", "🌹")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Interactive Meadow: MiA's Flower Garden
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFE1F5FE), // Soft sky
                                    Color(0xFFF1F8E9), // Horizon
                                    Color(0xFFC8E6C9)  // Meadow grass
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🌿 Vườn hoa của MiA ($plantedFlowers bông)",
                                style = MaterialTheme.typography.titleLarge,
                                color = SunnyBrown
                            )
                            Text(
                                text = if (plantedFlowers > 0) "Chạm vào từng bông hoa để hoa nhảy múa nhé!" else "Kiếm sao để trồng khu vườn rực rỡ nào!",
                                fontSize = 13.sp,
                                color = SunnyBrown.copy(alpha = 0.75f)
                            )
                        }
                        Toy3DButton(
                            onClick = onPlantFlower,
                            enabled = stars >= 2,
                            containerColor = SunnyGreen,
                            shadowColor = Color(0xFF2E7D32),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "🌱 Trồng hoa (⭐ 2)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    if (plantedFlowers == 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "☀️ Bãi cỏ đang chờ bông hoa đầu tiên của MiA...",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SunnyBrown.copy(alpha = 0.8f)
                            )
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items((0 until plantedFlowers).toList()) { idx ->
                                InteractiveMeadowFlower(
                                    emoji = flowerEmojis[idx % flowerEmojis.size],
                                    seedIndex = idx,
                                    onTap = onFlowerTap
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Sunny Bear Wardrobe (8 accessories)
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🧸 Tủ đồ của Gấu Sunny (${unlockedAccessories.size}/${BEAR_ACCESSORIES.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = SunnyBrown
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(BEAR_ACCESSORIES, key = { it.id }) { acc ->
                            val unlocked = acc.id in unlockedAccessories
                            val equipped = acc.id in equippedAccessories
                            Card(
                                onClick = { onUnlockOrToggleAccessory(acc) },
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        equipped -> Color(0xFFFFF3CD)
                                        unlocked -> Color(0xFFE8F5E9)
                                        else -> Color(0xFFF5F5F5)
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = acc.emoji, fontSize = 36.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = acc.titleVi,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = SunnyBrown
                                    )
                                    Text(
                                        text = when {
                                            equipped -> "Đang đeo"
                                            unlocked -> "Chạm để đeo"
                                            else -> "⭐ ${acc.costStars}"
                                        },
                                        fontSize = 13.sp,
                                        color = SunnyBrown.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Mystery Gift Box & Sticker Album
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFFFFF0F5),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🎁 Hộp Quà Bí Mật & Sticker (${unlockedStickers.size}/${MYSTERY_STICKERS.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = SunnyBrown
                            )
                            if (lastOpenedSticker != null) {
                                Text(
                                    text = "🎉 Bé vừa mở được sticker ${lastOpenedSticker.emoji} ${lastOpenedSticker.titleVi}!",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SunnyCoral
                                )
                            }
                        }
                        Toy3DButton(
                            onClick = onOpenMysteryGiftBox,
                            enabled = stars >= 10 && unlockedStickers.size < MYSTERY_STICKERS.size,
                            containerColor = SunnyCoral,
                            shadowColor = Color(0xFFD84315),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = if (unlockedStickers.size >= MYSTERY_STICKERS.size) "Đã đủ bộ! 🎉" else "🎁 Mở Quà (⭐ 10)",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(MYSTERY_STICKERS, key = { it.id }) { sticker ->
                            val owned = sticker.id in unlockedStickers
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (owned) Color.White else Color.White.copy(alpha = 0.45f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (owned) sticker.emoji else "❓",
                                        fontSize = 32.sp
                                    )
                                    Text(
                                        text = if (owned) sticker.titleVi else "Bí mật",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (owned) SunnyBrown else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Achievement Badges
        item {
            val badges = listOf(
                Triple("🏅", "Bé Chăm Chỉ", familiarCount >= 5),
                Triple("🌟", "Ngôi Sao Nhỏ", stars >= 20 || plantedFlowers >= 3),
                Triple("🦋", "Bạn Thân Gấu", familiarCount >= 25),
                Triple("👑", "Công Chúa Anh Ngữ", familiarCount >= 60)
            )
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFFFFF8E1),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🏅 Huy hiệu thành tích của MiA",
                        style = MaterialTheme.typography.titleLarge,
                        color = SunnyBrown
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        badges.forEach { (emoji, label, earned) ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (earned) Color.White else Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = if (earned) emoji else "🔒", fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (earned) SunnyBrown else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveMeadowFlower(
    emoji: String,
    seedIndex: Int,
    onTap: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "flower_sway_$seedIndex")
    val swayAngle by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1400 + (seedIndex % 4) * 220,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    var tapTick by remember { mutableIntStateOf(0) }
    val bounceScale = remember { Animatable(1f) }
    LaunchedEffect(tapTick) {
        if (tapTick > 0) {
            bounceScale.animateTo(1.28f, animationSpec = tween(90))
            bounceScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.78f),
        shadowElevation = 2.dp,
        modifier = Modifier
            .graphicsLayer {
                rotationZ = swayAngle
                scaleX = bounceScale.value
                scaleY = bounceScale.value
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                tapTick++
                onTap()
            }
    ) {
        Text(
            text = emoji,
            fontSize = 46.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}
