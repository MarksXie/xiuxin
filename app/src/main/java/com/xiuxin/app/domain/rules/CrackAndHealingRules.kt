package com.xiuxin.app.domain.rules

import com.xiuxin.app.domain.model.Crack
import com.xiuxin.app.domain.model.CultivationLevel
import com.xiuxin.app.domain.model.HealingSession
import com.xiuxin.app.domain.model.HealingStatus
import com.xiuxin.app.domain.model.XpEventType

data class RelapseRuleResult(
    val newCrack: Crack?,
    val clearExistingCracks: Boolean,
    val previousHealingBroken: HealingSession?,
    val newHealing: HealingSession,
    val demoted: Boolean,
    val demoteXpDelta: Int,
    val previousLevel: CultivationLevel,
    val newLevel: CultivationLevel,
    val demoteReason: String?
)

data class HealingAdvanceResult(
    val updatedHealing: HealingSession,
    val justCompleted: Boolean
)

object CrackAndHealingRules {
    const val HEALING_DURATION_MS: Long = 72L * 3600_000L
    const val ACCELERATE_STEP_MS: Long = 6L * 3600_000L
    const val CRACK_WINDOW_MS: Long = 30L * 24L * 3600_000L
    const val CRACKS_FOR_DEMOTION: Int = 3

    fun filterActiveCracks(cracks: List<Crack>, nowMillis: Long): List<Crack> {
        return cracks.filter { it.expiresAt > nowMillis }
    }

    fun syncHealing(session: HealingSession?, nowMillis: Long): HealingSession? {
        if (session == null) return null
        if (session.status != HealingStatus.ACTIVE) return session
        val elapsed = (nowMillis - session.lastUpdatedAt).coerceAtLeast(0L)
        val remaining = (session.remainingMs - elapsed).coerceAtLeast(0L)
        return session.copy(
            lastUpdatedAt = nowMillis,
            remainingMs = remaining,
            status = if (remaining == 0L) HealingStatus.COMPLETED else HealingStatus.ACTIVE
        )
    }

    fun applyPositiveActionToHealing(
        session: HealingSession?,
        eventType: XpEventType,
        xpAwarded: Int,
        nowMillis: Long
    ): HealingAdvanceResult? {
        if (session == null || !eventType.acceleratesHealing || xpAwarded <= 0) return null
        val synced = syncHealing(session, nowMillis) ?: return null
        if (synced.status != HealingStatus.ACTIVE) {
            return HealingAdvanceResult(
                updatedHealing = synced,
                justCompleted = session.status == HealingStatus.ACTIVE && synced.status == HealingStatus.COMPLETED
            )
        }
        val nextRemaining = (synced.remainingMs - ACCELERATE_STEP_MS).coerceAtLeast(0L)
        val completed = nextRemaining == 0L
        return HealingAdvanceResult(
            updatedHealing = synced.copy(
                lastUpdatedAt = nowMillis,
                remainingMs = nextRemaining,
                status = if (completed) HealingStatus.COMPLETED else HealingStatus.ACTIVE
            ),
            justCompleted = completed
        )
    }

    fun handleRelapse(
        relapseId: Long,
        nowMillis: Long,
        existingCracks: List<Crack>,
        currentHealing: HealingSession?,
        currentTotalXp: Int
    ): RelapseRuleResult {
        val validCracks = filterActiveCracks(existingCracks, nowMillis)
        val syncedHealing = syncHealing(currentHealing, nowMillis)
        val wasHealingActive = syncedHealing?.status == HealingStatus.ACTIVE

        val previousLevel = RealmRules.levelForXp(currentTotalXp)
        val projectedCracksCount = validCracks.size + 1
        val reachedThreeCracks = projectedCracksCount >= CRACKS_FOR_DEMOTION

        val shouldDemote = wasHealingActive || reachedThreeCracks
        val demoteDelta = if (shouldDemote) RealmRules.demoteXpDelta(currentTotalXp) else 0
        val newTotalXp = (currentTotalXp + demoteDelta).coerceAtLeast(0)
        val newLevel = RealmRules.levelForXp(newTotalXp)

        val brokenHealing = if (wasHealingActive) {
            syncedHealing?.copy(status = HealingStatus.BROKEN, lastUpdatedAt = nowMillis)
        } else {
            null
        }

        val newHealing = HealingSession(
            startAt = nowMillis,
            lastUpdatedAt = nowMillis,
            remainingMs = HEALING_DURATION_MS,
            status = HealingStatus.ACTIVE
        )

        val createdCrack = if (reachedThreeCracks) {
            null
        } else {
            Crack(
                relapseId = relapseId,
                createdAt = nowMillis,
                expiresAt = nowMillis + CRACK_WINDOW_MS
            )
        }

        val reason = when {
            wasHealingActive && reachedThreeCracks -> "闭关疗伤期间再次破戒，且30天内累计满3道裂痕"
            wasHealingActive -> "闭关疗伤期间再次破戒"
            reachedThreeCracks -> "30天内累计满3道裂痕，裂痕数已清零"
            else -> null
        }

        return RelapseRuleResult(
            newCrack = createdCrack,
            clearExistingCracks = reachedThreeCracks,
            previousHealingBroken = brokenHealing,
            newHealing = newHealing,
            demoted = shouldDemote,
            demoteXpDelta = demoteDelta,
            previousLevel = previousLevel,
            newLevel = newLevel,
            demoteReason = reason
        )
    }
}
