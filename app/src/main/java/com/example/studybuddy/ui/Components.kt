package com.example.studybuddy.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.ProofShot
import com.example.studybuddy.data.StudyTask
import com.example.studybuddy.viewmodel.DateUtil
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// ---------------- 基础动效与容器 ----------------

@Composable
fun EnterAnimation(delayMs: Int = 0, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMs.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(420)) + slideInVertically(initialOffsetY = { it / 12 }, animationSpec = tween(420))
    ) {
        content()
    }
}

@Composable
fun HarmonyCard(
    modifier: Modifier = Modifier,
    color: Color = Harmony.Card,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    var m = modifier
        .fillMaxWidth()
        .shadow(6.dp, shape)
        .clip(shape)
        .background(color)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(modifier = m.padding(14.dp), content = content)
}

@Composable
fun GradientCard(
    colors: List<Color>,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors))
            .padding(18.dp),
        content = content
    )
}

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
        .padding(horizontal = 12.dp, vertical = 6.dp)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Text(text, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = m)
}

@Composable
fun StatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.10f))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, color = Harmony.Ink2, fontSize = 11.sp)
    }
}

@Composable
fun Heatmap(minutesByDate: Map<String, Int>, modifier: Modifier = Modifier) {
    val days = remember { DateUtil.lastDays(35) }
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (col in 0 until 5) {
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

@Composable
fun EmptyState(emoji: String, text: String, hint: String = "") {
    Column(
        modifier = Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 36.sp)
        Spacer(Modifier.height(8.dp))
        Text(text, color = Harmony.Ink2, fontSize = 14.sp, textAlign = TextAlign.Center)
        if (hint.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(hint, color = Harmony.Ink2, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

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

@Composable
fun SectionTitle(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(width = 4.dp, height = 14.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.verticalGradient(listOf(Harmony.Blue, Harmony.Purple)))
            )
            Spacer(Modifier.width(7.dp))
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink)
        }
        if (action != null) {
            TextButton(onClick = { onAction?.invoke() }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                Text(action, color = Harmony.Ink2, fontSize = 12.sp)
            }
        }
    }
}

// ---------------- 少女风小组件 ----------------

/** 圆角胶囊进度条 */
@Composable
fun SoftProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Int = 7,
    track: Color = Color(0xFFF0EEF8)
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(50))
            .background(track)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.75f), color)))
        )
    }
}

/** 科目分组标题（左上角科目名 + 数量） */
@Composable
fun SubjectHeader(subject: String, count: Int, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(accent)
        )
        Spacer(Modifier.width(7.dp))
        Text(subject, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.weight(1f))
        Text("$count 项", fontSize = 11.sp, color = Harmony.Ink2)
    }
}

