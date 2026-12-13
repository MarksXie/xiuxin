package com.xiuxin.app.domain.usecase

import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.rules.*
import com.xiuxin.app.domain.time.LogicalClock

class SubmitCheckInUseCase(
    private val repo: CultivationRepository,
    private val evaluator: StateEvaluator,
    private val clock: LogicalClock
) {
    suspend operator fun invoke(mood: Int, energy: Int, urge: Int, note: String): ActionOutcome {
        val logicalDate = clock.currentLogicalDate().toString()
        val existing = repo.getCheckInByDate(logicalDate)
        if (existing != null) {
            return evaluator.syncTimeDrivenState().copy(
                xpGained = 0,
                message = "今日已完成打卡，明天再来吧"
            )
        }
        repo.insertCheckIn(
            CheckIn(
                logicalDate = logicalDate,
                timestamp = clock.nowMillis(),
                mood = mood.coerceIn(1, 5),
                energy = energy.coerceIn(1, 5),
                urge = urge.coerceIn(1, 5),
                note = note.trim()
            )
        )
        return evaluator.recordXpAndEvaluate(
            type = XpEventType.CHECK_IN,
            amount = XpRules.CHECK_IN_XP,
            refId = "checkin_$logicalDate"
        ).copy(message = "打卡成功，+${XpRules.CHECK_IN_XP} 经验")
    }
}

class CompleteSosUseCase(
    private val repo: CultivationRepository,
    private val evaluator: StateEvaluator
) {
    suspend operator fun invoke(
        source: SosSource,
        startAt: Long,
        endAt: Long,
        urgeBefore: Int?,
        urgeAfter: Int?
    ): ActionOutcome {
        val (success, xp) = XpRules.calculateSosOutcome(startAt, endAt, urgeBefore, urgeAfter)
        val sessionId = repo.insertSosSession(
            SosSession(
                source = source,
                startAt = startAt,
                endAt = endAt,
                urgeBefore = urgeBefore,
                urgeAfter = urgeAfter,
                success = success,
                xpAwarded = xp
            )
        )
        return if (success) {
            evaluator.recordXpAndEvaluate(
                type = XpEventType.SOS_SUCCESS,
                amount = xp,
                refId = "sos_$sessionId"
            ).copy(message = "稳住了这一波冲动，+$xp 经验")
        } else {
            evaluator.syncTimeDrivenState().copy(
                xpGained = 0,
                message = "已记录本次冷静过程（满5分钟且完成前后打分可获经验）"
            )
        }
    }
}

data class RelapseOutcome(
    val relapseId: Long,
    val ruleResult: RelapseRuleResult,
    val newlyUnlockedBadges: List<BadgeId>
)

class ReportRelapseUseCase(
    private val repo: CultivationRepository,
    private val settings: DomainSettingsGateway,
    private val evaluator: StateEvaluator,
    private val clock: LogicalClock
) {
    suspend operator fun invoke(
        occurredAtMillis: Long,
        urge: Int,
        triggerTags: List<String>
    ): RelapseOutcome = evaluator.withLock {
        val now = clock.nowMillis()
        val effectiveTime = occurredAtMillis.coerceAtMost(now)
        val logicalDate = clock.toLogicalDate(effectiveTime).toString()

        val relapseId = repo.insertRelapse(
            Relapse(
                occurredAt = effectiveTime,
                logicalDate = logicalDate,
                urge = urge.coerceIn(1, 10),
                triggerTags = triggerTags.ifEmpty { listOf(TriggerTag.OTHER.label) },
                fullAnalysisDone = false
            )
        )

        val currentTotalXp = repo.getAllXpEvents().sumOf { it.amount }.coerceAtLeast(0)
        val activeCracks = repo.getAllCracks()
        val latestHealing = repo.getLatestHealing()

        val ruleResult = CrackAndHealingRules.handleRelapse(
            relapseId = relapseId,
            nowMillis = now,
            existingCracks = activeCracks,
            currentHealing = latestHealing,
            currentTotalXp = currentTotalXp
        )

        if (ruleResult.previousHealingBroken != null) {
            repo.upsertHealing(ruleResult.previousHealingBroken)
        }
        if (ruleResult.clearExistingCracks) {
            repo.clearAllCracks()
        } else if (ruleResult.newCrack != null) {
            repo.insertCrack(ruleResult.newCrack)
        }
        repo.upsertHealing(ruleResult.newHealing)

        if (ruleResult.demoted) {
            if (ruleResult.demoteXpDelta != 0) {
                repo.insertXpEvent(
                    XpEvent(
                        type = XpEventType.DEMOTION,
                        amount = ruleResult.demoteXpDelta,
                        timestamp = now,
                        refId = "demote_$relapseId"
                    )
                )
            }
            val snap = settings.getSnapshot()
            val prevPeak = maxOf(
                snap.preDemotionLevelIndex ?: 0,
                ruleResult.previousLevel.index
            )
            if (prevPeak > ruleResult.newLevel.index) {
                settings.setPreDemotionLevelIndex(prevPeak)
            }
            settings.setConsecutiveHealingsWithoutDemotion(0)
        }

        val badges = evaluator.evaluateAndGrantBadgesLocked(now)
        RelapseOutcome(
            relapseId = relapseId,
            ruleResult = ruleResult,
            newlyUnlockedBadges = badges
        )
    }
}

class CompleteChainAnalysisUseCase(
    private val repo: CultivationRepository,
    private val evaluator: StateEvaluator
) {
    suspend operator fun invoke(chain: ChainAnalysis, alsoCreatePlan: Boolean): ActionOutcome {
        repo.insertChainAnalysis(chain)
        repo.markRelapseFullAnalysisDone(chain.relapseId)

        var totalOutcome = evaluator.recordXpAndEvaluate(
            type = XpEventType.CHAIN_ANALYSIS,
            amount = XpRules.CHAIN_ANALYSIS_XP,
            refId = "chain_${chain.relapseId}"
        )

        if (alsoCreatePlan && chain.situation.isNotBlank() && chain.nextPlan.isNotBlank()) {
            val (planId, isNew) = repo.insertOrUpdateIfThenPlan(
                IfThenPlan(
                    riskSituationId = null,
                    ifText = chain.situation.trim(),
                    thenText = chain.nextPlan.trim(),
                    reminderHour = null,
                    reminderMinute = null,
                    repeatDaysOfWeek = emptyList(),
                    enabled = true
                )
            )
            if (isNew) {
                val planOutcome = evaluator.recordXpAndEvaluate(
                    type = XpEventType.IF_THEN_CREATE,
                    amount = XpRules.IF_THEN_CREATE_XP,
                    refId = "plan_$planId"
                )
                totalOutcome = totalOutcome.copy(
                    xpGained = totalOutcome.xpGained + planOutcome.xpGained,
                    newLevel = planOutcome.newLevel,
                    leveledUp = planOutcome.newLevel.index > totalOutcome.previousLevel.index,
                    healingCompleted = totalOutcome.healingCompleted || planOutcome.healingCompleted,
                    newlyUnlockedBadges = (totalOutcome.newlyUnlockedBadges + planOutcome.newlyUnlockedBadges).distinct()
                )
            }
        }
        return totalOutcome.copy(message = "行为链复盘已完成，+${totalOutcome.xpGained} 经验")
    }
}
