package com.xiuxin.app.domain.usecase

import com.xiuxin.app.domain.model.BadgeId
import com.xiuxin.app.domain.model.BadgeUnlock
import com.xiuxin.app.domain.model.CultivationLevel
import com.xiuxin.app.domain.model.HealingStatus
import com.xiuxin.app.domain.model.XpEvent
import com.xiuxin.app.domain.model.XpEventType
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.rules.BadgeRules
import com.xiuxin.app.domain.rules.BadgeStatsSnapshot
import com.xiuxin.app.domain.rules.CrackAndHealingRules
import com.xiuxin.app.domain.rules.RealmRules
import com.xiuxin.app.domain.rules.StreakRules
import com.xiuxin.app.domain.rules.XpRules
import com.xiuxin.app.domain.time.LogicalClock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class ActionOutcome(
    val xpGained: Int,
    val previousLevel: CultivationLevel,
    val newLevel: CultivationLevel,
    val leveledUp: Boolean = newLevel.index > previousLevel.index,
    val demoted: Boolean = false,
    val healingCompleted: Boolean = false,
    val newlyUnlockedBadges: List<BadgeId> = emptyList(),
    val message: String = ""
)

class StateEvaluator(
    private val repo: CultivationRepository,
    private val settings: DomainSettingsGateway,
    private val clock: LogicalClock
) {
    private val mutex = Mutex()

    suspend fun <T> withLock(block: suspend () -> T): T = mutex.withLock { block() }

    suspend fun recordXpAndEvaluate(
        type: XpEventType,
        amount: Int,
        refId: String = ""
    ): ActionOutcome = mutex.withLock {
        val now = clock.nowMillis()
        val beforeTotal = repo.getAllXpEvents().sumOf { it.amount }.coerceAtLeast(0)
        val prevLevel = RealmRules.levelForXp(beforeTotal)

        if (amount != 0) {
            repo.insertXpEvent(
                XpEvent(
                    type = type,
                    amount = amount,
                    timestamp = now,
                    refId = refId
                )
            )
        }

        val healingCompleted = advanceHealingIfApplicable(type, amount, now)
        val milestoneXp = syncStreakMilestonesLocked(now)
        val unlockedBadges = evaluateAndGrantBadgesLocked(now)

        val afterTotal = repo.getAllXpEvents().sumOf { it.amount }.coerceAtLeast(0)
        val newLevel = RealmRules.levelForXp(afterTotal)

        // 检查降级后是否升回原阶段，达成则清除 preDemotionLevelIndex
        val snap = settings.getSnapshot()
        if (snap.preDemotionLevelIndex != null && newLevel.index >= snap.preDemotionLevelIndex) {
            settings.setPreDemotionLevelIndex(null)
        }

        val totalGained = amount + milestoneXp + unlockedBadges.sumOf { it.xpReward }
        return ActionOutcome(
            xpGained = totalGained,
            previousLevel = prevLevel,
            newLevel = newLevel,
            leveledUp = newLevel.index > prevLevel.index,
            healingCompleted = healingCompleted,
            newlyUnlockedBadges = unlockedBadges
        )
    }

    suspend fun syncTimeDrivenState(): ActionOutcome = mutex.withLock {
        val now = clock.nowMillis()
        val beforeTotal = repo.getAllXpEvents().sumOf { it.amount }.coerceAtLeast(0)
        val prevLevel = RealmRules.levelForXp(beforeTotal)

        repo.deleteExpiredCracks(now)

        var healingCompleted = false
        val latestHealing = repo.getLatestHealing()
        if (latestHealing != null && latestHealing.status == HealingStatus.ACTIVE) {
            val synced = CrackAndHealingRules.syncHealing(latestHealing, now)
            if (synced != null && synced != latestHealing) {
                repo.upsertHealing(synced)
                if (synced.status == HealingStatus.COMPLETED) {
                    healingCompleted = true
                    onHealingCompletedLocked()
                }
            }
        }

        val milestoneXp = syncStreakMilestonesLocked(now)
        val unlockedBadges = evaluateAndGrantBadgesLocked(now)
        val afterTotal = repo.getAllXpEvents().sumOf { it.amount }.coerceAtLeast(0)
        val newLevel = RealmRules.levelForXp(afterTotal)

        return ActionOutcome(
            xpGained = milestoneXp + unlockedBadges.sumOf { it.xpReward },
            previousLevel = prevLevel,
            newLevel = newLevel,
            healingCompleted = healingCompleted,
            newlyUnlockedBadges = unlockedBadges
        )
    }

    internal suspend fun advanceHealingIfApplicable(
        type: XpEventType,
        amount: Int,
        now: Long
    ): Boolean {
        val latest = repo.getLatestHealing() ?: return false
        if (latest.status != HealingStatus.ACTIVE) return false
        val result = CrackAndHealingRules.applyPositiveActionToHealing(latest, type, amount, now)
            ?: return false
        repo.upsertHealing(result.updatedHealing)
        if (result.justCompleted) {
            onHealingCompletedLocked()
        }
        return result.justCompleted
    }

    private suspend fun onHealingCompletedLocked() {
        val snap = settings.getSnapshot()
        settings.setConsecutiveHealingsWithoutDemotion(snap.consecutiveHealingsWithoutDemotion + 1)
    }

    internal suspend fun syncStreakMilestonesLocked(now: Long): Int {
        val snap = settings.getSnapshot()
        val latestRelapse = repo.getLatestRelapse()
        val anchor = StreakRules.streakAnchorMillis(snap.firstInstallMillis, latestRelapse?.occurredAt)
        val streakDays = StreakRules.calculateStreakDays(clock, snap.firstInstallMillis, latestRelapse?.occurredAt)

        var gained = 0
        for ((days, xp) in XpRules.STREAK_MILESTONES) {
            if (streakDays >= days) {
                val refId = "streak_${anchor}_$days"
                if (!repo.hasXpEventWithRefId(refId)) {
                    repo.insertXpEvent(
                        XpEvent(
                            type = XpEventType.STREAK_MILESTONE,
                            amount = xp,
                            timestamp = now,
                            refId = refId
                        )
                    )
                    gained += xp
                }
            }
        }
        return gained
    }

    internal suspend fun evaluateAndGrantBadgesLocked(now: Long): List<BadgeId> {
        val snap = settings.getSnapshot()
        val latestRelapse = repo.getLatestRelapse()
        val streakDays = StreakRules.calculateStreakDays(clock, snap.firstInstallMillis, latestRelapse?.occurredAt)
        val totalXp = repo.getAllXpEvents().sumOf { it.amount }.coerceAtLeast(0)
        val currentLevel = RealmRules.levelForXp(totalXp)

        val sosSessions = repo.getAllSosSessions()
        val successfulSos = sosSessions.filter { it.success }
        val maxDrop = successfulSos.maxOfOrNull {
            val b = it.urgeBefore ?: 0
            val a = it.urgeAfter ?: 0
            (b - a).coerceAtLeast(0)
        } ?: 0

        val plans = repo.getAllIfThenPlans()
        val totalExecutedPlans = plans.sumOf { it.executedCount }
        val xpEvents = repo.getAllXpEvents()

        val thoughts = xpEvents.count { it.type == XpEventType.THOUGHT_RECORD }
        val cbtCount = xpEvents.count {
            it.type == XpEventType.THOUGHT_RECORD ||
                it.type == XpEventType.RISK_MAP_CREATE ||
                it.type == XpEventType.IF_THEN_CREATE ||
                it.type == XpEventType.REPLACEMENT_ADD ||
                it.type == XpEventType.FUTURE_LETTER
        }
        val mindfulnessCount = xpEvents.count {
            it.type == XpEventType.BREATHING || it.type == XpEventType.URGE_SURFING
        }

        val stats = BadgeStatsSnapshot(
            streakDays = streakDays,
            successfulSosCount = successfulSos.size,
            maxSosUrgeDrop = maxDrop,
            thoughtRecordCount = thoughts,
            riskSituationCount = xpEvents.count { it.type == XpEventType.RISK_MAP_CREATE },
            ifThenExecutedCount = totalExecutedPlans,
            futureLetterCount = repo.getAllFutureLetters().size,
            replacementActionCount = repo.getAllReplacements().size,
            chainAnalysisCount = repo.getChainAnalysisCount(),
            totalCompletedHealings = repo.getCompletedHealingCount(),
            consecutiveHealingsWithoutDemotion = snap.consecutiveHealingsWithoutDemotion,
            currentLevelIndex = currentLevel.index,
            preDemotionLevelIndex = snap.preDemotionLevelIndex,
            onboardingCompleted = snap.onboardingCompleted,
            checkInCount = repo.getAllCheckIns().size,
            anySosAttemptCount = sosSessions.size,
            mindfulnessCount = mindfulnessCount,
            journalCount = xpEvents.count { it.type == XpEventType.JOURNAL },
            cbtAnyCount = cbtCount,
            reportViewed = snap.reportViewed
        )

        val existing = repo.getAllBadgeUnlocks().map { it.badgeId }.toSet()
        val newlyUnlocked = BadgeRules.evaluateNewUnlocks(existing, stats)
        if (newlyUnlocked.isNotEmpty()) {
            repo.insertBadgeUnlocks(newlyUnlocked.map { BadgeUnlock(it, now) })
            newlyUnlocked.forEach { badge ->
                repo.insertXpEvent(
                    XpEvent(
                        type = XpEventType.BADGE_UNLOCK,
                        amount = badge.xpReward,
                        timestamp = now,
                        refId = "badge_${badge.name}"
                    )
                )
            }
        }
        return newlyUnlocked
    }
}
