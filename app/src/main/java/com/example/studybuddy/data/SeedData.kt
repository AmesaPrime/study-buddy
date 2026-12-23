package com.example.studybuddy.data

import com.example.studybuddy.viewmodel.DateUtil

/**
 * 初始内容库：科目 → 学习种类 → 每月航道 + 本周任务模板
 * 首次启动时写入数据库，之后不再重复写入。
 */
object SeedData {

    const val SUB_EN = "英语二"
    const val SUB_ECO = "865 经济学"
    const val SUB_AGR = "342 农学"
    const val SUB_PO = "政治"

    // ---------------- 学习种类（进度条） ----------------
    val categories = listOf(
        StudyCategory("en-word", SUB_EN, "单词背诵（核心词 5500）", 1120, 1650, "词", "新词30+复习20/天", 0),
        StudyCategory("en-video", SUB_EN, "颉斌斌 · 阅读方法视频", 9, 20, "讲", "先题后文+定位法", 1),
        StudyCategory("en-reading", SUB_EN, "阅读真题刷题（2010-2026）", 8, 36, "篇", "强化期主攻", 2),
        StudyCategory("en-sentence", SUB_EN, "长难句拆解", 42, 120, "句", "每天2句", 3),
        StudyCategory("en-writing", SUB_EN, "作文真题背诵（大小作文）", 0, 20, "篇", "11 月启动", 4),
        StudyCategory("en-trans", SUB_EN, "翻译练习", 0, 20, "段", "7 月后开始", 5),
        StudyCategory("en-new", SUB_EN, "新题型 · 完形", 0, 15, "篇", "10 月后再开", 6),
        StudyCategory("en-mock", SUB_EN, "整套真题模考", 0, 8, "套", "11-12 月 14:00-17:00", 7),
        StudyCategory("eco-micro1", SUB_ECO, "微观 · 需求供给与消费者理论", 13, 18, "知识点", "第 1-3 章", 8),
        StudyCategory("eco-micro2", SUB_ECO, "微观 · 生产与成本理论", 8, 20, "知识点", "第 4-5 章", 9),
        StudyCategory("eco-micro3", SUB_ECO, "微观 · 市场结构与博弈论", 0, 25, "知识点", "第 6-9 章", 10),
        StudyCategory("eco-macro1", SUB_ECO, "宏观 · 国民收入与 IS-LM", 0, 20, "知识点", "第 1-4 章", 11),
        StudyCategory("eco-macro2", SUB_ECO, "宏观 · 政策与经济增长", 0, 18, "知识点", "第 5-8 章", 12),
        StudyCategory("agr-soc", SUB_AGR, "农村社会学 · 考点背诵", 7, 12, "考点", "第一部分", 13),
        StudyCategory("agr-dev", SUB_AGR, "发展经济学 · 简答 21 天冲关", 78, 156, "题", "Day 1-18", 14),
        StudyCategory("agr-eco", SUB_AGR, "农业经济学 · 考点背诵", 6, 50, "考点", "供需/要素/农产品市场", 15),
        StudyCategory("po-marx", SUB_PO, "马原 · 强化课+1000题", 0, 40, "题", "7 月启动", 16)
    )

    // ---------------- 月（航道层） ----------------
    val months = listOf(
        PlanStage("m1", "month", "", "12-2 月 · 基础起步", "2026/12 - 2027/02",
            "英语打地基，专业课过第一遍，养成每天坐下来习惯", 0),
        PlanStage("m2", "month", "", "3-6 月 · 基础巩固", "2027/03 - 2027/06",
            "真题精读 + 专业课第二轮，开始成体系做笔记", 1),
        PlanStage("m3", "month", "", "7-8 月 · 强化（政治启动）", "2027/07 - 2027/08",
            "政治开课 + 英语真题 + 专业课背诵强度上来", 2),
        PlanStage("m4", "month", "", "9-10 月 · 专项突破", "2027/09 - 2027/10",
            "弱科专项 + 新题型完形 + 作文启动", 3),
        PlanStage("m5", "month", "", "11-12 月 · 冲刺模考", "2027/11 - 2027/12",
            "套卷模考 + 肖四肖八 + 作文模板 + 考前点题", 4)
    )

