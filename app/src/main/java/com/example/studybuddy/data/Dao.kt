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

    // 任务
    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY sortOrder, id")
    fun tasksOn(date: String): Flow<List<StudyTask>>

    @Query("SELECT * FROM tasks ORDER BY date DESC, id")
    fun allTasks(): Flow<List<StudyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTask)

    @Update
    suspend fun updateTask(task: StudyTask)

    @Delete
    suspend fun deleteTask(task: StudyTask)

    // 复习
    @Query("SELECT * FROM review_items WHERE dueDate <= :today ORDER BY dueDate, id")
    fun dueReviews(today: String): Flow<List<ReviewItem>>

    @Query("SELECT * FROM review_items ORDER BY dueDate, id")
    fun allReviews(): Flow<List<ReviewItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(item: ReviewItem)

    @Update
    suspend fun updateReview(item: ReviewItem)

    @Delete
    suspend fun deleteReview(item: ReviewItem)

    // 打卡
    @Query("SELECT * FROM checkins WHERE date = :date")
    fun checkInOn(date: String): Flow<List<CheckIn>>

    @Query("SELECT * FROM checkins ORDER BY date DESC")
    fun allCheckIns(): Flow<List<CheckIn>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: CheckIn)

    // 设置
    @Query("SELECT * FROM settings WHERE id = 1")
    fun setting(): Flow<ExamSetting?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSetting(setting: ExamSetting)
}
