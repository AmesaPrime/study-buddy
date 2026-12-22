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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.StudyTask
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

@Composable
fun TodayScreen(vm: StudyViewModel) {
    val tasks by vm.todayTasks.collectAsState(initial = emptyList())
    val checkIns by vm.todayCheckIns.collectAsState(initial = emptyList())
    val setting by vm.setting.collectAsState(initial = null)
    val dueReviews by vm.dueReviews.collectAsState(initial = emptyList())

    val daysLeft = setting?.let { DateUtil.daysUntil(it.examDate) }
    val doneCount = tasks.count { it.isDone }
    val totalMinutes = checkIns.sumOf { it.totalMinutes }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 顶部卡片
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    setting?.targetSchool?.takeIf { it.isNotBlank() }?.let {
                        Text(it, color = Color.White, fontSize = 14.sp)
                    }
                    Text(
                        if (daysLeft == null) "设置考试日期开始倒计时" else "距离考研还有 $daysLeft 天",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "今日任务 $doneCount/${tasks.size} 完成  ·  已学 ${totalMinutes} 分钟  ·  待复习 ${dueReviews.size} 条",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // 任务标题
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("今日任务", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("共 ${tasks.size} 项", color = Color.Gray, fontSize = 13.sp)
            }
        }

        if (tasks.isEmpty()) {
            item {
                Text("还没有任务，去「计划」页添加吧", color = Color.Gray, fontSize = 14.sp)
            }
        }

        items(tasks, key = { it.id }) { task ->
            TaskRow(task = task, onToggle = { vm.toggleTask(task) }, onDelete = { vm.deleteTask(task) })
        }

        // 打卡按钮
        item {
            CheckInButton(vm)
        }
    }
}

@Composable
private fun TaskRow(task: StudyTask, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.isDone, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    fontSize = 15.sp,
                    textDecoration = if (task.isDone) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                    color = if (task.isDone) Color.Gray else MaterialTheme.colorScheme.onSurface
                )
                Text("${task.subject}${if (task.estimatedMinutes > 0) " · ${task.estimatedMinutes}分钟" else ""}",
                    color = Color.Gray, fontSize = 12.sp)
            }
            TextButton(onClick = onDelete) { Text("删除", color = Color.Gray, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun CheckInButton(vm: StudyViewModel) {
    var minutesText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            if (saved) {
                Text("已打卡 ✓ 今天也要加油", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (expanded) "收起" else "记录今日学习")
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter { c -> c.isDigit() } },
                    label = { Text("今天学了多久（分钟）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("今日小结（可选）") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val m = minutesText.toIntOrNull() ?: 0
                        vm.checkIn(m, noteText)
                        minutesText = ""
                        noteText = ""
                        expanded = false
                        saved = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("保存打卡") }
            }
        }
    }
}
