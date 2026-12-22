package com.example.studybuddy.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.StudyTask
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

@Composable
fun TodayScreen(vm: StudyViewModel, onGoFocus: () -> Unit) {
    val tasks by vm.todayTasks.collectAsState(initial = emptyList())
    val checkIns by vm.todayCheckIns.collectAsState(initial = emptyList())
    val setting by vm.setting.collectAsState(initial = null)
    val dueReviews by vm.dueReviews.collectAsState(initial = emptyList())
    val sessions by vm.todaySessions.collectAsState(initial = emptyList())
    val allCheckIns by vm.allCheckIns.collectAsState(initial = emptyList())

    val daysLeft = setting?.let { DateUtil.daysUntil(it.examDate) }
    val doneCount = tasks.count { it.isDone }
    val progress = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size
    val focusMinutes = sessions.sumOf { it.minutes }
    val checkMinutes = checkIns.sumOf { it.totalMinutes }
    val totalMinutes = focusMinutes + checkMinutes
    val goal = setting?.dailyGoalMinutes?.coerceAtLeast(1) ?: 180
    val streak = DateUtil.streak(allCheckIns.map { it.date }.toSet())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EnterAnimation {
                GradientCard(listOf(Harmony.Blue, Harmony.BlueLight)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                setting?.targetSchool?.takeIf { it.isNotBlank() } ?: "目标院校待设置",
                                color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            if (daysLeft == null) {
                                Text("设置考试日期\n开启倒计时", color = Color.White,
                                    fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                            } else {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        if (daysLeft >= 0) "$daysLeft" else "0",
                                        color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("天后上考场", color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))
                                }
                            }
                        }
                        ProgressRing(
                            progress = progress,
                            size = 92,
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.28f),
                            strokeWidth = 9
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$doneCount/${tasks.size}", color = Color.White,
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text("任务", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🔥 连续 $streak 天", color = Color.White, fontSize = 12.sp)
                        Text("待复习 ${dueReviews.size} 条", color = Color.White, fontSize = 12.sp)
                        Text("今日 ${totalMinutes} 分钟", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 60) {
                HarmonyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("今日专注", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = onGoFocus,
                            colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue),
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("开始专注", fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    val goalProgress = (totalMinutes.toFloat() / goal).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)),
                        color = Harmony.Blue,
                        trackColor = Harmony.BluePale
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "今日目标 $goal 分钟 · 已完成 ${(goalProgress * 100).toInt()}%",
                        color = Harmony.Ink3, fontSize = 12.sp
                    )
                }
            }
        }

        item {
            EnterAnimation(delayMs = 100) {
                SectionTitle("今日任务", "去计划") { /* 底部导航切换由主界面处理 */ }
            }
        }

        if (tasks.isEmpty()) {
            item {
                EnterAnimation(delayMs = 120) {
                    HarmonyCard { EmptyState("📝", "今天还没有任务", "去「计划」页添加，或用模板一键生成") }
                }
            }
        }

        items(tasks, key = { it.id }) { task ->
            EnterAnimation(delayMs = 120) {
                TaskRow(task = task, onToggle = { vm.toggleTask(task) }, onDelete = { vm.deleteTask(task) })
            }
        }

        item {
            EnterAnimation(delayMs = 160) {
                CheckInCard(vm, totalMinutes)
            }
        }
    }
}

@Composable
private fun TaskRow(task: StudyTask, onToggle: () -> Unit, onDelete: () -> Unit) {
    val accent = Harmony.subjectColor(task.subject)
    HarmonyCard(onClick = onToggle) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = accent)
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (task.isDone) Harmony.Ink3 else Harmony.Ink,
                    textDecoration = if (task.isDone) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(accent, RoundedCornerShape(50))
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "${task.subject}${if (task.estimatedMinutes > 0) " · ${task.estimatedMinutes}分钟" else ""}",
                        color = Harmony.Ink3, fontSize = 12.sp
                    )
                }
            }
            TextButton(onClick = onDelete) {
                Text("删除", color = Harmony.Ink3, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CheckInCard(vm: StudyViewModel, totalMinutes: Int) {
    var minutesText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    HarmonyCard(color = Harmony.GreenPale) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✅", fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("学习打卡", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("记录今天学到的东西", color = Harmony.Ink3, fontSize = 12.sp)
            }
            Button(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Harmony.Green)
            ) {
                Text(if (expanded) "收起" else "打卡", fontSize = 13.sp)
            }
        }
        if (saved) {
            Spacer(Modifier.height(8.dp))
            Text("✓ 打卡成功，今天也在_progress加油！".replace("_progress", "努力"), color = Harmony.Green, fontSize = 13.sp)
        }
        if (expanded) {
            Spacer(Modifier.height(12.dp))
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
                maxLines = 3,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    vm.checkIn(minutesText.toIntOrNull() ?: totalMinutes, noteText)
                    minutesText = ""
                    noteText = ""
                    expanded = false
                    saved = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Harmony.Green)
            ) { Text("保存打卡") }
        }
    }
}
