package com.xiuxin.app.data.repo

import com.xiuxin.app.data.db.*
import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CultivationRepositoryImpl @Inject constructor(
    private val dao: XiuxinDao
) : CultivationRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private fun decodeStringList(raw: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())

    private fun decodeIntList(raw: String): List<Int> =
        runCatching { json.decodeFromString<List<Int>>(raw) }.getOrDefault(emptyList())

    override fun observeXpEvents(): Flow<List<XpEvent>> =
        dao.observeXpEvents().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllXpEvents(): List<XpEvent> =
        dao.getAllXpEvents().map { it.toDomain() }

    override suspend fun insertXpEvent(event: XpEvent): Long =
        dao.insertXpEvent(event.toEntity())

    override suspend fun hasXpEventWithRefId(refId: String): Boolean =
        dao.hasXpEventWithRefId(refId)

    override fun observeRelapses(): Flow<List<Relapse>> =
        dao.observeRelapses().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllRelapses(): List<Relapse> =
        dao.getAllRelapses().map { it.toDomain() }

    override suspend fun getLatestRelapse(): Relapse? =
        dao.getLatestRelapse()?.toDomain()

    override suspend fun insertRelapse(relapse: Relapse): Long =
        dao.insertRelapse(relapse.toEntity())

    override suspend fun markRelapseFullAnalysisDone(relapseId: Long) =
        dao.markRelapseFullAnalysisDone(relapseId)

    override suspend fun insertChainAnalysis(chain: ChainAnalysis) =
        dao.insertChainAnalysis(chain.toEntity())

    override suspend fun getChainAnalysisCount(): Int =
        dao.getChainAnalysisCount()

    override fun observeActiveCracks(): Flow<List<Crack>> =
        dao.observeCracks().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllCracks(): List<Crack> =
        dao.getAllCracks().map { it.toDomain() }

    override suspend fun insertCrack(crack: Crack): Long =
        dao.insertCrack(crack.toEntity())

    override suspend fun deleteExpiredCracks(nowMillis: Long) =
        dao.deleteExpiredCracks(nowMillis)

    override suspend fun clearAllCracks() =
        dao.clearAllCracks()

    override fun observeLatestHealing(): Flow<HealingSession?> =
        dao.observeLatestHealing().map { it?.toDomain() }

    override suspend fun getLatestHealing(): HealingSession? =
        dao.getLatestHealing()?.toDomain()

    override suspend fun upsertHealing(session: HealingSession): Long =
        dao.upsertHealing(session.toEntity())

    override suspend fun getCompletedHealingCount(): Int =
        dao.getCompletedHealingCount()

    override fun observeSosSessions(): Flow<List<SosSession>> =
        dao.observeSosSessions().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllSosSessions(): List<SosSession> =
        dao.getAllSosSessions().map { it.toDomain() }

    override suspend fun insertSosSession(session: SosSession): Long =
        dao.insertSosSession(session.toEntity())

    override fun observeCheckIns(): Flow<List<CheckIn>> =
        dao.observeCheckIns().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllCheckIns(): List<CheckIn> =
        dao.getAllCheckIns().map { it.toDomain() }

    override suspend fun getCheckInByDate(logicalDate: String): CheckIn? =
        dao.getCheckInByDate(logicalDate)?.toDomain()

    override suspend fun insertCheckIn(checkIn: CheckIn) =
        dao.insertCheckIn(checkIn.toEntity())

    override fun observeThoughtRecords(): Flow<List<ThoughtRecord>> =
        dao.observeThoughtRecords().map { list -> list.map { it.toDomain() } }

    override suspend fun insertThoughtRecord(record: ThoughtRecord): Long =
        dao.insertThoughtRecord(record.toEntity())

    override fun observeRiskSituations(): Flow<List<RiskSituation>> =
        dao.observeRiskSituations().map { list -> list.map { it.toDomain() } }

    override suspend fun insertOrUpdateRiskSituation(item: RiskSituation): Pair<Long, Boolean> {
        val isNew = item.id == 0L
        val id = dao.insertRiskSituation(item.toEntity())
        return id to isNew
    }

    override suspend fun deleteRiskSituation(id: Long) =
        dao.deleteRiskSituation(id)

    override suspend fun updateRiskSortOrders(items: List<RiskSituation>) =
        dao.updateRiskSituations(items.mapIndexed { idx, item -> item.copy(sortOrder = idx).toEntity() })

    override fun observeIfThenPlans(): Flow<List<IfThenPlan>> =
        dao.observeIfThenPlans().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllIfThenPlans(): List<IfThenPlan> =
        dao.getAllIfThenPlans().map { it.toDomain() }

    override suspend fun getIfThenPlanById(id: Long): IfThenPlan? =
        dao.getIfThenPlanById(id)?.toDomain()

    override suspend fun insertOrUpdateIfThenPlan(plan: IfThenPlan): Pair<Long, Boolean> {
        val isNew = plan.id == 0L
        val id = dao.insertIfThenPlan(plan.toEntity())
        return id to isNew
    }

    override suspend fun deleteIfThenPlan(id: Long) =
        dao.deleteIfThenPlan(id)

    override suspend fun incrementIfThenExecuted(id: Long) =
        dao.incrementIfThenExecuted(id)

    override fun observeReplacements(): Flow<List<ReplacementAction>> =
        dao.observeReplacements().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllReplacements(): List<ReplacementAction> =
        dao.getAllReplacements().map { it.toDomain() }

    override suspend fun insertReplacement(action: ReplacementAction): Long =
        dao.insertReplacement(action.toEntity())

    override suspend fun deleteReplacement(id: Long) =
        dao.deleteReplacement(id)

    override fun observeFutureLetters(): Flow<List<FutureLetter>> =
        dao.observeFutureLetters().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllFutureLetters(): List<FutureLetter> =
        dao.getAllFutureLetters().map { it.toDomain() }

    override suspend fun insertFutureLetter(letter: FutureLetter): Long =
        dao.insertFutureLetter(letter.toEntity())

    override suspend fun deleteFutureLetter(id: Long) =
        dao.deleteFutureLetter(id)

    override fun observeJournalEntries(): Flow<List<JournalEntry>> =
        dao.observeJournals().map { list -> list.map { it.toDomain() } }

    override suspend fun insertJournalEntry(entry: JournalEntry): Long =
        dao.insertJournal(entry.toEntity())

    override suspend fun deleteJournalEntry(id: Long) =
        dao.deleteJournal(id)

    override fun observeBlockLogs(): Flow<List<BlockLog>> =
        dao.observeBlockLogs().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllBlockLogs(): List<BlockLog> =
        dao.getAllBlockLogs().map { it.toDomain() }

    override suspend fun insertBlockLog(log: BlockLog): Long =
        dao.insertBlockLog(log.toEntity())

    override suspend fun markBlockLogFalsePositive(id: Long) =
        dao.markBlockLogFalsePositive(id)

    override fun observeBadgeUnlocks(): Flow<List<BadgeUnlock>> =
        dao.observeBadgeUnlocks().map { list ->
            list.mapNotNull { entity ->
                runCatching { BadgeId.valueOf(entity.badgeId) }.getOrNull()
                    ?.let { BadgeUnlock(it, entity.unlockedAt) }
            }
        }

    override suspend fun getAllBadgeUnlocks(): List<BadgeUnlock> =
        dao.getAllBadgeUnlocks().mapNotNull { entity ->
            runCatching { BadgeId.valueOf(entity.badgeId) }.getOrNull()
                ?.let { BadgeUnlock(it, entity.unlockedAt) }
        }

    override suspend fun insertBadgeUnlocks(unlocks: List<BadgeUnlock>) =
        dao.insertBadgeUnlocks(unlocks.map { BadgeUnlockEntity(it.badgeId.name, it.unlockedAt) })

    override fun observeReports(): Flow<List<ReportRecord>> =
        dao.observeReports().map { list -> list.map { it.toDomain() } }

    override suspend fun insertReport(report: ReportRecord): Long =
        dao.insertReport(report.toEntity())

    override fun observeUserValues(): Flow<List<UserValueItem>> =
        dao.observeUserValues().map { list -> list.map { UserValueItem(it.id, it.valueName, it.statement) } }

    override suspend fun getAllUserValues(): List<UserValueItem> =
        dao.getAllUserValues().map { UserValueItem(it.id, it.valueName, it.statement) }

    override suspend fun replaceUserValues(items: List<UserValueItem>) {
        dao.clearUserValues()
        dao.insertUserValues(items.map { UserValueEntity(valueName = it.valueName, statement = it.statement) })
    }

    override fun observeProsCons(): Flow<ProsConsRecord> =
        dao.observeProsCons().map { entity ->
            if (entity == null) ProsConsRecord()
            else ProsConsRecord(entity.quitBenefits, entity.quitCosts, entity.keepBenefits, entity.keepCosts)
        }

    override suspend fun saveProsCons(record: ProsConsRecord) {
        dao.saveProsCons(
            ProsConsEntity(
                id = 1,
                quitBenefits = record.quitBenefits,
                quitCosts = record.quitCosts,
                keepBenefits = record.keepBenefits,
                keepCosts = record.keepCosts
            )
        )
    }

    private fun XpEventEntity.toDomain() = XpEvent(
        id = id,
        type = XpEventType.valueOf(type),
        amount = amount,
        timestamp = timestamp,
        refId = refId
    )

    private fun XpEvent.toEntity() = XpEventEntity(
        id = id,
        type = type.name,
        amount = amount,
        timestamp = timestamp,
        refId = refId
    )

    private fun RelapseEntity.toDomain() = Relapse(
        id = id,
        occurredAt = occurredAt,
        logicalDate = logicalDate,
        urge = urge,
        triggerTags = decodeStringList(triggerTagsJson),
        fullAnalysisDone = fullAnalysisDone
    )

    private fun Relapse.toEntity() = RelapseEntity(
        id = id,
        occurredAt = occurredAt,
        logicalDate = logicalDate,
        urge = urge,
        triggerTagsJson = json.encodeToString(triggerTags),
        fullAnalysisDone = fullAnalysisDone
    )

    private fun ChainAnalysis.toEntity() = ChainAnalysisEntity(
        relapseId = relapseId,
        situation = situation,
        thought = thought,
        emotion = emotion,
        behavior = behavior,
        consequence = consequence,
        nextPlan = nextPlan
    )

    private fun CrackEntity.toDomain() = Crack(id, relapseId, createdAt, expiresAt)
    private fun Crack.toEntity() = CrackEntity(id, relapseId, createdAt, expiresAt)

    private fun HealingEntity.toDomain() = HealingSession(
        id = id,
        startAt = startAt,
        lastUpdatedAt = lastUpdatedAt,
        remainingMs = remainingMs,
        status = HealingStatus.valueOf(status)
    )

    private fun HealingSession.toEntity() = HealingEntity(
        id = id,
        startAt = startAt,
        lastUpdatedAt = lastUpdatedAt,
        remainingMs = remainingMs,
        status = status.name
    )

    private fun SosSessionEntity.toDomain() = SosSession(
        id = id,
        source = SosSource.valueOf(source),
        startAt = startAt,
        endAt = endAt,
        urgeBefore = urgeBefore,
        urgeAfter = urgeAfter,
        success = success,
        xpAwarded = xpAwarded
    )

    private fun SosSession.toEntity() = SosSessionEntity(
        id = id,
        source = source.name,
        startAt = startAt,
        endAt = endAt,
        urgeBefore = urgeBefore,
        urgeAfter = urgeAfter,
        success = success,
        xpAwarded = xpAwarded
    )

    private fun CheckInEntity.toDomain() = CheckIn(logicalDate, timestamp, mood, energy, urge, note)
    private fun CheckIn.toEntity() = CheckInEntity(logicalDate, timestamp, mood, energy, urge, note)

    private fun ThoughtRecordEntity.toDomain() = ThoughtRecord(
        id = id,
        createdAt = createdAt,
        situation = situation,
        automaticThought = automaticThought,
        emotion = emotion,
        emotionIntensityBefore = emotionIntensityBefore,
        distortions = decodeStringList(distortionsJson),
        alternativeThought = alternativeThought,
        emotionIntensityAfter = emotionIntensityAfter
    )

    private fun ThoughtRecord.toEntity() = ThoughtRecordEntity(
        id = id,
        createdAt = createdAt,
        situation = situation,
        automaticThought = automaticThought,
        emotion = emotion,
        emotionIntensityBefore = emotionIntensityBefore,
        distortionsJson = json.encodeToString(distortions),
        alternativeThought = alternativeThought,
        emotionIntensityAfter = emotionIntensityAfter
    )

    private fun RiskSituationEntity.toDomain() = RiskSituation(
        id = id,
        category = runCatching { RiskCategory.valueOf(category) }.getOrDefault(RiskCategory.SCENE),
        description = description,
        dangerLevel = dangerLevel,
        sortOrder = sortOrder
    )

    private fun RiskSituation.toEntity() = RiskSituationEntity(
        id = id,
        category = category.name,
        description = description,
        dangerLevel = dangerLevel,
        sortOrder = sortOrder
    )

    private fun IfThenPlanEntity.toDomain() = IfThenPlan(
        id = id,
        riskSituationId = riskSituationId,
        ifText = ifText,
        thenText = thenText,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        repeatDaysOfWeek = decodeIntList(repeatDaysJson),
        enabled = enabled,
        executedCount = executedCount
    )

    private fun IfThenPlan.toEntity() = IfThenPlanEntity(
        id = id,
        riskSituationId = riskSituationId,
        ifText = ifText,
        thenText = thenText,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        repeatDaysJson = json.encodeToString(repeatDaysOfWeek),
        enabled = enabled,
        executedCount = executedCount
    )

    private fun ReplacementEntity.toDomain() = ReplacementAction(
        id = id,
        content = content,
        category = runCatching { ReplacementCategory.valueOf(category) }.getOrDefault(ReplacementCategory.BODY),
        estimatedMinutes = estimatedMinutes
    )

    private fun ReplacementAction.toEntity() = ReplacementEntity(
        id = id,
        content = content,
        category = category.name,
        estimatedMinutes = estimatedMinutes
    )

    private fun LetterEntity.toDomain() = FutureLetter(id, createdAt, title, content, stateScore)
    private fun FutureLetter.toEntity() = LetterEntity(id, createdAt, title, content, stateScore)

    private fun JournalEntity.toDomain() = JournalEntry(id, createdAt, logicalDate, title, content)
    private fun JournalEntry.toEntity() = JournalEntity(id, createdAt, logicalDate, title, content)

    private fun BlockLogEntity.toDomain() = BlockLog(
        id = id,
        timestamp = timestamp,
        matchType = runCatching { MatchType.valueOf(matchType) }.getOrDefault(MatchType.KEYWORD),
        sourcePkg = sourcePkg,
        markedFalsePositive = markedFalsePositive
    )

    private fun BlockLog.toEntity() = BlockLogEntity(
        id = id,
        timestamp = timestamp,
        matchType = matchType.name,
        sourcePkg = sourcePkg,
        markedFalsePositive = markedFalsePositive
    )

    private fun ReportEntity.toDomain() = ReportRecord(
        id = id,
        periodType = periodType,
        periodKey = periodKey,
        createdAt = createdAt,
        statsJson = statsJson,
        aiText = aiText,
        status = status
    )

    private fun ReportRecord.toEntity() = ReportEntity(
        id = id,
        periodType = periodType,
        periodKey = periodKey,
        createdAt = createdAt,
        statsJson = statsJson,
        aiText = aiText,
        status = status
    )
}
