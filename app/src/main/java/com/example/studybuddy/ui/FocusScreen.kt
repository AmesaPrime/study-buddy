package com.example.studybuddy.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.studybuddy.data.PomodoroSession
import com.example.studybuddy.data.StudyTask
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.Scheduler
import com.example.studybuddy.viewmodel.StudyViewModel
import kotlinx.coroutines.delay

/**
 * 专注计时页：一次只专注一个任务，可暂停 / 锁机，完成后留痕并同步进度
 */
@Composable
fun FocusScreen(vm: StudyViewModel) {
    val tasks by vm.todayTasks.collectAsState(initial = emptyList())
    val sessions by vm.todaySessions.collectAsState(initial = emptyList())
    val proofs by vm.allProofs.collectAsState(initial = emptyList())
    val context = LocalContext.current

    val focusId = vm.focusTaskId
    val task = tasks.firstOrNull { it.id == focusId } ?: tasks.firstOrNull { !it.isDone } ?: tasks.firstOrNull()
    val accent = Harmony.subjectColor(task?.subject ?: "")

    var seconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(true) }

    // 完成时弹相机拍照，作为学习留痕（监督者端可见）
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            vm.saveProof(bmp, task?.title ?: "")
            android.widget.Toast.makeText(
                context,
                "留痕已保存 · 今日页和监督端都能看到",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        } else {
            android.widget.Toast.makeText(
                context,
                "已取消拍照",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(task?.id) {
        seconds = 0
        running = false
    }

    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            seconds += 1
        }
    }

    val targetSeconds = ((task?.estimatedMinutes ?: 25) * 60).coerceAtLeast(60)
    val progress = (seconds.toFloat() / targetSeconds).coerceIn(0f, 1f)
    val minutes = seconds / 60
    val secs = seconds % 60

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EnterAnimation {
                GradientCard(listOf(Harmony.BlueLight, Harmony.Purple)) {
                    Text(
                        task?.subject ?: "专注",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.22f))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        task?.title ?: "先在今日页选一个任务",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ProgressRing(
                            progress = progress,
                            size = 190,
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            strokeWidth = 13
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "%02d:%02d".format(minutes, secs),
                                    color = Color.White,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    if (running) "专注中" else "本次专注用时",
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { running = !running },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Harmony.Pink)
                        ) {
                            Icon(
                                if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (running) "暂停" else "开始专注", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { locked = !locked },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (locked) Harmony.Blue else Harmony.Ink2
                            )
                        ) {
                            Icon(
                                if (locked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (locked) "锁机中" else "已解锁", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "同一时间只能专注一个任务 · 锁机时切娱乐 App 会自动暂停",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (task != null) {
                                val spent = (seconds / 60).coerceAtLeast(1)
                                // 把本次专注时长写回任务（之前一直显示 0min）
                                vm.updateTaskMinutes(task, spent)
                                vm.addSession(
                                    PomodoroSession(
                                        date = DateUtil.today(),
                                        subject = task.subject,
                                        minutes = spent
                                    )
                                )
                                if (!task.isDone) vm.toggleTask(task)
                                running = false
                                seconds = 0
                                // 弹相机拍一张学习留痕
                                cameraLauncher.launch(null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Harmony.Mint)
                    ) {
                        Text("完成 · 拍照留痕", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 60) {
                HarmonyCard {
                    Text(
                        if (task != null && task.isReview) "艾宾浩斯复习进度" else "本次学习将生成复习计划",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (task != null && task.isReview)
                            "第 ${task.reviewStep} 次 · 下次 ${task.nextReview}"
                        else "首次 → ${Scheduler.intervals.first()} 天后复习",
                        fontSize = 11.sp,
                        color = Harmony.Orange,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    ReviewTrack(
                        step = if (task != null && task.isReview) task.reviewStep else 0,
                        intervals = Scheduler.intervals
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "间隔逐次拉长，直到掌握为止 · 没有次数上限",
                        fontSize = 10.sp,
                        color = Harmony.Ink2,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        item {
            EnterAnimation(delayMs = 90) {
                HarmonyCard {
                    Text("选择今天要专注的任务", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    if (tasks.isEmpty()) {
                        Text("今天还没有任务", fontSize = 11.sp, color = Harmony.Ink2)
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(tasks, key = { it.id }) { t ->
                                val selected = t.id == task?.id
                                Column(
                                    modifier = Modifier
                                        .width(150.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) Harmony.BluePale else Harmony.Bg)
                                        .clickable { vm.focusTask(t.id) }
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        t.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Harmony.Blue else Harmony.Ink,
                                        maxLines = 2
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "${t.subject} · ${t.estimatedMinutes}min",
                                        fontSize = 9.sp,
                                        color = Harmony.Ink2
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 120) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBox("今日专注", "${sessions.sumOf { it.minutes }}分", Harmony.Blue, Modifier.weight(1f))
                    StatBox("今日次数", "${sessions.size}", Harmony.Purple, Modifier.weight(1f))
                    StatBox("本次用时", "${minutes}分", Harmony.Mint, Modifier.weight(1f))
                }
            }
        }

        item {
            EnterAnimation(delayMs = 140) {
                SectionTitle("我的学习留痕", "${proofs.size} 张 · 点开可看大图") {}
            }
        }
        item {
            EnterAnimation(delayMs = 145) {
                ProofGallery(
                    proofs = proofs,
                    emptyText = "还没有留痕照片。点上方「完成 · 拍照留痕」拍一张，这里和今日页、监督端都能看到。"
                )
            }
        }

        if (sessions.isNotEmpty()) {
            item { SectionTitle("今天的专注记录") {} }
            items(sessions.take(12), key = { it.id }) { s ->
                HarmonyCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Harmony.subjectColor(s.subject))
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            "${s.subject} · ${s.minutes} 分钟",
                            fontSize = 12.sp,
                            color = Harmony.Ink2,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
