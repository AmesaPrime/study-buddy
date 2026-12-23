package com.example.studybuddy.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studybuddy.data.AppDatabase
import com.example.studybuddy.data.CheckIn
import com.example.studybuddy.data.CloudClient
import com.example.studybuddy.data.CloudSyncStore
import com.example.studybuddy.data.ExamSetting
import com.example.studybuddy.data.GlobalId
import com.example.studybuddy.data.Milestone
import com.example.studybuddy.data.PlanGoal
import com.example.studybuddy.data.PlanStage
import com.example.studybuddy.data.PointEvent
import com.example.studybuddy.data.PomodoroSession
import com.example.studybuddy.data.ProofShot
import com.example.studybuddy.data.ReviewItem
import com.example.studybuddy.data.Reward
import com.example.studybuddy.data.SeedData
import com.example.studybuddy.data.Tombstone
import com.example.studybuddy.data.StudyCategory
import com.example.studybuddy.data.StudyContract
import com.example.studybuddy.data.StudyTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class StudyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()

    // ---------- 基础数据流 ----------
    val todayTasks: Flow<List<StudyTask>> = dao.tasksOn(DateUtil.today())
    val allTasks: Flow<List<StudyTask>> = dao.allTasks()
    val allCategories: Flow<List<StudyCategory>> = dao.allCategories()
    val allPlans: Flow<List<PlanStage>> = dao.allPlans()
    val allGoals: Flow<List<PlanGoal>> = dao.allGoals()
    val allMilestones: Flow<List<Milestone>> = dao.allMilestones()
    val allRewards: Flow<List<Reward>> = dao.allRewards()
    val dueReviews: Flow<List<ReviewItem>> = dao.dueReviews(DateUtil.today())
    val allReviews: Flow<List<ReviewItem>> = dao.allReviews()
    val todayCheckIns: Flow<List<CheckIn>> = dao.checkInOn(DateUtil.today())
    val allCheckIns: Flow<List<CheckIn>> = dao.allCheckIns()
    val todaySessions: Flow<List<PomodoroSession>> = dao.sessionsOn(DateUtil.today())
    val allSessions: Flow<List<PomodoroSession>> = dao.allSessions()
    val allProofs: Flow<List<ProofShot>> = dao.allProofs()
    val activeContract: Flow<StudyContract?> = dao.activeContract()
    val allContracts: Flow<List<StudyContract>> = dao.allContracts()

    // ---------- 设置 / 角色 ----------
    private val _settings = MutableStateFlow(ExamSetting())
    val settings: StateFlow<ExamSetting> = _settings.asStateFlow()

    val isSupervisor: Boolean get() = _settings.value.isSupervisor

    /** 当前专注中的任务（点任务进入计时页） */
    var focusTaskId by mutableStateOf<Long?>(null)
        private set

    // ---------- 全局专注计时（按真实时间戳累加，切页不中断） ----------
    private var focusAnchorMs = 0L
    private var focusAccumSec = 0
    var focusRunning by mutableStateOf(false)
        private set
    var focusLocked by mutableStateOf(true)
    var focusElapsedSec by mutableStateOf(0)
        private set

    fun startFocus() {
        if (focusRunning) return
        focusAnchorMs = System.currentTimeMillis()
        focusRunning = true
        schedulePush(silent = true, pushFocus = true)
    }

    fun pauseFocus() {
        if (!focusRunning) return
        focusAccumSec = currentFocusSeconds()
        focusRunning = false
        focusElapsedSec = focusAccumSec
        schedulePush(silent = true, pushFocus = true)
    }

    fun currentFocusSeconds(): Int {
        val extra = if (focusRunning) ((System.currentTimeMillis() - focusAnchorMs) / 1000).toInt().coerceAtLeast(0) else 0
        return focusAccumSec + extra
    }

    fun refreshFocusSeconds() {
        focusElapsedSec = currentFocusSeconds()
    }

    fun resetFocus() {
        focusRunning = false
        focusAccumSec = 0
        focusAnchorMs = 0L
        focusElapsedSec = 0
        schedulePush(silent = true, pushFocus = true)
    }

    /** 最近一次排程/操作提示 */
    var lastMessage by mutableStateOf("")
        private set

    /** 当前排程建议（每次任务变动后刷新） */
    var advice by mutableStateOf<Scheduler.Advice?>(null)
        private set

    // ---------- 原生云同步 ----------
    val cloudClient: CloudClient = CloudClient(app)

    data class CloudStatus(val kind: String, val text: String, val loggedIn: Boolean, val phone: String = "")
    private val _cloudStatus = MutableStateFlow(
        if (cloudClient.isLoggedIn)
            CloudStatus("sync", "连接云端…", true, cloudClient.loggedInPhone ?: "")
        else CloudStatus("offline", "未登录 · 仅本机", false)
    )
    val cloudStatus: StateFlow<CloudStatus> = _cloudStatus.asStateFlow()

    /** 另一台设备正在专注的实时状态 */
    data class RemoteFocus(
        val taskName: String, val subject: String, val elapsed: Int,
        val paused: Boolean, val running: Boolean, val ts: Long
    )
    var remoteFocus by mutableStateOf<RemoteFocus?>(null)
        private set

    var focusTaskTitle by mutableStateOf("")
        private set
    var focusTaskSubject by mutableStateOf("")
        private set

    private var cloudRowId: Long? = null
    private var cloudRev: Long = 0
    @Volatile private var syncReady = false
    @Volatile private var suppressSync = false
    @Volatile private var syncing = false
    @Volatile private var pendingSync = false
    private var syncTimer: Job? = null
    private var pollJob: Job? = null
    private var heartbeatJob: Job? = null
    private var lastSyncedFingerprint: String = ""
    private var lastSyncedFocus: String = ""

    init {
        viewModelScope.launch {
            val saved = dao.settingOnce()
            if (saved != null) _settings.value = saved
            seedIfNeeded()
            refreshAdvice()
            startCloudSync()
        }
        // 监听全部本地数据表，任何页面写入都会自动触发云端推送
        viewModelScope.launch {
            merge(
                allTasks, allCategories, allPlans, allGoals, allMilestones, allRewards,
                allReviews, allCheckIns, allSessions, allProofs, allContracts, settings
            ).collect { onLocalChanged() }
        }
    }

    suspend fun refreshAdvice() {
        val categories = dao.allCategoriesNow()
        val history = buildHistory()
        val s = _settings.value
        advice = Scheduler.advice(s.examDate, categories, history, s.loadGrowth, s.targetTaskCount)
    }

    // ---------------- 首次启动写入内容库 ----------------
    private suspend fun seedIfNeeded() {
        val today = DateUtil.today()
        val hasCategories = dao.categoryCount() > 0
        if (!hasCategories) {
            dao.insertCategories(SeedData.categories)
            SeedData.months.forEach { dao.insertPlan(it) }
            dao.insertGoals(SeedData.goals)
            dao.insertMilestones(SeedData.milestones)
            dao.insertRewards(SeedData.rewards)
        }
        if (dao.taskCount() == 0) {
            val monday = DateUtil.mondayOf(today)
            val dates = (0 until 28).map { DateUtil.addDays(monday, it) }
            dao.insertTasks(SeedData.buildWeekTasks(dates, today))
            SeedData.buildWeeks(monday).forEach { dao.insertPlan(it) }
        }
        if (dao.reviewCount() == 0) {
            SeedData.buildReviews(today).forEach { dao.insertReview(it) }
        }
        if (dao.checkInCount() == 0) {
            SeedData.buildCheckIns(today, 12).forEach { dao.insertCheckIn(it) }
        }
        val setting = _settings.value
        if (setting.targetSchool.isBlank()) {
            _settings.value = setting.copy(
                id = 1,
                targetSchool = "中南林业科技大学",
                examDate = "2027-12-20",
                targetScore = 0,
                dailyGoalMinutes = 300,
                points = if (setting.points == 0) CloudSyncStore.POINT_BASE else setting.points
            )
            dao.saveSetting(_settings.value)
        }
        migratePointsToLedger()
    }

    /**
     * 升级兼容：v0.8 起积分改为「基准分 + 流水事件」累加。
     * 老版本已有的积分差额写成一条固定 id 的初始事件（幂等，多端合并不会重复累加）。
     */
    private suspend fun migratePointsToLedger() {
        if (dao.allPointEvents().isNotEmpty()) return
        val current = _settings.value.points
        val diff = current - CloudSyncStore.POINT_BASE
        if (diff == 0) return
        dao.insertPointEvent(
            PointEvent(
                id = "init-points",
                delta = diff,
                timestamp = System.currentTimeMillis()
            )
        )
        lastMessage = "积分已迁移为流水记录（+$diff）"
    }

    // ---------------- 任务 ----------------
    fun focusTask(taskId: Long?) {
        if (focusTaskId != taskId) resetFocus()
        focusTaskId = taskId
        viewModelScope.launch {
            val t = dao.taskById(taskId ?: -1L)
            focusTaskTitle = t?.title ?: ""
            focusTaskSubject = t?.subject ?: ""
        }
    }

    fun addTask(task: StudyTask) = viewModelScope.launch {
        dao.insertTask(
            task.copy(
                id = if (task.id == 0L) GlobalId.next() else task.id,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun updateTask(task: StudyTask) = viewModelScope.launch {
        dao.updateTask(task.copy(updatedAt = System.currentTimeMillis()))
        lastMessage = "任务已更新"
    }

    fun deleteTask(task: StudyTask) = viewModelScope.launch {
        if (task.isDone) syncCategoryAndGoal(task.categoryId, -1)
        dao.deleteTask(task)
        // 写墓碑，让另一台设备也删除这条任务
        dao.insertTombstone(Tombstone(key = "tasks:${task.id}"))
    }

    /** 完成 / 取消完成：任务 → 分类进度 → 月度目标 → 积分 全部联动 */
    fun toggleTask(task: StudyTask) = viewModelScope.launch {
        val newDone = !task.isDone
        dao.updateTask(task.copy(isDone = newDone, updatedAt = System.currentTimeMillis()))
        syncCategoryAndGoal(task.categoryId, if (newDone) 1 else -1)
        val gain = (if (task.isReview) 15 else 10) * (if (newDone) 1 else -1)
        adjustPoints(gain)
        refreshAdvice()
        lastMessage = if (newDone) "已完成「${task.title}」· 进度已同步" else "已取消完成 · 进度已回退"
    }

    private suspend fun syncCategoryAndGoal(categoryId: String, delta: Int) {
        if (categoryId.isBlank() || delta == 0) return
        dao.categoryById(categoryId)?.let { c ->
            dao.updateCategory(
                c.copy(
                    doneCount = (c.doneCount + delta).coerceAtLeast(0),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        dao.goalsOfCategory(categoryId).forEach { g ->
            dao.updateGoal(
                g.copy(
                    done = (g.done + delta).coerceAtLeast(0),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    // ---------------- 智能排程 ----------------
    fun aiReschedule(date: String, onDone: (String) -> Unit = {}) = viewModelScope.launch {
        val categories = dao.allCategoriesNow()
        val history = buildHistory()
        val s = _settings.value
        val planAdvice = Scheduler.advice(s.examDate, categories, history, s.loadGrowth, s.targetTaskCount)
        val tasks = dao.tasksOnNow(date)
        val plan = Scheduler.reschedule(tasks, categories, planAdvice)
        val keepIds = plan.map { it.id }.toSet()
        tasks.filter { !keepIds.contains(it.id) }.forEach {
            dao.deleteTask(it)
            dao.insertTombstone(Tombstone(key = "tasks:${it.id}"))
        }
        plan.forEachIndexed { index, t ->
            dao.updateTask(t.copy(sortOrder = index, updatedAt = System.currentTimeMillis()))
        }
        refreshAdvice()
        lastMessage = "AI 已重排 ${date}：${plan.size} 项（建议 ${planAdvice.suggestCount} 项 / ${planAdvice.targetMinutes} 分钟）"
        onDone(lastMessage)
    }

    suspend fun categoriesNow(): List<StudyCategory> = dao.allCategoriesNow()

    private suspend fun buildHistory(): List<Scheduler.HistoryPoint> {
        val from = DateUtil.addDays(DateUtil.today(), -13)
        val tasks = dao.tasksBetweenNow(from, DateUtil.today())
        return tasks.groupBy { it.date }
            .map { (d, list) ->
                Scheduler.HistoryPoint(
                    date = d,
                    count = list.count { it.isDone },
                    minutes = list.filter { it.isDone }.sumOf { it.estimatedMinutes }
                )
            }
            .sortedBy { it.date }
    }

    // ---------------- 拍照留痕 ----------------
    /** 保存一张学习留痕照片（压缩为 dataURL，可随云同步到另一台手机） */
    fun saveProof(bitmap: Bitmap, taskTitle: String) = viewModelScope.launch {
        try {
            // 缩放到最长边 480px，JPEG 质量 60，控制单张体积便于云端同步
            val maxSide = 480
            val scale = minOf(1f, maxSide.toFloat() / maxOf(bitmap.width, bitmap.height))
            val small = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else bitmap
            val out = ByteArrayOutputStream()
            small.compress(Bitmap.CompressFormat.JPEG, 60, out)
            val dataUrl = "data:image/jpeg;base64," +
                Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            dao.insertProof(
                ProofShot(
                    id = GlobalId.next(),
                    date = DateUtil.today(),
                    taskTitle = taskTitle,
                    imagePath = dataUrl
                )
            )
            lastMessage = "拍照留痕已保存 · 两部手机都能看到"
        } catch (e: Exception) {
            lastMessage = "留痕保存失败：${e.message}"
        }
    }

    /** 计时结束后把本次专注分钟写回任务 */
    fun updateTaskMinutes(task: StudyTask, minutes: Int) = viewModelScope.launch {
        dao.updateTask(task.copy(actualMinutes = minutes, updatedAt = System.currentTimeMillis()))
    }

    /** 监督者远程指派任务 */
    fun addTaskOn(
        date: String,
        title: String,
        minutes: Int,
        subject: String,
        categoryId: String
    ) = viewModelScope.launch {
        val order = dao.tasksOnNow(date).size
        dao.insertTask(
            StudyTask(
                id = GlobalId.next(),
                date = date,
                subject = subject,
                title = title,
                estimatedMinutes = minutes,
                isDone = false,
                sortOrder = order,
                categoryId = categoryId,
                difficulty = 2
            )
        )
        refreshAdvice()
        lastMessage = "已指派任务到 $date · ${title.trim()}"
    }

    /** 本周学习报告（纯文本，可复制） */
    suspend fun buildWeeklyReport(): String {
        val today = DateUtil.today()
        val from = DateUtil.addDays(today, -6)
        val tasks = dao.tasksBetweenNow(from, today)
        val done = tasks.count { it.isDone }
        val minutes = tasks.filter { it.isDone }.sumOf { it.estimatedMinutes }
        val perSubject = tasks.groupBy { it.subject }
            .map { (s, l) -> "$s ${l.count { it.isDone }}/${l.size}" }
            .joinToString("   ")
        val todaySessions = dao.sessionsOnNow(today)
        val catSum = categoriesNow().sumOf { it.doneCount }
        return buildString {
            appendLine("考研督学 · 本周学习报告")
            appendLine("统计区间：$from ~ $today")
            appendLine("完成任务：$done / ${tasks.size}")
            appendLine("任务时长：$minutes 分钟")
            appendLine("分科目进度：$perSubject")
            appendLine("今日番茄：${todaySessions.size} 个")
            appendLine("累计知识点：$catSum 个")
            append("生成时间：$today")
        }
    }

    fun clearMessage() {
        lastMessage = ""
    }

    // ---------------- 学习种类 ----------------
    fun saveCategory(category: StudyCategory) = viewModelScope.launch {
        dao.insertCategory(category.copy(updatedAt = System.currentTimeMillis()))
    }

    fun deleteCategory(category: StudyCategory) = viewModelScope.launch {
        dao.deleteCategory(category)
        dao.insertTombstone(Tombstone(key = "categories:${category.id}"))
    }

    fun savePlan(plan: PlanStage) = viewModelScope.launch {
        dao.insertPlan(plan.copy(updatedAt = System.currentTimeMillis()))
    }

    /** 模板导入：重建学习种类 + 月度航道 + 周计划（仅监督人使用） */
    fun importTemplate(kind: String, onDone: (String) -> Unit = {}) = viewModelScope.launch {
        val cats = when (kind) {
            "en" -> SeedData.categories.filter { it.subject == SeedData.SUB_EN }
            "eco" -> SeedData.categories.filter { it.subject == SeedData.SUB_ECO }
            "agr" -> SeedData.categories.filter { it.subject == SeedData.SUB_AGR }
            "po" -> SeedData.categories.filter { it.subject == SeedData.SUB_PO }
            else -> SeedData.categories
        }
        dao.insertCategories(cats)
        if (kind == "all") {
            SeedData.months.forEach { dao.insertPlan(it) }
            SeedData.buildWeeks(DateUtil.mondayOf(DateUtil.today())).forEach { dao.insertPlan(it) }
            dao.insertGoals(SeedData.goals)
        }
        refreshAdvice()
        val msg = "已导入：${cats.size} 个学习种类" + if (kind == "all") " + 5 个月航道 + 周计划" else ""
        lastMessage = msg
        onDone(msg)
    }

    // ---------------- 月度目标 ----------------
    fun saveGoal(goal: PlanGoal) = viewModelScope.launch {
        dao.updateGoal(goal.copy(updatedAt = System.currentTimeMillis()))
    }

    // ---------------- 里程碑 / 奖品 ----------------
    fun saveMilestone(m: Milestone) = viewModelScope.launch {
        dao.insertMilestone(m.copy(updatedAt = System.currentTimeMillis()))
    }

    fun deleteMilestone(m: Milestone) = viewModelScope.launch {
        dao.deleteMilestone(m)
        dao.insertTombstone(Tombstone(key = "milestones:${m.id}"))
    }

    fun saveReward(r: Reward) = viewModelScope.launch {
        dao.insertReward(r.copy(updatedAt = System.currentTimeMillis()))
    }

    fun deleteReward(r: Reward) = viewModelScope.launch {
        dao.deleteReward(r)
        dao.insertTombstone(Tombstone(key = "rewards:${r.id}"))
    }

    /** 兑换奖品（扣积分） */
    fun redeem(reward: Reward, onResult: (String) -> Unit = {}) = viewModelScope.launch {
        if (reward.isRedeemed) {
            onResult("已经兑换过啦")
            return@launch
        }
        if (_settings.value.points < reward.cost) {
            onResult("积分不够，再加油鸭")
            return@launch
        }
        dao.updateReward(reward.copy(isRedeemed = true, updatedAt = System.currentTimeMillis()))
        adjustPoints(-reward.cost)
        onResult("已兑换「${reward.name}」· 扣 ${reward.cost} 分")
    }

    fun adjustPoints(delta: Int) {
        if (delta == 0) return
        viewModelScope.launch {
            // 记录一条积分流水（全局唯一 id），多设备并发时按事件累加而不是互相覆盖
            dao.insertPointEvent(
                PointEvent(
                    id = "pe_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(8)}",
                    delta = delta
                )
            )
            val total = CloudSyncStore.POINT_BASE + dao.allPointEvents().sumOf { it.delta }
            _settings.value = _settings.value.copy(points = total)
            dao.saveSetting(_settings.value)
        }
    }

    fun setSupervisor(flag: Boolean) {
        _settings.value = _settings.value.copy(isSupervisor = flag)
        viewModelScope.launch { dao.saveSetting(_settings.value) }
    }

    fun saveSetting(s: ExamSetting) = viewModelScope.launch {
        _settings.value = s
        dao.saveSetting(s)
    }

    // ---------------- 复习（SM-2 简化算法） ----------------
    fun addReview(item: ReviewItem) = viewModelScope.launch {
        dao.insertReview(item.copy(id = if (item.id == 0L) GlobalId.next() else item.id))
    }
    fun deleteReview(item: ReviewItem) = viewModelScope.launch {
        dao.deleteReview(item)
        dao.insertTombstone(Tombstone(key = "review_items:${item.id}"))
    }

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
                dueDate = DateUtil.addDays(DateUtil.today(), interval),
                updatedAt = System.currentTimeMillis()
            )
        )
        val gain = when (result) {
            ReviewResult.KNOWN -> 15
            ReviewResult.FUZZY -> 8
            ReviewResult.FORGOT -> 3
        }
        adjustPoints(gain)
        lastMessage = when (result) {
            ReviewResult.KNOWN -> "记住啦！下次 +${interval} 天 · +$gain 分"
            ReviewResult.FUZZY -> "有点模糊，下次 +${interval} 天 · +$gain 分"
            ReviewResult.FORGOT -> "没关系，明天再来一次 · +$gain 分"
        }
    }

    /** 复习自评入口（0 忘了 / 1 模糊 / 2 认识） */
    fun rateReview(item: ReviewItem, choice: Int) {
        val result = when (choice) {
            2 -> ReviewResult.KNOWN
            1 -> ReviewResult.FUZZY
            else -> ReviewResult.FORGOT
        }
        review(item, result)
    }

    // ---------------- 打卡 / 专注 / 契约 ----------------
    fun checkIn(minutes: Int, note: String) = viewModelScope.launch {
        dao.insertCheckIn(
            CheckIn(
                id = GlobalId.next(),
                date = DateUtil.today(),
                note = note,
                totalMinutes = minutes
            )
        )
    }

    fun addSession(session: PomodoroSession) = viewModelScope.launch {
        dao.insertSession(session.copy(id = if (session.id == 0L) GlobalId.next() else session.id))
    }
    fun deleteSession(session: PomodoroSession) = viewModelScope.launch { dao.deleteSession(session) }

    fun saveContract(contract: StudyContract) = viewModelScope.launch { dao.insertContract(contract) }
    fun finishContract(contract: StudyContract) = viewModelScope.launch {
        dao.updateContract(contract.copy(isActive = false))
    }

    // ================= 原生云同步调度 =================

    private fun currentFocusLiveJson(): JSONObject = JSONObject().apply {
        put("taskName", focusTaskTitle)
        put("subject", focusTaskSubject)
        put("elapsed", currentFocusSeconds())
        put("paused", !focusRunning && focusAccumSec > 0)
        put("running", focusRunning)
        put("ts", System.currentTimeMillis())
    }

    private fun applyRemoteFocus(fl: JSONObject?) {
        if (fl == null) { remoteFocus = null; return }
        if (focusRunning) return // 本机正在计时，以本机为准
        val running = fl.optBoolean("running", false)
        remoteFocus = if (running) RemoteFocus(
            taskName = fl.optString("taskName"),
            subject = fl.optString("subject"),
            elapsed = fl.optInt("elapsed"),
            paused = fl.optBoolean("paused"),
            running = true,
            ts = fl.optLong("ts")
        ) else null
    }

    /** 业务状态指纹：排除含时间戳的 focusLive，避免心跳造成两端无限互相推送 */
    private fun fingerprint(state: JSONObject): String = CloudSyncStore.canonicalFingerprint(state)

    private fun status(kind: String, text: String) {
        _cloudStatus.value = CloudStatus(kind, text, cloudClient.isLoggedIn, cloudClient.loggedInPhone ?: "")
    }

    private fun onLocalChanged() {
        if (!syncReady || suppressSync) return
        schedulePush(silent = false)
    }

    private fun schedulePush(silent: Boolean, pushFocus: Boolean = false) {
        if (!syncReady || !cloudClient.isLoggedIn || suppressSync) return
        syncTimer?.cancel()
        if (!silent) status("sync", "同步中…")
        syncTimer = viewModelScope.launch {
            delay(350)
            syncTimer = null
            pushState(pushFocus)
        }
    }

    private suspend fun pushState(pushFocus: Boolean = false) {
        if (syncing) { pendingSync = true; return }
        syncing = true
        try {
            val localState = withContext(Dispatchers.IO) {
                CloudSyncStore.pack(dao, currentFocusLiveJson())
            }
            val cur = withContext(Dispatchers.IO) { cloudClient.selectState() }
            if (!cur.ok) { status("error", cur.error ?: "同步失败"); return }
            val row = cur.data

            // 与云端当前内容合并后再上传，避免用旧数据覆盖另一台设备的新改动
            val state = if (row == null) localState
            else CloudSyncStore.mergeStates(localState, row.state)

            val fp = fingerprint(state)
            val focus = state.optJSONObject("focusLive")?.toString() ?: ""
            if (row != null && fp == lastSyncedFingerprint &&
                (!pushFocus || focus == lastSyncedFocus)
            ) return

            if (row == null) {
                val ins = withContext(Dispatchers.IO) { cloudClient.insertState(state) }
                if (!ins.ok) { status("error", ins.error ?: "初始化云端失败"); return }
                cloudRowId = ins.data?.id
                cloudRev = ins.data?.rev ?: 1L
            } else {
                cloudRowId = row.id
                var rev = row.rev
                var upd = withContext(Dispatchers.IO) { cloudClient.updateState(row.id, rev, state) }
                if (!upd.ok && upd.error == "CONFLICT") {
                    val again = withContext(Dispatchers.IO) { cloudClient.selectState() }
                    if (again.ok && again.data != null) {
                        val merged = CloudSyncStore.mergeStates(localState, again.data.state)
                        rev = again.data.rev
                        upd = withContext(Dispatchers.IO) { cloudClient.updateState(again.data.id, rev, merged) }
                    }
                }
                if (!upd.ok) { status("error", upd.error ?: "上传失败"); return }
                cloudRev = upd.data ?: (rev + 1)
            }
            lastSyncedFingerprint = fp
            lastSyncedFocus = focus
            status("ok", "已同步 · 实时")
        } catch (e: Exception) {
            status("error", "同步异常：${e.message}")
        } finally {
            syncing = false
            if (pendingSync) {
                pendingSync = false
                schedulePush(silent = true)
            }
        }
    }

    private suspend fun pullState() {
        val res = withContext(Dispatchers.IO) { cloudClient.selectState() }
        if (!res.ok) { status("error", res.error ?: "读取云端失败"); return }
        val row = res.data
        if (row == null) {
            syncReady = true
            pushState()
            return
        }
        cloudRowId = row.id
        cloudRev = row.rev
        // 合并远端与本地后再落库，避免用远端旧数据覆盖本地刚做的改动
        val localState = withContext(Dispatchers.IO) {
            CloudSyncStore.pack(dao, currentFocusLiveJson())
        }
        val merged = CloudSyncStore.mergeStates(localState, row.state)
        val (setting, fl) = CloudSyncStore.apply(AppDatabase.get(getApplication()), dao, merged)
        if (setting != null) _settings.value = setting
        applyRemoteFocus(fl)
        lastSyncedFingerprint = fingerprint(merged)
        lastSyncedFocus = merged.optJSONObject("focusLive")?.toString() ?: ""
        suppressSync = true
        try {
            refreshAdvice()
            delay(200) // 等待 Room Flow 的回环发射完成
        } finally {
            suppressSync = false
        }
        syncReady = true
        // 合并后的结果若与云端不同（例如本地有更新的数据），回传一次
        if (fingerprint(merged) != fingerprint(row.state)) pushState()
    }

    private suspend fun startCloudSync() {
        if (!cloudClient.isLoggedIn) return
        syncReady = false
        status("sync", "正在加载云端数据…")
        pullState()
        if (!syncReady) return
        startPolling()
        startHeartbeat()
        status("ok", "已同步 · 实时")
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(1200)
                if (!syncReady || syncing || syncTimer?.isActive == true) continue
                val probe = withContext(Dispatchers.IO) { cloudClient.probeRev() }
                if (!probe.ok) continue
                val remoteRev = probe.data ?: continue
                if (remoteRev <= cloudRev) continue
                val res = withContext(Dispatchers.IO) { cloudClient.selectState() }
                if (!res.ok || res.data == null) continue
                val row = res.data
                cloudRowId = row.id
                cloudRev = row.rev
                val fp = fingerprint(row.state)
                // 业务数据未变（仅对方专注心跳）时，只更新专注提示，不重建本地表
                if (fp == lastSyncedFingerprint) {
                    applyRemoteFocus(row.state.optJSONObject("focusLive"))
                    status("ok", "已同步 · 实时")
                    continue
                }
                suppressSync = true
                try {
                    // 同样按记录合并，避免远端旧数据覆盖本地新改动
                    val localState = withContext(Dispatchers.IO) {
                        CloudSyncStore.pack(dao, currentFocusLiveJson())
                    }
                    val merged = CloudSyncStore.mergeStates(localState, row.state)
                    val (setting, fl) = CloudSyncStore.apply(AppDatabase.get(getApplication()), dao, merged)
                    if (setting != null) _settings.value = setting
                    applyRemoteFocus(fl)
                    lastSyncedFingerprint = fingerprint(merged)
                    lastSyncedFocus = merged.optJSONObject("focusLive")?.toString() ?: ""
                    refreshAdvice()
                    delay(200)
                } finally {
                    suppressSync = false
                }
                status("ok", "已同步 · 实时")
            }
        }
    }

    /** 专注期间每 2 秒静默推送实时计时，另一端可看到「正在学…」 */
    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = viewModelScope.launch {
            while (isActive) {
                delay(2000)
                if (focusRunning) schedulePush(silent = true, pushFocus = true)
            }
        }
    }

    fun sendCloudOtp(phone: String, onResult: (Boolean, String, String, Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val r = cloudClient.sendOtp(phone)
            withContext(Dispatchers.Main) {
                onResult(r.ok, r.data?.first ?: "", r.error ?: "", r.data?.second ?: false)
            }
        }
    }

    fun verifyCloudOtp(
        phone: String, verificationId: String, code: String, isExistingUser: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val r = cloudClient.verifyAndLogin(phone, verificationId, code, isExistingUser)
            withContext(Dispatchers.Main) {
                if (r.ok) {
                    startCloudSync()
                    onResult(true, "")
                } else onResult(false, r.error ?: "登录失败")
            }
        }
    }

    fun logoutCloud() {
        cloudClient.logout()
        syncReady = false
        suppressSync = false
        pollJob?.cancel()
        heartbeatJob?.cancel()
        syncTimer?.cancel()
        cloudRowId = null
        cloudRev = 0
        lastSyncedFingerprint = ""
        lastSyncedFocus = ""
        remoteFocus = null
        status("offline", "未登录 · 仅本机")
        lastMessage = "已退出云同步"
    }

    fun syncNow() {
        viewModelScope.launch {
            if (syncReady) pushState() else startCloudSync()
        }
    }

    private data class Quad(val a: Int, val b: Int, val c: Double, val d: Int)
}

enum class ReviewResult { KNOWN, FUZZY, FORGOT }
