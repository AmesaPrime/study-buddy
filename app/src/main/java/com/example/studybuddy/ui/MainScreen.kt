package com.example.studybuddy.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.studybuddy.viewmodel.StudyViewModel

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
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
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
            enterTransition = {
                fadeIn(animationSpec = tween(250)) +
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(250))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(200)) +
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(200))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(250)) +
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(250))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(200)) +
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(200))
            }
        ) {
            composable("sup") { SupervisorScreen(vm) }
            composable("today") { TodayScreen(vm, onGoFocus = { navController.navigate("focus") }) }
            composable("plan") { PlanScreen(vm, onGoFocus = { navController.navigate("focus") }) }
            composable("focus") { FocusScreen(vm) }
            composable("progress") { ProgressScreen(vm) }
            composable("me") { MeScreen(vm) }
        }
    }
}
