package com.example.studybuddy.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 少女风 × HarmonyOS 设计令牌 */
object Harmony {
    val Bg = Color(0xFFF2F1F9)
    val Card = Color(0xFFFFFFFF)
    val Ink = Color(0xFF38356B)
    val Ink2 = Color(0xFF9491B4)

    val Blue = Color(0xFF6B7CF6)
    val BlueLight = Color(0xFF8B9BFF)
    val BluePale = Color(0xFFEDEBFB)

    val Pink = Color(0xFFFF90BC)
    val PinkLight = Color(0xFFFFB0D1)
    val PinkPale = Color(0xFFFFEFF6)

    val Purple = Color(0xFFA88BF2)
    val PurpleLight = Color(0xFFC0AAFA)
    val PurplePale = Color(0xFFF1ECFF)

    val Mint = Color(0xFF57D1B2)
    val MintLight = Color(0xFF7FE0C8)
    val MintPale = Color(0xFFE6F8F2)

    val Orange = Color(0xFFFFAE70)
    val OrangePale = Color(0xFFFFF2E8)

    val Gold = Color(0xFFF5B942)
    val GoldPale = Color(0xFFFFF6E3)

    val Red = Color(0xFFF5535D)

    // 旧版主题里的别名，保留以兼容可能残留的旧文件
    val Ink3 = Color(0xFF9491B4)
    val Green = Color(0xFF3FC5A4)
    val GreenPale = Color(0xFFE6F8F2)
    val Line = Color(0xFFE4E0F2)

    fun subjectColor(subject: String): Color = when {
        subject.contains("英语") -> Blue
        subject.contains("865") -> Purple
        subject.contains("342") || subject.contains("农") -> Mint
        subject.contains("政治") -> Pink
        else -> Blue
    }

    fun subjectGradient(subject: String): List<Color> = when {
        subject.contains("英语") -> listOf(BlueLight, Blue)
        subject.contains("865") -> listOf(PurpleLight, Purple)
        subject.contains("342") || subject.contains("农") -> listOf(MintLight, Mint)
        subject.contains("政治") -> listOf(PinkLight, Pink)
        else -> listOf(BlueLight, Blue)
    }
}

private val LightColors = lightColorScheme(
    primary = Harmony.Blue,
    onPrimary = Color.White,
    primaryContainer = Harmony.BluePale,
    onPrimaryContainer = Harmony.Blue,
    secondary = Harmony.Pink,
    onSecondary = Color.White,
    secondaryContainer = Harmony.PinkPale,
    onSecondaryContainer = Harmony.Pink,
    tertiary = Harmony.Purple,
    background = Harmony.Bg,
    onBackground = Harmony.Ink,
    surface = Harmony.Card,
    onSurface = Harmony.Ink,
    surfaceVariant = Harmony.BluePale,
    onSurfaceVariant = Harmony.Ink2,
    outline = Color(0xFFE4E0F2),
    error = Harmony.Red
)

private val DarkColors = darkColorScheme(
    primary = Harmony.BlueLight,
    onPrimary = Color.White,
    background = Color(0xFF111318),
    onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF1D2129),
    onSurface = Color(0xFFF5F7FA),
    error = Harmony.Red
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelMedium = TextStyle(fontSize = 12.sp)
)

@Composable
fun StudyBuddyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
