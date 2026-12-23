package com.example.studybuddy.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// 学习任务（与计划、进度、复习共用一张表）
@Entity(tableName = "tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val subject: String,
    val title: String,
    val estimatedMinutes: Int = 0,
    val actualMinutes: Int = 0,
    val isDone: Boolean = false,
    val sortOrder: Int = 0,
    // 新增（迁移 2→3）
    val categoryId: String = "",
    val difficulty: Int = 2,
    val isReview: Boolean = false,
    val reviewStep: Int = 0,
    val nextReview: String = "",
    // 最后修改时间（迁移 5→6）：多端合并时以时间较新的一方为准
    val updatedAt: Long = 0L
)

// 学习种类（进度条）
@Entity(tableName = "categories")
data class StudyCategory(
    @PrimaryKey val id: String,
    val subject: String,
    val name: String,
    val doneCount: Int = 0,
    val totalCount: Int = 1,
    val unit: String = "项",
    val note: String = "",
    val sortOrder: Int = 0,
    val updatedAt: Long = 0L
)

// 计划层级：月（航道）/ 周（总结）/ 日（执行）
@Entity(tableName = "plans")
data class PlanStage(
    @PrimaryKey val id: String,
    val type: String,          // month | week | day
    val parentId: String = "", // 周指向月
    val title: String,
    val range: String = "",
    val focus: String = "",
    val sortOrder: Int = 0,
    val updatedAt: Long = 0L
)

// 月度目标：绑定一个学习种类
@Entity(tableName = "plan_goals")
data class PlanGoal(
    @PrimaryKey val id: String,  // planId:categoryId
    val planId: String,
    val categoryId: String,
    val target: Int,
    val done: Int = 0,
    val updatedAt: Long = 0L
)

// 成长里程碑
@Entity(tableName = "milestones")
data class Milestone(
    @PrimaryKey val id: String,
    val name: String,
    val current: Int,
    val target: Int,
    val icon: String = "⭐",   // emoji 或 img:开头的图片 URI
    val color: String = "#FFB0D1",
    val sortOrder: Int = 0,
    val updatedAt: Long = 0L
)

// 积分兑换奖品
@Entity(tableName = "rewards")
data class Reward(
    @PrimaryKey val id: String,
    val name: String,
    val description: String = "",
    val cost: Int,
    val icon: String = "🎁",
    val color: String = "#FFE0EE",
    val isRedeemed: Boolean = false,
    val sortOrder: Int = 0,
    val updatedAt: Long = 0L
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
    val mastery: Int = 0,
    val updatedAt: Long = 0L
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

// 学习契约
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

// 备考设置（含积分与角色）
@Entity(tableName = "settings")
data class ExamSetting(
    @PrimaryKey val id: Int = 1,
    val targetSchool: String = "",
    val examDate: String = "",
    val targetScore: Int = 0,
    val dailyGoalMinutes: Int = 180,
    // 新增（迁移 2→3）
    val points: Int = 1280,
    val isSupervisor: Boolean = false,
    val loadGrowth: Int = 8,
    val targetTaskCount: Int = 6
)

// 积分流水（多设备并发时按事件合并，避免一方覆盖另一方的积分）
@Entity(tableName = "point_events")
data class PointEvent(
    @PrimaryKey val id: String,   // 全局唯一事件 id
    val delta: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// 删除墓碑：记录已被删除的记录 id，保证删除动作也能同步到另一台设备
@Entity(tableName = "tombstones")
data class Tombstone(
    @PrimaryKey val key: String,  // 形如 "tasks:123"
    val deletedAt: Long = System.currentTimeMillis()
)

// 拍照留痕（任务完成时拍的学习证据，监督者端可见）
@Entity(tableName = "proof_shots")
data class ProofShot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val taskTitle: String = "",
    val imagePath: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
