package com.example.studybuddy.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studybuddy.viewmodel.StudyViewModel
import kotlinx.coroutines.delay

@Composable
private fun RowScope.FocusStatusChip(
    vm: StudyViewModel,
    onGoFocus: () -> Unit,
    onGoCloud: () -> Unit
) {
    var sec by remember { mutableIntStateOf(vm.focusElapsedSec) }
    var remoteSec by remember { mutableIntStateOf(0) }
    val sync by vm.cloudStatus.collectAsState()
    val remote = vm.remoteFocus
    LaunchedEffect(vm.focusRunning) {
        vm.refreshFocusSeconds()
        sec = vm.focusElapsedSec
        while (vm.focusRunning) {
            delay(1000)
            vm.refreshFocusSeconds()
            sec = vm.focusElapsedSec
        }
    }
    LaunchedEffect(remote) {
        val r = remote ?: return@LaunchedEffect
        while (true) {
            val extra = if (!r.paused) ((System.currentTimeMillis() - r.ts) / 1000).toInt().coerceAtLeast(0) else 0
            remoteSec = r.elapsed + extra
            delay(1000)
        }
    }
    val active = vm.focusRunning
    val text = when {
        active -> "⏱ 专注中 %02d:%02d".format(sec / 60, sec % 60)
        remote != null -> "💗 她正在学「${remote.taskName.take(10)}」%02d:%02d".format(remoteSec / 60, remoteSec % 60)
        sync.loggedIn -> when (sync.kind) {
            "ok" -> "☁️ 已同步 · 实时"
            "sync" -> "☁️ 同步中…"
            "error" -> "⚠️ 同步异常，点此重试"
            else -> "☁️ 连接云端…"
        }
        else -> "☁️ 未登录 · 点此开启同步"
    }
    val color = when {
        active -> Harmony.Pink
        remote != null -> Harmony.Purple
        sync.kind == "error" -> Harmony.Red
        sync.loggedIn -> Harmony.Mint
        else -> Harmony.Ink2
    }
    Text(
        text,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier
            .weight(1f)
            .clickable { if (active) onGoFocus() else onGoCloud() }
    )
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val learnerTabs = listOf(
    Tab("today", "今日", Icons.Filled.Home),
    Tab("plan", "计划", Icons.Filled.DateRange),
    Tab("focus", "专注", Icons.Filled.AutoAwesome),
    Tab("progress", "学习进度", Icons.Filled.BarChart),
    Tab("me", "成就积分", Icons.Filled.EmojiEvents)
)

private val supervisorTabs = listOf(
    Tab("sup", "总览", Icons.Filled.Insights),
    Tab("today", "今日", Icons.Filled.Home),
    Tab("plan", "计划", Icons.Filled.DateRange),
    Tab("focus", "专注", Icons.Filled.AutoAwesome),
    Tab("progress", "学习进度", Icons.Filled.BarChart),
    Tab("me", "成就积分", Icons.Filled.EmojiEvents)
)

@Composable
fun MainScreen(vm: StudyViewModel) {
    val navController = rememberNavController()
    val settings by vm.settings.collectAsState()
    val tabs = if (settings.isSupervisor) supervisorTabs else learnerTabs

    Scaffold(
        containerColor = Harmony.Bg,
        topBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val sync by vm.cloudStatus.collectAsState()
            if (navBackStackEntry?.destination?.route != "cloud") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Harmony.Card)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FocusStatusChip(
                        vm,
                        onGoFocus = { navController.navigate("focus") },
                        onGoCloud = { navController.navigate("cloud") }
                    )
                    TextButton(onClick = { navController.navigate("cloud") }) {
                        Text(if (sync.loggedIn) "同步设置 →" else "登录 →", color = Harmony.Blue,
                            fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Harmony.Card,
                tonalElevation = 0.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    NavigationBarItem(
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 10.sp) },
                        selected = selected,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Harmony.Blue,
                            selectedTextColor = Harmony.Blue,
                            unselectedIconColor = Harmony.Ink2,
                            unselectedTextColor = Harmony.Ink2,
                            indicatorColor = Harmony.BluePale
                        ),
                        onClick = {
                            // 目标页面已在返回栈中时直接回退，避免 popUpTo(start) + restoreState
                            // 在 navigation-compose 2.7.7 下从「专注」回「今日」卡住/无法进入
                            val popped = navController.popBackStack(tab.route, inclusive = false)
                            if (!popped) {
                                navController.navigate(tab.route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "today",
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() }
        ) {
            composable("sup") { SupervisorScreen(vm) }
            composable("today") { TodayScreen(vm, onGoFocus = { navController.navigate("focus") }) }
            composable("plan") { PlanScreen(vm, onGoFocus = { navController.navigate("focus") }) }
            composable("focus") { FocusScreen(vm) }
            composable("progress") { ProgressScreen(vm) }
            composable("me") { MeScreen(vm) }
            composable("cloud") { CloudScreen(vm, onBack = { navController.popBackStack() }) }
        }
    }
}