/** 圆形图标按钮（▶ / ✓ / ✎） */
@Composable
fun RoundIconButton(
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 27,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.verticalGradient(colors))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** 今日任务胶囊 */
@Composable
fun TaskCapsule(
    task: StudyTask,
    index: Int,
    accent: Color,
    onPlay: () -> Unit,
    onToggle: () -> Unit,
    onEdit: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(15.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(5.dp, shape)
            .clip(shape)
            .background(Harmony.Card)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.75f), accent))),
            contentAlignment = Alignment.Center
        ) {
            Text("$index", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                task.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (task.isDone) Harmony.Ink2 else Harmony.Ink,
                maxLines = 2,
                textDecoration = if (task.isDone) TextDecoration.LineThrough else null
            )
            if (task.isReview) {
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = Harmony.Orange,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "复习 · 第${task.reviewStep}次 · 下次 ${task.nextReview}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Harmony.Orange
                    )
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        Text(
            "用时 ${task.actualMinutes}min",
            fontSize = 9.sp,
            color = Harmony.Ink2
        )
        Spacer(Modifier.width(6.dp))
        if (onEdit != null) {
            RoundIconButton(
                colors = listOf(Color(0xFFD6D2EC), Color(0xFFB9B5D2)),
                onClick = onEdit,
                size = 23
            ) {
                Text("✎", color = Color.White, fontSize = 11.sp)
            }
            Spacer(Modifier.width(6.dp))
        }
        if (task.isDone) {
            RoundIconButton(
                colors = listOf(Harmony.MintLight, Harmony.Mint),
                onClick = onToggle
            ) {
                Text("✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            RoundIconButton(
                colors = if (task.isReview) listOf(Color(0xFFFFB97E), Color(0xFFF5974A))
                else listOf(Harmony.BlueLight, Harmony.Blue),
                onClick = onPlay
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = "开始专注",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

/** 学习进度条目（名称 + 百分比 + 进度条 + 说明） */
@Composable
fun ProgressRow(
    name: String,
    percent: Int,
    detail: String,
    accent: Color,
    onEdit: (() -> Unit)? = null
) {
    HarmonyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text("$percent%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink2)
            if (onEdit != null) {
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .size(19.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Harmony.BluePale)
                        .clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) { Text("✎", fontSize = 9.sp, color = Harmony.Ink2) }
            }
        }
        Spacer(Modifier.height(7.dp))
        SoftProgressBar(percent / 100f, accent)
        Spacer(Modifier.height(5.dp))
        Text(detail, fontSize = 10.sp, color = Harmony.Ink2)
    }
}

/** AI 排程卡片 */
@Composable
fun AiPlanCard(
    suggestCount: Int,
    targetMinutes: Int,
    avgCount: Double,
    growth: Int,
    reason: String,
    currentText: String,
    onReschedule: () -> Unit
) {
    HarmonyCard(color = Color(0xFFF6F4FF)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.linearGradient(listOf(Harmony.Purple, Harmony.Pink)))
            )
            Spacer(Modifier.width(6.dp))
            Text("智能排程", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink)
            Spacer(Modifier.weight(1f))
            Text(
                "AI 建议",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Harmony.Purple, Harmony.Pink)))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AiCell("$suggestCount", "建议项数", Modifier.weight(1f))
            AiCell("${targetMinutes / 60}h", "目标时长", Modifier.weight(1f))
            AiCell(String.format("%.1f", avgCount), "近7日均值", Modifier.weight(1f))
            AiCell("+$growth%", "负荷增长", Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Text(reason, fontSize = 9.sp, color = Harmony.Ink2, lineHeight = 14.sp)
        Spacer(Modifier.height(4.dp))
        Text(currentText, fontSize = 9.sp, color = Harmony.Ink2, lineHeight = 14.sp)
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onReschedule,
            modifier = Modifier.fillMaxWidth().height(40.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Harmony.Purple)
        ) {
            Text("✨ AI 重新排程这一天", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AiCell(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.9f))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Harmony.Purple)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 8.sp, color = Harmony.Ink2)
    }
}

/** 艾宾浩斯复习轨道 */
@Composable
fun ReviewTrack(step: Int, intervals: List<Int>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        intervals.take(6).forEachIndexed { index, days ->
            val done = index < step
            val now = index == step
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            when {
                                now -> Brush.linearGradient(listOf(Harmony.BlueLight, Harmony.Blue))
                                done -> Brush.linearGradient(listOf(Color(0xFFFFC79A), Harmony.Orange))
                                else -> Brush.linearGradient(listOf(Color(0xFFEDEBF7), Color(0xFFEDEBF7)))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (done) "✓" else "${index + 1}",
                        color = if (done || now) Color.White else Harmony.Ink2,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "+${days}天",
                    fontSize = 8.sp,
                    color = Harmony.Ink2,
                    maxLines = 1
                )
            }
        }
    }
}

/** 面包屑 */
@Composable
fun CrumbRow(items: List<Pair<String, Boolean>>, onClick: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) Text("›", color = Color(0xFFCFCBDF), fontSize = 12.sp)
            Text(
                item.first,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (item.second) Color.White else Harmony.Ink2,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (item.second) Harmony.Blue else Harmony.Card)
                    .clickable { onClick(index) }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
    }
}

/** 趋势柱状图 */
@Composable
fun TrendChart(values: List<Int>, labels: List<String>) {
    val max = (values.maxOrNull() ?: 1).coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Harmony.Card)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, v ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((8 + 46 * v / max).dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    if (index == values.lastIndex) Harmony.Pink else Harmony.BlueLight,
                                    if (index == values.lastIndex) Color(0xFFF97FB0) else Harmony.Blue
                                )
                            )
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(labels.getOrElse(index) { "" }, fontSize = 9.sp, color = Harmony.Ink2)
            }
        }
    }
}

/** 图标徽章：emoji 或本地图片（img: 前缀） */
@Composable
fun IconBadge(icon: String, color: Color, size: Int = 40) {
    val isImage = icon.startsWith("img:")
    val image = rememberUriImage(if (isImage) icon.removePrefix("img:") else null)
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 3).dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(if (isImage) "🖼" else icon, fontSize = (size * 0.45).sp)
        }
    }
}

