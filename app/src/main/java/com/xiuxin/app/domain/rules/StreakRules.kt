package com.xiuxin.app.domain.rules

import com.xiuxin.app.domain.time.LogicalClock
import java.time.temporal.ChronoUnit

object StreakRules {
    fun streakAnchorMillis(firstStartMillis: Long, latestRelapseMillis: Long?): Long {
        return maxOf(firstStartMillis, latestRelapseMillis ?: firstStartMillis)
    }

    fun calculateStreakDays(
        clock: LogicalClock,
        firstStartMillis: Long,
        latestRelapseMillis: Long?
    ): Int {
        val anchor = streakAnchorMillis(firstStartMillis, latestRelapseMillis)
        val anchorDate = clock.toLogicalDate(anchor)
        val todayDate = clock.currentLogicalDate()
        return ChronoUnit.DAYS.between(anchorDate, todayDate).toInt().coerceAtLeast(0)
    }
}
