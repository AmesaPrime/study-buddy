package com.example.studybuddy.viewmodel

import java.text.SimpleDateFormat
import java.util.Calendar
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

    fun lastDays(n: Int): List<String> {
        val t = parse(today())
        return (0 until n).map { i -> fmt.format(Date(t - TimeUnit.DAYS.toMillis((n - 1 - i).toLong()))) }
    }

    fun weekdayCn(date: String): String {
        val millis = parse(date)
        if (millis == 0L) return ""
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "周一"
            Calendar.TUESDAY -> "周二"
            Calendar.WEDNESDAY -> "周三"
            Calendar.THURSDAY -> "周四"
            Calendar.FRIDAY -> "周五"
            Calendar.SATURDAY -> "周六"
            else -> "周日"
        }
    }

    fun streak(dates: Set<String>): Int {
        if (dates.isEmpty()) return 0
        var count = 0
        var cursor = today()
        while (dates.contains(cursor)) {
            count++
            cursor = addDays(cursor, -1)
        }
        return count
    }
}
