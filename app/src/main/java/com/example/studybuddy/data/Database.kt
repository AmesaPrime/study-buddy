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

// 学习种类 / 计划 / 里程碑 / 奖品 + 任务与设置扩展
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS categories (" +
                "id TEXT NOT NULL, subject TEXT NOT NULL, name TEXT NOT NULL, " +
                "doneCount INTEGER NOT NULL, totalCount INTEGER NOT NULL, unit TEXT NOT NULL, " +
                "note TEXT NOT NULL, sortOrder INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS plans (" +
                "id TEXT NOT NULL, type TEXT NOT NULL, parentId TEXT NOT NULL, title TEXT NOT NULL, " +
                "range TEXT NOT NULL, focus TEXT NOT NULL, sortOrder INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS plan_goals (" +
                "id TEXT NOT NULL, planId TEXT NOT NULL, categoryId TEXT NOT NULL, " +
                "target INTEGER NOT NULL, done INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS milestones (" +
                "id TEXT NOT NULL, name TEXT NOT NULL, current INTEGER NOT NULL, target INTEGER NOT NULL, " +
                "icon TEXT NOT NULL, color TEXT NOT NULL, sortOrder INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS rewards (" +
                "id TEXT NOT NULL, name TEXT NOT NULL, description TEXT NOT NULL, cost INTEGER NOT NULL, " +
                "icon TEXT NOT NULL, color TEXT NOT NULL, isRedeemed INTEGER NOT NULL, " +
                "sortOrder INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL("ALTER TABLE tasks ADD COLUMN categoryId TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE tasks ADD COLUMN difficulty INTEGER NOT NULL DEFAULT 2")
        db.execSQL("ALTER TABLE tasks ADD COLUMN isReview INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE tasks ADD COLUMN reviewStep INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE tasks ADD COLUMN nextReview TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE settings ADD COLUMN points INTEGER NOT NULL DEFAULT 1280")
        db.execSQL("ALTER TABLE settings ADD COLUMN isSupervisor INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE settings ADD COLUMN loadGrowth INTEGER NOT NULL DEFAULT 8")
        db.execSQL("ALTER TABLE settings ADD COLUMN targetTaskCount INTEGER NOT NULL DEFAULT 6")
    }
}

// 拍照留痕表
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS proof_shots (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "date TEXT NOT NULL, taskTitle TEXT NOT NULL, " +
                "imagePath TEXT NOT NULL, createdAt INTEGER NOT NULL)"
        )
    }
}

// 积分流水表（多设备并发积分合并）
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS point_events (" +
                "id TEXT NOT NULL, delta INTEGER NOT NULL, timestamp INTEGER NOT NULL, PRIMARY KEY(id))"
        )
    }
}

// 多端合并：记录最后修改时间 + 删除墓碑表
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tasks ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE categories ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE milestones ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE rewards ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE review_items ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE plans ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE plan_goals ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS tombstones (" +
                "key TEXT NOT NULL, deletedAt INTEGER NOT NULL, PRIMARY KEY(key))"
        )
    }
}

@Database(
    entities = [StudyTask::class, ReviewItem::class, CheckIn::class,
        PomodoroSession::class, StudyContract::class, ExamSetting::class,
        StudyCategory::class, PlanStage::class, PlanGoal::class,
        Milestone::class, Reward::class, ProofShot::class, PointEvent::class,
        Tombstone::class],
    version = 6,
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                INSTANCE = db
                db
            }
        }
    }
}
