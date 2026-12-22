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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.data.PomodoroSession
import com.example.studybuddy.viewmodel.DateUtil
import com.example.studybuddy.viewmodel.StudyViewModel
import kotlinx.coroutines.delay

private val presets = listOf(25, 45, 60)
private val subjects = listOf("数学", "英语", "政治", "专业课", "其他")

@Composable
fun FocusScreen(vm: StudyViewModel) {
    val sessions by vm.allSessions.collectAsState(initial = emptyList())
    val todaySessions by vm.todaySessions.collectAsState(initial = emptyList())

    var minutes by remember { mutableIntStateOf(25) }
    var remain by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("数学") }
    var justFinished by remember { mutableStateOf(false) }

    val totalSeconds = minutes * 60
    val progress = 1f - (remain.toFloat() / totalSeconds.toFloat())

    LaunchedEffect(running, minutes) {
        while (running && remain > 0) {
            delay(1000)
            remain -= 1
        }
        if (remain <= 0 && running) {
            running = false
            justFinished = true
            vm.addSession(
                PomodoroSession(
                    date = DateUtil.today(),
                    subject = subject,
                    minutes = minutes,
                    completed = true
                )
            )
        }
    }

    fun resetTimer(m: Int) {
        running = false
        minutes = m
        remain = m * 60
        justFinished = false
    }

    val breathe = breathingScale()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EnterAnimation {
                Text("专注", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Harmony.Ink)
                Text("一个番茄，一次只做一件事", color = Harmony.Ink3, fontSize = 13.sp)
            }
        }

        item {
            EnterAnimation(delayMs = 60) {
                HarmonyCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        // 科目选择
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            subjects.forEach { s ->
                                Pill(text = s, color = Harmony.subjectColor(s), selected = subject == s) {
                                    subject = s
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))

                        // 圆环倒计时
                        Box(contentAlignment = Alignment.Center) {
                            ProgressRing(
                                progress = progress,
                                size = 220,
                                color = Harmony.subjectColor(subject),
                                trackColor = Harmony.BluePale,
                                strokeWidth = 14
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val m = remain / 60
                                    val s = remain % 60
                                    Text(
                                        "%02d:%02d".format(m, s),
                                        fontSize = 46.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Harmony.Ink
                                    )
                                    Text(
                                        if (running) "专注中 · $subject" else "准备开始",
                                        color = Harmony.Ink3, fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // 时长预设
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            presets.forEach { p ->
                                Pill(
                                    text = "${p}分钟",
                                    color = Harmony.Blue,
                                    selected = minutes == p
                                ) { resetTimer(p) }
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        // 控制按钮
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { resetTimer(minutes) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Harmony.Ink2)
                            ) { Text("重置") }

                            Button(
                                onClick = {
                                    if (remain <= 0) remain = totalSeconds
                                    running = !running
                                    justFinished = false
                                },
                                modifier = Modifier
                                    .size(width = 150.dp, height = 52.dp)
                                    .scale(if (running) 1f else breathe),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Harmony.subjectColor(subject)
                                )
                            ) {
                                Text(if (running) "暂停" else "开始", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        AnimatedVisibility(
                            visible = justFinished,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Spacer(Modifier.height(12.dp))
                            Text("🎉 一个番茄完成！休息一下吧", color = Harmony.Green, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        item {
            EnterAnimation(delayMs = 100) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBox("今日番茄", "${todaySessions.size}", Harmony.Blue, Modifier.weight(1f))
                    StatBox("今日专注", "${todaySessions.sumOf { it.minutes }}分", Harmony.Purple, Modifier.weight(1f))
                    StatBox("累计番茄", "${sessions.size}", Harmony.Orange, Modifier.weight(1f))
                }
            }
        }

        item {
            EnterAnimation(delayMs = 140) {
                SectionTitle("专注记录")
            }
        }

        if (sessions.isEmpty()) {
            item {
                HarmonyCard { EmptyState("🍅", "还没有专注记录", "开始第一个番茄钟吧") }
            }
        }

        items(sessions.take(20), key = { it.id }) { s ->
            HarmonyCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(10.dp).background(Harmony.subjectColor(s.subject), androidx.compose.foundation.shape.RoundedCornerShape(50))
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("${s.date} · ${s.subject}", fontSize = 14.sp, color = Harmony.Ink2, modifier = Modifier.weight(1f))
                    Text("${s.minutes} 分钟", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Harmony.Blue)
                }
            }
        }
    }
}
