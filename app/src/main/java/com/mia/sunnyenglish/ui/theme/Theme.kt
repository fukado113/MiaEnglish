package com.mia.sunnyenglish.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SunnyCream = Color(0xFFFFF8EC)
val SunnyAmber = Color(0xFFFFB703)
val SunnyGreen = Color(0xFF4CAF7A)
val SunnyCoral = Color(0xFFFF7A59)
val SunnySky = Color(0xFF4FC3F7)
val SunnyLavender = Color(0xFFB39DDB)
val SunnyBrown = Color(0xFF5D4037)
val SunnyBrownLight = Color(0xFF8D6E63)
val SunnyCardWhite = Color(0xFFFFFFFF)

private val SunnyColorScheme = lightColorScheme(
    primary = SunnyAmber,
    onPrimary = Color(0xFF3E2723),
    secondary = SunnyGreen,
    onSecondary = Color.White,
    tertiary = SunnyCoral,
    onTertiary = Color.White,
    background = SunnyCream,
    onBackground = SunnyBrown,
    surface = SunnyCardWhite,
    onSurface = SunnyBrown,
    surfaceVariant = Color(0xFFFFF1D6),
    onSurfaceVariant = SunnyBrownLight
)

private val SunnyTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 42.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
)

@Composable
fun SunnyEnglishTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SunnyColorScheme,
        typography = SunnyTypography,
        content = content
    )
}
