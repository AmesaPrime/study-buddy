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

object Harmony {
    val Blue = Color(0xFF0A59F7)
    val BlueLight = Color(0xFF4D8BFF)
    val BluePale = Color(0xFFE8F0FF)
    val Pink = Color(0xFFFF6B9D)
    val PinkPale = Color(0xFFFFE8F0)
    val Green = Color(0xFF00B42A)
    val GreenPale = Color(0xFFE8FFEB)
    val Orange = Color(0xFFFF7A00)
    val OrangePale = Color(0xFFFFF3E8)
    val Purple = Color(0xFF7B61FF)
    val PurplePale = Color(0xFFF0ECFF)
    val Red = Color(0xFFF53F3F)
    val Bg = Color(0xFFF5F7FA)
    val Card = Color(0xFFFFFFFF)
    val Ink = Color(0xFF1D2129)
    val Ink2 = Color(0xFF4E5969)
    val Ink3 = Color(0xFF86909C)
    val Line = Color(0xFFE5E8EF)

    fun subjectColor(s: String): Color = when {
        s.contains("政治") -> Red
        s.contains("英语") -> Blue
        s.contains("数学") -> Purple
        s.contains("专业") -> Green
        s.contains("语文") -> Orange
        else -> Pink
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
    background = Harmony.Bg,
    onBackground = Harmony.Ink,
    surface = Harmony.Card,
    onSurface = Harmony.Ink,
    surfaceVariant = Harmony.Bg,
    onSurfaceVariant = Harmony.Ink2,
    outline = Harmony.Line,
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
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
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
