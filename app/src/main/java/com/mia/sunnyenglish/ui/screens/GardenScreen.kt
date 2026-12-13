package com.mia.sunnyenglish.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.mia.sunnyenglish.ui.theme.SunnyGreen

data class BearAccessory(
    val id: String,
    val emoji: String,
    val titleVi: String,
    val costStars: Int
)

val BEAR_ACCESSORIES = listOf(
    BearAccessory("bow_pink", "🎀", "Nơ hồng", 0),
    BearAccessory("glasses_cool", "🕶️", "Kính ngầu", 5),
    BearAccessory("hat_sunny", "👒", "Mũ nắng", 8),
    BearAccessory("crown_gold", "👑", "Vương miện", 15)
)

@Composable
fun GardenScreen(
    stars: Int,
    plantedFlowers: Int,
    unlockedAccessories: Set<String>,
    equippedAccessories: Set<String>,
    onPlantFlower: () -> Unit,
    onUnlockOrToggleAccessory: (BearAccessory) -> Unit,
    modifier: Modifier = Modifier
) {
    val flowerEmojis = listOf("🌸", "🌻", "🌷", "🌼", "🌺", "🌹")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sunny Bear Wardrobe
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🧸 Tủ đồ của Gấu Sunny",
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
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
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

        // MiA's Flower Garden
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFE8F5E9),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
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
                        fontSize = 18.sp,
                        color = SunnyBrown.copy(alpha = 0.8f)
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items((0 until plantedFlowers).toList()) { idx ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.8f)
                            ) {
                                Text(
                                    text = flowerEmojis[idx % flowerEmojis.size],
                                    fontSize = 48.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SunnyAmber.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = "⭐ Con đang có $stars ngôi sao!",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        fontWeight = FontWeight.Bold,
                        color = SunnyBrown
                    )
                }
            }
        }
    }
}
