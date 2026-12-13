package com.xiuxin.app.domain.rules

import com.xiuxin.app.domain.model.CheckIn
import com.xiuxin.app.domain.model.Relapse
import com.xiuxin.app.domain.model.SosSession
import com.xiuxin.app.domain.time.LogicalClock
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class HomeDashboardStats(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val totalCheckInDays: Int,
    val joinedDays: Int,
    val successfulSosCount: Int,
    val totalCleanDays: Int
)

object HomeStatsRules {
    fun compute(
        clock: LogicalClock,
        firstInstallMillis: Long,
        relapses: List<Relapse>,
        checkIns: List<CheckIn>,
        sosSessions: List<SosSession>
    ): HomeDashboardStats {
        val today = clock.currentLogicalDate()
        val installDate = clock.toLogicalDate(firstInstallMillis).let {
            if (it.isAfter(today)) today else it
        }

        val joinedDays = ChronoUnit.DAYS.between(installDate, today).toInt().coerceAtLeast(0) + 1

        val latestRelapse = relapses.maxByOrNull { it.occurredAt }
        val currentStreak = StreakRules.calculateStreakDays(
            clock = clock,
            firstStartMillis = firstInstallMillis,
            latestRelapseMillis = latestRelapse?.occurredAt
        )

        val validRelapseDates = relapses
            .map { rel ->
                runCatching { LocalDate.parse(rel.logicalDate) }
                    .getOrElse { clock.toLogicalDate(rel.occurredAt) }
            }
            .filter { !it.isBefore(installDate) && !it.isAfter(today) }
            .sorted()

        var maxGap = currentStreak
        if (validRelapseDates.isNotEmpty()) {
            var prev = installDate
            for (relDate in validRelapseDates) {
                val gap = ChronoUnit.DAYS.between(prev, relDate).toInt().coerceAtLeast(0)
                if (gap > maxGap) maxGap = gap
                prev = relDate
            }
            val tailGap = ChronoUnit.DAYS.between(prev, today).toInt().coerceAtLeast(0)
            if (tailGap > maxGap) maxGap = tailGap
        } else {
            val wholeGap = ChronoUnit.DAYS.between(installDate, today).toInt().coerceAtLeast(0)
            if (wholeGap > maxGap) maxGap = wholeGap
        }

        val distinctRelapseDays = validRelapseDates.distinct().size
        val cleanDays = (joinedDays - distinctRelapseDays).coerceAtLeast(0)

        return HomeDashboardStats(
            currentStreakDays = currentStreak,
            longestStreakDays = maxGap,
            totalCheckInDays = checkIns.map { it.logicalDate }.distinct().size,
            joinedDays = joinedDays,
            successfulSosCount = sosSessions.count { it.success },
            totalCleanDays = cleanDays
        )
    }
}
