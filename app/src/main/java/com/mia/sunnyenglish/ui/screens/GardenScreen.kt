package com.mia.sunnyenglish.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.ui.theme.SunnyAmber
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
    modifier: Modifier = Modifier
) {
    val flowerEmojis = listOf("🌸", "🌻", "🌷", "🌼", "🌺", "🌹")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sunny Bear Wardrobe (8 accessories)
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

        // 2. Mystery Gift Box & Sticker Album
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
                        Column {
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
                        Button(
                            onClick = onOpenMysteryGiftBox,
                            enabled = stars >= 10 && unlockedStickers.size < MYSTERY_STICKERS.size,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SunnyCoral)
                        ) {
                            Text(
                                text = if (unlockedStickers.size >= MYSTERY_STICKERS.size) "Đã đủ bộ! 🎉" else "🎁 Mở Quà (⭐ 10)",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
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

        // 3. Achievement Badges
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

        // 4. MiA's Flower Garden
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFFE8F5E9),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🌿 Vườn hoa của MiA ($plantedFlowers bông)",
                            style = MaterialTheme.typography.titleLarge,
                            color = SunnyBrown
                        )
                        Button(
                            onClick = onPlantFlower,
                            enabled = stars >= 2,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SunnyGreen)
                        ) {
                            Text(
                                text = "🌱 Trồng hoa (⭐ 2)",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    if (plantedFlowers == 0) {
                        Text(
                            text = "Hãy học thật vui để kiếm sao và trồng những bông hoa xinh nhé!",
                            fontSize = 16.sp,
                            color = SunnyBrown.copy(alpha = 0.8f)
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items((0 until plantedFlowers).toList()) { idx ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White.copy(alpha = 0.85f)
                                ) {
                                    Text(
                                        text = flowerEmojis[idx % flowerEmojis.size],
                                        fontSize = 44.sp,
                                        modifier = Modifier.padding(10.dp)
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
