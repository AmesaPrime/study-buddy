package com.example.studybuddy.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.viewmodel.DateUtil
import kotlinx.coroutines.delay

// 渐显入场动画
@Composable
fun EnterAnimation(delayMs: Int = 0, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMs.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450)) + slideInVertically(initialOffsetY = { it / 12 }, animationSpec = tween(450))
    ) {
        content()
    }
}

// 鸿蒙风格卡片
@Composable
fun HarmonyCard(
    modifier: Modifier = Modifier,
    color: Color = Harmony.Card,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    var m = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(color)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(modifier = m.padding(16.dp), content = content)
}

// 渐变 Hero 卡片
@Composable
fun GradientCard(
    colors: List<Color>,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(colors))
            .padding(20.dp),
        content = content
    )
}

// 圆环进度（带动画）
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Int = 120,
    color: Color = Harmony.Blue,
    trackColor: Color = Harmony.BluePale,
    strokeWidth: Int = 10,
    content: @Composable BoxScope.() -> Unit
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "ring"
    )
    Box(modifier = modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = strokeWidth.dp.toPx()
            drawArc(color = trackColor, 0f, 360f, false, style = Stroke(width = w))
            drawArc(
                color = color, -90f, 360f * animated, false,
                style = Stroke(width = w, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

// 胶囊标签
@Composable
fun Pill(
    text: String,
    color: Color,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(50)
    val bg = if (selected) color else color.copy(alpha = 0.10f)
    val fg = if (selected) Color.White else color
    var m = Modifier
        .clip(shape)
        .background(bg)
        .border(1.dp, color.copy(alpha = 0.25f), shape)
        .padding(horizontal = 14.dp, vertical = 7.dp)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Text(text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = m)
}

// 统计小块
@Composable
fun StatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, color = Harmony.Ink3, fontSize = 11.sp)
    }
}

// 打卡热力图
@Composable
fun Heatmap(minutesByDate: Map<String, Int>, modifier: Modifier = Modifier) {
    val days = remember { DateUtil.lastDays(35) }
    val weeks = 5
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (col in 0 until weeks) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0 until 7) {
                    val idx = col * 7 + row
                    if (idx < days.size) {
                        val m = minutesByDate[days[idx]] ?: 0
                        val c = when {
                            m >= 180 -> Harmony.Blue
                            m >= 90 -> Harmony.BlueLight
                            m >= 30 -> Harmony.Blue.copy(alpha = 0.45f)
                            m > 0 -> Harmony.Blue.copy(alpha = 0.20f)
                            else -> Harmony.Line
                        }
                        Box(
                            Modifier
                                .size(15.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(c)
                        )
                    }
                }
            }
        }
    }
}

// 空状态
@Composable
fun EmptyState(emoji: String, text: String, hint: String = "") {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 40.sp)
        Spacer(Modifier.height(8.dp))
        Text(text, color = Harmony.Ink2, fontSize = 14.sp, textAlign = TextAlign.Center)
        if (hint.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(hint, color = Harmony.Ink3, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

// 呼吸动画修饰（用于番茄钟按钮）
@Composable
fun breathingScale(): Float {
    val infinite = rememberInfiniteTransition(label = "breath")
    return infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "breathScale"
    ).value
}

// 分区标题
@Composable
fun SectionTitle(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink)
        if (action != null) {
            TextButton(onClick = { onAction?.invoke() }) {
                Text(action, color = Harmony.Blue, fontSize = 13.sp)
            }
        }
    }
}
