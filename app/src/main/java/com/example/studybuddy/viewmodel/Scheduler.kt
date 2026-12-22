package com.example.studybuddy.viewmodel

import com.example.studybuddy.data.StudyCategory
import com.example.studybuddy.data.StudyTask
import kotlin.math.roundToInt

/**
 * 智能排程引擎（本地规则版）。
 * 输入：剩余天数、剩余知识点、历史完成量、负荷增长、任务难度与耗时
 * 输出：当天建议任务条数、目标时长、任务排序
 * 后续接入云端大模型时，模型只负责把知识点翻译成具体任务名和顺序，数字仍由这里把关。
 */
object Scheduler {

    /** 艾宾浩斯间隔序列（无限递增） */
    val intervals = listOf(1, 2, 4, 7, 15, 30, 60, 120, 240)

    data class HistoryPoint(val date: String, val count: Int, val minutes: Int)

    data class Advice(
        val daysLeft: Int,
        val remainingItems: Int,
        val dailyNeed: Double,
        val avgCount: Double,
        val avgMinutes: Double,
        val growth: Int,
        val suggestCount: Int,
        val targetMinutes: Int,
        val reason: String
    )

    fun advice(
        examDate: String,
        categories: List<StudyCategory>,
        history: List<HistoryPoint>,
        growth: Int,
        targetCount: Int
    ): Advice {
        val daysLeft = (DateUtil.daysUntil(examDate) ?: 300L).coerceAtLeast(1)
        val remaining = categories.sumOf { (it.totalCount - it.doneCount).coerceAtLeast(0) }
        val dailyNeed = if (daysLeft > 0) remaining.toDouble() / daysLeft else remaining.toDouble()

        val last7 = history.sortedBy { it.date }.takeLast(7)
        val avgCount = if (last7.isEmpty()) targetCount.toDouble()
        else last7.sumOf { it.count }.toDouble() / last7.size
        val avgMinutes = if (last7.isEmpty()) 180.0
        else last7.sumOf { it.minutes }.toDouble() / last7.size

        val suggested = (avgCount * (1 + growth / 100.0) + 1).roundToInt()
            .coerceIn(3, 14)
            .let { if (targetCount > 0) it.coerceAtMost(targetCount + 3) else it }
        val targetMinutes = ((avgMinutes * 1.1).roundToInt() / 15 * 15).coerceIn(120, 600)

        val reason = "依据：距考 $daysLeft 天 · 剩余 $remaining 个知识点（日均需 ${"%.1f".format(dailyNeed)}）" +
            " · 近 7 日实际完成 ${"%.1f".format(avgCount)} 项/天、${avgMinutes.roundToInt()} 分钟/天" +
            " · 负荷按 +$growth%/周递增 · 难度权重：专业课 3 / 英语 2 / 复习 1"

        return Advice(
            daysLeft = daysLeft.toInt(),
            remainingItems = remaining,
            dailyNeed = dailyNeed,
            avgCount = avgCount,
            avgMinutes = avgMinutes,
            growth = growth,
            suggestCount = suggested,
            targetMinutes = targetMinutes,
            reason = reason
        )
    }

    /** 排序：到期复习 → 落后最多的学习种类 → 高难度 → 短耗时 */
    fun rank(tasks: List<StudyTask>, categories: List<StudyCategory>): List<StudyTask> {
        val map = categories.associateBy { it.id }
        return tasks.sortedWith(
            Comparator { a, b ->
                val ra = if (a.isReview) 0 else 1
                val rb = if (b.isReview) 0 else 1
                if (ra != rb) return@Comparator ra - rb
                val ca = map[a.categoryId]
                val cb = map[b.categoryId]
                val pa = ca?.let { if (it.totalCount == 0) 0 else it.doneCount * 100 / it.totalCount } ?: 50
                val pb = cb?.let { if (it.totalCount == 0) 0 else it.doneCount * 100 / it.totalCount } ?: 50
                if (pa != pb) return@Comparator pa - pb
                if (a.difficulty != b.difficulty) return@Comparator b.difficulty - a.difficulty
                a.estimatedMinutes.compareTo(b.estimatedMinutes)
            }
        )
    }

    /** 依据建议重新排一天的任务（保留已完成） */
    fun reschedule(
        tasks: List<StudyTask>,
        categories: List<StudyCategory>,
        advice: Advice
    ): List<StudyTask> {
        val done = tasks.filter { it.isDone }
        val pending = rank(tasks.filter { !it.isDone }, categories)
        val picked = mutableListOf<StudyTask>()
        var sum = 0
        for (t in pending) {
            if (picked.size >= advice.suggestCount) break
            if (sum + t.estimatedMinutes <= advice.targetMinutes * 1.15) {
                picked.add(t)
                sum += t.estimatedMinutes
            }
        }
        for (t in pending) {
            if (picked.size >= advice.suggestCount) break
            if (!picked.contains(t)) {
                picked.add(t)
                sum += t.estimatedMinutes
            }
        }
        val result = done + picked
        // 复习排前面，其余按排序
        return result.sortedWith(
            Comparator { a, b ->
                val ra = if (a.isReview) 0 else 1
                val rb = if (b.isReview) 0 else 1
                if (ra != rb) return@Comparator ra - rb
                a.sortOrder.compareTo(b.sortOrder)
            }
        )
    }

    /** 艾宾浩斯下一次间隔（天） */
    fun nextInterval(step: Int): Int {
        if (step <= 0) return intervals.first()
        return intervals.getOrElse(step - 1) { intervals.last() }
    }
}
