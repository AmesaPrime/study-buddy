package com.example.studybuddy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.StudyTask
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

private data class Template(val icon: String, val subject: String, val title: String, val minutes: Int)
private val templates = listOf(
    Template("📐", "数学", "高数/线代刷题 + 整理错题", 120),
    Template("📖", "英语", "单词背诵 + 阅读精读", 60),
    Template("📕", "政治", "知识点梳理 + 选择题", 60),
    Template("📗", "专业课", "章节精读 + 笔记", 120)
)

@Composable
fun PlanScreen(vm: StudyViewModel) {
    val tasks by vm.allTasks.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("全部") }
    val filters = listOf("全部", "数学", "英语", "政治", "专业课", "其他")

    val shown = if (filter == "全部") tasks else tasks.filter { it.subject == filter }

    Scaffold(
        containerColor = Harmony.Bg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Harmony.Blue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) { Text("+", fontSize = 28.sp) }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                EnterAnimation {
                    Text("学习计划", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink)
                    Text("把大目标拆成每天能完成的小事", color = Harmony.Ink3, fontSize = 13.sp)
                }
            }

            item {
                EnterAnimation(delayMs = 50) {
                    SectionTitle("一键套用模板")
                }
            }

            item {
                EnterAnimation(delayMs = 80) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        templates.take(2).forEach { t ->
                            TemplateCard(t, Modifier.weight(1f)) {
                                vm.addTask(
                                    StudyTask(
                                        date = DateUtil.today(),
                                        subject = t.subject,
                                        title = t.title,
                                        estimatedMinutes = t.minutes
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                EnterAnimation(delayMs = 100) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        templates.drop(2).forEach { t ->
                            TemplateCard(t, Modifier.weight(1f)) {
                                vm.addTask(
                                    StudyTask(
                                        date = DateUtil.today(),
                                        subject = t.subject,
                                        title = t.title,
                                        estimatedMinutes = t.minutes
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                EnterAnimation(delayMs = 130) {
                    SectionTitle("全部任务 · 共 ${tasks.size} 项")
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filters.forEach { f ->
                        Pill(text = f, color = Harmony.Blue, selected = filter == f) { filter = f }
                    }
                }
            }

            if (shown.isEmpty()) {
                item {
                    HarmonyCard { EmptyState("📋", "这里还没有任务", "点右下角 + 添加，或用上方模板") }
                }
            }

            items(shown, key = { it.id }) { task ->
                HarmonyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = task.isDone,
                            onCheckedChange = { vm.toggleTask(task) },
                            colors = CheckboxDefaults.colors(checkedColor = Harmony.subjectColor(task.subject))
                        )
                        Spacer(Modifier.width(6.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                task.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (task.isDone) Harmony.Ink3 else Harmony.Ink
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "${task.date} · ${task.subject}" +
                                    if (task.estimatedMinutes > 0) " · ${task.estimatedMinutes}分钟" else "",
                                color = Harmony.Ink3, fontSize = 11.sp
                            )
                        }
                        TextButton(onClick = { vm.deleteTask(task) }) {
                            Text("删除", color = Harmony.Ink3, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddTaskDialog(
            onDismiss = { showDialog = false },
            onAdd = { date, subject, title, minutes ->
                vm.addTask(
                    StudyTask(
                        date = date,
                        subject = subject,
                        title = title,
                        estimatedMinutes = minutes
                    )
                )
                showDialog = false
            }
        )
    }
}

@Composable
private fun TemplateCard(t: Template, modifier: Modifier = Modifier, onClick: () -> Unit) {
    HarmonyCard(modifier = modifier, onClick = onClick, color = Harmony.subjectColor(t.subject).copy(alpha = 0.08f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(t.icon, fontSize = 24.sp)
            Spacer(Modifier.height(6.dp))
            Text(t.subject, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Harmony.subjectColor(t.subject))
            Text("${t.minutes}分钟", fontSize = 11.sp, color = Harmony.Ink3)
        }
    }
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Int) -> Unit
) {
    var date by remember { mutableStateOf(DateUtil.today()) }
    var subject by remember { mutableStateOf("数学") }
    var title by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加任务", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = date, onValueChange = { date = it },
                    label = { Text("日期 yyyy-MM-dd") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = subject, onValueChange = { subject = it },
                    label = { Text("科目") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = title, onValueChange = { title = it },
                    label = { Text("任务内容") }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = minutes,
                    onValueChange = { minutes = it.filter { c -> c.isDigit() } },
                    label = { Text("预计分钟数") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onAdd(date, subject.ifBlank { "综合" }, title, minutes.toIntOrNull() ?: 0)
                }
            }, shape = RoundedCornerShape(50)) { Text("添加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