    val monthDirections = mapOf(
        "m1" to listOf("英语 核心词 List1-10 + 长难句入门", "865 微观第1-5章", "342 农村社会学 + 发展经济学", "政治 不排"),
        "m2" to listOf("英语 真题阅读精读", "865 微观第6-9章 + 宏观第2-4章", "342 农业经济学 + 简答二刷", "政治 每周1h时政"),
        "m3" to listOf("英语 整套真题 + 翻译", "865 宏观第5-8章 + 计算题", "342 三部分背诵轮转", "政治 马原/毛中特+1000题"),
        "m4" to listOf("英语 新题型/完形 + 作文", "865 真题计算专项", "342 背诵默写 + 论述题", "政治 史纲思修"),
        "m5" to listOf("英语 整套模考 + 作文背诵", "865 背诵默写 + 计算保温", "342 全部考点循环", "政治 肖四肖八 + 时政")
    )

    val goals = listOf(
        PlanGoal("m1:en-word", "m1", "en-word", 240, 180),
        PlanGoal("m1:eco-micro1", "m1", "eco-micro1", 18, 13),
        PlanGoal("m1:agr-soc", "m1", "agr-soc", 12, 7),
        PlanGoal("m2:en-reading", "m2", "en-reading", 20, 8),
        PlanGoal("m2:eco-micro3", "m2", "eco-micro3", 25, 0),
        PlanGoal("m2:agr-eco", "m2", "agr-eco", 30, 6),
        PlanGoal("m3:po-marx", "m3", "po-marx", 40, 0),
        PlanGoal("m3:en-video", "m3", "en-video", 20, 9),
        PlanGoal("m3:en-trans", "m3", "en-trans", 12, 0),
        PlanGoal("m4:en-new", "m4", "en-new", 15, 0),
        PlanGoal("m4:en-writing", "m4", "en-writing", 20, 0),
        PlanGoal("m5:en-mock", "m5", "en-mock", 8, 0)
    )

    // ---------------- 里程碑 ----------------
    val milestones = listOf(
        Milestone("ms1", "背诵100词", 1120, 100, "📖", "#FFB0D1", 0),
        Milestone("ms2", "连续7天", 12, 7, "🔥", "#8B9BFF", 1),
        Milestone("ms3", "学习50小时", 68, 50, "⏱", "#7FE0C8", 2),
        Milestone("ms4", "完美完成一周", 1, 1, "✅", "#C0AAFA", 3),
        Milestone("ms5", "复习100次", 86, 100, "🔁", "#FFD97A", 4),
        Milestone("ms6", "单词1000", 1120, 1000, "📚", "#8B9BFF", 5),
        Milestone("ms7", "任务100个", 74, 100, "🎯", "#C0AAFA", 6),
        Milestone("ms8", "真题刷50篇", 8, 50, "📝", "#7FE0C8", 7),
        Milestone("ms9", "连续30天", 12, 30, "🌅", "#FFB0D1", 8),
        Milestone("ms10", "单日专注8h", 5, 8, "⚡", "#FFD97A", 9),
        Milestone("ms11", "知识点300", 186, 300, "🧠", "#8B9BFF", 10),
        Milestone("ms12", "成功上岸", 5, 100, "🎓", "#C0AAFA", 11)
    )

    // ---------------- 积分兑换奖品 ----------------
    val rewards = listOf(
        Reward("r1", "粉色发夹 30 件套装", "少女心日系头饰 · 参考价 <20 元", 80, "🎀", "#FFE0EE", false, 0),
        Reward("r2", "蝴蝶胸针礼盒", "丝绒礼盒 · 参考价 27.8 元", 120, "🦋", "#E4E0FF", false, 1),
        Reward("r3", "淡水珍珠耳环", "小巧百搭 · 参考价 30 元", 150, "✨", "#FFF0D6", false, 2),
        Reward("r4", "Loopy 抱枕 / U 型枕", "粉色可爱 · 参考价 35-40 元", 180, "🧸", "#FFE4F0", false, 3),
        Reward("r5", "中国风手账礼盒", "女生文具套装 · 参考价 29.9 元", 130, "📔", "#DFF5EC", false, 4),
        Reward("r6", "金榜题名御守挂件", "开运祝福 · 参考价 12.8 元", 50, "🏅", "#E8E4FF", false, 5)
    )

