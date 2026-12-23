package com.example.studybuddy.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.studybuddy.data.StudyTask
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

@Composable
fun TodayScreen(vm: StudyViewModel, onGoFocus: () -> Unit) {
    val tasks by vm.todayTasks.collectAsState(initial = emptyList())
    val checkIns by vm.todayCheckIns.collectAsState(initial = emptyList())
    val allCheckIns by vm.allCheckIns.collectAsState(initial = emptyList())
    val sessions by vm.todaySessions.collectAsState(initial = emptyList())
    val settings by vm.settings.collectAsState()
    val advice = vm.advice
    val context = LocalContext.current
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    val reviewItems by vm.dueReviews.collectAsState(initial = emptyList())
    val proofs by vm.allProofs.collectAsState(initial = emptyList())

    // 操作反馈横幅，3.5 秒后自动消失
    LaunchedEffect(vm.lastMessage) {
        if (vm.lastMessage.isNotBlank()) {
            delay(3500)
            vm.clearMessage()
        }
    }

    val examDate = settings.examDate
    val daysLeft = if (examDate.isNotBlank()) DateUtil.daysUntil(examDate)?.toInt() else null
    val doneCount = tasks.count { it.isDone }
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size
    val focusMinutes = sessions.sumOf { it.minutes } + checkIns.sumOf { it.totalMinutes }
    val streak = DateUtil.streak(allCheckIns.map { it.date }.toSet())
    val dueReviewCount = tasks.count { it.isReview && !it.isDone }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EnterAnimation {
                GradientCard(listOf(Harmony.Blue, Harmony.Purple)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "距离 2027 考研",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    if (daysLeft != null && daysLeft > 0) "$daysLeft" else "—",
                                    color = Color.White,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "天",
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                            Text(
                                settings.targetSchool.ifBlank { "中南林业科技大学" } + " · 基础起步期",
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 11.sp
                            )
                        }
                        ProgressRing(
                            progress = progress,
                            size = 74,
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 8
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$doneCount/${tasks.size}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text("任务", color = Color.White.copy(alpha = 0.85f), fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 50) {
                HarmonyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressStat("专注时长", "${focusMinutes / 60}h ${focusMinutes % 60}m", Harmony.Blue, Modifier.weight(1f))
                        ProgressStat("连续打卡", "$streak 天", Harmony.Pink, Modifier.weight(1f))
                        ProgressStat("待复习", "$dueReviewCount 条", Harmony.Ink, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 80) {
                val a = advice
                HarmonyCard(color = Color(0xFFF6F4FF)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Brush.linearGradient(listOf(Harmony.Purple, Harmony.Pink))),
                            contentAlignment = Alignment.Center
                        ) { Text("✨", fontSize = 12.sp) }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("今日任务由 AI 排程", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (a != null) "${tasks.size} 项 · 建议 ${a.suggestCount} 项 / ${a.targetMinutes / 60}h" else "正在计算…",
                                fontSize = 10.sp,
                                color = Harmony.Ink2
                            )
                        }
                        Button(
                            onClick = {
                                vm.aiReschedule(DateUtil.today()) { msg ->
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Harmony.Purple),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier.height(30.dp)
                        ) { Text("重排", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = vm.lastMessage.isNotBlank()) {
                HarmonyCard(color = Harmony.MintPale) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎉", fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            vm.lastMessage,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Harmony.Mint,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 100) {
                SectionTitle("今日任务", "${tasks.size} 项") {}
            }
        }

        if (tasks.isEmpty()) {
            item {
                HarmonyCard { EmptyState("📝", "今天还没有任务", "去「计划」页或用 AI 排程生成") }
            }
        }

        val grouped = tasks.groupBy { it.subject }
        grouped.forEach { (subject, list) ->
            item(key = "head_$subject") {
                SubjectHeader(subject, list.size, Harmony.subjectColor(subject))
            }
            items(list, key = { it.id }) { task ->
                EnterAnimation {
                    TaskCapsule(
                        task = task,
                        index = list.indexOf(task) + 1,
                        accent = Harmony.subjectColor(task.subject),
                        onPlay = {
                            vm.focusTask(task.id)
                            onGoFocus()
                        },
                        onToggle = { vm.toggleTask(task) },
                        onEdit = { editingTask = task }
                    )
                }
            }
        }

        if (reviewItems.isNotEmpty()) {
            item(key = "sec_review") {
                SectionTitle("今日复习", "艾宾浩斯 · 次数不限") {}
            }
            items(reviewItems, key = { it.id }) { r ->
                EnterAnimation {
                    ReviewCard(
                        title = r.content,
                        subject = r.subject,
                        intervalDays = r.intervalDays,
                        repetitions = r.repetitions,
                        mastery = r.mastery,
                        onRate = { choice -> vm.rateReview(r, choice) }
                    )
                }
            }
        }

        item {
            EnterAnimation(delayMs = 130) {
                SectionTitle("我的学习留痕", "${proofs.size} 张 · 点开可看大图") {}
            }
        }
        item {
            EnterAnimation(delayMs = 135) {
                ProofGallery(
                    proofs = proofs,
                    emptyText = "还没有留痕照片。在「专注」页点「完成 · 拍照留痕」拍一张，这里和监督端都能看到。"
                )
            }
        }

        item {
            EnterAnimation(delayMs = 140) {
                CheckInCard(vm, focusMinutes)
            }
        }
    }

    editingTask?.let { task ->
        editTaskDialog(context, vm, task) { editingTask = null }
    }
}

@Composable
private fun ProgressStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 10.sp, color = Harmony.Ink2)
    }
}

