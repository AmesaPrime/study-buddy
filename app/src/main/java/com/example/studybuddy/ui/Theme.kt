package com.example.studybuddy.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AppColors = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF6366F1),
    secondary = androidx.compose.ui.graphics.Color(0xFFEC4899),
    tertiary = androidx.compose.ui.graphics.Color(0xFFF59E0B),
    background = androidx.compose.ui.graphics.Color(0xFFFFFBFF),
    surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun StudyBuddyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = Typography(),
        shapes = AppShapes,
        content = content
    )
}
