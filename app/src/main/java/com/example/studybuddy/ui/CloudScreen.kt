package com.example.studybuddy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studybuddy.viewmodel.StudyViewModel

/**
 * 原生云同步页：手机号验证码登录 + 实时同步状态。
 * 登录一次后，App 主界面（今日/计划/专注/进度/积分/监督总览）的所有改动都会自动双向同步，
 * 无需再进入本页面操作。
 */
@Composable
fun CloudScreen(vm: StudyViewModel, onBack: () -> Unit) {
    val status by vm.cloudStatus.collectAsState()
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf("") }
    var isExisting by remember { mutableStateOf(false) }
    var codeSent by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var logging by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    var info by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Harmony.Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("← 返回", color = Harmony.Blue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(4.dp))
            Text("☁️ 跨手机实时同步", color = Harmony.Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(10.dp))

        // 同步状态卡
        HarmonyCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val dot = when (status.kind) {
                    "ok" -> Harmony.Mint
                    "sync" -> Harmony.Gold
                    "error" -> Harmony.Red
                    else -> Harmony.Ink2
                }
                Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
                Spacer(Modifier.width(8.dp))
                Text(
                    status.text,
                    color = Harmony.Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (status.loggedIn) {
                    TextButton(onClick = { vm.syncNow() }) {
                        Text("立即同步", color = Harmony.Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (status.loggedIn) {
                Spacer(Modifier.height(6.dp))
                Text("账号：${status.phone}", color = Harmony.Ink2, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (status.loggedIn) {
            HarmonyCard(color = Harmony.MintPale) {
                Text("✅ 已开启实时同步", color = Harmony.Ink, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "两部手机登录同一手机号即可共享数据。现在回到主界面直接操作：勾选任务、开始专注、拍照留痕、改积分/里程碑/奖品，另一台手机 2~3 秒内自动更新。",
                    color = Harmony.Ink2, fontSize = 11.sp, lineHeight = 17.sp
                )
                Spacer(Modifier.height(10.dp))
                TextButton(onClick = {
                    vm.logoutCloud()
                    codeSent = false
                    verificationId = ""
                    code = ""
                    info = ""
                    err = ""
                }) {
                    Text("退出登录", color = Harmony.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            HarmonyCard {
                Text("手机号登录", color = Harmony.Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "首次登录将自动注册；两部手机登录同一手机号即可共享全部学习数据。",
                    color = Harmony.Ink2, fontSize = 10.5.sp, lineHeight = 15.sp
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("手机号", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("短信验证码", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        enabled = codeSent
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            err = ""; info = ""
                            sending = true
                            vm.sendCloudOtp(phone.trim()) { ok, vid, msg, existing ->
                                sending = false
                                if (ok) {
                                    verificationId = vid
                                    isExisting = existing
                                    codeSent = true
                                    info = "验证码已发送，请查收短信"
                                } else err = msg
                            }
                        },
                        enabled = !sending && phone.trim().length == 11
                    ) {
                        Text(if (sending) "发送中…" else "获取验证码", color = Harmony.Blue,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (info.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(info, color = Harmony.Mint, fontSize = 10.5.sp)
                }
                if (err.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(err, color = Harmony.Red, fontSize = 10.5.sp)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        err = ""
                        logging = true
                        vm.verifyCloudOtp(phone.trim(), verificationId, code.trim(), isExisting) { ok, msg ->
                            logging = false
                            if (!ok) err = msg
                        }
                    },
                    enabled = !logging && codeSent && code.trim().isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Harmony.Blue)
                ) {
                    Text(if (logging) "登录中…" else "登录并开启同步", color = Color.White,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        HarmonyCard(color = Harmony.PinkPale) {
            Text("💡 使用说明", color = Harmony.Ink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(4.dp))
            Text(
                "• 学习者手机与监督者手机登录同一手机号\n" +
                    "• 监督者进入「成就积分 → 切换到监督者身份」，输入密钥 12345\n" +
                    "• 首页顶部始终显示同步状态，专注中还会显示实时用时\n" +
                    "• 拍照留痕会自动压缩上传，两端都能看到照片\n" +
                    "• 两端同时改动时会按「谁改得晚听谁的」合并，不会互相覆盖",
                color = Harmony.Ink2, fontSize = 10.5.sp, lineHeight = 17.sp
            )
        }
    }
}