    // ---------------- 任务模板 ----------------
    data class Tpl(
        val categoryId: String,
        val subject: String,
        val title: String,
        val minutes: Int,
        val difficulty: Int = 2,
        val isReview: Boolean = false,
        val reviewStep: Int = 0,
        val nextReview: String = ""
    )

    val templates = listOf(
        Tpl("en-word", SUB_EN, "核心词 · List 1 新词 30 个", 28, 1),
        Tpl("en-word", SUB_EN, "核心词 · List 2 新词 30 个", 26, 1),
        Tpl("en-word", SUB_EN, "复习词 · 旧词回顾 20 个", 15, 1),
        Tpl("en-word", SUB_EN, "核心词 List 1", 18, 1, true, 2, "+4天"),
        Tpl("en-sentence", SUB_EN, "长难句 · 2010 Text1 划线句 2 句", 25, 2),
        Tpl("en-sentence", SUB_EN, "长难句 · 2010 Text2 划线句 2 句", 22, 2),
        Tpl("en-reading", SUB_EN, "阅读真题 · 2010 Text1 精读", 45, 3),
        Tpl("en-video", SUB_EN, "颉斌斌阅读方法 · 第 9 讲", 30, 2),
        Tpl("eco-micro1", SUB_ECO, "微观 · 稀缺（必背★）", 12, 1),
        Tpl("eco-micro1", SUB_ECO, "微观 · 需求函数与需求曲线", 35, 2),
        Tpl("eco-micro1", SUB_ECO, "微观 · 供给函数与供给曲线", 30, 2),
        Tpl("eco-micro1", SUB_ECO, "微观 · 均衡价格与均衡数量", 32, 2),
        Tpl("eco-micro2", SUB_ECO, "微观 · 生产者与生产函数", 34, 3),
        Tpl("eco-micro2", SUB_ECO, "微观 · 成本函数与短期成本", 32, 3),
        Tpl("eco-micro3", SUB_ECO, "微观 · 经济学的分析方法（★★★）", 35, 3),
        Tpl("eco-micro2", SUB_ECO, "需求的价格弹性", 28, 3, true, 1, "+2天"),
        Tpl("agr-soc", SUB_AGR, "农村社会学 · 概念与对象", 30, 2),
        Tpl("agr-soc", SUB_AGR, "农村社会学 · 农民与农村社会", 28, 2),
        Tpl("agr-dev", SUB_AGR, "发展经济学 · Day10 简答题", 25, 2),
        Tpl("agr-dev", SUB_AGR, "发展经济学 · 简答题", 20, 2, true, 3, "+6天"),
        Tpl("agr-eco", SUB_AGR, "农产品市场的概念、内涵与类型", 21, 2),
        Tpl("agr-eco", SUB_AGR, "农产品现货市场的概念、特点、功能与作用", 25, 2),
        Tpl("agr-eco", SUB_AGR, "农业土地资源的特性和土地报酬递减规律", 30, 3),
        Tpl("po-marx", SUB_PO, "时政 · 每周 1h", 60, 1)
    )

    /** 本周 7 天的任务 */
    fun buildWeekTasks(dates: List<String>, today: String): List<StudyTask> {
        val out = mutableListOf<StudyTask>()
        dates.forEachIndexed { dayIndex, date ->
            val count = when (dayIndex % 3) {
                0 -> 6
                1 -> 7
                else -> 5
            }
            for (k in 0 until count) {
                val tpl = templates[(dayIndex * 5 + k * 3) % templates.size]
                val done = when {
                    date < today -> (k % 5 != 0)
                    date == today -> (k % 3 == 0)
                    else -> false
                }
                out.add(
                    StudyTask(
                        id = stableId("task", date, k),
                        date = date,
                        subject = tpl.subject,
                        title = tpl.title,
                        estimatedMinutes = tpl.minutes,
                        actualMinutes = if (done) tpl.minutes else 0,
                        isDone = done,
                        sortOrder = k,
                        categoryId = tpl.categoryId,
                        difficulty = tpl.difficulty,
                        isReview = tpl.isReview,
                        reviewStep = tpl.reviewStep,
                        nextReview = tpl.nextReview
                    )
                )
            }
        }
        return out
    }

