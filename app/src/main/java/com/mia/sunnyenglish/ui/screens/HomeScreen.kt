package com.mia.sunnyenglish.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.ui.theme.SunnyBrown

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HomeTileCard(
                emoji = "🗺️",
                title = "Khám phá",
                subtitle = "13 chủ đề vui",
                bgColor = Color(0xFFFFF3E0),
                showText = showLabels,
                onClick = { onSelect(HomeDestination.EXPLORE) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            HomeTileCard(
                emoji = "🔍",
                title = "Tìm hình",
                subtitle = "Nghe & chọn đúng",
                bgColor = Color(0xFFE8F5E9),
                showText = showLabels,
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
            HomeTileCard(
                emoji = "🎤",
                title = "Tập nói",
                subtitle = if (stage == AgeStage.STAGE_8_10) "Đọc cả câu" else "Nói cùng Gấu",
                bgColor = Color(0xFFE3F2FD),
                showText = showLabels,
                onClick = { onSelect(HomeDestination.SPEAK) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
            HomeTileCard(
                emoji = "🌸",
                title = "Vườn MiA",
                subtitle = "Trồng hoa & mặc đồ",
                bgColor = Color(0xFFFCE4EC),
                showText = showLabels,
                onClick = { onSelect(HomeDestination.GARDEN) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            )
        }
    }
}

@Composable
private fun HomeTileCard(
    emoji: String,
    title: String,
    subtitle: String,
    bgColor: Color,
    showText: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                fontSize = if (showText) 56.sp else 76.sp
            )
            if (showText) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SunnyBrown,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = SunnyBrown.copy(alpha = 0.75f)
                )
            }
        }
    }
}
