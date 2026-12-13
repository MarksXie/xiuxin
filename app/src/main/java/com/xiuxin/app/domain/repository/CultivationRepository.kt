package com.xiuxin.app.domain.repository

import com.xiuxin.app.domain.model.*
import kotlinx.coroutines.flow.Flow

interface CultivationRepository {
    fun observeXpEvents(): Flow<List<XpEvent>>
    suspend fun getAllXpEvents(): List<XpEvent>
    suspend fun insertXpEvent(event: XpEvent): Long
    suspend fun hasXpEventWithRefId(refId: String): Boolean

    fun observeRelapses(): Flow<List<Relapse>>
    suspend fun getAllRelapses(): List<Relapse>
    suspend fun getLatestRelapse(): Relapse?
    suspend fun insertRelapse(relapse: Relapse): Long
    suspend fun markRelapseFullAnalysisDone(relapseId: Long)
    suspend fun insertChainAnalysis(chain: ChainAnalysis)
    suspend fun getChainAnalysisCount(): Int

    fun observeActiveCracks(): Flow<List<Crack>>
    suspend fun getAllCracks(): List<Crack>
    suspend fun insertCrack(crack: Crack): Long
    suspend fun deleteExpiredCracks(nowMillis: Long)
    suspend fun clearAllCracks()

    fun observeLatestHealing(): Flow<HealingSession?>
    suspend fun getLatestHealing(): HealingSession?
    suspend fun upsertHealing(session: HealingSession): Long
    suspend fun getCompletedHealingCount(): Int

    fun observeSosSessions(): Flow<List<SosSession>>
    suspend fun getAllSosSessions(): List<SosSession>
    suspend fun insertSosSession(session: SosSession): Long

    fun observeCheckIns(): Flow<List<CheckIn>>
    suspend fun getAllCheckIns(): List<CheckIn>
    suspend fun getCheckInByDate(logicalDate: String): CheckIn?
    suspend fun insertCheckIn(checkIn: CheckIn)

    fun observeThoughtRecords(): Flow<List<ThoughtRecord>>
    suspend fun insertThoughtRecord(record: ThoughtRecord): Long

    fun observeRiskSituations(): Flow<List<RiskSituation>>
    suspend fun insertOrUpdateRiskSituation(item: RiskSituation): Pair<Long, Boolean>
    suspend fun deleteRiskSituation(id: Long)
    suspend fun updateRiskSortOrders(items: List<RiskSituation>)

    fun observeIfThenPlans(): Flow<List<IfThenPlan>>
    suspend fun getAllIfThenPlans(): List<IfThenPlan>
    suspend fun getIfThenPlanById(id: Long): IfThenPlan?
    suspend fun insertOrUpdateIfThenPlan(plan: IfThenPlan): Pair<Long, Boolean>
    suspend fun deleteIfThenPlan(id: Long)
    suspend fun incrementIfThenExecuted(id: Long)

    fun observeReplacements(): Flow<List<ReplacementAction>>
    suspend fun getAllReplacements(): List<ReplacementAction>
    suspend fun insertReplacement(action: ReplacementAction): Long
    suspend fun deleteReplacement(id: Long)

    fun observeFutureLetters(): Flow<List<FutureLetter>>
    suspend fun getAllFutureLetters(): List<FutureLetter>
    suspend fun insertFutureLetter(letter: FutureLetter): Long
    suspend fun deleteFutureLetter(id: Long)

    fun observeJournalEntries(): Flow<List<JournalEntry>>
    suspend fun insertJournalEntry(entry: JournalEntry): Long
    suspend fun deleteJournalEntry(id: Long)

    fun observeBlockLogs(): Flow<List<BlockLog>>
    suspend fun getAllBlockLogs(): List<BlockLog>
    suspend fun insertBlockLog(log: BlockLog): Long
    suspend fun markBlockLogFalsePositive(id: Long)

    fun observeBadgeUnlocks(): Flow<List<BadgeUnlock>>
    suspend fun getAllBadgeUnlocks(): List<BadgeUnlock>
    suspend fun insertBadgeUnlocks(unlocks: List<BadgeUnlock>)

    fun observeReports(): Flow<List<ReportRecord>>
    suspend fun insertReport(report: ReportRecord): Long

    fun observeUserValues(): Flow<List<UserValueItem>>
    suspend fun getAllUserValues(): List<UserValueItem>
    suspend fun replaceUserValues(items: List<UserValueItem>)

    fun observeProsCons(): Flow<ProsConsRecord>
    suspend fun saveProsCons(record: ProsConsRecord)
}

data class DomainSettingsSnapshot(
    val firstInstallMillis: Long,
    val onboardingCompleted: Boolean,
    val preDemotionLevelIndex: Int?,
    val consecutiveHealingsWithoutDemotion: Int,
    val reportViewed: Boolean
)

interface DomainSettingsGateway {
    suspend fun getSnapshot(): DomainSettingsSnapshot
    suspend fun setPreDemotionLevelIndex(levelIndex: Int?)
    suspend fun setConsecutiveHealingsWithoutDemotion(count: Int)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setReportViewed(viewed: Boolean)
}
