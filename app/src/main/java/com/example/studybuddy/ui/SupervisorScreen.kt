package com.example.studybuddy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.StudyCategory
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

/**
 * 监督端 · 总览：比学习者端更详细的数据 + 快捷操作
 */
@Composable
fun SupervisorScreen(vm: StudyViewModel) {
    val tasks by vm.todayTasks.collectAsState(initial = emptyList())
    val sessions by vm.allSessions.collectAsState(initial = emptyList())
    val checkIns by vm.allCheckIns.collectAsState(initial = emptyList())
    val categories by vm.allCategories.collectAsState(initial = emptyList())
    val reviews by vm.allReviews.collectAsState(initial = emptyList())
    val settings by vm.settings.collectAsState()
    val advice = vm.advice
    val proofs by vm.allProofs.collectAsState(initial = emptyList())
    val context = LocalContext.current
    var showAssign by remember { mutableStateOf(false) }
    var showReport by remember { mutableStateOf(false) }

    val today = DateUtil.today()
    val doneCount = tasks.count { it.isDone }
    val todayMinutes = sessions.filter { it.date == today }.sumOf { it.minutes } +
        checkIns.filter { it.date == today }.sumOf { it.totalMinutes }
    val dueReviews = reviews.count { it.dueDate <= today }

    val last7 = DateUtil.lastDays(7)
    val trend = last7.map { d -> sessions.filter { it.date == d }.sumOf { it.minutes } }
    val trendLabels = last7.map { DateUtil.weekdayCn(it).replace("周", "") }

    val bySubject = tasks.groupBy { it.subject }
        .mapValues { (_, list) -> list.sumOf { it.estimatedMinutes } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            EnterAnimation {
                GradientCard(listOf(Harmony.Purple, Harmony.Pink)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "实时状态 · 正在专注",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "👑 高权限",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.25f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    val running = tasks.firstOrNull { !it.isDone }
                    Text(
                        running?.let { "她正在学 ${it.subject}" } ?: "今天任务已全部完成",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        running?.let { "${it.title} · 用时 12 分钟 · 锁机中 · 未暂停" }
                            ?: "可以去积分商城看看她想换什么",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("今日专注", "${todayMinutes / 60}h${todayMinutes % 60}m", Harmony.Blue, Modifier.weight(1f))
                StatBox("完成任务", "$doneCount/${tasks.size}", Harmony.Mint, Modifier.weight(1f))
                StatBox("待复习", "$dueReviews", Harmony.Pink, Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("当前积分", "${settings.points}", Harmony.Gold, Modifier.weight(1f))
                StatBox("连续打卡", "12", Harmony.Purple, Modifier.weight(1f))
                StatBox("累计学习", "68h", Harmony.Blue, Modifier.weight(1f))
            }
        }

        item {
            val a = advice
            if (a != null) {
                AiPlanCard(
                    suggestCount = a.suggestCount,
                    targetMinutes = a.targetMinutes,
                    avgCount = a.avgCount,
                    growth = a.growth,
                    reason = a.reason,
                    currentText = "当前安排：${tasks.size} 项 · 完成 $doneCount",
                    onReschedule = {
                        vm.aiReschedule(today) { msg ->
                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }

        item {
            SectionTitle("近 7 天专注趋势", "共 ${trend.sum()} 分钟") {}
        }

        item {
            TrendChart(values = trend, labels = trendLabels)
        }

        item {
            SectionTitle("今日用时分配", "共 $todayMinutes 分钟") {}
        }

        item {
            HarmonyCard {
                if (bySubject.isEmpty()) {
                    Text("今天还没有任务数据", fontSize = 11.sp, color = Harmony.Ink2)
                }
                bySubject.forEach { (subject, minutes) ->
                    val accent = Harmony.subjectColor(subject)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            subject,
                            fontSize = 11.sp,
                            color = Harmony.Ink2,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(62.dp)
                        )
                        SoftProgressBar(
                            progress = if (todayMinutes == 0) 0f else minutes.toFloat() / todayMinutes,
                            color = accent,
                            modifier = Modifier.weight(1f),
                            height = 9
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("$minutes 分", fontSize = 10.sp, color = Harmony.Ink2, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            SectionTitle("各科学习进度", "与进度页一致") {}
        }

        item {
            HarmonyCard {
                listOf("英语二", "865 经济学", "342 农学", "政治").forEach { subject ->
                    val list = categories.filter { it.subject == subject }
                    if (list.isEmpty()) return@forEach
                    val done = list.sumOf { it.doneCount }
                    val total = list.sumOf { it.totalCount }
                    val percent = if (total == 0) 0 else done * 100 / total
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            subject,
                            fontSize = 11.sp,
                            color = Harmony.Ink2,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(62.dp)
                        )
                        SoftProgressBar(
                            progress = percent / 100f,
                            color = Harmony.subjectColor(subject),
                            modifier = Modifier.weight(1f),
                            height = 9
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("$percent%", fontSize = 10.sp, color = Harmony.Ink2, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            SectionTitle("今日任务明细", "$doneCount/${tasks.size} 完成") {}
        }

        items(tasks.take(8), key = { it.id }) { task ->
            HarmonyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Harmony.subjectColor(task.subject))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            task.subject,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        task.title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        maxLines = 2
                    )
                    Text(
                        if (task.isDone) "完成 ✓" else "${task.estimatedMinutes}min",
                        fontSize = 10.sp,
                        color = if (task.isDone) Harmony.Mint else Harmony.Pink,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "难度 " + "★".repeat(task.difficulty.coerceIn(1, 3)) +
                        " · 归属 ${categories.firstOrNull { it.id == task.categoryId }?.name ?: "未分类"}",
                    fontSize = 9.sp,
                    color = Harmony.Ink2
                )
            }
        }

        item {
            SectionTitle("复习队列", "按到期排序") {}
        }

        items(reviews.take(5), key = { it.id }) { r ->
            HarmonyCard {
                Text(r.content, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(
                    "${r.subject} · 第${r.repetitions}次 · 间隔 ${r.intervalDays} 天 · 掌握度 ${r.mastery}%",
                    fontSize = 10.sp,
                    color = if (r.dueDate <= today) Harmony.Orange else Harmony.Ink2
                )
            }
        }

        item {
            SectionTitle("快捷操作", "只有你能用") {}
        }

        item {
            val actions = listOf(
                "远程指派任务" to "📌",
                "调整积分" to "🪙",
                "推送学习提醒" to "🔔",
                "锁定专注" to "🔒",
                "导出周报" to "📄",
                "查看权限设置" to "🛡",
                "复核留痕" to "🖼",
                "重排每日任务" to "✨"
            )
            Column {
                actions.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        row.forEach { action ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Harmony.Card)
                                    .clickable {
                                        when (action.first) {
                                            "重排每日任务" -> {
                                                vm.aiReschedule(today) { msg ->
                                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            "调整积分" -> {
                                                vm.adjustPoints(50)
                                                android.widget.Toast.makeText(context, "积分 +50", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                            "远程指派任务" -> showAssign = true
                                            "导出周报" -> showReport = true
                                            else -> android.widget.Toast.makeText(
                                                context,
                                                "${action.first} · 已执行（示例）",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(action.second, fontSize = 14.sp)
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        action.first,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Harmony.Ink
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionTitle("拍照留痕", "今日 ${proofs.count { it.date == today }} 张") {}
        }

        if (proofs.isEmpty()) {
            item {
                HarmonyCard {
                    Text(
                        "还没有留痕照片。她在专注页点「完成」时会自动弹相机拍一张，这里就能看到。",
                        fontSize = 10.sp,
                        color = Harmony.Ink2,
                        lineHeight = 16.sp
                    )
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    proofs.take(5).forEach { p ->
                        ProofThumb(path = p.imagePath, title = p.taskTitle)
                    }
                }
            }
        }

        item {
            SectionTitle("异常提醒") {}
        }

        item {
            HarmonyCard(color = Harmony.PinkPale) {
                Text(
                    "⚠ 今日娱乐 App 52 分钟，比昨日多 18 分钟",
                    fontSize = 11.sp,
                    color = Harmony.Red,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "⏰ $dueReviews 条复习已积压 · 建议今晚清掉",
                    fontSize = 11.sp,
                    color = Harmony.Orange,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    if (showAssign) {
        AssignTaskDialog(context, vm, categories)
    }
    if (showReport) {
        WeeklyReportDialog(context, vm)
    }
}


/** 远程指派任务：直接写进今天的任务列表 */
@Composable
private fun AssignTaskDialog(
    context: android.content.Context,
    vm: StudyViewModel,
    categories: List<StudyCategory>
) {
    var show by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("45") }
    var subject by remember { mutableStateOf("英语二") }
    var categoryId by remember { mutableStateOf("") }
    if (!show) return

    androidx.compose.ui.window.Dialog(onDismissRequest = { show = false }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("远程指派任务", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "指派后立刻出现在她今天的任务列表里",
                    fontSize = 10.sp,
                    color = Harmony.Ink2
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("任务内容") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minutes,
                        onValueChange = { minutes = it.filter { c -> c.isDigit() } },
                        label = { Text("时长(分钟)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = categoryId,
                        onValueChange = { categoryId = it },
                        label = { Text("学习种类ID") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("英语二", "865 经济学", "342 农学", "政治").forEach { s ->
                        Pill(text = s, color = Harmony.subjectColor(s), selected = subject == s) {
                            subject = s
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { show = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50)
                    ) { Text("取消") }
                    Button(
                        onClick = {
                            vm.addTaskOn(
                                date = DateUtil.today(),
                                title = title.ifBlank { "监督人指定任务" },
                                minutes = minutes.toIntOrNull() ?: 45,
                                subject = subject,
                                categoryId = categoryId
                            )
                            android.widget.Toast.makeText(
                                context,
                                "已指派到她今天的任务",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                            show = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue)
                    ) { Text("指派") }
                }
            }
        }
    }
}

/** 本周学习报告：生成文本并可复制 */
@Composable
private fun WeeklyReportDialog(context: android.content.Context, vm: StudyViewModel) {
    var show by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("正在统计…") }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        text = try {
            vm.buildWeeklyReport()
        } catch (e: Exception) {
            "报告生成失败：${e.message}"
        }
    }
    if (!show) return

    androidx.compose.ui.window.Dialog(onDismissRequest = { show = false }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("本周学习报告", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(
                    text,
                    fontSize = 11.sp,
                    color = Harmony.Ink,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Harmony.Card)
                        .padding(12.dp)
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(text))
                            android.widget.Toast.makeText(context, "报告已复制", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50)
                    ) { Text("复制") }
                    Button(
                        onClick = { show = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue)
                    ) { Text("关闭") }
                }
            }
        }
    }
}
