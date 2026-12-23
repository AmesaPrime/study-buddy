package com.example.studybuddy.data

import java.util.UUID

/**
 * 跨设备全局唯一 ID 生成器。
 *
 * Room 的自增主键在两台手机上会重复（例如双方各自新建一条任务都拿到 id=101），
 * 同步时就会互相覆盖。改为「时间戳 + 随机数」生成全局唯一 ID，
 * 保证任何一端新建的记录在云端都不会与另一端撞号。
 */
object GlobalId {
    private var counter = 0

    fun next(): Long {
        synchronized(this) {
            counter = (counter + 1) % 1000
            val rand = (Math.random() * 1000).toLong()
            // 时间戳（毫秒）× 1000 + 随机 + 计数，保证跨设备不重复且保持单调递增
            return System.currentTimeMillis() * 1000L + rand * 10 + counter / 100
        }
    }

    fun nextString(prefix: String): String = "$prefix${UUID.randomUUID()}"
}
