package com.mia.sunnyenglish.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mia.sunnyenglish.ui.components.BearMood
import com.mia.sunnyenglish.ui.components.SunnyBearMascot
import com.mia.sunnyenglish.ui.theme.SunnyAmber
import com.mia.sunnyenglish.ui.theme.SunnyBrown

/**
 * Soft sleep screen triggered by eye-protection timer or Goodbye button.
 */
@Composable
fun SleepOverlayScreen(
    equippedAccessories: Set<String>,
    onWakeUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1F2A44)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SunnyBearMascot(
                mood = BearMood.SLEEPY,
                equippedAccessories = equippedAccessories,
                overrideAssetPath = "mia/mia_sleep_bear.webp",
                size = 240.dp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "🌙 Gấu Sunny đi ngủ rồi...",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFFF8EC)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Hôm nay MiA học rất là giỏi!\nBây giờ mình nghỉ mắt, hẹn gặp lại vào ngày mai nha!",
                fontSize = 20.sp,
                color = Color(0xFFD6E0F5),
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = onWakeUp,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SunnyAmber)
            ) {
                Text(
                    text = "☀️ Đánh thức bạn Gấu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SunnyBrown,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
