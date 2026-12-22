package com.example.studybuddy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studybuddy.data.AppDatabase
import com.example.studybuddy.data.CheckIn
import com.example.studybuddy.data.ExamSetting
import com.example.studybuddy.data.PomodoroSession
import com.example.studybuddy.data.ReviewItem
import com.example.studybuddy.data.StudyContract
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
    val todaySessions: Flow<List<PomodoroSession>> = dao.sessionsOn(DateUtil.today())
    val allSessions: Flow<List<PomodoroSession>> = dao.allSessions()
    val activeContract: Flow<StudyContract?> = dao.activeContract()
    val setting: Flow<ExamSetting?> = dao.setting()

    fun addTask(task: StudyTask) = viewModelScope.launch { dao.insertTask(task) }
    fun toggleTask(task: StudyTask) = viewModelScope.launch {
        dao.updateTask(task.copy(isDone = !task.isDone))
    }
    fun deleteTask(task: StudyTask) = viewModelScope.launch { dao.deleteTask(task) }

    fun addTasks(tasks: List<StudyTask>) = viewModelScope.launch {
        tasks.forEach { dao.insertTask(it) }
    }

    fun addReview(item: ReviewItem) = viewModelScope.launch { dao.insertReview(item) }
    fun deleteReview(item: ReviewItem) = viewModelScope.launch { dao.deleteReview(item) }

    // SM-2 简化算法：按自评调整间隔、难度系数和掌握度
    fun review(item: ReviewItem, result: ReviewResult) = viewModelScope.launch {
        val ef0 = item.easeFactor
        val (interval, reps, ef, mastery) = when (result) {
            ReviewResult.KNOWN -> {
                val nextEf = (ef0 + 0.1).coerceAtLeast(1.3)
                val nextReps = item.repetitions + 1
                val days = when {
                    nextReps <= 1 -> 1
                    nextReps == 2 -> 6
                    else -> (item.intervalDays * nextEf).toInt().coerceAtMost(180)
                }
                Quad(days, nextReps, nextEf, (item.mastery + 25).coerceAtMost(100))
            }
            ReviewResult.FUZZY -> {
                val nextEf = (ef0 - 0.15).coerceAtLeast(1.3)
                val days = (item.intervalDays * 1.2).toInt().coerceAtLeast(1).coerceAtMost(30)
                Quad(days, item.repetitions + 1, nextEf, (item.mastery + 8).coerceAtMost(100))
            }
            ReviewResult.FORGOT -> {
                val nextEf = (ef0 - 0.2).coerceAtLeast(1.3)
                Quad(1, 0, nextEf, (item.mastery - 30).coerceAtLeast(0))
            }
        }
        dao.updateReview(
            item.copy(
                intervalDays = interval,
                repetitions = reps,
                easeFactor = ef,
                mastery = mastery,
                dueDate = DateUtil.addDays(DateUtil.today(), interval)
            )
        )
    }

    fun checkIn(minutes: Int, note: String) = viewModelScope.launch {
        dao.insertCheckIn(CheckIn(date = DateUtil.today(), note = note, totalMinutes = minutes))
    }

    fun addSession(session: PomodoroSession) = viewModelScope.launch { dao.insertSession(session) }
    fun deleteSession(session: PomodoroSession) = viewModelScope.launch { dao.deleteSession(session) }

    fun saveContract(contract: StudyContract) = viewModelScope.launch { dao.insertContract(contract) }
    fun finishContract(contract: StudyContract) = viewModelScope.launch {
        dao.updateContract(contract.copy(isActive = false))
    }

    fun saveSetting(s: ExamSetting) = viewModelScope.launch { dao.saveSetting(s) }

    private data class Quad(val a: Int, val b: Int, val c: Double, val d: Int)
}

enum class ReviewResult { KNOWN, FUZZY, FORGOT }
