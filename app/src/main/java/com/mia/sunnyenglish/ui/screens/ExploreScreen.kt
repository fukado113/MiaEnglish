package com.mia.sunnyenglish.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mia.sunnyenglish.data.content.LessonItem
import com.mia.sunnyenglish.data.content.TopicInfo
import com.mia.sunnyenglish.domain.AgeStage
import com.mia.sunnyenglish.ui.components.VocabVisualCard
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown
import com.mia.sunnyenglish.ui.theme.SunnyCoral
import com.mia.sunnyenglish.ui.theme.SunnyGreen

@Composable
fun ExploreScreen(
    topics: List<TopicInfo>,
    itemsProvider: (String) -> List<LessonItem>,
    masteredItemIds: Set<String>,
    stage: AgeStage,
    onPlayWord: (LessonItem, Float) -> Unit,
    onPlaySentence: (LessonItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTopic by remember { mutableStateOf<TopicInfo?>(null) }
    var selectedItem by remember { mutableStateOf<LessonItem?>(null) }

    when {
        selectedItem != null -> {
            WordDetailView(
                item = selectedItem!!,
                stage = stage,
                onPlayNormal = { onPlayWord(selectedItem!!, 1.0f) },
                onPlaySlow = { onPlayWord(selectedItem!!, 0.75f) },
                onPlaySentence = { onPlaySentence(selectedItem!!) },
                onClose = { selectedItem = null },
                modifier = modifier
            )
        }

        selectedTopic != null -> {
            val topicItems = remember(selectedTopic) { itemsProvider(selectedTopic!!.id) }
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { selectedTopic = null }) {
                        Text(
                            text = "⬅️ Chủ đề",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SunnyBrown
                        )
                    }
                    Text(
                        text = "${selectedTopic!!.iconEmoji} ${selectedTopic!!.titleVi}",
                        style = MaterialTheme.typography.titleLarge,
                        color = SunnyBrown
                    )
                    Spacer(modifier = Modifier.width(64.dp))
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(topicItems, key = { it.id }) { item ->
                        VocabVisualCard(
                            emoji = item.iconEmoji,
                            imageAssetPath = item.localImage.ifBlank { "images/${item.id}.webp" },
                            baseColor = parseHexColor(item.bgColor),
                            title = if (stage != AgeStage.STAGE_4_5) item.en else null,
                            emojiSize = 52.sp,
                            glowCircleSize = 78.dp,
                            cornerRadius = 24.dp,
                            isMastered = item.id in masteredItemIds,
                            onClick = {
                                selectedItem = item
                                onPlayWord(item, 1.0f)
                            },
                            modifier = Modifier.height(160.dp)
                        )
                    }
                }
            }
        }

        else -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = modifier.fillMaxSize()
            ) {
                items(topics, key = { it.id }) { topic ->
                    VocabVisualCard(
                        emoji = topic.iconEmoji,
                        imageAssetPath = "images/${topic.id}.webp",
                        baseColor = parseHexColor(topic.bgColor),
                        title = topic.titleVi,
                        subtitle = if (stage != AgeStage.STAGE_4_5) topic.titleEn else null,
                        emojiSize = 46.sp,
                        glowCircleSize = 72.dp,
                        cornerRadius = 26.dp,
                        onClick = { selectedTopic = topic },
                        modifier = Modifier.height(152.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WordDetailView(
    item: LessonItem,
    stage: AgeStage,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    onPlaySentence: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(parseHexColor(item.bgColor), Color.White)
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    TextButton(onClick = onClose) {
                        Text("⬅️ Quay lại thẻ", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SunnyBrown)
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(156.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color.White, Color.White.copy(alpha = 0.3f), Color.Transparent)
                            ),
                            CircleShape
                        )
                ) {
                    val imgPath = item.localImage.ifBlank { "images/${item.id}.webp" }
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("file:///android_asset/$imgPath")
                            .crossfade(true)
                            .build(),
                        contentDescription = item.en,
                        modifier = Modifier.size(124.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = item.en,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyBrown
                    )

                    if (stage != AgeStage.STAGE_4_5) {
                        Spacer(modifier = Modifier.height(6.dp))
                        PhonicsRow(phonics = item.phonics)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.vi,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SunnyBrown.copy(alpha = 0.85f)
                        )
                    }

                    if (stage == AgeStage.STAGE_8_10) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            onClick = onPlaySentence,
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.9f),
                            shadowElevation = 2.dp
                        ) {
                            Text(
                                text = "💬 ${item.sentence}",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = SunnyBrown
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onPlayNormal,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber),
                        modifier = Modifier.height(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Nghe",
                            tint = SunnyBrown,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Nghe", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SunnyBrown)
                    }

                    Button(
                        onClick = onPlaySlow,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SunnyGreen),
                        modifier = Modifier.height(64.dp)
                    ) {
                        Text("🐢 Nghe chậm", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun PhonicsRow(phonics: String) {
    val palette = listOf(SunnyCoral, SunnyGreen, Color(0xFF1E88E5), Color(0xFF8E24AA))
    val parts = phonics.split("-").map { it.trim() }.filter { it.isNotEmpty() }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        parts.forEachIndexed { idx, part ->
            Text(
                text = part,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette[idx % palette.size],
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

fun parseHexColor(hex: String): Color {
    return runCatching {
        Color(android.graphics.Color.parseColor(hex))
    }.getOrDefault(Color(0xFFFFF8EC))
}
