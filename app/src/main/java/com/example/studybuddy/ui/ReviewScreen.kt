package com.example.studybuddy.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.ReviewItem
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.ReviewResult
import com.example.studybuddy.viewmodel.StudyViewModel

@Composable
fun ReviewScreen(vm: StudyViewModel) {
    val due by vm.dueReviews.collectAsState(initial = emptyList())
    val all by vm.allReviews.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }

    val avgMastery = if (all.isEmpty()) 0 else all.sumOf { it.mastery } / all.size

    Scaffold(
        containerColor = Harmony.Bg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Harmony.Blue,
                contentColor = androidx.compose.ui.graphics.Color.White,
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
                    Text("复习", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink)
                    Text("科学间隔重复，记得更牢", color = Harmony.Ink3, fontSize = 13.sp)
                }
            }

            item {
                EnterAnimation(delayMs = 50) {
                    GradientCard(listOf(Harmony.Purple, Harmony.BlueLight)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("今日待复习", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                Text("${due.size}", color = androidx.compose.ui.graphics.Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                                Text("条卡片", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                ProgressRing(progress = avgMastery / 100f, size = 88,
                                    color = androidx.compose.ui.graphics.Color.White,
                                    trackColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.28f), strokeWidth = 8) {
                                    Text("$avgMastery%", color = androidx.compose.ui.graphics.Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("平均掌握度", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item {
                EnterAnimation(delayMs = 90) {
                    SectionTitle("待复习卡片", "共 ${all.size} 条")
                }
            }

            if (due.isEmpty()) {
                item {
                    HarmonyCard { EmptyState("🎯", "今天都复习完啦", "明天再来看看，或点 + 添加新卡片") }
                }
            }

            items(due, key = { it.id }) { item ->
                EnterAnimation(delayMs = 110) {
                    ReviewCard(item = item, onResult = { vm.review(item, it) }, onDelete = { vm.deleteReview(item) })
                }
            }
        }
    }

    if (showDialog) {
        AddReviewDialog(
            onDismiss = { showDialog = false },
            onAdd = { subject, content, answer ->
                vm.addReview(
                    ReviewItem(
                        subject = subject,
                        content = content,
                        answer = answer,
                        dueDate = DateUtil.today(),
                        mastery = 0
                    )
                )
                showDialog = false
            }
        )
    }
}

@Composable
private fun ReviewCard(
    item: ReviewItem,
    onResult: (ReviewResult) -> Unit,
    onDelete: () -> Unit
) {
    var showAnswer by remember { mutableStateOf(false) }
    val accent = Harmony.subjectColor(item.subject)

    HarmonyCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill(text = item.subject, color = accent)
            Spacer(Modifier.weight(1f))
            Text("第${item.repetitions + 1}次 · 间隔${item.intervalDays}天",
                color = Harmony.Ink3, fontSize = 11.sp)
            TextButton(onClick = onDelete) { Text("删", color = Harmony.Ink3, fontSize = 11.sp) }
        }
        Spacer(Modifier.height(12.dp))
        Text(item.content, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Harmony.Ink)

        // 掌握度条
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { item.mastery / 100f },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
            color = accent, trackColor = accent.copy(alpha = 0.12f)
        )
        Spacer(Modifier.height(4.dp))
        Text("掌握度 ${item.mastery}%", color = Harmony.Ink3, fontSize = 11.sp)

        if (item.answer.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { showAnswer = !showAnswer }) {
                Text(if (showAnswer) "隐藏答案" else "显示答案", fontSize = 13.sp, color = accent)
            }
            AnimatedVisibility(
                visible = showAnswer,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Text(item.answer, color = accent, fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.08f)).padding(10.dp))
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onResult(ReviewResult.FORGOT) },
                colors = ButtonDefaults.buttonColors(containerColor = Harmony.Red),
                shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("忘了", fontSize = 12.sp) }
            Button(onClick = { onResult(ReviewResult.FUZZY) },
                colors = ButtonDefaults.buttonColors(containerColor = Harmony.Orange),
                shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("模糊", fontSize = 12.sp) }
            Button(onClick = { onResult(ReviewResult.KNOWN) },
                colors = ButtonDefaults.buttonColors(containerColor = Harmony.Green),
                shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) { Text("记住", fontSize = 12.sp) }
        }
    }
}

@Composable
private fun AddReviewDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var subject by remember { mutableStateOf("政治") }
    var content by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加复习卡片", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = subject, onValueChange = { subject = it },
                    label = { Text("科目") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = content, onValueChange = { content = it },
                    label = { Text("知识点 / 题目") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = answer, onValueChange = { answer = it },
                    label = { Text("答案（可选）") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            Button(onClick = {
                if (content.isNotBlank()) onAdd(subject.ifBlank { "综合" }, content, answer)
            }, shape = RoundedCornerShape(50)) { Text("添加") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
        shape = RoundedCornerShape(24.dp)
    )
}
