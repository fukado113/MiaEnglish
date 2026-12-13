package com.mia.sunnyenglish.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.ui.components.VocabVisualCard

enum class HomeDestination {
    EXPLORE,
    QUIZ,
    SPEAK,
    GARDEN
}

@Composable
fun HomeScreen(
    stage: AgeStage,
    onSelect: (HomeDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val showLabels = stage != AgeStage.STAGE_4_5

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                VocabVisualCard(
                    emoji = "🗺️",
                    baseColor = Color(0xFFFFF3E0),
                    title = if (showLabels) "Khám phá" else null,
                    subtitle = if (showLabels) "13 chủ đề vui" else null,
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
                    subtitle = if (showLabels) "Nghe & chọn đúng" else null,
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
                horizontalArrangement = Arrangement.spacedBy(16.dp)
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
                    subtitle = if (showLabels) "Trồng hoa & mặc đồ" else null,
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
}
