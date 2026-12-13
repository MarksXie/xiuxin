package com.xiuxin.app.domain.usecase

import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.HeatmapRules
import com.xiuxin.app.domain.rules.RealmRules
import com.xiuxin.app.domain.rules.StreakRules
import com.xiuxin.app.domain.time.LogicalClock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate

data class CalendarDaySummary(
    val date: LocalDate,
    val positiveCount: Int,
    val hasRelapse: Boolean
)

data class GrowthPoint(
    val timestamp: Long,
    val cumulativeXp: Int,
    val label: String,
    val markerType: String? // "BREAKTHROUGH", "DEMOTION", "HEALED", null
)

data class UrgePoint(
    val label: String,
    val beforeAvg: Float,
    val afterAvg: Float
)

@Serializable
data class AnonymizedReportStats(
    val periodLabel: String,
    val relapseCount: Int,
    val triggerTagCounts: Map<String, Int>,
    val avgSosUrgeBefore: Double?,
    val avgSosUrgeAfter: Double?,
    val mostDangerousHourSlot: String?,
    val positivePracticeCount: Int,
    val avgCheckInMood: Double?,
    val currentRealmName: String,
    val streakDays: Int
)

data class ReportStatsBundle(
    val calendarDays: Map<LocalDate, CalendarDaySummary>,
    val heatmapMatrix: Array<IntArray>,
    val triggerRanking: List<Pair<String, Int>>,
    val urgeCurve: List<UrgePoint>,
    val growthCurve: List<GrowthPoint>,
    val anonymizedStats: AnonymizedReportStats,
    val anonymizedStatsJson: String
)

