package com.xiuxin.app.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface XiuxinDao {
    // XP Events
    @Query("SELECT * FROM xp_events ORDER BY timestamp ASC")
    fun observeXpEvents(): Flow<List<XpEventEntity>>

    @Query("SELECT * FROM xp_events ORDER BY timestamp ASC")
    suspend fun getAllXpEvents(): List<XpEventEntity>

    @Insert
    suspend fun insertXpEvent(entity: XpEventEntity): Long

    @Query("SELECT EXISTS(SELECT 1 FROM xp_events WHERE refId = :refId)")
    suspend fun hasXpEventWithRefId(refId: String): Boolean

    // Relapses & Chain Analysis
    @Query("SELECT * FROM relapses ORDER BY occurredAt DESC")
    fun observeRelapses(): Flow<List<RelapseEntity>>

    @Query("SELECT * FROM relapses ORDER BY occurredAt DESC")
    suspend fun getAllRelapses(): List<RelapseEntity>

    @Query("SELECT * FROM relapses ORDER BY occurredAt DESC LIMIT 1")
    suspend fun getLatestRelapse(): RelapseEntity?

    @Insert
    suspend fun insertRelapse(entity: RelapseEntity): Long

    @Query("UPDATE relapses SET fullAnalysisDone = 1 WHERE id = :relapseId")
    suspend fun markRelapseFullAnalysisDone(relapseId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChainAnalysis(entity: ChainAnalysisEntity)

    @Query("SELECT * FROM chain_analyses")
    suspend fun getAllChainAnalyses(): List<ChainAnalysisEntity>

    @Query("SELECT COUNT(*) FROM chain_analyses")
    suspend fun getChainAnalysisCount(): Int

    // Cracks
    @Query("SELECT * FROM cracks ORDER BY createdAt ASC")
    fun observeCracks(): Flow<List<CrackEntity>>

    @Query("SELECT * FROM cracks ORDER BY createdAt ASC")
    suspend fun getAllCracks(): List<CrackEntity>

    @Insert
    suspend fun insertCrack(entity: CrackEntity): Long

    @Query("DELETE FROM cracks WHERE expiresAt <= :nowMillis")
    suspend fun deleteExpiredCracks(nowMillis: Long)

    @Query("DELETE FROM cracks")
    suspend fun clearAllCracks()

    // Healing
    @Query("SELECT * FROM healings ORDER BY id DESC LIMIT 1")
    fun observeLatestHealing(): Flow<HealingEntity?>

    @Query("SELECT * FROM healings ORDER BY id DESC LIMIT 1")
    suspend fun getLatestHealing(): HealingEntity?

    @Query("SELECT * FROM healings ORDER BY id ASC")
    suspend fun getAllHealings(): List<HealingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHealing(entity: HealingEntity): Long

    @Query("SELECT COUNT(*) FROM healings WHERE status = 'COMPLETED'")
    suspend fun getCompletedHealingCount(): Int

    // SOS
    @Query("SELECT * FROM sos_sessions ORDER BY startAt DESC")
    fun observeSosSessions(): Flow<List<SosSessionEntity>>

    @Query("SELECT * FROM sos_sessions ORDER BY startAt DESC")
    suspend fun getAllSosSessions(): List<SosSessionEntity>

    @Insert
    suspend fun insertSosSession(entity: SosSessionEntity): Long

    // Check-in
    @Query("SELECT * FROM check_ins ORDER BY timestamp DESC")
    fun observeCheckIns(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM check_ins ORDER BY timestamp DESC")
    suspend fun getAllCheckIns(): List<CheckInEntity>

    @Query("SELECT * FROM check_ins WHERE logicalDate = :logicalDate LIMIT 1")
    suspend fun getCheckInByDate(logicalDate: String): CheckInEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCheckIn(entity: CheckInEntity)

    // CBT
    @Query("SELECT * FROM thought_records ORDER BY createdAt DESC")
    fun observeThoughtRecords(): Flow<List<ThoughtRecordEntity>>

    @Query("SELECT * FROM thought_records ORDER BY createdAt DESC")
    suspend fun getAllThoughtRecords(): List<ThoughtRecordEntity>

    @Insert
    suspend fun insertThoughtRecord(entity: ThoughtRecordEntity): Long

    @Query("SELECT * FROM risk_situations ORDER BY sortOrder ASC, id ASC")
    fun observeRiskSituations(): Flow<List<RiskSituationEntity>>

    @Query("SELECT * FROM risk_situations ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllRiskSituations(): List<RiskSituationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRiskSituation(entity: RiskSituationEntity): Long

    @Update
    suspend fun updateRiskSituations(items: List<RiskSituationEntity>)

    @Query("DELETE FROM risk_situations WHERE id = :id")
    suspend fun deleteRiskSituation(id: Long)

    @Query("SELECT * FROM if_then_plans ORDER BY id DESC")
    fun observeIfThenPlans(): Flow<List<IfThenPlanEntity>>

    @Query("SELECT * FROM if_then_plans ORDER BY id DESC")
    suspend fun getAllIfThenPlans(): List<IfThenPlanEntity>

    @Query("SELECT * FROM if_then_plans WHERE id = :id LIMIT 1")
    suspend fun getIfThenPlanById(id: Long): IfThenPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIfThenPlan(entity: IfThenPlanEntity): Long

    @Query("DELETE FROM if_then_plans WHERE id = :id")
    suspend fun deleteIfThenPlan(id: Long)

    @Query("UPDATE if_then_plans SET executedCount = executedCount + 1 WHERE id = :id")
    suspend fun incrementIfThenExecuted(id: Long)

    @Query("SELECT * FROM replacements ORDER BY id DESC")
    fun observeReplacements(): Flow<List<ReplacementEntity>>

    @Query("SELECT * FROM replacements ORDER BY id DESC")
    suspend fun getAllReplacements(): List<ReplacementEntity>

    @Insert
    suspend fun insertReplacement(entity: ReplacementEntity): Long

    @Query("DELETE FROM replacements WHERE id = :id")
    suspend fun deleteReplacement(id: Long)

    @Query("SELECT * FROM future_letters ORDER BY createdAt DESC")
    fun observeFutureLetters(): Flow<List<LetterEntity>>

    @Query("SELECT * FROM future_letters ORDER BY createdAt DESC")
    suspend fun getAllFutureLetters(): List<LetterEntity>

    @Insert
    suspend fun insertFutureLetter(entity: LetterEntity): Long

    @Query("DELETE FROM future_letters WHERE id = :id")
    suspend fun deleteFutureLetter(id: Long)

    @Query("SELECT * FROM journals ORDER BY createdAt DESC")
    fun observeJournals(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journals ORDER BY createdAt DESC")
    suspend fun getAllJournals(): List<JournalEntity>

    @Insert
    suspend fun insertJournal(entity: JournalEntity): Long

    @Query("DELETE FROM journals WHERE id = :id")
    suspend fun deleteJournal(id: Long)

    // Guard logs & rules
    @Query("SELECT * FROM block_logs ORDER BY timestamp DESC")
    fun observeBlockLogs(): Flow<List<BlockLogEntity>>

    @Query("SELECT * FROM block_logs ORDER BY timestamp DESC")
    suspend fun getAllBlockLogs(): List<BlockLogEntity>

    @Insert
    suspend fun insertBlockLog(entity: BlockLogEntity): Long

    @Query("UPDATE block_logs SET markedFalsePositive = 1 WHERE id = :id")
    suspend fun markBlockLogFalsePositive(id: Long)

    @Query("SELECT * FROM guard_rules ORDER BY id DESC")
    fun observeGuardRules(): Flow<List<GuardRuleEntity>>

    @Query("SELECT * FROM guard_rules")
    suspend fun getAllGuardRules(): List<GuardRuleEntity>

    @Insert
    suspend fun insertGuardRule(entity: GuardRuleEntity): Long

    @Query("DELETE FROM guard_rules WHERE id = :id")
    suspend fun deleteGuardRule(id: Long)

    // Badges
    @Query("SELECT * FROM badge_unlocks ORDER BY unlockedAt DESC")
    fun observeBadgeUnlocks(): Flow<List<BadgeUnlockEntity>>

    @Query("SELECT * FROM badge_unlocks")
    suspend fun getAllBadgeUnlocks(): List<BadgeUnlockEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadgeUnlocks(items: List<BadgeUnlockEntity>)

    // Reports
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    suspend fun getAllReports(): List<ReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(entity: ReportEntity): Long

    // Values & ProsCons
    @Query("SELECT * FROM user_values ORDER BY id ASC")
    fun observeUserValues(): Flow<List<UserValueEntity>>

    @Query("SELECT * FROM user_values ORDER BY id ASC")
    suspend fun getAllUserValues(): List<UserValueEntity>

    @Query("DELETE FROM user_values")
    suspend fun clearUserValues()

    @Insert
    suspend fun insertUserValues(items: List<UserValueEntity>)

    @Query("SELECT * FROM pros_cons WHERE id = 1 LIMIT 1")
    fun observeProsCons(): Flow<ProsConsEntity?>

    @Query("SELECT * FROM pros_cons WHERE id = 1 LIMIT 1")
    suspend fun getProsCons(): ProsConsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProsCons(entity: ProsConsEntity)

    // Restore helper
    @Query("DELETE FROM xp_events") suspend fun clearXpEvents()
    @Query("DELETE FROM relapses") suspend fun clearRelapses()
    @Query("DELETE FROM chain_analyses") suspend fun clearChainAnalyses()
    @Query("DELETE FROM healings") suspend fun clearHealings()
    @Query("DELETE FROM sos_sessions") suspend fun clearSosSessions()
    @Query("DELETE FROM check_ins") suspend fun clearCheckIns()
    @Query("DELETE FROM thought_records") suspend fun clearThoughtRecords()
    @Query("DELETE FROM risk_situations") suspend fun clearRiskSituations()
    @Query("DELETE FROM if_then_plans") suspend fun clearIfThenPlans()
    @Query("DELETE FROM replacements") suspend fun clearReplacements()
    @Query("DELETE FROM future_letters") suspend fun clearFutureLetters()
    @Query("DELETE FROM journals") suspend fun clearJournals()
    @Query("DELETE FROM block_logs") suspend fun clearBlockLogs()
    @Query("DELETE FROM badge_unlocks") suspend fun clearBadgeUnlocks()
    @Query("DELETE FROM reports") suspend fun clearReports()
    @Query("DELETE FROM guard_rules") suspend fun clearGuardRules()
    @Query("DELETE FROM pros_cons") suspend fun clearProsCons()

    @Insert suspend fun insertAllXpEvents(items: List<XpEventEntity>)
    @Insert suspend fun insertAllRelapses(items: List<RelapseEntity>)
    @Insert suspend fun insertAllChainAnalyses(items: List<ChainAnalysisEntity>)
    @Insert suspend fun insertAllCracks(items: List<CrackEntity>)
    @Insert suspend fun insertAllHealings(items: List<HealingEntity>)
    @Insert suspend fun insertAllSosSessions(items: List<SosSessionEntity>)
    @Insert suspend fun insertAllCheckIns(items: List<CheckInEntity>)
    @Insert suspend fun insertAllThoughtRecords(items: List<ThoughtRecordEntity>)
    @Insert suspend fun insertAllRiskSituations(items: List<RiskSituationEntity>)
    @Insert suspend fun insertAllIfThenPlans(items: List<IfThenPlanEntity>)
    @Insert suspend fun insertAllReplacements(items: List<ReplacementEntity>)
    @Insert suspend fun insertAllFutureLetters(items: List<LetterEntity>)
    @Insert suspend fun insertAllJournals(items: List<JournalEntity>)
    @Insert suspend fun insertAllBlockLogs(items: List<BlockLogEntity>)
    @Insert suspend fun insertAllGuardRules(items: List<GuardRuleEntity>)
    @Insert suspend fun insertAllReports(items: List<ReportEntity>)
}
