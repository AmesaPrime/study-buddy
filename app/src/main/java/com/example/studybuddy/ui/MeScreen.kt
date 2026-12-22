package com.example.studybuddy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.ExamSetting
import com.example.studybuddy.data.StudyContract
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

private data class Badge(val icon: String, val name: String, val desc: String, val unlocked: Boolean, val color: androidx.compose.ui.graphics.Color)

@Composable
fun MeScreen(vm: StudyViewModel) {
    val setting by vm.setting.collectAsState(initial = null)
    val checkIns by vm.allCheckIns.collectAsState(initial = emptyList())
    val sessions by vm.allSessions.collectAsState(initial = emptyList())
    val reviews by vm.allReviews.collectAsState(initial = emptyList())
    val contract by vm.activeContract.collectAsState(initial = null)
    var showSettingDialog by remember { mutableStateOf(false) }
    var showContractDialog by remember { mutableStateOf(false) }

    val totalMinutes = checkIns.sumOf { it.totalMinutes } + sessions.sumOf { it.minutes }
    val checkInDays = checkIns.map { it.date }.distinct().size
    val streak = DateUtil.streak(checkIns.map { it.date }.toSet())
    val minutesByDate = remember(checkIns, sessions) {
        (checkIns.map { it.date to it.totalMinutes } + sessions.map { it.date to it.minutes })
            .groupBy({ it.first }, { it.second })
            .mapValues { it.value.sum() }
    }

    val badges = listOf(
        Badge("🌱", "启程", "完成第一次打卡", checkIns.isNotEmpty(), Harmony.Green),
        Badge("🔥", "坚持一周", "连续打卡7天", streak >= 7, Harmony.Orange),
        Badge("🍅", "番茄新手", "完成第一个番茄", sessions.isNotEmpty(), Harmony.Red),
        Badge("💪", "专注达人", "累计10个番茄", sessions.size >= 10, Harmony.Blue),
        Badge("🧠", "记忆大师", "复习卡片20次", reviews.sumOf { it.repetitions } >= 20, Harmony.Purple),
        Badge("⏰", "百分钟", "单日学习100分钟", minutesByDate.values.any { it >= 100 }, Harmony.Pink)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EnterAnimation {
                Text("我的", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink)
            }
        }

        item {
            EnterAnimation(delayMs = 40) {
                GradientCard(listOf(Harmony.Purple, Harmony.Blue)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(56.dp).clip(RoundedCornerShape(50))
                                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) { Text("📚", fontSize = 28.sp) }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                setting?.targetSchool?.takeIf { it.isNotBlank() } ?: "设置你的目标",
                                color = androidx.compose.ui.graphics.Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                setting?.examDate?.takeIf { it.isNotBlank() }?.let { "考试日 $it" } ?: "点击编辑备考信息",
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f), fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { showSettingDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(50)
                        ) { Text("编辑", fontSize = 12.sp) }
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 70) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox("累计学习", "${totalMinutes}分", Harmony.Blue, Modifier.weight(1f))
                    StatBox("打卡天数", "${checkInDays}天", Harmony.Green, Modifier.weight(1f))
                    StatBox("连续打卡", "${streak}天", Harmony.Orange, Modifier.weight(1f))
                }
            }
        }

        item {
            EnterAnimation(delayMs = 100) {
                HarmonyCard {
                    SectionTitle("打卡热力图")
                    Text("最近 5 周的学习记录，颜色越深学得越多", color = Harmony.Ink3, fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    Heatmap(minutesByDate)
                }
            }
        }

        item {
            EnterAnimation(delayMs = 130) {
                HarmonyCard(color = Harmony.OrangePale) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🤝", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("学习契约", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("给自己一个承诺，坚持就有回报", color = Harmony.Ink3, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { showContractDialog = true },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Harmony.Orange)
                        ) { Text(if (contract == null) "立契约" else "查看", fontSize = 12.sp) }
                    }
                    if (contract != null) {
                        Spacer(Modifier.height(12.dp))
                        Text("「${contract!!.title}」", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Harmony.Orange)
                        if (contract!!.promise.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(contract!!.promise, fontSize = 13.sp, color = Harmony.Ink2)
                        }
                        if (contract!!.reward.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("🎁 达成奖励：${contract!!.reward}", fontSize = 12.sp, color = Harmony.Ink3)
                        }
                        val passed = DateUtil.daysUntil(DateUtil.addDays(contract!!.startDate, contract!!.targetDays))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (passed != null && passed < 0) "契约已到期，去完成它吧" else "还剩 ${(-(passed ?: 0)) + contract!!.targetDays} 天",
                            fontSize = 12.sp, color = Harmony.Ink3
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { vm.finishContract(contract!!) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Harmony.Green)
                        ) { Text("我做到了，完成契约", fontSize = 12.sp) }
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 160) {
                SectionTitle("成就徽章", "${badges.count { it.unlocked }}/${badges.size}")
            }
        }

        item {
            EnterAnimation(delayMs = 180) {
                HarmonyCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        badges.take(3).forEach { BadgeItem(it, Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        badges.drop(3).forEach { BadgeItem(it, Modifier.weight(1f)) }
                    }
                }
            }
        }

        item {
            HarmonyCard(color = Harmony.Ink3.copy(alpha = 0.08f)) {
                Text("💡 本版本数据保存在手机本地，不联网、不上传。卸载 App 会丢失数据，请注意。",
                    fontSize = 12.sp, color = Harmony.Ink2)
            }
        }
    }

    if (showSettingDialog) {
        SettingDialog(
            current = setting ?: ExamSetting(),
            onDismiss = { showSettingDialog = false },
            onSave = { s -> vm.saveSetting(s); showSettingDialog = false }
        )
    }
    if (showContractDialog) {
        ContractDialog(
            onDismiss = { showContractDialog = false },
            onSave = { title, promise, reward, days ->
                vm.saveContract(
                    StudyContract(
                        title = title, promise = promise, reward = reward,
                        startDate = DateUtil.today(), targetDays = days
                    )
                )
                showContractDialog = false
            }
        )
    }
}

