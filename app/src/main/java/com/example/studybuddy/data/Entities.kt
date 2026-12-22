package com.example.studybuddy.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// 学习任务
@Entity(tableName = "tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val subject: String,
    val title: String,
    val estimatedMinutes: Int = 0,
    val actualMinutes: Int = 0,
    val isDone: Boolean = false,
    val sortOrder: Int = 0
)

// 复习卡片（SM-2 简化版）
@Entity(tableName = "review_items")
data class ReviewItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val content: String,
    val answer: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val dueDate: String,
    val intervalDays: Int = 1,
    val repetitions: Int = 0,
    val easeFactor: Double = 2.5,
    val mastery: Int = 0
)

// 打卡记录
@Entity(tableName = "checkins")
data class CheckIn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val note: String = "",
    val totalMinutes: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

// 番茄专注记录
@Entity(tableName = "pomodoro_sessions")
data class PomodoroSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val subject: String,
    val minutes: Int,
    val completed: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

// 学习契约（本地版：自我承诺 + 履约记录）
@Entity(tableName = "contracts")
data class StudyContract(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val promise: String = "",
    val reward: String = "",
    val startDate: String,
    val targetDays: Int = 7,
    val isActive: Boolean = true
)

// 备考设置
@Entity(tableName = "settings")
data class ExamSetting(
    @PrimaryKey val id: Int = 1,
    val targetSchool: String = "",
    val examDate: String = "",
    val targetScore: Int = 0,
    val dailyGoalMinutes: Int = 180
)
