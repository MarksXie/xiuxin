package com.xiuxin.app

import com.xiuxin.app.domain.time.LogicalClock
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class FakeLogicalClock(
    var currentMillis: Long = 0L,
    private val zone: ZoneId = ZoneId.of("Asia/Shanghai")
) : LogicalClock {
    override fun nowMillis(): Long = currentMillis
    override fun zoneId(): ZoneId = zone
}

class LogicalClockTest {
    private val zone = ZoneId.of("Asia/Shanghai")
    private val clock = FakeLogicalClock(zone = zone)

    private fun millisAt(year: Int, month: Int, day: Int, hour: Int, min: Int, sec: Int): Long {
        return LocalDateTime.of(year, month, day, hour, min, sec)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    @Test
    fun `03_59_59 belongs to previous logical date and 04_00_00 starts new day`() {
        val beforeBoundary = millisAt(2026, 5, 10, 3, 59, 59)
        val atBoundary = millisAt(2026, 5, 10, 4, 0, 0)

        assertEquals(LocalDate.of(2026, 5, 9), clock.toLogicalDate(beforeBoundary))
        assertEquals(LocalDate.of(2026, 5, 10), clock.toLogicalDate(atBoundary))
    }

    @Test
    fun `cross month and cross year logical date boundaries`() {
        val mar1Early = millisAt(2026, 3, 1, 2, 30, 0)
        assertEquals(LocalDate.of(2026, 2, 28), clock.toLogicalDate(mar1Early))

        val jan1Early = millisAt(2026, 1, 1, 3, 59, 59)
        assertEquals(LocalDate.of(2025, 12, 31), clock.toLogicalDate(jan1Early))

        val jan1Morning = millisAt(2026, 1, 1, 4, 0, 0)
        assertEquals(LocalDate.of(2026, 1, 1), clock.toLogicalDate(jan1Morning))
    }
}
