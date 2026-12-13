package com.xiuxin.app.domain.rules

import java.time.Instant
import java.time.ZoneId

data class HighRiskSlot(
    val dayOfWeek: Int, // 1 (Mon) .. 7 (Sun)
    val hour: Int,      // 0 .. 23
    val count: Int
) {
    /** 提前 30 分钟的预警时间 */
    fun warningDayAndTime(): Triple<Int, Int, Int> {
        val totalMinutes = hour * 60 - 30
        return if (totalMinutes >= 0) {
            Triple(dayOfWeek, totalMinutes / 60, totalMinutes % 60)
        } else {
            val prevDay = if (dayOfWeek == 1) 7 else dayOfWeek - 1
            val wrapped = 24 * 60 + totalMinutes
            Triple(prevDay, wrapped / 60, wrapped % 60)
        }
    }
}

object HeatmapRules {
    const val TWO_WEEKS_MS: Long = 14L * 24L * 3600_000L

    /**
     * 返回 7x24 矩阵：row 0..6 对应周一..周日，col 0..23 对应小时
     */
    fun buildMatrix(timestamps: List<Long>, zoneId: ZoneId): Array<IntArray> {
        val matrix = Array(7) { IntArray(24) }
        timestamps.forEach { ts ->
            val zdt = Instant.ofEpochMilli(ts).atZone(zoneId)
            val row = zdt.dayOfWeek.value - 1
            val col = zdt.hour
            matrix[row][col]++
        }
        return matrix
    }

    fun topHighRiskSlots(
        timestamps: List<Long>,
        firstInstallMillis: Long,
        nowMillis: Long,
        zoneId: ZoneId,
        maxSlots: Int = 3
    ): List<HighRiskSlot> {
        if (nowMillis - firstInstallMillis < TWO_WEEKS_MS) return emptyList()
        val matrix = buildMatrix(timestamps, zoneId)
        val slots = mutableListOf<HighRiskSlot>()
        for (d in 0 until 7) {
            for (h in 0 until 24) {
                val c = matrix[d][h]
                if (c > 0) {
                    slots.add(HighRiskSlot(dayOfWeek = d + 1, hour = h, count = c))
                }
            }
        }
        return slots.sortedByDescending { it.count }.take(maxSlots)
    }
}
