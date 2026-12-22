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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.PlanGoal
import com.example.studybuddy.data.PlanStage
import com.example.studybuddy.data.StudyCategory
import com.example.studybuddy.data.StudyTask
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel

private enum class PlanLevel { MONTH, WEEK, DAY }

/**
 * 计划页：月（航道）→ 周（日的总结）→ 日（今日同源，可切日期）
 */
@Composable
fun PlanScreen(vm: StudyViewModel, onGoFocus: () -> Unit = {}) {
    val plans by vm.allPlans.collectAsState(initial = emptyList())
    val goals by vm.allGoals.collectAsState(initial = emptyList())
    val categories by vm.allCategories.collectAsState(initial = emptyList())
    val allTasks by vm.allTasks.collectAsState(initial = emptyList())
    val advice = vm.advice
    val context = LocalContext.current
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }

    var level by remember { mutableStateOf(PlanLevel.MONTH) }
    var monthId by remember { mutableStateOf("m1") }
    var weekId by remember { mutableStateOf("w_${DateUtil.mondayOf(DateUtil.today())}") }
    var date by remember { mutableStateOf(DateUtil.today()) }

    val months = plans.filter { it.type == "month" }.sortedBy { it.sortOrder }
    val weeks = plans.filter { it.type == "week" }.sortedBy { it.sortOrder }
    val month = months.firstOrNull { it.id == monthId } ?: months.firstOrNull()
    val week = weeks.firstOrNull { it.id == weekId }
        ?: weeks.firstOrNull { it.id == "w_${DateUtil.mondayOf(DateUtil.today())}" }

    val catMap = categories.associateBy { it.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            EnterAnimation {
                GradientCard(listOf(Harmony.BlueLight, Harmony.Blue, Harmony.Purple)) {
                    Text("学习规划", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "2027 考研 · 中南林科大 · 月→周→日 逐层下钻",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            CrumbRow(
                items = listOf(
                    "2027 考研" to (level == PlanLevel.MONTH),
                    (month?.title ?: "月份") to (level == PlanLevel.WEEK),
                    (week?.title ?: "周") to (level == PlanLevel.DAY)
                )
            ) { index ->
                when (index) {
                    0 -> level = PlanLevel.MONTH
                    1 -> level = PlanLevel.WEEK
                    else -> level = PlanLevel.DAY
                }
            }
        }

        // ---------------- 月：航道 ----------------
        if (level == PlanLevel.MONTH) {
            item { SectionTitle("航道 · 各阶段方向", "点月份看周计划") {} }
            items(months, key = { it.id }) { m ->
                EnterAnimation {
                    MonthCard(
                        month = m,
                        goals = goals.filter { it.planId == m.id },
                        catMap = catMap,
                        onClick = {
                            monthId = m.id
                            level = PlanLevel.WEEK
                        }
                    )
                }
            }
            item {
                Text(
                    "月是航道（方向）→ 点进去看周 → 再点看每天怎么排",
                    fontSize = 11.sp,
                    color = Harmony.Ink2,
                    modifier = Modifier.fillMaxWidth().padding(6.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // ---------------- 周：日的总结 ----------------
        if (level == PlanLevel.WEEK) {
            val monthWeeks = weeks.filter { it.parentId == month?.id }
            item { SectionTitle("${month?.title ?: ""} · 周计划", "点周看每日安排") {} }
            if (monthWeeks.isEmpty()) {
                item {
                    HarmonyCard {
                        EmptyState("🗓", "该阶段周计划待生成", "进入下一阶段时由 AI 自动排布")
                    }
                }
            }
            items(monthWeeks, key = { it.id }) { w ->
                EnterAnimation {
                    val wTasks = allTasks.filter { it.date in DateUtil.weekDates(w.id.removePrefix("w_")) }
                    WeekCard(
                        week = w,
                        tasks = wTasks,
                        onClick = {
                            weekId = w.id
                            date = w.id.removePrefix("w_")
                            level = PlanLevel.DAY
                        }
                    )
                }
            }
        }

        // ---------------- 日：今日同源 ----------------
        if (level == PlanLevel.DAY) {
            val weekStart = week?.id?.removePrefix("w_") ?: DateUtil.mondayOf(DateUtil.today())
            val dates = DateUtil.weekDates(weekStart)
            item { SectionTitle("${week?.title ?: ""} · 每日安排", "点某天看详细任务") {} }
            items(dates, key = { it }) { d ->
                val dayTasks = allTasks.filter { it.date == d }
                EnterAnimation {
                    DayCard(
                        date = d,
                        tasks = dayTasks,
                        isToday = d == DateUtil.today(),
                        onClick = { date = d }
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "‹ 前一天",
                        fontSize = 12.sp,
                        color = Harmony.Blue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Harmony.Card)
                            .clickable { date = DateUtil.addDays(date, -1) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    Text(
                        "${DateUtil.md(date)} ${DateUtil.weekdayCn(date)} · 日计划",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Harmony.Ink
                    )
                    Text(
                        "后一天 ›",
                        fontSize = 12.sp,
                        color = Harmony.Blue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Harmony.Card)
                            .clickable { date = DateUtil.addDays(date, 1) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            val dayTasks = allTasks.filter { it.date == date }
            if (dayTasks.isEmpty()) {
                item {
                    HarmonyCard {
                        EmptyState("✨", "这一天还没有安排", "点下面的按钮让 AI 排一份")
                    }
                }
            }
            val grouped = dayTasks.groupBy { it.subject }
            grouped.forEach { (subject, list) ->
                item(key = "h_$subject") {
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

            item {
                val a = advice
                if (a != null) {
                    val minutes = dayTasks.sumOf { it.estimatedMinutes }
                    AiPlanCard(
                        suggestCount = a.suggestCount,
                        targetMinutes = a.targetMinutes,
                        avgCount = a.avgCount,
                        growth = a.growth,
                        reason = a.reason,
                        currentText = "当前安排：${dayTasks.size} 项 · 合计 $minutes 分钟",
                        onReschedule = {
                            vm.aiReschedule(date) { msg ->
                                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
            item {
                Text(
                    "✓ 完成后 → 学习进度条 +1 → 所属月/周进度自动上升",
                    fontSize = 11.sp,
                    color = Harmony.Ink2,
                    modifier = Modifier.fillMaxWidth().padding(6.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    editingTask?.let { task ->
        editTaskDialog(context, vm, task) { editingTask = null }
    }
}

@Composable
private fun MonthCard(
    month: PlanStage,
    goals: List<PlanGoal>,
    catMap: Map<String, StudyCategory>,
    onClick: () -> Unit
) {
    val progress = if (goals.isEmpty()) 0 else goals.sumOf { g ->
        if (g.target <= 0) 0 else g.done * 100 / g.target
    } / goals.size
    HarmonyCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(month.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("$progress%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Harmony.Purple)
        }
        Spacer(Modifier.height(5.dp))
        Text("方向：${month.focus}", fontSize = 11.sp, color = Harmony.Ink2, lineHeight = 16.sp)
        Spacer(Modifier.height(8.dp))
        goals.forEach { g ->
            val c = catMap[g.categoryId]
            val accent = Harmony.subjectColor(c?.subject ?: "")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.10f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${c?.subject ?: ""} ${c?.name ?: g.categoryId}",
                    fontSize = 10.sp,
                    color = accent,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${g.done}/${g.target}",
                    fontSize = 10.sp,
                    color = Harmony.Ink2,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        SoftProgressBar(progress / 100f, Harmony.Purple)
        Spacer(Modifier.height(6.dp))
        Text("${month.range} · 点开看周计划", fontSize = 10.sp, color = Harmony.Ink2)
    }
}

@Composable
private fun WeekCard(week: PlanStage, tasks: List<StudyTask>, onClick: () -> Unit) {
    val done = tasks.count { it.isDone }
    val bySubject = tasks.groupBy { it.subject }
    HarmonyCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${week.title} · ${week.range}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                "$done/${tasks.size}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Harmony.Purple
            )
        }
        Spacer(Modifier.height(5.dp))
        Text("本周重点：${week.focus}", fontSize = 11.sp, color = Harmony.Ink2, lineHeight = 16.sp)
        Spacer(Modifier.height(8.dp))
        bySubject.forEach { (subject, list) ->
            val accent = Harmony.subjectColor(subject)
            val d = list.count { it.isDone }
            Column(Modifier.padding(bottom = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        subject,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.width(62.dp)
                    )
                    SoftProgressBar(
                        progress = if (list.isEmpty()) 0f else d.toFloat() / list.size,
                        color = accent,
                        modifier = Modifier.weight(1f),
                        height = 8
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("$d/${list.size}", fontSize = 10.sp, color = Harmony.Ink2, fontWeight = FontWeight.Bold)
                }
                Text(
                    list.take(3).joinToString("、") { it.title } + " 等 ${list.size} 项",
                    fontSize = 10.sp,
                    color = Harmony.Ink2,
                    modifier = Modifier.padding(start = 62.dp, top = 2.dp),
                    maxLines = 2
                )
            }
        }
        if (tasks.isNotEmpty()) {
            SoftProgressBar(
                progress = done.toFloat() / tasks.size,
                color = Harmony.Purple,
                height = 6
            )
        }
    }
}

@Composable
private fun DayCard(date: String, tasks: List<StudyTask>, isToday: Boolean, onClick: () -> Unit) {
    val done = tasks.count { it.isDone }
    val minutes = tasks.sumOf { it.estimatedMinutes }
    val state = when {
        tasks.isEmpty() -> "AI 待排"
        done == tasks.size -> "已完成"
        done > 0 -> "进行中"
        else -> "待开始"
    }
    val stateColor = when {
        tasks.isEmpty() -> Harmony.Purple
        done == tasks.size -> Harmony.Mint
        done > 0 -> Harmony.Orange
        else -> Harmony.Ink2
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isToday) Color(0xFFEDEBFB) else Harmony.Card)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    if (isToday) Brush.linearGradient(listOf(Harmony.BlueLight, Harmony.Blue))
                    else Brush.linearGradient(listOf(Color(0xFFF1EFFF), Color(0xFFE6E2FF)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (isToday) "今" else DateUtil.md(date),
                    color = if (isToday) Color.White else Harmony.Blue,
                    fontSize = if (isToday) 16.sp else 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    DateUtil.weekdayCn(date),
                    color = if (isToday) Color.White.copy(alpha = 0.85f) else Harmony.Ink2,
                    fontSize = 9.sp
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (isToday) "今日安排" else "${DateUtil.md(date)} ${DateUtil.weekdayCn(date)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Harmony.Ink
            )
            Spacer(Modifier.height(2.dp))
            Text(
                if (tasks.isEmpty()) "尚未生成" else "${tasks.size} 项 · $minutes 分钟 · 完成 $done",
                fontSize = 10.sp,
                color = Harmony.Ink2
            )
        }
        Text(
            state,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = stateColor,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(stateColor.copy(alpha = 0.12f))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
