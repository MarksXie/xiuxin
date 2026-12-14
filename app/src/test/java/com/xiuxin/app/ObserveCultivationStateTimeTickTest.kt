package com.xiuxin.app

import app.cash.turbine.test
import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.repository.DomainSettingsSnapshot
import com.xiuxin.app.domain.rules.CrackAndHealingRules
import com.xiuxin.app.domain.time.TimeTickSource
import com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.ZoneId

private class FakeTimeTickSource : TimeTickSource {
    private val _ticks = MutableStateFlow(0L)
    override val ticks = _ticks.asStateFlow()
    override fun pulse() {
        _ticks.update { it + 1L }
    }
}

class ObserveCultivationStateTimeTickTest {

    private val zone = ZoneId.of("Asia/Shanghai")

    private fun millisAt(year: Int, month: Int, day: Int, hour: Int, min: Int = 0): Long {
        return LocalDateTime.of(year, month, day, hour, min)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    @Test
    fun `streakDays and checkedInToday and healingRemainingMs update on time tick without db writes`() = runTest {
        val day1Afternoon = millisAt(2026, 12, 13, 17, 0)
        val clock = FakeLogicalClock(day1Afternoon, zone)
        val tickSource = FakeTimeTickSource()
        val repo = TimeTickFakeRepo()
        val settings = TimeTickFakeSettings(day1Afternoon)

        // 插入第一天打卡与一个 72h 闭关疗伤会话，之后数据库再无任何写入
        repo.insertCheckIn(CheckIn("2026-12-13", day1Afternoon, 4, 4, 2, "day1"))
        repo.upsertHealing(
            HealingSession(
                id = 1L,
                startAt = day1Afternoon,
                lastUpdatedAt = day1Afternoon,
                remainingMs = CrackAndHealingRules.HEALING_DURATION_MS,
                status = HealingStatus.ACTIVE
            )
        )

        val useCase = ObserveCultivationStateUseCase(repo, settings, clock, tickSource)

        useCase().test {
            val initial = awaitItem()
            assertEquals(0, initial.streakDays)
            assertTrue(initial.checkedInToday)
            assertEquals(72L * 3_600_000L, initial.healingSession?.remainingMs)

            // 推进 5 小时到 22:00（尚未跨凌晨4点，天数仍为0，但疗伤剩余时间减少5小时）
            clock.currentMillis = millisAt(2026, 12, 13, 22, 0)
            tickSource.pulse()
            val fiveHoursLater = awaitItem()
            assertEquals(0, fiveHoursLater.streakDays)
            assertTrue(fiveHoursLater.checkedInToday)
            assertEquals(67L * 3_600_000L, fiveHoursLater.healingSession?.remainingMs)

            // 推进到次日 08:30（跨过凌晨 4:00）：天数自动变 1，今日打卡复位 false，疗伤减少 15.5 小时
            clock.currentMillis = millisAt(2026, 12, 14, 8, 30)
            tickSource.pulse()
            val nextDay = awaitItem()
            assertEquals(1, nextDay.streakDays)
            assertFalse(nextDay.checkedInToday)
            assertEquals((72L * 60 - 15 * 60 - 30) * 60_000L, nextDay.healingSession?.remainingMs)

            // 推进满 72 小时后：疗伤自动结束为 null
            clock.currentMillis = day1Afternoon + CrackAndHealingRules.HEALING_DURATION_MS
            tickSource.pulse()
            val healed = awaitItem()
            assertEquals(3, healed.streakDays)
            assertNull(healed.healingSession)

            cancelAndIgnoreRemainingEvents()
        }
    }
}

private class TimeTickFakeSettings(firstInstall: Long) : DomainSettingsGateway {
    private val snapshot = DomainSettingsSnapshot(firstInstall, true, null, 0, false)
    override suspend fun getSnapshot() = snapshot
    override suspend fun setPreDemotionLevelIndex(levelIndex: Int?) {}
    override suspend fun setConsecutiveHealingsWithoutDemotion(count: Int) {}
    override suspend fun setOnboardingCompleted(completed: Boolean) {}
    override suspend fun setReportViewed(viewed: Boolean) {}
}

private class TimeTickFakeRepo : CultivationRepository {
    private val xpEvents = MutableStateFlow<List<XpEvent>>(emptyList())
    private val relapses = MutableStateFlow<List<Relapse>>(emptyList())
    private val cracks = MutableStateFlow<List<Crack>>(emptyList())
    private val healing = MutableStateFlow<HealingSession?>(null)
    private val checkIns = MutableStateFlow<List<CheckIn>>(emptyList())

    override fun observeXpEvents() = xpEvents
    override suspend fun getAllXpEvents() = xpEvents.value
    override suspend fun insertXpEvent(event: XpEvent) = 1L
    override suspend fun hasXpEventWithRefId(refId: String) = false

