package com.xiuxin.app

import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.repository.DomainSettingsSnapshot
import com.xiuxin.app.domain.rules.StreakRules
import com.xiuxin.app.domain.rules.XpRules
import com.xiuxin.app.domain.usecase.StateEvaluator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.time.ZoneId

class SosAndXpRulesTest {

    @Test
    fun `sos requires at least 5 minutes and both scores`() {
        val start = 1_000_000L
        // 4 分 59 秒不成功
        val tooShort = XpRules.calculateSosOutcome(start, start + 299_000L, 8, 2)
        assertFalse(tooShort.first)
        assertEquals(0, tooShort.second)

        // 缺少打分不成功
        val missingScore = XpRules.calculateSosOutcome(start, start + 300_000L, 8, null)
        assertFalse(missingScore.first)
        assertEquals(0, missingScore.second)

        // 满 5 分钟且降 5 分 -> 50 + 25 = 75
        val successDrop = XpRules.calculateSosOutcome(start, start + 300_000L, 8, 3)
        assertTrue(successDrop.first)
        assertEquals(75, successDrop.second)

        // 升分也不扣分 -> 保底 50
        val noPenalty = XpRules.calculateSosOutcome(start, start + 300_000L, 4, 7)
        assertTrue(noPenalty.first)
        assertEquals(50, noPenalty.second)
    }

    @Test
    fun `streak calculation and milestone grants only once per round`() = runTest {
        val zone = ZoneId.of("Asia/Shanghai")
        val install = LocalDateTime.of(2026, 1, 1, 10, 0).atZone(zone).toInstant().toEpochMilli()
        val day8 = LocalDateTime.of(2026, 1, 9, 10, 0).atZone(zone).toInstant().toEpochMilli()

        val clock = FakeLogicalClock(day8, zone)
        val repo = InMemoryCultivationRepository()
        val settings = InMemorySettingsGateway(install)
        val evaluator = StateEvaluator(repo, settings, clock)

        assertEquals(8, StreakRules.calculateStreakDays(clock, install, null))

        val firstEval = evaluator.syncTimeDrivenState()
        assertTrue(firstEval.xpGained >= 50)
        assertEquals(1, repo.getAllXpEvents().count { it.type == XpEventType.STREAK_MILESTONE })

        // 同一轮连续天数再次同步，不再重复发放 7 天里程碑
        evaluator.syncTimeDrivenState()
        assertEquals(1, repo.getAllXpEvents().count { it.type == XpEventType.STREAK_MILESTONE })
    }
}

private class InMemorySettingsGateway(firstInstall: Long) : DomainSettingsGateway {
    private var snapshot = DomainSettingsSnapshot(firstInstall, true, null, 0, false)
    override suspend fun getSnapshot() = snapshot
    override suspend fun setPreDemotionLevelIndex(levelIndex: Int?) {
        snapshot = snapshot.copy(preDemotionLevelIndex = levelIndex)
    }
    override suspend fun setConsecutiveHealingsWithoutDemotion(count: Int) {
        snapshot = snapshot.copy(consecutiveHealingsWithoutDemotion = count)
    }
    override suspend fun setOnboardingCompleted(completed: Boolean) {
        snapshot = snapshot.copy(onboardingCompleted = completed)
    }
    override suspend fun setReportViewed(viewed: Boolean) {
        snapshot = snapshot.copy(reportViewed = viewed)
    }
}

private class InMemoryCultivationRepository : CultivationRepository {
    private val xpEvents = MutableStateFlow<List<XpEvent>>(emptyList())
    private val relapses = MutableStateFlow<List<Relapse>>(emptyList())
    private val cracks = MutableStateFlow<List<Crack>>(emptyList())
    private val healing = MutableStateFlow<HealingSession?>(null)
    private val sos = MutableStateFlow<List<SosSession>>(emptyList())
    private val checkIns = MutableStateFlow<List<CheckIn>>(emptyList())
    private val badges = MutableStateFlow<List<BadgeUnlock>>(emptyList())
    private var nextId = 1L

    override fun observeXpEvents() = xpEvents
    override suspend fun getAllXpEvents() = xpEvents.value
    override suspend fun insertXpEvent(event: XpEvent): Long {
        val id = nextId++
        xpEvents.value = xpEvents.value + event.copy(id = id)
        return id
    }
    override suspend fun hasXpEventWithRefId(refId: String) = xpEvents.value.any { it.refId == refId }

    override fun observeRelapses() = relapses
    override suspend fun getAllRelapses() = relapses.value
    override suspend fun getLatestRelapse() = relapses.value.maxByOrNull { it.occurredAt }
    override suspend fun insertRelapse(relapse: Relapse): Long {
        val id = nextId++
        relapses.value = relapses.value + relapse.copy(id = id)
        return id
    }
    override suspend fun markRelapseFullAnalysisDone(relapseId: Long) {}
    override suspend fun insertChainAnalysis(chain: ChainAnalysis) {}
    override suspend fun getChainAnalysisCount() = 0

    override fun observeActiveCracks() = cracks
    override suspend fun getAllCracks() = cracks.value
    override suspend fun insertCrack(crack: Crack): Long {
        val id = nextId++
        cracks.value = cracks.value + crack.copy(id = id)
        return id
    }
    override suspend fun deleteExpiredCracks(nowMillis: Long) {
        cracks.value = cracks.value.filter { it.expiresAt > nowMillis }
    }
    override suspend fun clearAllCracks() { cracks.value = emptyList() }

    override fun observeLatestHealing() = healing
    override suspend fun getLatestHealing() = healing.value
    override suspend fun upsertHealing(session: HealingSession): Long {
        val saved = if (session.id == 0L) session.copy(id = nextId++) else session
        healing.value = saved
        return saved.id
    }
    override suspend fun getCompletedHealingCount() = 0

    override fun observeSosSessions() = sos
    override suspend fun getAllSosSessions() = sos.value
    override suspend fun insertSosSession(session: SosSession): Long {
        val id = nextId++
        sos.value = sos.value + session.copy(id = id)
        return id
    }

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
    override fun observeBadgeUnlocks() = badges
    override suspend fun getAllBadgeUnlocks() = badges.value
    override suspend fun insertBadgeUnlocks(unlocks: List<BadgeUnlock>) {
        badges.value = badges.value + unlocks
    }
    override fun observeReports(): Flow<List<ReportRecord>> = MutableStateFlow(emptyList())
    override suspend fun insertReport(report: ReportRecord) = 1L
    override fun observeUserValues(): Flow<List<UserValueItem>> = MutableStateFlow(emptyList())
    override suspend fun getAllUserValues() = emptyList<UserValueItem>()
    override suspend fun replaceUserValues(items: List<UserValueItem>) {}
    override fun observeProsCons(): Flow<ProsConsRecord> = MutableStateFlow(ProsConsRecord())
    override suspend fun saveProsCons(record: ProsConsRecord) {}
}
