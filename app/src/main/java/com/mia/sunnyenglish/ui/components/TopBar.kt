package com.mia.sunnyenglish.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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

@Composable
fun TopBar(
    title: String,
    stars: Int,
    isBgmMuted: Boolean,
    showBack: Boolean,
    showTitleText: Boolean,
    onBack: () -> Unit,
    onToggleBgm: () -> Unit,
    onGoodbyeClick: () -> Unit,
    onParentGateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showBack) {
                FilledTonalIconButton(
                    onClick = onBack,
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.White,
                        contentColor = SunnyBrown
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Quay lại",
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            if (showTitleText) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = SunnyBrown
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Star Counter Pill
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Sao",
                        tint = SunnyAmber,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stars.toString(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunnyBrown
                    )
                }
            }

            // Quick BGM Mute/Unmute Button
            FilledTonalIconButton(
                onClick = onToggleBgm,
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (isBgmMuted) Color(0xFFEEEEEE) else Color(0xFFFFF3E0),
                    contentColor = SunnyBrown
                )
            ) {
                Icon(
                    imageVector = if (isBgmMuted) Icons.Filled.MusicOff else Icons.Filled.MusicNote,
                    contentDescription = "Nhạc nền",
                    modifier = Modifier.size(25.dp)
                )
            }

            // Sleep / Goodbye Button
            FilledTonalIconButton(
                onClick = onGoodbyeClick,
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color(0xFFE8EAF6),
                    contentColor = Color(0xFF3F51B5)
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Bedtime,
                    contentDescription = "Tạm biệt / Đi ngủ",
                    modifier = Modifier.size(26.dp)
                )
            }

            // Parent Gate Button
            FilledTonalIconButton(
                onClick = onParentGateClick,
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.Transparent, CircleShape),
                shape = CircleShape,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Color.White,
                    contentColor = SunnyBrown
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Phụ huynh",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
