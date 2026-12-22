package com.example.studybuddy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.ExamSetting
import com.example.studybuddy.viewmodel.StudyViewModel

@Composable
fun MeScreen(vm: StudyViewModel) {
    val setting by vm.setting.collectAsState(initial = null)
    val checkIns by vm.allCheckIns.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }

    val totalMinutes = checkIns.sumOf { it.totalMinutes }
    val checkInDays = checkIns.map { it.date }.distinct().size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("我的备考", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    setting?.targetSchool?.takeIf { it.isNotBlank() }?.let {
                        Text("目标院校：$it", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                    Text("考试日期：${setting?.examDate?.takeIf { it.isNotBlank() } ?: "未设置"}", fontSize = 14.sp, color = Color.Gray)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { showDialog = true }) { Text("编辑备考信息") }
                }
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("累计学习", "${totalMinutes}分钟", Modifier.weight(1f))
                StatCard("打卡天数", "${checkInDays}天", Modifier.weight(1f))
            }
        }

        item { Text("打卡记录", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        items(checkIns.take(20)) { c ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("${c.date}  学习${c.totalMinutes}分钟", fontSize = 14.sp)
                }
            }
        }
    }

    if (showDialog) {
        SettingDialog(
            current = setting ?: ExamSetting(),
            onDismiss = { showDialog = false },
            onSave = { s -> vm.saveSetting(s); showDialog = false }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = Color.Gray, fontSize = 13.sp)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun SettingDialog(
    current: ExamSetting,
    onDismiss: () -> Unit,
    onSave: (ExamSetting) -> Unit
) {
    var school by remember { mutableStateOf(current.targetSchool) }
    var date by remember { mutableStateOf(current.examDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("备考信息") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = school, onValueChange = { school = it },
                    label = { Text("目标院校专业") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = date, onValueChange = { date = it },
                    label = { Text("考试日期 yyyy-MM-dd") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(current.copy(targetSchool = school, examDate = date)) }) {
                Text("保存")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
