package com.example.studybuddy.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS pomodoro_sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "date TEXT NOT NULL, subject TEXT NOT NULL, minutes INTEGER NOT NULL, " +
                "completed INTEGER NOT NULL, timestamp INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS contracts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "title TEXT NOT NULL, promise TEXT NOT NULL, reward TEXT NOT NULL, " +
                "startDate TEXT NOT NULL, targetDays INTEGER NOT NULL, isActive INTEGER NOT NULL)"
        )
        db.execSQL("ALTER TABLE review_items ADD COLUMN easeFactor REAL NOT NULL DEFAULT 2.5")
        db.execSQL("ALTER TABLE review_items ADD COLUMN mastery INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE settings ADD COLUMN dailyGoalMinutes INTEGER NOT NULL DEFAULT 180")
    }
}

@Database(
    entities = [StudyTask::class, ReviewItem::class, CheckIn::class,
        PomodoroSession::class, StudyContract::class, ExamSetting::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "study_buddy.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = db
                db
            }
        }
    }
}
