package com.example.studybuddy.data

import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

/**
 * Room 全量状态 <-> JSON 双向映射（多端合并版）。
 *
 * 合并策略：按「记录」而非「整表」合并，每条记录带 updatedAt 时间戳，
 * 冲突时以时间较新的一方为准；删除通过墓碑表（tombstones）传播。
 * 这样监督者手机的旧数据不会覆盖学习者刚完成的任务，反之亦然。
 */
object CloudSyncStore {

    private const val SCHEMA = "native-v2"

    /** 积分基准分（所有流水累加在此基础上） */
    const val POINT_BASE = 1280

    // ---------------- 打包 ----------------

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
                    put("updatedAt", t.updatedAt)
                })
            }
        }
        val categories = JSONArray().apply {
            dao.allCategoriesNow().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("subject", c.subject); put("name", c.name)
                    put("doneCount", c.doneCount); put("totalCount", c.totalCount)
                    put("unit", c.unit); put("note", c.note); put("sortOrder", c.sortOrder)
                    put("updatedAt", c.updatedAt)
                })
            }
        }
        val plans = JSONArray().apply {
            dao.allPlansNow().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("type", p.type); put("parentId", p.parentId)
                    put("title", p.title); put("range", p.range); put("focus", p.focus)
                    put("sortOrder", p.sortOrder); put("updatedAt", p.updatedAt)
                })
            }
        }
        val goals = JSONArray().apply {
            dao.allGoalsNow().forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id); put("planId", g.planId); put("categoryId", g.categoryId)
                    put("target", g.target); put("done", g.done); put("updatedAt", g.updatedAt)
                })
            }
        }
        val milestones = JSONArray().apply {
            dao.allMilestonesNow().forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id); put("name", m.name); put("current", m.current)
                    put("target", m.target); put("icon", m.icon); put("color", m.color)
                    put("sortOrder", m.sortOrder); put("updatedAt", m.updatedAt)
                })
            }
        }
        val rewards = JSONArray().apply {
            dao.allRewardsNow().forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id); put("name", r.name); put("description", r.description)
                    put("cost", r.cost); put("icon", r.icon); put("color", r.color)
                    put("isRedeemed", r.isRedeemed); put("sortOrder", r.sortOrder)
                    put("updatedAt", r.updatedAt)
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
                    put("mastery", r.mastery); put("updatedAt", r.updatedAt)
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
        val pointEvents = JSONArray().apply {
            dao.allPointEvents().forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id); put("delta", e.delta); put("timestamp", e.timestamp)
                })
            }
        }
        val tombstones = JSONArray().apply {
            dao.allTombstones().forEach { t ->
                put(JSONObject().apply {
                    put("key", t.key); put("deletedAt", t.deletedAt)
                })
            }
        }
        val setting = dao.settingOnce()?.let { s ->
            JSONObject().apply {
                put("id", 1); put("targetSchool", s.targetSchool); put("examDate", s.examDate)
                put("targetScore", s.targetScore); put("dailyGoalMinutes", s.dailyGoalMinutes)
                // points 由 point_events 流水累加得出，不直接同步绝对值，避免两端并发互相覆盖
                put("pointsBase", POINT_BASE)
                // isSupervisor 是本机角色开关，不参与同步，避免两端互相强制切换身份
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
            put("point_events", pointEvents)
            put("tombstones", tombstones)
            put("settings", setting)
            put("focusLive", focusLive)
        }
    }

    // ---------------- 合并 + 应用 ----------------

    /** 在单一事务内按记录合并并重建本地表；返回 settings 与 focusLive */
    suspend fun apply(
        db: AppDatabase,
        dao: StudyDao,
        json: JSONObject
    ): Pair<ExamSetting?, JSONObject?> {
        if (json.optString("schema", "") != SCHEMA) return null to null

        val localEvents = dao.allPointEvents()
        val localTombstones = dao.allTombstones()
        val remoteTombstones = arr(json, "tombstones")

        return db.withTransaction {
            // 1) 墓碑合并（取较晚的删除时间）
            val tombMap = LinkedHashMap<String, Long>()
            localTombstones.forEach { tombMap[it.key] = it.deletedAt }
            remoteTombstones.forEach { o ->
                val k = o.optString("key", "")
                if (k.isNotBlank()) {
                    val ts = o.optLong("deletedAt")
                    if (ts > (tombMap[k] ?: 0L)) tombMap[k] = ts
                }
            }
            dao.clearTombstones()
            tombMap.forEach { (k, ts) -> dao.insertTombstone(Tombstone(key = k, deletedAt = ts)) }

            fun isDeleted(key: String, updatedAt: Long): Boolean {
                val t = tombMap[key] ?: return false
                // 删除时间晚于最后修改时间才算真正被删除
                return t > updatedAt
            }

            // 2) 积分流水合并（按事件 id 累加）
            val mergedEvents = LinkedHashMap<String, Int>()
            localEvents.forEach { mergedEvents[it.id] = it.delta }
            arr(json, "point_events").forEach { o ->
                val eid = o.optString("id", "")
                if (eid.isNotBlank()) mergedEvents[eid] = o.optInt("delta")
            }
            dao.clearPointEvents()
            mergedEvents.forEach { (eid, delta) ->
                dao.insertPointEvent(PointEvent(id = eid, delta = delta))
            }

            // 3) 按记录合并（updatedAt 较新者胜）
            val mergedTasks = mergeByKey(
                remote = arr(json, "tasks"),
                localKey = "id",
                localUpdatedAt = "updatedAt",
                local = dao.allTasksNow().map { t ->
                    JSONObject().apply {
                        put("id", t.id); put("date", t.date); put("subject", t.subject)
                        put("title", t.title); put("estimatedMinutes", t.estimatedMinutes)
                        put("actualMinutes", t.actualMinutes); put("isDone", t.isDone)
                        put("sortOrder", t.sortOrder); put("categoryId", t.categoryId)
                        put("difficulty", t.difficulty); put("isReview", t.isReview)
                        put("reviewStep", t.reviewStep); put("nextReview", t.nextReview)
                        put("updatedAt", t.updatedAt)
                    }
                }
            )
            dao.clearTasks()
            mergedTasks.forEach { o ->
                dao.insertTask(
                    StudyTask(
                        id = o.optLong("id"), date = o.optString("date"), subject = o.optString("subject"),
                        title = o.optString("title"), estimatedMinutes = o.optInt("estimatedMinutes"),
                        actualMinutes = o.optInt("actualMinutes"), isDone = o.optBoolean("isDone"),
                        sortOrder = o.optInt("sortOrder"), categoryId = o.optString("categoryId"),
                        difficulty = o.optInt("difficulty", 2), isReview = o.optBoolean("isReview"),
                        reviewStep = o.optInt("reviewStep"), nextReview = o.optString("nextReview"),
                        updatedAt = o.optLong("updatedAt")
                    )
                )
            }

            val mergedCats = mergeByKey(
                remote = arr(json, "categories"),
                localKey = "id",
                localUpdatedAt = "updatedAt",
                local = dao.allCategoriesNow().map { c ->
                    JSONObject().apply {
                        put("id", c.id); put("subject", c.subject); put("name", c.name)
                        put("doneCount", c.doneCount); put("totalCount", c.totalCount)
                        put("unit", c.unit); put("note", c.note); put("sortOrder", c.sortOrder)
                        put("updatedAt", c.updatedAt)
                    }
                }
            )
            dao.clearCategories()
            mergedCats.forEach { o ->
                dao.insertCategory(
                    StudyCategory(
                        id = o.optString("id"), subject = o.optString("subject"), name = o.optString("name"),
                        doneCount = o.optInt("doneCount"), totalCount = o.optInt("totalCount", 1),
                        unit = o.optString("unit", "项"), note = o.optString("note"),
                        sortOrder = o.optInt("sortOrder"), updatedAt = o.optLong("updatedAt")
                    )
                )
            }

            // 计划 / 月度目标：按记录合并
            val mergedPlans = mergeByKey(
                remote = arr(json, "plans"),
                localKey = "id",
                localUpdatedAt = "updatedAt",
                local = dao.allPlansNow().map { p ->
                    JSONObject().apply {
                        put("id", p.id); put("type", p.type); put("parentId", p.parentId)
                        put("title", p.title); put("range", p.range); put("focus", p.focus)
                        put("sortOrder", p.sortOrder); put("updatedAt", p.updatedAt)
                    }
                }
            )
            dao.clearPlans()
            mergedPlans.forEach { o ->
                dao.insertPlan(
                    PlanStage(
                        id = o.optString("id"), type = o.optString("type"), parentId = o.optString("parentId"),
                        title = o.optString("title"), range = o.optString("range"), focus = o.optString("focus"),
                        sortOrder = o.optInt("sortOrder"), updatedAt = o.optLong("updatedAt")
                    )
                )
            }
            val mergedGoals = mergeByKey(
                remote = arr(json, "plan_goals"),
                localKey = "id",
                localUpdatedAt = "updatedAt",
                local = dao.allGoalsNow().map { g ->
                    JSONObject().apply {
                        put("id", g.id); put("planId", g.planId); put("categoryId", g.categoryId)
                        put("target", g.target); put("done", g.done); put("updatedAt", g.updatedAt)
                    }
                }
            )
            dao.clearGoals()
            mergedGoals.forEach { o ->
                dao.insertGoal(
                    PlanGoal(
                        id = o.optString("id"), planId = o.optString("planId"),
                        categoryId = o.optString("categoryId"), target = o.optInt("target"),
                        done = o.optInt("done"), updatedAt = o.optLong("updatedAt")
                    )
                )
            }

            val mergedMiles = mergeByKey(
                remote = arr(json, "milestones"),
                localKey = "id",
                localUpdatedAt = "updatedAt",
                local = dao.allMilestonesNow().map { m ->
                    JSONObject().apply {
                        put("id", m.id); put("name", m.name); put("current", m.current)
                        put("target", m.target); put("icon", m.icon); put("color", m.color)
                        put("sortOrder", m.sortOrder); put("updatedAt", m.updatedAt)
                    }
                }
            )
            dao.clearMilestones()
            mergedMiles.forEach { o ->
                dao.insertMilestone(
                    Milestone(
                        id = o.optString("id"), name = o.optString("name"), current = o.optInt("current"),
                        target = o.optInt("target"), icon = o.optString("icon", "⭐"),
                        color = o.optString("color", "#FFB0D1"), sortOrder = o.optInt("sortOrder"),
                        updatedAt = o.optLong("updatedAt")
                    )
                )
            }

            val mergedRewards = mergeByKey(
                remote = arr(json, "rewards"),
                localKey = "id",
                localUpdatedAt = "updatedAt",
                local = dao.allRewardsNow().map { r ->
                    JSONObject().apply {
                        put("id", r.id); put("name", r.name); put("description", r.description)
                        put("cost", r.cost); put("icon", r.icon); put("color", r.color)
                        put("isRedeemed", r.isRedeemed); put("sortOrder", r.sortOrder)
                        put("updatedAt", r.updatedAt)
                    }
                }
            )
            dao.clearRewards()
            mergedRewards.forEach { o ->
                dao.insertReward(
                    Reward(
                        id = o.optString("id"), name = o.optString("name"), description = o.optString("description"),
                        cost = o.optInt("cost"), icon = o.optString("icon", "🎁"),
                        color = o.optString("color", "#FFE0EE"), isRedeemed = o.optBoolean("isRedeemed"),
                        sortOrder = o.optInt("sortOrder"), updatedAt = o.optLong("updatedAt")
                    )
                )
            }

            val mergedReviews = mergeByKey(
                remote = arr(json, "review_items"),
                localKey = "id",
                localUpdatedAt = "updatedAt",
                local = dao.allReviewsNow().map { r ->
                    JSONObject().apply {
                        put("id", r.id); put("subject", r.subject); put("content", r.content)
                        put("answer", r.answer); put("createdAt", r.createdAt)
                        put("dueDate", r.dueDate); put("intervalDays", r.intervalDays)
                        put("repetitions", r.repetitions); put("easeFactor", r.easeFactor)
                        put("mastery", r.mastery); put("updatedAt", r.updatedAt)
                    }
                }
            )
            dao.clearReviews()
            mergedReviews.forEach { o ->
                dao.insertReview(
                    ReviewItem(
                        id = o.optLong("id"), subject = o.optString("subject"), content = o.optString("content"),
                        answer = o.optString("answer"), createdAt = o.optLong("createdAt"),
                        dueDate = o.optString("dueDate"), intervalDays = o.optInt("intervalDays", 1),
                        repetitions = o.optInt("repetitions"), easeFactor = o.optDouble("easeFactor", 2.5),
                        mastery = o.optInt("mastery"), updatedAt = o.optLong("updatedAt")
                    )
                )
            }

            // 打卡 / 番茄 / 契约 / 留痕：只增不改的流水型数据，按 id 取并集（本地独有的也保留）
            val mergedCheckIns = unionById(arr(json, "checkins"), dao.allCheckInsNow().map { c ->
                JSONObject().apply {
                    put("id", c.id); put("date", c.date); put("note", c.note)
                    put("totalMinutes", c.totalMinutes); put("timestamp", c.timestamp)
                }
            })
            dao.clearCheckIns()
            mergedCheckIns.forEach { o ->
                dao.insertCheckIn(
                    CheckIn(
                        id = o.optLong("id"), date = o.optString("date"), note = o.optString("note"),
                        totalMinutes = o.optInt("totalMinutes"), timestamp = o.optLong("timestamp")
                    )
                )
            }
            val mergedSessions = unionById(arr(json, "pomodoro_sessions"), dao.allSessionsNow().map { s ->
                JSONObject().apply {
                    put("id", s.id); put("date", s.date); put("subject", s.subject)
                    put("minutes", s.minutes); put("completed", s.completed); put("timestamp", s.timestamp)
                }
            })
            dao.clearSessions()
            mergedSessions.forEach { o ->
                dao.insertSession(
                    PomodoroSession(
                        id = o.optLong("id"), date = o.optString("date"), subject = o.optString("subject"),
                        minutes = o.optInt("minutes"), completed = o.optBoolean("completed", true),
                        timestamp = o.optLong("timestamp")
                    )
                )
            }
            val mergedContracts = unionById(arr(json, "contracts"), dao.allContractsNow().map { c ->
                JSONObject().apply {
                    put("id", c.id); put("title", c.title); put("promise", c.promise)
                    put("reward", c.reward); put("startDate", c.startDate)
                    put("targetDays", c.targetDays); put("isActive", c.isActive)
                }
            })
            dao.clearContracts()
            mergedContracts.forEach { o ->
                dao.insertContract(
                    StudyContract(
                        id = o.optLong("id"), title = o.optString("title"), promise = o.optString("promise"),
                        reward = o.optString("reward"), startDate = o.optString("startDate"),
                        targetDays = o.optInt("targetDays", 7), isActive = o.optBoolean("isActive", true)
                    )
                )
            }
            val mergedProofs = unionById(arr(json, "proof_shots"), dao.allProofsNow().map { p ->
                JSONObject().apply {
                    put("id", p.id); put("date", p.date); put("taskTitle", p.taskTitle)
                    put("imagePath", p.imagePath); put("createdAt", p.createdAt)
                }
            })
            dao.clearProofs()
            mergedProofs.forEach { o ->
                dao.insertProof(
                    ProofShot(
                        id = o.optLong("id"), date = o.optString("date"),
                        taskTitle = o.optString("taskTitle"), imagePath = o.optString("imagePath"),
                        createdAt = o.optLong("createdAt")
                    )
                )
            }

            // 4) 设置：积分 = 基准 + 流水累加；身份保留本机
            val s = json.optJSONObject("settings")
            val localRole = dao.settingOnce()?.isSupervisor ?: false
            val setting = if (s != null && s.length() > 0) {
                val points = POINT_BASE + mergedEvents.values.sum()
                ExamSetting(
                    id = 1, targetSchool = s.optString("targetSchool"), examDate = s.optString("examDate"),
                    targetScore = s.optInt("targetScore"), dailyGoalMinutes = s.optInt("dailyGoalMinutes", 180),
                    points = points, isSupervisor = localRole,
                    loadGrowth = s.optInt("loadGrowth", 8), targetTaskCount = s.optInt("targetTaskCount", 6)
                )
            } else null
            if (setting != null) dao.saveSetting(setting)

            // 5) 清理已被墓碑标记删除的任务 / 里程碑 / 奖品 / 复习卡
            dao.deleteTombstonedTasks()
            dao.deleteTombstonedMilestones()
            dao.deleteTombstonedRewards()
            dao.deleteTombstonedReviews()

            return@withTransaction setting to json.optJSONObject("focusLive")
        }
    }

    /**
     * 按主键合并远端与本地记录：远端 updatedAt 更新则取远端，否则保留本地。
     * 返回合并后的记录列表（本地独有记录也会保留）。
     */
    private fun mergeByKey(
        remote: List<JSONObject>,
        local: List<JSONObject>,
        localKey: String,
        localUpdatedAt: String
    ): List<JSONObject> {
        val out = LinkedHashMap<String, JSONObject>()
        local.forEach { o -> out[o.optString(localKey)] = o }
        remote.forEach { o ->
            val k = o.optString(localKey)
            val cur = out[k]
            if (cur == null) {
                out[k] = o
            } else {
                val rTs = o.optLong(localUpdatedAt)
                val lTs = cur.optLong(localUpdatedAt)
                if (rTs > lTs) out[k] = o
            }
        }
        return out.values.toList()
    }

    /**
     * 纯 JSON 层面的状态合并：把 local 与 remote 按记录合并，结果用于上传云端。
     * 避免「监督者手机的旧数据覆盖学习者刚完成的任务」这类问题。
     */
    fun mergeStates(local: JSONObject, remote: JSONObject): JSONObject {
        val out = JSONObject(remote.toString())
        out.put("schema", SCHEMA)

        // 带 updatedAt 的表：按记录取较新者
        listOf(
            "tasks" to "id",
            "categories" to "id",
            "plans" to "id",
            "plan_goals" to "id",
            "milestones" to "id",
            "rewards" to "id",
            "review_items" to "id"
        ).forEach { (table, key) ->
            val merged = mergeByKey(
                remote = arr(remote, table),
                local = arr(local, table),
                localKey = key,
                localUpdatedAt = "updatedAt"
            )
            out.put(table, JSONArray().apply { merged.forEach { put(it) } })
        }

        // 只增不改的流水型表：按 id 取并集
        listOf("checkins", "pomodoro_sessions", "contracts", "proof_shots").forEach { table ->
            val map = LinkedHashMap<String, JSONObject>()
            arr(local, table).forEach { map[it.optString("id")] = it }
            arr(remote, table).forEach { map[it.optString("id")] = it }
            out.put(table, JSONArray().apply { map.values.forEach { put(it) } })
        }

        // 积分流水：按事件 id 并集（两端产生的积分都会累加）
        val events = LinkedHashMap<String, JSONObject>()
        arr(local, "point_events").forEach { events[it.optString("id")] = it }
        arr(remote, "point_events").forEach { events[it.optString("id")] = it }
        out.put("point_events", JSONArray().apply { events.values.forEach { put(it) } })

        // 墓碑：按键取较晚的删除时间
        val tombs = LinkedHashMap<String, Long>()
        arr(local, "tombstones").forEach { tombs[it.optString("key")] = it.optLong("deletedAt") }
        arr(remote, "tombstones").forEach {
            val k = it.optString("key")
            val ts = it.optLong("deletedAt")
            if (ts > (tombs[k] ?: 0L)) tombs[k] = ts
        }
        out.put("tombstones", JSONArray().apply {
            tombs.forEach { (k, ts) ->
                put(JSONObject().apply {
                    put("key", k); put("deletedAt", ts)
                })
            }
        })

        // 设置：沿用云端配置，积分由流水另行累加
        val rs = remote.optJSONObject("settings")
        val ls = local.optJSONObject("settings")
        val settings = JSONObject()
        if (rs != null) {
            rs.keys().forEach { k ->
                if (k != "points" && k != "isSupervisor") settings.put(k, rs.get(k))
            }
        }
        if (ls != null && settings.length() == 0) {
            ls.keys().forEach { k ->
                if (k != "points" && k != "isSupervisor") settings.put(k, ls.get(k))
            }
        }
        settings.put("pointsBase", POINT_BASE)
        out.put("settings", settings)

        // 专注状态：本机正在计时时以本机为准
        val lf = local.optJSONObject("focusLive")
        val rf = remote.optJSONObject("focusLive")
        val focus = if (lf != null && lf.optBoolean("running", false)) lf else (rf ?: lf)
        if (focus != null) out.put("focusLive", focus)

        return out
    }

    /** 只增不改的流水型数据：按 id 取并集 */
    private fun unionById(remote: List<JSONObject>, local: List<JSONObject>): List<JSONObject> {
        val map = LinkedHashMap<String, JSONObject>()
        local.forEach { map[it.optString("id")] = it }
        remote.forEach { map[it.optString("id")] = it }
        return map.values.toList()
    }

    /**
     * 规范化指纹：对象键排序、数组按 id 排序，排除含时间戳的 focusLive。
     * 两台设备即使记录顺序不同也能得到相同指纹，避免互相触发无限推送。
     */
    fun canonicalFingerprint(state: JSONObject): String {
        val sb = StringBuilder()
        canonicalize(state, sb)
        return sb.toString()
    }

    private fun canonicalize(value: Any?, sb: StringBuilder) {
        when (value) {
            is JSONObject -> {
                sb.append('{')
                val keys = value.keys().asSequence().filter { it != "focusLive" }.sorted().toList()
                keys.forEach { k ->
                    sb.append('"').append(k).append("\":")
                    canonicalize(value.opt(k), sb)
                    sb.append(',')
                }
                sb.append('}')
            }
            is JSONArray -> {
                sb.append('[')
                val items = (0 until value.length()).map { value.opt(it) }
                val rendered = items.map { item ->
                    val tmp = StringBuilder()
                    canonicalize(item, tmp)
                    tmp.toString()
                }.sorted()
                rendered.forEachIndexed { i, r ->
                    if (i > 0) sb.append(',')
                    sb.append(r)
                }
                sb.append(']')
            }
            null -> sb.append("null")
            else -> sb.append(value.toString())
        }
    }

    private fun arr(json: JSONObject, key: String): List<JSONObject> {
        val a = json.optJSONArray(key) ?: return emptyList()
        return (0 until a.length()).mapNotNull { a.optJSONObject(it) }
    }
}
