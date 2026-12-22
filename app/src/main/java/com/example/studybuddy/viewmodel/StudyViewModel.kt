package com.example.studybuddy.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.studybuddy.data.AppDatabase
import com.example.studybuddy.data.CheckIn
import com.example.studybuddy.data.ExamSetting
import com.example.studybuddy.data.Milestone
import com.example.studybuddy.data.PlanGoal
import com.example.studybuddy.data.PlanStage
import com.example.studybuddy.data.PomodoroSession
import com.example.studybuddy.data.ReviewItem
import com.example.studybuddy.data.Reward
import com.example.studybuddy.data.SeedData
import com.example.studybuddy.data.StudyCategory
import com.example.studybuddy.data.StudyContract
import com.example.studybuddy.data.StudyTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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
    val activeContract: Flow<StudyContract?> = dao.activeContract()
    val allContracts: Flow<List<StudyContract>> = dao.allContracts()

    // ---------- 设置 / 角色 ----------
    private val _settings = MutableStateFlow(ExamSetting())
    val settings: StateFlow<ExamSetting> = _settings.asStateFlow()

    val isSupervisor: Boolean get() = _settings.value.isSupervisor

    /** 当前专注中的任务（点任务进入计时页） */
    var focusTaskId by mutableStateOf<Long?>(null)
        private set

    /** 最近一次排程/操作提示 */
    var lastMessage by mutableStateOf("")
        private set

    /** 当前排程建议（每次任务变动后刷新） */
    var advice by mutableStateOf<Scheduler.Advice?>(null)
        private set

    init {
        viewModelScope.launch {
            val saved = dao.settingOnce()
            if (saved != null) _settings.value = saved
        }
        viewModelScope.launch { seedIfNeeded() }
        viewModelScope.launch { refreshAdvice() }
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
                points = if (setting.points == 0) 1280 else setting.points
            )
            dao.saveSetting(_settings.value)
        }
    }

    // ---------------- 任务 ----------------
    fun focusTask(taskId: Long?) {
        focusTaskId = taskId
    }

    fun addTask(task: StudyTask) = viewModelScope.launch { dao.insertTask(task) }

    fun updateTask(task: StudyTask) = viewModelScope.launch {
        dao.updateTask(task)
        lastMessage = "任务已更新"
    }

    fun deleteTask(task: StudyTask) = viewModelScope.launch {
        if (task.isDone) syncCategoryAndGoal(task.categoryId, -1)
        dao.deleteTask(task)
    }

    /** 完成 / 取消完成：任务 → 分类进度 → 月度目标 → 积分 全部联动 */
    fun toggleTask(task: StudyTask) = viewModelScope.launch {
        val newDone = !task.isDone
        dao.updateTask(task.copy(isDone = newDone))
        syncCategoryAndGoal(task.categoryId, if (newDone) 1 else -1)
        val gain = (if (task.isReview) 15 else 10) * (if (newDone) 1 else -1)
        adjustPoints(gain)
        refreshAdvice()
        lastMessage = if (newDone) "已完成「${task.title}」· 进度已同步" else "已取消完成 · 进度已回退"
    }

    private suspend fun syncCategoryAndGoal(categoryId: String, delta: Int) {
        if (categoryId.isBlank() || delta == 0) return
        dao.categoryById(categoryId)?.let { c ->
            dao.updateCategory(c.copy(doneCount = (c.doneCount + delta).coerceAtLeast(0)))
        }
        dao.goalsOfCategory(categoryId).forEach { g ->
            dao.updateGoal(g.copy(done = (g.done + delta).coerceAtLeast(0)))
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
        tasks.filter { !keepIds.contains(it.id) }.forEach { dao.deleteTask(it) }
        plan.forEachIndexed { index, t -> dao.updateTask(t.copy(sortOrder = index)) }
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

    // ---------------- 学习种类 ----------------
    fun saveCategory(category: StudyCategory) = viewModelScope.launch {
        dao.insertCategory(category)
    }

    fun deleteCategory(category: StudyCategory) = viewModelScope.launch {
        dao.deleteCategory(category)
    }

    fun savePlan(plan: PlanStage) = viewModelScope.launch { dao.insertPlan(plan) }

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
    fun saveGoal(goal: PlanGoal) = viewModelScope.launch { dao.updateGoal(goal) }

    // ---------------- 里程碑 / 奖品 ----------------
    fun saveMilestone(m: Milestone) = viewModelScope.launch { dao.insertMilestone(m) }

    fun deleteMilestone(m: Milestone) = viewModelScope.launch { dao.deleteMilestone(m) }

    fun saveReward(r: Reward) = viewModelScope.launch { dao.insertReward(r) }

    fun deleteReward(r: Reward) = viewModelScope.launch { dao.deleteReward(r) }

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
        dao.updateReward(reward.copy(isRedeemed = true))
        adjustPoints(-reward.cost)
        onResult("已兑换「${reward.name}」· 扣 ${reward.cost} 分")
    }

    fun adjustPoints(delta: Int) {
        val next = (_settings.value.points + delta).coerceAtLeast(0)
        _settings.value = _settings.value.copy(points = next)
        viewModelScope.launch { dao.saveSetting(_settings.value) }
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
    fun addReview(item: ReviewItem) = viewModelScope.launch { dao.insertReview(item) }
    fun deleteReview(item: ReviewItem) = viewModelScope.launch { dao.deleteReview(item) }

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
                dueDate = DateUtil.addDays(DateUtil.today(), interval)
            )
        )
    }

    // ---------------- 打卡 / 专注 / 契约 ----------------
    fun checkIn(minutes: Int, note: String) = viewModelScope.launch {
        dao.insertCheckIn(CheckIn(date = DateUtil.today(), note = note, totalMinutes = minutes))
    }

    fun addSession(session: PomodoroSession) = viewModelScope.launch { dao.insertSession(session) }
    fun deleteSession(session: PomodoroSession) = viewModelScope.launch { dao.deleteSession(session) }

    fun saveContract(contract: StudyContract) = viewModelScope.launch { dao.insertContract(contract) }
    fun finishContract(contract: StudyContract) = viewModelScope.launch {
        dao.updateContract(contract.copy(isActive = false))
    }

    private data class Quad(val a: Int, val b: Int, val c: Double, val d: Int)
}

enum class ReviewResult { KNOWN, FUZZY, FORGOT }
