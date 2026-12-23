package com.example.studybuddy.data

import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

/**
 * Room 全量状态 <-> JSON 双向映射。
 * 打包所有 12 张表 + 实时专注状态，供 CloudClient 整体上传到云端 study_state.state。
 * 另一台设备拉取后在同一事务内重建本地表，从而实现原生主界面所有页面实时同步。
 */
object CloudSyncStore {

    private const val SCHEMA = "native-v1"

    suspend fun pack(dao: StudyDao, focusLive: JSONObject): JSONObject {
        val tasks = JSONArray().apply {
            dao.allTasksNow().forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id); put("date", t.date); put("subject", t.subject)
                    put("title", t.title); put("estimatedMinutes", t.estimatedMinutes)
                    put("actualMinutes", t.actualMinutes); put("isDone", t.isDone)
                    put("sortOrder", t.sortOrder); put("categoryId", t.categoryId)
                    put("difficulty", t.difficulty); put("isReview", t.isReview)
                    put("reviewStep", t.reviewStep); put("nextReview", t.nextReview)
                })
            }
        }
        val categories = JSONArray().apply {
            dao.allCategoriesNow().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("subject", c.subject); put("name", c.name)
                    put("doneCount", c.doneCount); put("totalCount", c.totalCount)
                    put("unit", c.unit); put("note", c.note); put("sortOrder", c.sortOrder)
                })
            }
        }
        val plans = JSONArray().apply {
            dao.allPlansNow().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("type", p.type); put("parentId", p.parentId)
                    put("title", p.title); put("range", p.range); put("focus", p.focus)
                    put("sortOrder", p.sortOrder)
                })
            }
        }
        val goals = JSONArray().apply {
            dao.allGoalsNow().forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id); put("planId", g.planId); put("categoryId", g.categoryId)
                    put("target", g.target); put("done", g.done)
                })
            }
        }
        val milestones = JSONArray().apply {
            dao.allMilestonesNow().forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id); put("name", m.name); put("current", m.current)
                    put("target", m.target); put("icon", m.icon); put("color", m.color)
                    put("sortOrder", m.sortOrder)
                })
            }
        }
        val rewards = JSONArray().apply {
            dao.allRewardsNow().forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id); put("name", r.name); put("description", r.description)
                    put("cost", r.cost); put("icon", r.icon); put("color", r.color)
                    put("isRedeemed", r.isRedeemed); put("sortOrder", r.sortOrder)
                })
            }
        }
        val reviews = JSONArray().apply {
            dao.allReviewsNow().forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id); put("subject", r.subject); put("content", r.content)
                    put("answer", r.answer); put("createdAt", r.createdAt)
                    put("dueDate", r.dueDate); put("intervalDays", r.intervalDays)
                    put("repetitions", r.repetitions); put("easeFactor", r.easeFactor)
                    put("mastery", r.mastery)
                })
            }
        }
        val checkins = JSONArray().apply {
            dao.allCheckInsNow().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("date", c.date); put("note", c.note)
                    put("totalMinutes", c.totalMinutes); put("timestamp", c.timestamp)
                })
            }
        }
        val sessions = JSONArray().apply {
            dao.allSessionsNow().forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("date", s.date); put("subject", s.subject)
                    put("minutes", s.minutes); put("completed", s.completed)
                    put("timestamp", s.timestamp)
                })
            }
        }
        val contracts = JSONArray().apply {
            dao.allContractsNow().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("title", c.title); put("promise", c.promise)
                    put("reward", c.reward); put("startDate", c.startDate)
                    put("targetDays", c.targetDays); put("isActive", c.isActive)
                })
            }
        }
        val proofs = JSONArray().apply {
            dao.allProofsNow().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("date", p.date); put("taskTitle", p.taskTitle)
                    put("imagePath", p.imagePath); put("createdAt", p.createdAt)
                })
            }
        }
        val setting = dao.settingOnce()?.let { s ->
            JSONObject().apply {
                put("id", 1); put("targetSchool", s.targetSchool); put("examDate", s.examDate)
                put("targetScore", s.targetScore); put("dailyGoalMinutes", s.dailyGoalMinutes)
                put("points", s.points); put("isSupervisor", s.isSupervisor)
                put("loadGrowth", s.loadGrowth); put("targetTaskCount", s.targetTaskCount)
            }
        } ?: JSONObject()

        return JSONObject().apply {
            put("schema", SCHEMA)
            put("tasks", tasks)
            put("categories", categories)
            put("plans", plans)
            put("plan_goals", goals)
            put("milestones", milestones)
            put("rewards", rewards)
            put("review_items", reviews)
            put("checkins", checkins)
            put("pomodoro_sessions", sessions)
            put("contracts", contracts)
            put("proof_shots", proofs)
            put("settings", setting)
            put("focusLive", focusLive)
        }
    }

    /** 在单一事务内重建所有表；返回其中的 settings 与 focusLive 供 ViewModel 同步内存状态 */
    suspend fun apply(db: AppDatabase, dao: StudyDao, json: JSONObject): Pair<ExamSetting?, JSONObject?> {
        if (json.optString("schema", "") != SCHEMA) return null to null
        return db.withTransaction {
            dao.clearTasks()
            dao.clearCategories()
            dao.clearPlans()
            dao.clearGoals()
            dao.clearMilestones()
            dao.clearRewards()
            dao.clearReviews()
            dao.clearCheckIns()
            dao.clearSessions()
            dao.clearContracts()
            dao.clearProofs()

            arr(json, "tasks").forEach { o ->
                dao.insertTask(
                    StudyTask(
                        id = o.optLong("id"), date = o.optString("date"), subject = o.optString("subject"),
                        title = o.optString("title"), estimatedMinutes = o.optInt("estimatedMinutes"),
                        actualMinutes = o.optInt("actualMinutes"), isDone = o.optBoolean("isDone"),
                        sortOrder = o.optInt("sortOrder"), categoryId = o.optString("categoryId"),
                        difficulty = o.optInt("difficulty", 2), isReview = o.optBoolean("isReview"),
                        reviewStep = o.optInt("reviewStep"), nextReview = o.optString("nextReview")
                    )
                )
            }
            arr(json, "categories").forEach { o ->
                dao.insertCategory(
                    StudyCategory(
                        id = o.optString("id"), subject = o.optString("subject"), name = o.optString("name"),
                        doneCount = o.optInt("doneCount"), totalCount = o.optInt("totalCount", 1),
                        unit = o.optString("unit", "项"), note = o.optString("note"),
                        sortOrder = o.optInt("sortOrder")
                    )
                )
            }
            arr(json, "plans").forEach { o ->
                dao.insertPlan(
                    PlanStage(
                        id = o.optString("id"), type = o.optString("type"), parentId = o.optString("parentId"),
                        title = o.optString("title"), range = o.optString("range"), focus = o.optString("focus"),
                        sortOrder = o.optInt("sortOrder")
                    )
                )
            }
            arr(json, "plan_goals").forEach { o ->
                dao.insertGoal(
                    PlanGoal(
                        id = o.optString("id"), planId = o.optString("planId"),
                        categoryId = o.optString("categoryId"), target = o.optInt("target"),
                        done = o.optInt("done")
                    )
                )
            }
            arr(json, "milestones").forEach { o ->
                dao.insertMilestone(
                    Milestone(
                        id = o.optString("id"), name = o.optString("name"), current = o.optInt("current"),
                        target = o.optInt("target"), icon = o.optString("icon", "⭐"),
                        color = o.optString("color", "#FFB0D1"), sortOrder = o.optInt("sortOrder")
                    )
                )
            }
            arr(json, "rewards").forEach { o ->
                dao.insertReward(
                    Reward(
                        id = o.optString("id"), name = o.optString("name"), description = o.optString("description"),
                        cost = o.optInt("cost"), icon = o.optString("icon", "🎁"),
                        color = o.optString("color", "#FFE0EE"), isRedeemed = o.optBoolean("isRedeemed"),
                        sortOrder = o.optInt("sortOrder")
                    )
                )
            }
            arr(json, "review_items").forEach { o ->
                dao.insertReview(
                    ReviewItem(
                        id = o.optLong("id"), subject = o.optString("subject"), content = o.optString("content"),
                        answer = o.optString("answer"), createdAt = o.optLong("createdAt"),
                        dueDate = o.optString("dueDate"), intervalDays = o.optInt("intervalDays", 1),
                        repetitions = o.optInt("repetitions"), easeFactor = o.optDouble("easeFactor", 2.5),
                        mastery = o.optInt("mastery")
                    )
                )
            }
            arr(json, "checkins").forEach { o ->
                dao.insertCheckIn(
                    CheckIn(
                        id = o.optLong("id"), date = o.optString("date"), note = o.optString("note"),
                        totalMinutes = o.optInt("totalMinutes"), timestamp = o.optLong("timestamp")
                    )
                )
            }
            arr(json, "pomodoro_sessions").forEach { o ->
                dao.insertSession(
                    PomodoroSession(
                        id = o.optLong("id"), date = o.optString("date"), subject = o.optString("subject"),
                        minutes = o.optInt("minutes"), completed = o.optBoolean("completed", true),
                        timestamp = o.optLong("timestamp")
                    )
                )
            }
            arr(json, "contracts").forEach { o ->
                dao.insertContract(
                    StudyContract(
                        id = o.optLong("id"), title = o.optString("title"), promise = o.optString("promise"),
                        reward = o.optString("reward"), startDate = o.optString("startDate"),
                        targetDays = o.optInt("targetDays", 7), isActive = o.optBoolean("isActive", true)
                    )
                )
            }
            arr(json, "proof_shots").forEach { o ->
                dao.insertProof(
                    ProofShot(
                        id = o.optLong("id"), date = o.optString("date"),
                        taskTitle = o.optString("taskTitle"), imagePath = o.optString("imagePath"),
                        createdAt = o.optLong("createdAt")
                    )
                )
            }
            val s = json.optJSONObject("settings")
            val setting = if (s != null && s.length() > 0) {
                ExamSetting(
                    id = 1, targetSchool = s.optString("targetSchool"), examDate = s.optString("examDate"),
                    targetScore = s.optInt("targetScore"), dailyGoalMinutes = s.optInt("dailyGoalMinutes", 180),
                    points = s.optInt("points", 1280), isSupervisor = s.optBoolean("isSupervisor"),
                    loadGrowth = s.optInt("loadGrowth", 8), targetTaskCount = s.optInt("targetTaskCount", 6)
                )
            } else null
            if (setting != null) dao.saveSetting(setting)
            return@withTransaction setting to json.optJSONObject("focusLive")
        }
    }

    private fun arr(json: JSONObject, key: String): List<JSONObject> {
        val a = json.optJSONArray(key) ?: return emptyList()
        return (0 until a.length()).mapNotNull { a.optJSONObject(it) }
    }
}