@Composable
private fun BadgeItem(b: Badge, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(52.dp).clip(RoundedCornerShape(50))
                .background(if (b.unlocked) b.color.copy(alpha = 0.15f) else Harmony.Line),
            contentAlignment = Alignment.Center
        ) {
            Text(if (b.unlocked) b.icon else "🔒", fontSize = 24.sp,
                color = if (b.unlocked) b.color else Harmony.Ink3)
        }
        Spacer(Modifier.height(6.dp))
        Text(b.name, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            color = if (b.unlocked) Harmony.Ink else Harmony.Ink3)
        Text(b.desc, fontSize = 10.sp, color = Harmony.Ink3)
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
    var goal by remember { mutableStateOf(if (current.dailyGoalMinutes > 0) current.dailyGoalMinutes.toString() else "180") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("备考信息", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = school, onValueChange = { school = it },
                    label = { Text("目标院校专业") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = date, onValueChange = { date = it },
                    label = { Text("考试日期 yyyy-MM-dd") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = goal, onValueChange = { goal = it.filter { c -> c.isDigit() } },
                    label = { Text("每日目标（分钟）") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(current.copy(
                    targetSchool = school,
                    examDate = date,
                    dailyGoalMinutes = goal.toIntOrNull() ?: 180
                ))
            }, shape = RoundedCornerShape(50)) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun ContractDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var promise by remember { mutableStateOf("") }
    var reward by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("7") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("立一个学习契约", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it },
                    label = { Text("契约名称") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = promise, onValueChange = { promise = it },
                    label = { Text("我的承诺") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = reward, onValueChange = { reward = it },
                    label = { Text("达成奖励") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = days, onValueChange = { days = it.filter { c -> c.isDigit() } },
                    label = { Text("坚持天数") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(title, promise, reward, days.toIntOrNull()?.coerceAtLeast(1) ?: 7)
                }
            }, shape = RoundedCornerShape(50)) { Text("签订") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
        shape = RoundedCornerShape(24.dp)
    )
}
