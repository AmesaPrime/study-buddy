package com.example.studybuddy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("今日复习", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("到期 ${due.size} 条 · 共 ${all.size} 条卡片", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
            }

            items(due, key = { it.id }) { item ->
                ReviewCard(item = item, onResult = { vm.review(item, it) })
            }

            if (due.isEmpty()) {
                item { Text("今天没有到期的复习 ✓", color = Color.Gray) }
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
                        dueDate = DateUtil.today()
                    )
                )
                showDialog = false
            }
        )
    }
}

@Composable
private fun ReviewCard(item: ReviewItem, onResult: (ReviewResult) -> Unit) {
    var showAnswer by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("${item.subject} · 第${item.repetitions + 1}次复习", color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(item.content, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            if (item.answer.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showAnswer = !showAnswer }) {
                    Text(if (showAnswer) "隐藏答案" else "显示答案", fontSize = 13.sp)
                }
                if (showAnswer) {
                    Text(item.answer, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onResult(ReviewResult.FORGOT) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.weight(1f)) { Text("忘了", fontSize = 12.sp) }
                Button(onClick = { onResult(ReviewResult.FUZZY) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    modifier = Modifier.weight(1f)) { Text("模糊", fontSize = 12.sp) }
                Button(onClick = { onResult(ReviewResult.KNOWN) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    modifier = Modifier.weight(1f)) { Text("记住", fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun AddReviewDialog(onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var subject by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加复习卡片") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = subject, onValueChange = { subject = it },
                    label = { Text("科目") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it },
                    label = { Text("知识点/题目") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = answer, onValueChange = { answer = it },
                    label = { Text("答案（可选）") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (content.isNotBlank()) onAdd(subject.ifBlank { "综合" }, content, answer)
            }) { Text("添加") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