class ComputeReportStatsUseCase(
    private val repo: CultivationRepository,
    private val clock: LogicalClock
) {
    private val json = Json { prettyPrint = false }

    suspend operator fun invoke(
        firstInstallMillis: Long,
        periodLabel: String = "近 7 天",
        windowDays: Long = 7
    ): ReportStatsBundle {
        val now = clock.nowMillis()
        val zone = clock.zoneId()
        val windowStart = now - windowDays * 24L * 3600_000L

        val xpEvents = repo.getAllXpEvents().sortedBy { it.timestamp }
        val relapses = repo.getAllRelapses()
        val sosSessions = repo.getAllSosSessions()
        val checkIns = repo.getAllCheckIns()
        val blockLogs = repo.getAllBlockLogs()

        // 1. 修行日历
        val calendarMap = mutableMapOf<LocalDate, CalendarDaySummary>()
        xpEvents.filter { it.amount > 0 && it.type != XpEventType.BADGE_UNLOCK && it.type != XpEventType.STREAK_MILESTONE }
            .forEach { ev ->
                val d = clock.toLogicalDate(ev.timestamp)
                val old = calendarMap[d]
                calendarMap[d] = CalendarDaySummary(
                    date = d,
                    positiveCount = (old?.positiveCount ?: 0) + 1,
                    hasRelapse = old?.hasRelapse ?: false
                )
            }
        relapses.forEach { rel ->
            val d = runCatching { LocalDate.parse(rel.logicalDate) }
                .getOrElse { clock.toLogicalDate(rel.occurredAt) }
            val old = calendarMap[d]
            calendarMap[d] = CalendarDaySummary(
                date = d,
                positiveCount = old?.positiveCount ?: 0,
                hasRelapse = true
            )
        }

        // 2. 高危时段热力图 (破戒 + 拦截 + 紧急冷静)
        val riskTimestamps = buildList {
            addAll(relapses.map { it.occurredAt })
            addAll(blockLogs.filter { !it.markedFalsePositive }.map { it.timestamp })
            addAll(sosSessions.map { it.startAt })
        }
        val matrix = HeatmapRules.buildMatrix(riskTimestamps, zone)

        // 3. 触发因素排行
        val tagCounts = mutableMapOf<String, Int>()
        relapses.forEach { rel ->
            rel.triggerTags.forEach { tag ->
                tagCounts[tag] = (tagCounts[tag] ?: 0) + 1
            }
        }
        val triggerRanking = tagCounts.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        // 4. 冲动消退曲线 (按日聚合有前后打分的冷静会话)
        val urgeCurve = sosSessions
            .filter { it.urgeBefore != null && it.urgeAfter != null }
            .groupBy { clock.toLogicalDate(it.startAt) }
            .toSortedMap()
            .entries
            .toList()
            .takeLast(14)
            .map { (date, list) ->
                UrgePoint(
                    label = "${date.monthValue}/${date.dayOfMonth}",
                    beforeAvg = list.mapNotNull { it.urgeBefore }.average().toFloat(),
                    afterAvg = list.mapNotNull { it.urgeAfter }.average().toFloat()
                )
            }

        // 5. 境界成长曲线
        var runningXp = 0
        var prevLevelIdx = 0
        val growthPoints = mutableListOf<GrowthPoint>()
        xpEvents.forEach { ev ->
            runningXp = (runningXp + ev.amount).coerceAtLeast(0)
            val newLevel = RealmRules.levelForXp(runningXp)
            val marker = when {
                ev.type == XpEventType.DEMOTION -> "DEMOTION"
                newLevel.index > prevLevelIdx -> "BREAKTHROUGH"
                else -> null
            }
            prevLevelIdx = newLevel.index
            val date = clock.toLogicalDate(ev.timestamp)
            growthPoints.add(
                GrowthPoint(
                    timestamp = ev.timestamp,
                    cumulativeXp = runningXp,
                    label = "${date.monthValue}/${date.dayOfMonth}",
                    markerType = marker
                )
            )
        }

        // 6. 脱敏统计 JSON (仅给千问使用，绝不含日记和想法原文)
        val periodRelapses = relapses.filter { it.occurredAt >= windowStart }
        val periodTags = mutableMapOf<String, Int>()
        periodRelapses.forEach { rel ->
            rel.triggerTags.forEach { tag -> periodTags[tag] = (periodTags[tag] ?: 0) + 1 }
        }
        val periodSos = sosSessions.filter { it.startAt >= windowStart && it.urgeBefore != null && it.urgeAfter != null }
        val periodCheckIns = checkIns.filter { it.timestamp >= windowStart }
        val periodPractices = xpEvents.count {
            it.timestamp >= windowStart && it.amount > 0 && it.type.acceleratesHealing
        }

        var maxSlotCount = 0
        var maxSlotLabel: String? = null
        val weekNames = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
        for (d in 0 until 7) {
            for (h in 0 until 24) {
                if (matrix[d][h] > maxSlotCount) {
                    maxSlotCount = matrix[d][h]
                    maxSlotLabel = "${weekNames[d]} ${h.toString().padStart(2, '0')}:00"
                }
            }
        }

        val totalXp = xpEvents.sumOf { it.amount }.coerceAtLeast(0)
        val currentRealm = RealmRules.levelForXp(totalXp).fullName
        val streakDays = StreakRules.calculateStreakDays(clock, firstInstallMillis, relapses.maxByOrNull { it.occurredAt }?.occurredAt)

        val anonStats = AnonymizedReportStats(
            periodLabel = periodLabel,
            relapseCount = periodRelapses.size,
            triggerTagCounts = periodTags,
            avgSosUrgeBefore = if (periodSos.isEmpty()) null else periodSos.mapNotNull { it.urgeBefore }.average(),
            avgSosUrgeAfter = if (periodSos.isEmpty()) null else periodSos.mapNotNull { it.urgeAfter }.average(),
            mostDangerousHourSlot = maxSlotLabel,
            positivePracticeCount = periodPractices,
            avgCheckInMood = if (periodCheckIns.isEmpty()) null else periodCheckIns.map { it.mood }.average(),
            currentRealmName = currentRealm,
            streakDays = streakDays
        )

        return ReportStatsBundle(
            calendarDays = calendarMap,
            heatmapMatrix = matrix,
            triggerRanking = triggerRanking,
            urgeCurve = urgeCurve,
            growthCurve = growthPoints,
            anonymizedStats = anonStats,
            anonymizedStatsJson = json.encodeToString(anonStats)
        )
    }
}
