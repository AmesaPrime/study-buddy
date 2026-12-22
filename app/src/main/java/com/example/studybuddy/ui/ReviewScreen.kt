package com.example.studybuddy.ui

import androidx.compose.runtime.Composable
import com.example.studybuddy.viewmodel.StudyViewModel

/**
 * 兼容占位文件。
 *
 * 旧版的「复习」页已经被「学习进度」页取代（复习内容并入了今日任务的艾宾浩斯轨道）。
 * 保留这个文件是为了让 GitHub 上可能残留的旧 ReviewScreen.kt 能被正常覆盖/编译，
 * 直接删掉也不影响任何功能。
 */
@Composable
fun ReviewScreen(vm: StudyViewModel) {
    ProgressScreen(vm)
}
