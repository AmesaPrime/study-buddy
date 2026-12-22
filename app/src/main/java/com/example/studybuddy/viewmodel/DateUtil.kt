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

    /** 简短日期：M/d */
    fun md(date: String): String {
        val parts = date.split("-")
        if (parts.size < 3) return date
        return "${parts[1].trimStart('0')}/${parts[2].trimStart('0')}"
    }

    /** 该日期所在周的周一 */
    fun mondayOf(date: String): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = parse(date)
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val diff = when (dow) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> -1
            Calendar.WEDNESDAY -> -2
            Calendar.THURSDAY -> -3
            Calendar.FRIDAY -> -4
            Calendar.SATURDAY -> -5
            else -> -6
        }
        return addDays(date, diff)
    }

    /** 该日期所在周的 7 天（周一 → 周日） */
    fun weekDates(date: String): List<String> {
        val monday = mondayOf(date)
        return (0 until 7).map { addDays(monday, it) }
    }

    /** 相差天数（b - a） */
    fun daysBetween(a: String, b: String): Int =
        TimeUnit.MILLISECONDS.toDays(parse(b) - parse(a)).toInt()
}
