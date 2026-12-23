package com.example.studybuddy.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.Milestone
import com.example.studybuddy.data.Reward
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

/**
 * 成就 · 积分页：里程碑 + 积分兑换 + 设置
 */
@Composable
fun MeScreen(vm: StudyViewModel) {
    val milestones by vm.allMilestones.collectAsState(initial = emptyList())
    val rewards by vm.allRewards.collectAsState(initial = emptyList())
    val settings by vm.settings.collectAsState()
    val checkIns by vm.allCheckIns.collectAsState(initial = emptyList())
    val context = LocalContext.current
    val isSupervisor = settings.isSupervisor
    val streak = DateUtil.streak(checkIns.map { it.date }.toSet())
    var editingMilestone by remember { mutableStateOf<Milestone?>(null) }
    var editingReward by remember { mutableStateOf<Reward?>(null) }
    var addingMilestone by remember { mutableStateOf(false) }
    var addingReward by remember { mutableStateOf(false) }
    var showSupKeyDialog by remember { mutableStateOf(false) }
    var supKeyInput by remember { mutableStateOf("") }
    var supKeyErr by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            EnterAnimation {
                GradientCard(listOf(Harmony.Gold, Harmony.Pink, Harmony.Purple)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) { Text("🎀", fontSize = 20.sp) }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${settings.targetSchool.ifBlank { "中南林科大" }} · 考研加油",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "连续打卡 $streak 天 · 加油鸭",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp
                            )
                        }
                        if (isSupervisor) {
                            Text(
                                "👑 高权限",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.28f))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        settings.points.toString(),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "完成任务 +10 · 复习 +15 · 全天达标 +30 · 完美一周 +100",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 10.sp
                    )
                }
            }
        }

        item {
            SectionTitle(
                "成长里程碑",
                "${milestones.count { it.current >= it.target }} / ${milestones.size} 解锁" + if (isSupervisor) " · 点 ✎ 改" else ""
            ) {}
        }

        items(milestones.chunked(3), key = { it.first().id }) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { m ->
                    MilestoneCard(
                        milestone = m,
                        isSupervisor = isSupervisor,
                        modifier = Modifier.weight(1f),
                        onEdit = { editingMilestone = m }
                    )
                }
                repeat(3 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        if (isSupervisor) {
            item {
                Button(
                    onClick = { addingMilestone = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue)
                ) { Text("＋ 新增里程碑") }
            }
        }

        item {
            SectionTitle(
                "积分兑换",
                "当前 ${settings.points} 分" + if (isSupervisor) " · 点 ✎ 改奖品" else ""
            ) {}
        }

        items(rewards, key = { it.id }) { r ->
            RewardRow(
                reward = r,
                isSupervisor = isSupervisor,
                points = settings.points,
                onRedeem = {
                    vm.redeem(r) { msg ->
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                onEdit = { editingReward = r }
            )
        }

        if (isSupervisor) {
            item {
                Button(
                    onClick = { addingReward = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue)
                ) { Text("＋ 新增兑换奖品") }
            }
        }

        item {
            Text(
                if (isSupervisor) "奖品、分值、图标都由你定 · 学习者端只显示兑换按钮"
                else "奖品和分值由他设定 · 兑换后记得找他兑现😊",
                fontSize = 11.sp,
                color = Harmony.Ink2,
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                textAlign = TextAlign.Center
            )
        }

        item { SectionTitle("设置") {} }

        item {
            HarmonyCard {
                SettingRow("🔔", "学习提醒", "8:00 计划 · 复习到期 · 久坐提醒", true)
                SettingRow("🔒", "学习模式（锁机替代）", "切到娱乐 App 自动暂停计时", true)
                SettingRow("👀", "监督人查看权限", "允许监督人看状态 / 截图 / 时长", settings.isSupervisor)
                SettingRow(
                    "👑",
                    "切换到监督者身份",
                    "多出「总览」页，可改计划/里程碑/奖品",
                    settings.isSupervisor,
                    onToggle = {
                        if (settings.isSupervisor) {
                            vm.setSupervisor(false)
                        } else {
                            supKeyInput = ""
                            supKeyErr = false
                            showSupKeyDialog = true
                        }
                    }
                )
            }
        }

        item {
            HarmonyCard {
                Text("排程参数", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("每日负荷增长", fontSize = 12.sp, color = Harmony.Ink2, modifier = Modifier.weight(1f))
                    Text("+${settings.loadGrowth}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Harmony.Purple)
                }
                Slider(
                    value = settings.loadGrowth.toFloat(),
                    onValueChange = { v -> vm.saveSetting(settings.copy(loadGrowth = v.toInt())) },
                    valueRange = 0f..20f,
                    steps = 19
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("目标任务条数", fontSize = 12.sp, color = Harmony.Ink2, modifier = Modifier.weight(1f))
                    Text("${settings.targetTaskCount}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Harmony.Purple)
                }
                Slider(
                    value = settings.targetTaskCount.toFloat(),
                    onValueChange = { v -> vm.saveSetting(settings.copy(targetTaskCount = v.toInt())) },
                    valueRange = 3f..12f,
                    steps = 8
                )
                Text(
                    "这两个值会直接影响 AI 给出的每日任务条数与目标时长",
                    fontSize = 10.sp,
                    color = Harmony.Ink2
                )
            }
        }
    }
    editingMilestone?.let { m ->
        editMilestoneDialog(context, vm, m) { editingMilestone = null }
    }
    editingReward?.let { r ->
        editRewardDialog(context, vm, r) { editingReward = null }
    }
    if (addingMilestone) {
        addMilestoneDialog(context, vm) { addingMilestone = false }
    }
    if (addingReward) {
        addRewardDialog(context, vm) { addingReward = false }
    }
    if (showSupKeyDialog) {
        AlertDialog(
            onDismissRequest = { showSupKeyDialog = false },
            title = { Text("🔐 监督者身份验证", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("请输入 5 位监督者密钥，验证通过才能进入监督者界面。", fontSize = 12.sp, color = Harmony.Ink2)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = supKeyInput,
                        onValueChange = { supKeyInput = it; supKeyErr = false },
                        label = { Text("监督者密钥", fontSize = 11.sp) },
                        singleLine = true,
                        isError = supKeyErr,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (supKeyErr) {
                        Spacer(Modifier.height(4.dp))
                        Text("密钥不正确，请重新输入", fontSize = 11.sp, color = Harmony.Pink)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (supKeyInput.trim() == "12345") {
                        vm.setSupervisor(true)
                        showSupKeyDialog = false
                        android.widget.Toast.makeText(context, "监督者身份验证通过", android.widget.Toast.LENGTH_SHORT).show()
                    } else {
                        supKeyErr = true
                    }
                }) { Text("解锁", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSupKeyDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun MilestoneCard(
    milestone: Milestone,
    isSupervisor: Boolean,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit
) {
    val percent = if (milestone.target == 0) 0 else milestone.current * 100 / milestone.target
    val unlocked = milestone.current >= milestone.target
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Harmony.Card)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            IconBadge(milestone.icon, parseColor(milestone.color), size = 30)
            if (!unlocked) {
                Text(
                    "🔒",
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
            if (isSupervisor) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.9f))
                        .clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) { Text("✎", fontSize = 9.sp, color = Harmony.Ink2) }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            milestone.name,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (unlocked) Harmony.Ink else Harmony.Ink2,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(2.dp))
        Text(
            "${milestone.current}/${milestone.target}" + if (unlocked) " ✓" else "",
            fontSize = 9.sp,
            color = Harmony.Ink2
        )
        Spacer(Modifier.height(5.dp))
        SoftProgressBar(percent / 100f, Harmony.Gold, height = 4)
    }
}

@Composable
private fun RewardRow(
    reward: Reward,
    isSupervisor: Boolean,
    points: Int,
    onRedeem: () -> Unit,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Harmony.Card)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(reward.icon, parseColor(reward.color), size = 36)
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(reward.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(reward.description, fontSize = 10.sp, color = Harmony.Ink2, maxLines = 2)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${reward.cost} 分", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Harmony.Gold)
            Spacer(Modifier.height(4.dp))
            if (isSupervisor) {
                Button(
                    onClick = onEdit,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Harmony.Purple),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp)
                ) { Text("✎ 改", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            } else {
                Button(
                    onClick = onRedeem,
                    enabled = !reward.isRedeemed && points >= reward.cost,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Harmony.Gold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(28.dp)
                ) { Text(if (reward.isRedeemed) "已兑换" else "兑换", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun SettingRow(
    icon: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (() -> Unit)? = null
) {
    var local by remember(checked) { mutableStateOf(checked) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(50))
                .background(Harmony.BluePale),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 12.sp) }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 10.sp, color = Harmony.Ink2)
        }
        Switch(
            checked = local,
            onCheckedChange = {
                local = it
                onToggle?.invoke()
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Harmony.Mint
            )
        )
    }
}

/* ---------------- 编辑弹窗 ---------------- */

private val iconChoices = listOf(
    "📖", "🔥", "⏱", "✅", "🔁", "📚", "🎯", "📝", "🌅", "⚡", "🧠", "🎓",
    "🎀", "🦋", "✨", "🧸", "📔", "🏅", "🌟", "💎", "🍰", "🎁", "👑", "🌈"
)

@Composable
private fun editMilestoneDialog(context: android.content.Context, vm: StudyViewModel, milestone: Milestone, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf(milestone.name) }
    var target by remember { mutableStateOf(milestone.target.toString()) }
    var current by remember { mutableStateOf(milestone.current.toString()) }
    var icon by remember { mutableStateOf(milestone.icon) }
    if (!show) return

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
            }
            icon = "img:" + uri.toString()
        }
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("编辑里程碑", fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
                        value = target,
                        onValueChange = { target = it.filter { c -> c.isDigit() } },
                        label = { Text("目标值") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = current,
                        onValueChange = { current = it.filter { c -> c.isDigit() } },
                        label = { Text("当前值") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("图标（可上传图片）", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(icon, Harmony.PinkPale, size = 40)
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { picker.launch(arrayOf("image/*")) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Harmony.Purple),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) { Text("从相册上传", fontSize = 11.sp) }
                }
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(iconChoices) { choice ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (icon == choice) Harmony.BluePale else Harmony.Card)
                                .clickable { icon = choice },
                            contentAlignment = Alignment.Center
                        ) { Text(choice, fontSize = 16.sp) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            vm.deleteMilestone(milestone)
                            onClose()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50)
                    ) { Text("删除", color = Harmony.Red) }
                    Button(
                        onClick = {
                            vm.saveMilestone(
                                milestone.copy(
                                    name = name.ifBlank { milestone.name },
                                    target = target.toIntOrNull()?.coerceAtLeast(1) ?: milestone.target,
                                    current = current.toIntOrNull()?.coerceAtLeast(0) ?: milestone.current,
                                    icon = icon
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
private fun addMilestoneDialog(context: android.content.Context, vm: StudyViewModel, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("10") }
    var icon by remember { mutableStateOf("🌟") }
    if (!show) return

    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("新增里程碑", fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it.filter { c -> c.isDigit() } },
                    label = { Text("目标值") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(iconChoices) { choice ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (icon == choice) Harmony.BluePale else Harmony.Card)
                                .clickable { icon = choice },
                            contentAlignment = Alignment.Center
                        ) { Text(choice, fontSize = 16.sp) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        vm.saveMilestone(
                            Milestone(
                                id = "ms_" + System.currentTimeMillis(),
                                name = name.ifBlank { "新里程碑" },
                                current = 0,
                                target = target.toIntOrNull()?.coerceAtLeast(1) ?: 10,
                                icon = icon,
                                color = "#FFB0D1",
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
private fun editRewardDialog(context: android.content.Context, vm: StudyViewModel, reward: Reward, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf(reward.name) }
    var description by remember { mutableStateOf(reward.description) }
    var cost by remember { mutableStateOf(reward.cost.toString()) }
    var icon by remember { mutableStateOf(reward.icon) }
    if (!show) return

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
            }
            icon = "img:" + uri.toString()
        }
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("编辑兑换奖品", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("奖品名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("说明") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it.filter { c -> c.isDigit() } },
                    label = { Text("所需积分") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text("图标（可上传图片）", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(icon, Harmony.PinkPale, size = 40)
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = { picker.launch(arrayOf("image/*")) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Harmony.Purple),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) { Text("从相册上传", fontSize = 11.sp) }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            vm.deleteReward(reward)
                            onClose()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50)
                    ) { Text("下架", color = Harmony.Red) }
                    Button(
                        onClick = {
                            vm.saveReward(
                                reward.copy(
                                    name = name.ifBlank { reward.name },
                                    description = description,
                                    cost = cost.toIntOrNull()?.coerceAtLeast(1) ?: reward.cost,
                                    icon = icon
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
private fun addRewardDialog(context: android.content.Context, vm: StudyViewModel, onClose: () -> Unit) {
    var show by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("100") }
    var icon by remember { mutableStateOf("🎁") }
    if (!show) return

    androidx.compose.ui.window.Dialog(onDismissRequest = { onClose() }) {
        Surface(shape = RoundedCornerShape(20.dp), color = Harmony.Bg, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("新增兑换奖品", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("奖品名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("说明") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it.filter { c -> c.isDigit() } },
                    label = { Text("所需积分") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(iconChoices) { choice ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (icon == choice) Harmony.BluePale else Harmony.Card)
                                .clickable { icon = choice },
                            contentAlignment = Alignment.Center
                        ) { Text(choice, fontSize = 16.sp) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        vm.saveReward(
                            Reward(
                                id = "r_" + System.currentTimeMillis(),
                                name = name.ifBlank { "新奖品" },
                                description = description,
                                cost = cost.toIntOrNull()?.coerceAtLeast(1) ?: 100,
                                icon = icon,
                                color = "#FFE0EE",
                                isRedeemed = false,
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

/** 解析 #RRGGBB 颜色 */
fun parseColor(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    Harmony.PinkPale
}
