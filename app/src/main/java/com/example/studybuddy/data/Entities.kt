package com.example.studybuddy.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// 学习任务
@Entity(tableName = "tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,          // yyyy-MM-dd
    val subject: String,       // 科目
    val title: String,         // 任务内容
    val estimatedMinutes: Int = 0,
    val actualMinutes: Int = 0,
    val isDone: Boolean = false,
    val sortOrder: Int = 0
)

// 复习卡片（简化版 FSRS）
@Entity(tableName = "review_items")
data class ReviewItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val content: String,       // 知识点/题目
    val answer: String = "",   // 答案（填空卡可留空）
    val createdAt: Long = System.currentTimeMillis(),
    val dueDate: String,       // 下次复习日期 yyyy-MM-dd
    val intervalDays: Int = 1, // 当前间隔
    val repetitions: Int = 0   // 复习次数
)

// 打卡记录
@Entity(tableName = "checkins")
data class CheckIn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,          // yyyy-MM-dd
    val note: String = "",
    val totalMinutes: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

// 备考设置
@Entity(tableName = "settings")
data class ExamSetting(
    @PrimaryKey val id: Int = 1,
    val targetSchool: String = "",
    val examDate: String = "", // yyyy-MM-dd
    val targetScore: Int = 0
)
