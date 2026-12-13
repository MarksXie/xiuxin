package com.xiuxin.app

import com.xiuxin.app.domain.model.CheckIn
import com.xiuxin.app.domain.model.Relapse
import com.xiuxin.app.domain.model.SosSession
import com.xiuxin.app.domain.model.SosSource
import com.xiuxin.app.domain.rules.HomeStatsRules
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.ZoneId

class HomeStatsRulesTest {
    private val zone = ZoneId.of("Asia/Shanghai")

    private fun millis(year: Int, month: Int, day: Int, hour: Int = 10): Long {
        return LocalDateTime.of(year, month, day, hour, 0)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    @Test
    fun `computes dashboard stats without relapses`() {
        val install = millis(2026, 1, 1, 10)
        val day10 = millis(2026, 1, 10, 10)
        val clock = FakeLogicalClock(day10, zone)

        val checkIns = listOf(
            CheckIn("2026-01-01", install, 4, 4, 2, ""),
            CheckIn("2026-01-02", millis(2026, 1, 2), 4, 4, 2, ""),
            CheckIn("2026-01-10", day10, 5, 5, 1, "")
        )
        val sos = listOf(
            SosSession(1L, SosSource.HOME_BUTTON, install, install + 350_000L, 7, 2, true, 75),
            SosSession(2L, SosSource.HOME_BUTTON, install, install + 60_000L, 6, 4, false, 0)
        )

        val stats = HomeStatsRules.compute(clock, install, emptyList(), checkIns, sos)
        assertEquals(9, stats.currentStreakDays)
        assertEquals(9, stats.longestStreakDays)
        assertEquals(3, stats.totalCheckInDays)
        assertEquals(10, stats.joinedDays)
        assertEquals(1, stats.successfulSosCount)
        assertEquals(10, stats.totalCleanDays)
    }

    @Test
    fun `computes historical longest streak and deduplicated clean days across relapses and 4am boundary`() {
        val install = millis(2026, 1, 1, 10) // logical 01-01
        val r1 = millis(2026, 1, 11, 10) // 间隔 10 天
        // 凌晨 2 点发生在 01-12，但逻辑日仍归为 01-11（同一天去重）
        val r2SameLogicalDay = millis(2026, 1, 12, 2)
        val today = millis(2026, 1, 16, 10) // 当前连续 5 天 (01-11 -> 01-16)
        val clock = FakeLogicalClock(today, zone)

        val relapses = listOf(
            Relapse(1L, r1, "2026-01-11", 7, listOf("深夜")),
            Relapse(2L, r2SameLogicalDay, "2026-01-11", 6, listOf("疲惫"))
        )

        val stats = HomeStatsRules.compute(clock, install, relapses, emptyList(), emptyList())
        assertEquals(16, stats.joinedDays)
        assertEquals(5, stats.currentStreakDays)
        assertEquals(10, stats.longestStreakDays)
        // 16 天加入中仅 1 个去重逻辑日发生破戒 -> 15 天平稳
        assertEquals(15, stats.totalCleanDays)
    }
}
