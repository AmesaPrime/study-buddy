package com.example.studybuddy.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // ---------- 任务 ----------
    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY sortOrder, id")
    fun tasksOn(date: String): Flow<List<StudyTask>>

    @Query("SELECT * FROM tasks WHERE date BETWEEN :from AND :to ORDER BY date, sortOrder, id")
    fun tasksBetween(from: String, to: String): Flow<List<StudyTask>>

    @Query("SELECT * FROM tasks ORDER BY date DESC, id")
    fun allTasks(): Flow<List<StudyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTask): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyTask>)

    @Update
    suspend fun updateTask(task: StudyTask)

    @Delete
    suspend fun deleteTask(task: StudyTask)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun taskCount(): Int

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun categoryCount(): Int

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun taskById(id: Long): StudyTask?

    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY sortOrder, id")
    suspend fun tasksOnNow(date: String): List<StudyTask>

    @Query("SELECT * FROM tasks WHERE date BETWEEN :from AND :to ORDER BY date, sortOrder, id")
    suspend fun tasksBetweenNow(from: String, to: String): List<StudyTask>

    // ---------- 学习种类 ----------
    @Query("SELECT * FROM categories ORDER BY sortOrder, id")
    fun allCategories(): Flow<List<StudyCategory>>

    @Query("SELECT * FROM categories ORDER BY sortOrder, id")
    suspend fun allCategoriesNow(): List<StudyCategory>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun categoryById(id: String): StudyCategory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: StudyCategory)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<StudyCategory>)

    @Update
    suspend fun updateCategory(category: StudyCategory)

    @Delete
    suspend fun deleteCategory(category: StudyCategory)

    // ---------- 计划 ----------
    @Query("SELECT * FROM plans WHERE type = :type ORDER BY sortOrder, id")
    fun plansOfType(type: String): Flow<List<PlanStage>>

    @Query("SELECT * FROM plans ORDER BY sortOrder, id")
    fun allPlans(): Flow<List<PlanStage>>

    @Query("SELECT * FROM plans WHERE id = :id")
    suspend fun planById(id: String): PlanStage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: PlanStage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<PlanStage>)

    @Update
    suspend fun updatePlan(plan: PlanStage)

    @Query("DELETE FROM plans WHERE id = :id")
    suspend fun deletePlanById(id: String)

    // ---------- 月度目标 ----------
    @Query("SELECT * FROM plan_goals WHERE planId = :planId")
    suspend fun goalsOfPlan(planId: String): List<PlanGoal>

    @Query("SELECT * FROM plan_goals WHERE categoryId = :categoryId")
    suspend fun goalsOfCategory(categoryId: String): List<PlanGoal>

    @Query("SELECT * FROM plan_goals")
    fun allGoals(): Flow<List<PlanGoal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: PlanGoal)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<PlanGoal>)

    @Update
    suspend fun updateGoal(goal: PlanGoal)

    // ---------- 里程碑 ----------
    @Query("SELECT * FROM milestones ORDER BY sortOrder, id")
    fun allMilestones(): Flow<List<Milestone>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(m: Milestone)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(list: List<Milestone>)

    @Update
    suspend fun updateMilestone(m: Milestone)

    @Delete
    suspend fun deleteMilestone(m: Milestone)

    // ---------- 奖品 ----------
    @Query("SELECT * FROM rewards ORDER BY sortOrder, id")
    fun allRewards(): Flow<List<Reward>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(r: Reward)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewards(list: List<Reward>)

    @Update
    suspend fun updateReward(r: Reward)

    @Delete
    suspend fun deleteReward(r: Reward)

    // ---------- 复习 ----------
    @Query("SELECT * FROM review_items WHERE dueDate <= :today ORDER BY dueDate, id")
    fun dueReviews(today: String): Flow<List<ReviewItem>>

    @Query("SELECT * FROM review_items ORDER BY dueDate, id")
    fun allReviews(): Flow<List<ReviewItem>>

    @Query("SELECT COUNT(*) FROM review_items")
    suspend fun reviewCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(item: ReviewItem)

    @Update
    suspend fun updateReview(item: ReviewItem)

    @Delete
    suspend fun deleteReview(item: ReviewItem)

    // ---------- 打卡 ----------
    @Query("SELECT * FROM checkins WHERE date = :date")
    fun checkInOn(date: String): Flow<List<CheckIn>>

    @Query("SELECT * FROM checkins ORDER BY date DESC")
    fun allCheckIns(): Flow<List<CheckIn>>

    @Query("SELECT COUNT(*) FROM checkins")
    suspend fun checkInCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: CheckIn)

    // ---------- 番茄专注 ----------
    @Query("SELECT * FROM pomodoro_sessions WHERE date = :date ORDER BY timestamp DESC")
    fun sessionsOn(date: String): Flow<List<PomodoroSession>>

    @Query("SELECT * FROM pomodoro_sessions ORDER BY timestamp DESC")
    fun allSessions(): Flow<List<PomodoroSession>>

    @Query("SELECT * FROM pomodoro_sessions WHERE date = :date")
    suspend fun sessionsOnNow(date: String): List<PomodoroSession>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PomodoroSession)

    @Delete
    suspend fun deleteSession(session: PomodoroSession)

    // ---------- 留痕 ----------
    @Query("SELECT * FROM proof_shots ORDER BY createdAt DESC")
    fun allProofs(): Flow<List<ProofShot>>

    @Query("SELECT * FROM proof_shots WHERE date = :date ORDER BY createdAt DESC")
    fun proofsOn(date: String): Flow<List<ProofShot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProof(proof: ProofShot)

    // ---------- 契约 ----------
    @Query("SELECT * FROM contracts WHERE isActive = 1 ORDER BY id DESC LIMIT 1")
    fun activeContract(): Flow<StudyContract?>

    @Query("SELECT * FROM contracts ORDER BY id DESC")
    fun allContracts(): Flow<List<StudyContract>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContract(contract: StudyContract): Long

    @Update
    suspend fun updateContract(contract: StudyContract)

    // ---------- 设置 ----------
    @Query("SELECT * FROM settings WHERE id = 1")
    fun setting(): Flow<ExamSetting?>

    @Query("SELECT * FROM settings WHERE id = 1")
    suspend fun settingOnce(): ExamSetting?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: ExamSetting)

    // ---------- 云同步：全量读取与重建 ----------
    @Query("SELECT * FROM tasks ORDER BY id")
    suspend fun allTasksNow(): List<StudyTask>

    @Query("SELECT * FROM plans ORDER BY id")
    suspend fun allPlansNow(): List<PlanStage>

    @Query("SELECT * FROM plan_goals ORDER BY id")
    suspend fun allGoalsNow(): List<PlanGoal>

    @Query("SELECT * FROM milestones ORDER BY id")
    suspend fun allMilestonesNow(): List<Milestone>

    @Query("SELECT * FROM rewards ORDER BY id")
    suspend fun allRewardsNow(): List<Reward>

    @Query("SELECT * FROM review_items ORDER BY id")
    suspend fun allReviewsNow(): List<ReviewItem>

    @Query("SELECT * FROM checkins ORDER BY id")
    suspend fun allCheckInsNow(): List<CheckIn>

    @Query("SELECT * FROM pomodoro_sessions ORDER BY id")
    suspend fun allSessionsNow(): List<PomodoroSession>

    @Query("SELECT * FROM contracts ORDER BY id")
    suspend fun allContractsNow(): List<StudyContract>

    @Query("SELECT * FROM proof_shots ORDER BY id")
    suspend fun allProofsNow(): List<ProofShot>

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Query("DELETE FROM plans")
    suspend fun clearPlans()

    @Query("DELETE FROM plan_goals")
    suspend fun clearGoals()

    @Query("DELETE FROM milestones")
    suspend fun clearMilestones()

    @Query("DELETE FROM rewards")
    suspend fun clearRewards()

    @Query("DELETE FROM review_items")
    suspend fun clearReviews()

    @Query("DELETE FROM checkins")
    suspend fun clearCheckIns()

    @Query("DELETE FROM pomodoro_sessions")
    suspend fun clearSessions()

    @Query("DELETE FROM contracts")
    suspend fun clearContracts()

    @Query("DELETE FROM proof_shots")
    suspend fun clearProofs()

    // ---------- 积分流水 ----------
    @Query("SELECT * FROM point_events")
    suspend fun allPointEvents(): List<PointEvent>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPointEvent(event: PointEvent)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPointEvents(events: List<PointEvent>)

    @Query("DELETE FROM point_events")
    suspend fun clearPointEvents()

    // ---------- 删除墓碑 ----------
    @Query("SELECT * FROM tombstones")
    suspend fun allTombstones(): List<Tombstone>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTombstone(t: Tombstone)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTombstones(list: List<Tombstone>)

    @Query("DELETE FROM tombstones")
    suspend fun clearTombstones()

    // ---------- 墓碑清理（删除动作同步后移除本地记录） ----------
    @Query(
        "DELETE FROM tasks WHERE updatedAt < (SELECT deletedAt FROM tombstones " +
            "WHERE tombstones.key = 'tasks:' || tasks.id)"
    )
    suspend fun deleteTombstonedTasks()

    @Query(
        "DELETE FROM milestones WHERE updatedAt < (SELECT deletedAt FROM tombstones " +
            "WHERE tombstones.key = 'milestones:' || milestones.id)"
    )
    suspend fun deleteTombstonedMilestones()

    @Query(
        "DELETE FROM rewards WHERE updatedAt < (SELECT deletedAt FROM tombstones " +
            "WHERE tombstones.key = 'rewards:' || rewards.id)"
    )
    suspend fun deleteTombstonedRewards()

    @Query(
        "DELETE FROM review_items WHERE updatedAt < (SELECT deletedAt FROM tombstones " +
            "WHERE tombstones.key = 'review_items:' || review_items.id)"
    )
    suspend fun deleteTombstonedReviews()
}