@Composable
private fun CheckInCard(vm: StudyViewModel, totalMinutes: Int) {
    var minutesText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    HarmonyCard(color = Harmony.MintPale) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✅", fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text("学习打卡", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("记录今天学到的东西", color = Harmony.Ink2, fontSize = 11.sp)
            }
            Button(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Harmony.Mint),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) { Text(if (expanded) "收起" else "打卡", fontSize = 12.sp) }
        }
        if (expanded) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = minutesText,
                onValueChange = { minutesText = it.filter { c -> c.isDigit() } },
                label = { Text("学习时长（分钟）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("今日小结（可选）") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    vm.checkIn(minutesText.toIntOrNull() ?: totalMinutes, noteText)
                    minutesText = ""
                    noteText = ""
                    expanded = false
                    android.widget.Toast.makeText(context, "打卡成功，今天也在加油！", android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Harmony.Mint)
            ) { Text("保存打卡") }
        }
    }
}

/** 编辑任务弹窗 */
@Composable
fun editTaskDialog(context: android.content.Context, vm: StudyViewModel, task: StudyTask, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf(task.title) }
    var minutes by remember { mutableStateOf(task.estimatedMinutes.toString()) }
    var difficulty by remember { mutableStateOf(task.difficulty.toString()) }
    val categories by vm.allCategories.collectAsState(initial = emptyList())
    var categoryId by remember { mutableStateOf(task.categoryId) }

    if (!show) return
    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Harmony.Bg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("调整任务", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("任务名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it.filter { c -> c.isDigit() } },
                    label = { Text("预计用时（分钟）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = difficulty,
                    onValueChange = { difficulty = it.filter { c -> c.isDigit() } },
                    label = { Text("难度 1 轻 / 2 中 / 3 难") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                if (categories.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("归属学习种类", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    androidx.compose.foundation.lazy.LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(categories) { c ->
                            Pill(
                                text = c.name,
                                color = Harmony.subjectColor(c.subject),
                                selected = categoryId == c.id,
                                onClick = { categoryId = c.id }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            vm.deleteTask(task)
                            android.widget.Toast.makeText(context, "任务已删除", android.widget.Toast.LENGTH_SHORT).show()
                            onClose()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50)
                    ) { Text("删除", color = Harmony.Red) }
                    Button(
                        onClick = {
                            vm.updateTask(
                                task.copy(
                                    title = title.ifBlank { task.title },
                                    estimatedMinutes = minutes.toIntOrNull() ?: task.estimatedMinutes,
                                    difficulty = difficulty.toIntOrNull() ?: task.difficulty,
                                    categoryId = categoryId
                                )
                            )
                            android.widget.Toast.makeText(context, "已保存，双方同步", android.widget.Toast.LENGTH_SHORT).show()
                            onClose()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue)
                    ) { Text("保存") }
                }
            }
        }
    }
}