    override fun observeRelapses() = relapses
    override suspend fun getAllRelapses() = relapses.value
    override suspend fun getLatestRelapse(): Relapse? = null
    override suspend fun insertRelapse(relapse: Relapse) = 1L
    override suspend fun markRelapseFullAnalysisDone(relapseId: Long) {}
    override suspend fun insertChainAnalysis(chain: ChainAnalysis) {}
    override suspend fun getChainAnalysisCount() = 0

    override fun observeActiveCracks() = cracks
    override suspend fun getAllCracks() = cracks.value
    override suspend fun insertCrack(crack: Crack) = 1L
    override suspend fun deleteExpiredCracks(nowMillis: Long) {}
    override suspend fun clearAllCracks() {}

    override fun observeLatestHealing() = healing
    override suspend fun getLatestHealing() = healing.value
    override suspend fun upsertHealing(session: HealingSession): Long {
        healing.value = session
        return session.id
    }
    override suspend fun getCompletedHealingCount() = 0

    override fun observeSosSessions(): Flow<List<SosSession>> = MutableStateFlow(emptyList())
    override suspend fun getAllSosSessions() = emptyList<SosSession>()
    override suspend fun insertSosSession(session: SosSession) = 1L

    override fun observeCheckIns() = checkIns
    override suspend fun getAllCheckIns() = checkIns.value
    override suspend fun getCheckInByDate(logicalDate: String) = checkIns.value.firstOrNull { it.logicalDate == logicalDate }
    override suspend fun insertCheckIn(checkIn: CheckIn) { checkIns.value = checkIns.value + checkIn }

    override fun observeThoughtRecords(): Flow<List<ThoughtRecord>> = MutableStateFlow(emptyList())
    override suspend fun insertThoughtRecord(record: ThoughtRecord) = 1L
    override fun observeRiskSituations(): Flow<List<RiskSituation>> = MutableStateFlow(emptyList())
    override suspend fun insertOrUpdateRiskSituation(item: RiskSituation) = 1L to true
    override suspend fun deleteRiskSituation(id: Long) {}
    override suspend fun updateRiskSortOrders(items: List<RiskSituation>) {}
    override fun observeIfThenPlans(): Flow<List<IfThenPlan>> = MutableStateFlow(emptyList())
    override suspend fun getAllIfThenPlans() = emptyList<IfThenPlan>()
    override suspend fun getIfThenPlanById(id: Long): IfThenPlan? = null
    override suspend fun insertOrUpdateIfThenPlan(plan: IfThenPlan) = 1L to true
    override suspend fun deleteIfThenPlan(id: Long) {}
    override suspend fun incrementIfThenExecuted(id: Long) {}
    override fun observeReplacements(): Flow<List<ReplacementAction>> = MutableStateFlow(emptyList())
    override suspend fun getAllReplacements() = emptyList<ReplacementAction>()
    override suspend fun insertReplacement(action: ReplacementAction) = 1L
    override suspend fun deleteReplacement(id: Long) {}
    override fun observeFutureLetters(): Flow<List<FutureLetter>> = MutableStateFlow(emptyList())
    override suspend fun getAllFutureLetters() = emptyList<FutureLetter>()
    override suspend fun insertFutureLetter(letter: FutureLetter) = 1L
    override suspend fun deleteFutureLetter(id: Long) {}
    override fun observeJournalEntries(): Flow<List<JournalEntry>> = MutableStateFlow(emptyList())
    override suspend fun insertJournalEntry(entry: JournalEntry) = 1L
    override suspend fun deleteJournalEntry(id: Long) {}
    override fun observeBlockLogs(): Flow<List<BlockLog>> = MutableStateFlow(emptyList())
    override suspend fun getAllBlockLogs() = emptyList<BlockLog>()
    override suspend fun insertBlockLog(log: BlockLog) = 1L
    override suspend fun markBlockLogFalsePositive(id: Long) {}
    override fun observeBadgeUnlocks(): Flow<List<BadgeUnlock>> = MutableStateFlow(emptyList())
    override suspend fun getAllBadgeUnlocks() = emptyList<BadgeUnlock>()
    override suspend fun insertBadgeUnlocks(unlocks: List<BadgeUnlock>) {}
    override fun observeReports(): Flow<List<ReportRecord>> = MutableStateFlow(emptyList())
    override suspend fun insertReport(report: ReportRecord) = 1L
    override fun observeUserValues(): Flow<List<UserValueItem>> = MutableStateFlow(emptyList())
    override suspend fun getAllUserValues() = emptyList<UserValueItem>()
    override suspend fun replaceUserValues(items: List<UserValueItem>) {}
    override fun observeProsCons(): Flow<ProsConsRecord> = MutableStateFlow(ProsConsRecord())
    override suspend fun saveProsCons(record: ProsConsRecord) {}
}
