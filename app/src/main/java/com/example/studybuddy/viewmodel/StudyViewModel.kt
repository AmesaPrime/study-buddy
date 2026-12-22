package com.example.studybuddy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studybuddy.data.AppDatabase
import com.example.studybuddy.data.CheckIn
import com.example.studybuddy.data.ExamSetting
import com.example.studybuddy.data.ReviewItem
import com.example.studybuddy.data.StudyTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class StudyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()

    val todayTasks: Flow<List<StudyTask>> = dao.tasksOn(DateUtil.today())
    val allTasks: Flow<List<StudyTask>> = dao.allTasks()
    val dueReviews: Flow<List<ReviewItem>> = dao.dueReviews(DateUtil.today())
    val allReviews: Flow<List<ReviewItem>> = dao.allReviews()
    val todayCheckIns: Flow<List<CheckIn>> = dao.checkInOn(DateUtil.today())
    val allCheckIns: Flow<List<CheckIn>> = dao.allCheckIns()
    val setting: Flow<ExamSetting?> = dao.setting()

    fun addTask(task: StudyTask) = viewModelScope.launch { dao.insertTask(task) }
    fun toggleTask(task: StudyTask) = viewModelScope.launch {
        dao.updateTask(task.copy(isDone = !task.isDone))
    }
    fun deleteTask(task: StudyTask) = viewModelScope.launch { dao.deleteTask(task) }

    fun addReview(item: ReviewItem) = viewModelScope.launch { dao.insertReview(item) }

    // 复习自评：记住 / 模糊 / 忘记，调整下次间隔
    fun review(item: ReviewItem, result: ReviewResult) = viewModelScope.launch {
        val (interval, reps) = when (result) {
            ReviewResult.KNOWN -> {
                val next = if (item.repetitions == 0) 1 else item.intervalDays * 2
                Pair(next.coerceAtMost(60), item.repetitions + 1)
            }
            ReviewResult.FUZZY -> {
                val next = (item.intervalDays * 1.5).toInt().coerceAtLeast(1)
                Pair(next.coerceAtMost(30), item.repetitions + 1)
            }
            ReviewResult.FORGOT -> Pair(1, 0)
        }
        dao.updateReview(
            item.copy(
                intervalDays = interval,
                repetitions = reps,
                dueDate = DateUtil.addDays(DateUtil.today(), interval)
            )
        )
    }

    fun checkIn(minutes: Int, note: String) = viewModelScope.launch {
        dao.insertCheckIn(
            CheckIn(date = DateUtil.today(), note = note, totalMinutes = minutes)
        )
    }

    fun saveSetting(s: ExamSetting) = viewModelScope.launch { dao.saveSetting(s) }
}

enum class ReviewResult { KNOWN, FUZZY, FORGOT }