@Composable
fun rememberUriImage(uri: String?): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember(uri) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(uri) {
        bitmap = if (uri.isNullOrBlank()) null else decodeUri(context, uri)
    }
    return bitmap
}

private fun decodeUri(context: Context, uri: String): ImageBitmap? = try {
    val options = BitmapFactory.Options().apply { inSampleSize = 4 }
    context.contentResolver.openInputStream(Uri.parse(uri))?.use {
        BitmapFactory.decodeStream(it, null, options)
    }?.asImageBitmap()
} catch (e: Exception) {
    null
}


/** 艾宾浩斯复习自评卡：忘了 / 模糊 / 认识 三档 */
@Composable
fun ReviewCard(
    title: String,
    subject: String,
    intervalDays: Int,
    repetitions: Int,
    mastery: Int,
    onRate: (Int) -> Unit
) {
    HarmonyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Harmony.OrangePale),
                contentAlignment = Alignment.Center
            ) { Text("🔁", fontSize = 13.sp) }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                Spacer(Modifier.height(2.dp))
                Text(
                    "$subject · 已复习 $repetitions 次 · 当前间隔 ${intervalDays} 天 · 掌握度 $mastery%",
                    fontSize = 9.sp,
                    color = Harmony.Ink2
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            RateButton("忘了", Harmony.Red, Modifier.weight(1f)) { onRate(0) }
            RateButton("模糊", Harmony.Orange, Modifier.weight(1f)) { onRate(1) }
            RateButton("认识", Harmony.Mint, Modifier.weight(1f)) { onRate(2) }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            "认识 → 间隔拉长；模糊 → 间隔缩短；忘了 → 明天再来 · 次数不限",
            fontSize = 9.sp,
            color = Harmony.Ink2,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RateButton(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

/** 读取留痕照片：兼容 dataURL（云同步）与本地文件路径（历史数据） */
@Composable
fun rememberFileImage(path: String): ImageBitmap? {
    var bitmap by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) {
        bitmap = withContext(Dispatchers.IO) {
            try {
                if (path.startsWith("data:image")) {
                    val b64 = path.substringAfter(",", "")
                    val bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } else {
                    val file = File(path)
                    if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
                }
            } catch (e: Exception) {
                null
            }
        }
    }
    return bitmap
}

/** 留痕缩略图 */
@Composable
fun ProofThumb(path: String, title: String, modifier: Modifier = Modifier) {
    val image = rememberFileImage(path)
    Column(modifier = modifier.width(62.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Harmony.BluePale),
            contentAlignment = Alignment.Center
        ) {
            if (image != null) {
                Image(
                    bitmap = image,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text("🖼", fontSize = 20.sp)
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            title.ifBlank { "留痕" },
            fontSize = 8.sp,
            color = Harmony.Ink2,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/** 双人可见的留痕照片墙：横向缩略图，点击可放大查看 */
@Composable
fun ProofGallery(proofs: List<ProofShot>, emptyText: String) {
    var viewing by remember { mutableStateOf<ProofShot?>(null) }
    if (proofs.isEmpty()) {
        HarmonyCard {
            Text(emptyText, fontSize = 10.sp, color = Harmony.Ink2, lineHeight = 16.sp)
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            proofs.take(12).forEach { p ->
                Box(modifier = Modifier.clickable { viewing = p }) {
                    ProofThumb(path = p.imagePath, title = p.taskTitle)
                }
            }
        }
    }
    viewing?.let { shot ->
        val big = rememberFileImage(shot.imagePath)
        androidx.compose.ui.window.Dialog(onDismissRequest = { viewing = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Harmony.Card
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        shot.taskTitle.ifBlank { "学习留痕" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Harmony.Ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${shot.date} · 已保存的留痕照片",
                        fontSize = 10.sp,
                        color = Harmony.Ink2
                    )
                    Spacer(Modifier.height(10.dp))
                    if (big != null) {
                        Image(
                            bitmap = big,
                            contentDescription = shot.taskTitle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 380.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        Text("照片暂不可用", fontSize = 11.sp, color = Harmony.Ink2)
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { viewing = null }) {
                        Text("关闭", color = Harmony.Blue)
                    }
                }
            }
        }
    }
}
