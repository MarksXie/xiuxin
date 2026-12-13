package com.xiuxin.app.domain.time

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

interface LogicalClock {
    fun nowMillis(): Long
    fun zoneId(): ZoneId

    fun toLogicalDate(epochMillis: Long): LocalDate {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(zoneId())
            .minusHours(DAY_BOUNDARY_HOUR)
            .toLocalDate()
    }

    fun currentLogicalDate(): LocalDate = toLogicalDate(nowMillis())

    fun logicalDayStartMillis(logicalDate: LocalDate): Long {
        return logicalDate
            .atTime(DAY_BOUNDARY_HOUR.toInt(), 0)
            .atZone(zoneId())
            .toInstant()
            .toEpochMilli()
    }

    companion object {
        const val DAY_BOUNDARY_HOUR: Long = 4L
    }
}
