package com.mia.sunnyenglish.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.ui.components.VocabVisualCard
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyGreen

enum class HomeDestination {
    EXPLORE,
    QUIZ,
    SPEAK,
    GARDEN
}

@Composable
fun HomeScreen(
    stage: AgeStage,
    todayWordsPracticed: Int,
    streakDays: Int,
    plantedFlowers: Int,
    onSelect: (HomeDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val showLabels = stage != AgeStage.STAGE_4_5
    val dailyGoal = 5
    val progress = (todayWordsPracticed.toFloat() / dailyGoal).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Mini-Quest Bar (Visual & motivating even for 4yo pre-readers)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFFFFF8E1),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (todayWordsPracticed >= dailyGoal) "🏆" else "🎯",
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (todayWordsPracticed >= dailyGoal) {
                                "Tuyệt vời! Bé hoàn thành mục tiêu hôm nay!"
                            } else {
                                "Mục tiêu hôm nay: $todayWordsPracticed / $dailyGoal từ ⭐"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SunnyBrown
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (todayWordsPracticed >= dailyGoal) SunnyGreen else SunnyAmber,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuestBadgePill("🔥 $streakDays ngày", Color(0xFFFFE0B2))
                    QuestBadgePill("🌸 $plantedFlowers hoa", Color(0xFFFCE4EC))
                }
            }
        }

        // 4 Large Main Learning Tiles
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            VocabVisualCard(
                emoji = "🗺️",
                baseColor = Color(0xFFFFF3E0),
                title = if (showLabels) "Khám phá" else null,
                subtitle = if (showLabels) "23 chủ đề & cụm từ" else null,
                emojiSize = if (showLabels) 56.sp else 76.sp,
                glowCircleSize = if (showLabels) 90.dp else 118.dp,
                cornerRadius = 32.dp,
                onClick = { onSelect(HomeDestination.EXPLORE) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            VocabVisualCard(
                emoji = "🔍",
                baseColor = Color(0xFFE8F5E9),
                title = if (showLabels) "Tìm hình" else null,
                subtitle = if (showLabels) "Mở rương kho báu!" else null,
                emojiSize = if (showLabels) 56.sp else 76.sp,
                glowCircleSize = if (showLabels) 90.dp else 118.dp,
                cornerRadius = 32.dp,
                onClick = { onSelect(HomeDestination.QUIZ) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            VocabVisualCard(
                emoji = "🎤",
                baseColor = Color(0xFFE3F2FD),
                title = if (showLabels) "Tập nói" else null,
                subtitle = if (showLabels) {
                    if (stage == AgeStage.STAGE_8_10) "Đọc cả câu" else "Nói cùng Gấu"
                } else null,
                emojiSize = if (showLabels) 56.sp else 76.sp,
                glowCircleSize = if (showLabels) 90.dp else 118.dp,
                cornerRadius = 32.dp,
                onClick = { onSelect(HomeDestination.SPEAK) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            VocabVisualCard(
                emoji = "🌸",
                baseColor = Color(0xFFFCE4EC),
                title = if (showLabels) "Vườn MiA" else null,
                subtitle = if (showLabels) "Quà bí mật & tủ đồ" else null,
                emojiSize = if (showLabels) 56.sp else 76.sp,
                glowCircleSize = if (showLabels) 90.dp else 118.dp,
                cornerRadius = 32.dp,
                onClick = { onSelect(HomeDestination.GARDEN) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}

@Composable
private fun QuestBadgePill(text: String, bg: Color) {
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = SunnyBrown
        )
    }
}