    /** 从本周开始往后若干周（覆盖到 12 月冲刺） */
    fun buildWeeks(startMonday: String): List<PlanStage> {
        val focuses = listOf(
            "单词 List1-2 + 微观需求供给 + 342 农村社会学",
            "单词 List3-4 + 微观生产与成本 + 342 发展经济学",
            "单词 List5-8 + 微观消费者理论 + 342 简答 Day19+",
            "真题精读起步 + 微观市场结构与博弈",
            "政治开课 + 翻译启动 + 专业课背诵",
            "宏观国民收入核算 + 阅读真题精读",
            "专业课二轮笔记 + 长难句持续拆解",
            "政治 1000 题第一遍 + 专业课默写"
        )
        val out = mutableListOf<PlanStage>()
        for (i in 0 until 22) {
            val from = DateUtil.addDays(startMonday, i * 7)
            val to = DateUtil.addDays(from, 6)
            out.add(
                PlanStage(
                    id = "w_$from",
                    type = "week",
                    parentId = monthIdOfWeek(i),
                    title = "第 ${i + 1} 周",
                    range = "${DateUtil.md(from)} - ${DateUtil.md(to)}",
                    focus = focuses[i % focuses.size],
                    sortOrder = i
                )
            )
        }
        return out
    }

    private fun monthIdOfWeek(weekIndex: Int): String = when {
        weekIndex <= 11 -> "m1"
        weekIndex <= 25 -> "m2"
        weekIndex <= 31 -> "m3"
        weekIndex <= 37 -> "m4"
        else -> "m5"
    }

    /** 复习卡片（用于监督端复习队列） */
    fun buildReviews(today: String): List<ReviewItem> = listOf(
        ReviewItem(id = stableId("rev", "agr-simplify"), subject = SUB_AGR, content = "发展经济学 · 简答题", answer = "见笔记", dueDate = today, intervalDays = 7, repetitions = 2, mastery = 80),
        ReviewItem(id = stableId("rev", "en-core-list1"), subject = SUB_EN, content = "核心词 List 1", answer = "见墨墨卡", dueDate = today, intervalDays = 4, repetitions = 1, mastery = 65),
        ReviewItem(id = stableId("rev", "eco-price-elastic"), subject = SUB_ECO, content = "微观 · 需求的价格弹性", answer = "见笔记", dueDate = DateUtil.addDays(today, -1), intervalDays = 2, repetitions = 0, mastery = 40),
        ReviewItem(id = stableId("rev", "agr-rural-society"), subject = SUB_AGR, content = "农村社会学 · 农民与农村社会", answer = "见笔记", dueDate = DateUtil.addDays(today, -2), intervalDays = 1, repetitions = 0, mastery = 20)
    )

    /** 连续打卡记录 */
    fun buildCheckIns(today: String, days: Int): List<CheckIn> =
        (1..days).map { i ->
            CheckIn(
                id = stableId("check", DateUtil.addDays(today, -i)),
                date = DateUtil.addDays(today, -i),
                note = "",
                totalMinutes = 150 + (i * 13) % 120
            )
        }

    /**
     * 确定性主键：同样的输入在两台设备上得到同样的 id，
     * 这样首次同步时种子数据不会因为自增序列不同而变成两份。
     */
    fun stableId(prefix: String, vararg parts: Any): Long {
        val raw = (prefix + parts.joinToString("|")).hashCode().toLong() and 0x7FFFFFFF
        // 限制在 1..9_000_000_000，与运行时生成的全局唯一 ID（时间戳量级）不冲突
        return raw % 9_000_000_000L + 1L
    }
}
