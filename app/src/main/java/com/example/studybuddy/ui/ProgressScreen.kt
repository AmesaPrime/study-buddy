package com.example.studybuddy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.studybuddy.data.StudyCategory
import com.example.studybuddy.viewmodel.StudyViewModel

/**
 * 学习进度页：每科每个学习种类一条进度条，任务完成自动 +1
 */
@Composable
fun ProgressScreen(vm: StudyViewModel) {
    val categories by vm.allCategories.collectAsState(initial = emptyList())
    val settings by vm.settings.collectAsState()
    val isSupervisor = settings.isSupervisor
    val context = LocalContext.current
    var editingCategory by remember { mutableStateOf<StudyCategory?>(null) }
    var addingSubject by remember { mutableStateOf<String?>(null) }
    var showTemplate by remember { mutableStateOf(false) }

    val totalDone = categories.sumOf { it.doneCount }
    val totalAll = categories.sumOf { it.totalCount }
    val percent = if (totalAll == 0) 0 else totalDone * 100 / totalAll

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            EnterAnimation {
                GradientCard(listOf(Harmony.Mint, Harmony.Blue)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$percent%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("整体学习进度", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "已学 $totalDone / 共 $totalAll · 随任务完成自动更新",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        val subjects = listOf("英语二", "865 经济学", "342 农学", "政治")
        subjects.forEach { subject ->
            val list = categories.filter { it.subject == subject }
            if (list.isEmpty()) return@forEach
            item(key = "sec_$subject") {
                SectionTitle(subject, "${list.size} 类") {}
            }
            items(list, key = { it.id }) { category ->
                EnterAnimation {
                    ProgressRow(
                        name = category.name,
                        percent = if (category.totalCount == 0) 0
                        else category.doneCount * 100 / category.totalCount,
                        detail = "已学 ${category.doneCount} / ${category.totalCount} ${category.unit}" +
                            (if (category.note.isNotBlank()) " · ${category.note}" else ""),
                        accent = Harmony.subjectColor(category.subject),
                        onEdit = { editingCategory = category }
                    )
                }
            }
            item(key = "add_$subject") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.7f))
                        .clickable { addingSubject = subject }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("＋ 添加学习种类", fontSize = 12.sp, color = Harmony.Ink2, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isSupervisor) {
            item {
                SectionTitle("模板导入", "仅监督人可用") {}
            }
            item {
                HarmonyCard(onClick = { showTemplate = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Brush.linearGradient(listOf(Harmony.PurpleLight, Harmony.Purple))),
                            contentAlignment = Alignment.Center
                        ) { Text("▦", color = Color.White, fontSize = 13.sp) }
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text("从模板导入学习计划", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "科目 + 学习种类 + 每月目标 · 支持自定义 JSON/CSV",
                                fontSize = 10.sp,
                                color = Harmony.Ink2
                            )
                        }
                        Text("›", fontSize = 16.sp, color = Harmony.Ink2)
                    }
                }
            }
        }

        item {
            Text(
                "此处进度由今日任务完成情况驱动 · 也可手动改目标数",
                fontSize = 11.sp,
                color = Harmony.Ink2,
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
    editingCategory?.let { category ->
        editCategoryDialog(context, vm, category) { editingCategory = null }
    }
    addingSubject?.let { subject ->
        addCategoryDialog(context, vm, subject) { addingSubject = null }
    }
    if (showTemplate) {
        templateDialog(context, vm) { showTemplate = false }
    }
}

@Composable
private fun editCategoryDialog(context: android.content.Context, vm: StudyViewModel, category: StudyCategory, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf(category.name) }
    var total by remember { mutableStateOf(category.totalCount.toString()) }
    var done by remember { mutableStateOf(category.doneCount.toString()) }
    var note by remember { mutableStateOf(category.note) }
    if (!show) return

    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("调整学习种类", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = total,
                        onValueChange = { total = it.filter { c -> c.isDigit() } },
                        label = { Text("目标数量") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = done,
                        onValueChange = { done = it.filter { c -> c.isDigit() } },
                        label = { Text("已学数量") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            vm.deleteCategory(category)
                            onClose()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50)
                    ) { Text("删除", color = Harmony.Red) }
                    Button(
                        onClick = {
                            vm.saveCategory(
                                category.copy(
                                    name = name.ifBlank { category.name },
                                    totalCount = total.toIntOrNull()?.coerceAtLeast(1) ?: category.totalCount,
                                    doneCount = done.toIntOrNull()?.coerceAtLeast(0) ?: category.doneCount,
                                    note = note
                                )
                            )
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

@Composable
private fun addCategoryDialog(context: android.content.Context, vm: StudyViewModel, subject: String, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("100") }
    var unit by remember { mutableStateOf("项") }
    if (!show) return

    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("为「$subject」添加学习种类", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = total,
                        onValueChange = { total = it.filter { c -> c.isDigit() } },
                        label = { Text("目标数量") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("单位") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        vm.saveCategory(
                            StudyCategory(
                                id = "c_" + System.currentTimeMillis(),
                                subject = subject,
                                name = name.ifBlank { "新建学习种类" },
                                doneCount = 0,
                                totalCount = total.toIntOrNull()?.coerceAtLeast(1) ?: 100,
                                unit = unit.ifBlank { "项" },
                                note = "自定义",
                                sortOrder = 99
                            )
                        )
                        onClose()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue)
                ) { Text("添加") }
            }
        }
    }
}

@Composable
private fun templateDialog(context: android.content.Context, vm: StudyViewModel, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    if (!show) return
    val options = listOf(
        Triple("⭐ 学习计划 · 全年完整模板", "4 科 + 17 个学习种类 + 5 个月航道 + 周计划", "all"),
        Triple("英语二 · 全套（8 类）", "单词 / 阅读视频 / 真题 / 长难句 / 作文 / 翻译 / 新题型 / 模考", "en"),
        Triple("865 经济学 · 全套（5 类）", "微观 3 类 + 宏观 2 类，对应高鸿业教材章节", "eco"),
        Triple("342 农学 · 全套（3 类）", "农村社会学 / 发展经济学 / 农业经济学", "agr"),
        Triple("政治 · 全套（1 类起步）", "马原强化课 + 1000 题 · 7 月启动，前期不排", "po")
    )
    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("模板导入 · 学习计划", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "导入后按「科目 → 学习种类 → 每月目标」生成，并同步到今日任务与学习进度。",
                    fontSize = 11.sp,
                    color = Harmony.Ink2
                )
                Spacer(Modifier.height(10.dp))
                options.forEach { option ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Harmony.Card)
                            .clickable {
                                vm.importTemplate(option.third) { msg ->
                                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                                onClose()
                            }
                            .padding(11.dp)
                    ) {
                        Column {
                            Text(option.first, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(3.dp))
                            Text(option.second, fontSize = 10.sp, color = Harmony.Ink2)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { onClose() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50)
                ) { Text("取消") }
            }
        }
    }
}
