package com.example.studybuddy.viewmodel

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtil {
    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun today(): String = fmt.format(Date())

    fun parse(date: String): Long = try {
        fmt.parse(date)?.time ?: 0L
    } catch (e: Exception) {
        0L
    }

    // 距离考试还有多少天（正数=还没到，负数=已过）
    fun daysUntil(examDate: String): Long? {
        if (examDate.isBlank()) return null
        val target = parse(examDate)
        if (target == 0L) return null
        val todayStart = parse(today())
        return TimeUnit.MILLISECONDS.toDays(target - todayStart)
    }

    fun addDays(date: String, days: Int): String {
        val time = parse(date) + TimeUnit.DAYS.toMillis(days.toLong())
        return fmt.format(Date(time))
    }
}
