package com.xiuxin.app.domain.rules

import com.xiuxin.app.domain.model.BadgeId

data class BadgeStatsSnapshot(
    val streakDays: Int = 0,
    val successfulSosCount: Int = 0,
    val maxSosUrgeDrop: Int = 0,
    val thoughtRecordCount: Int = 0,
    val riskSituationCount: Int = 0,
    val ifThenExecutedCount: Int = 0,
    val futureLetterCount: Int = 0,
    val replacementActionCount: Int = 0,
    val chainAnalysisCount: Int = 0,
    val totalCompletedHealings: Int = 0,
    val consecutiveHealingsWithoutDemotion: Int = 0,
    val currentLevelIndex: Int = 0,
    val preDemotionLevelIndex: Int? = null,
    val onboardingCompleted: Boolean = false,
    val checkInCount: Int = 0,
    val anySosAttemptCount: Int = 0,
    val mindfulnessCount: Int = 0,
    val journalCount: Int = 0,
    val cbtAnyCount: Int = 0,
    val reportViewed: Boolean = false
)

object BadgeRules {
    fun evaluateNewUnlocks(
        alreadyUnlocked: Set<BadgeId>,
        stats: BadgeStatsSnapshot
    ): List<BadgeId> {
        val candidates = buildList {
            if (stats.streakDays >= 7) add(BadgeId.TIME_7)
            if (stats.streakDays >= 30) add(BadgeId.TIME_30)
            if (stats.streakDays >= 90) add(BadgeId.TIME_90)
            if (stats.streakDays >= 180) add(BadgeId.TIME_180)
            if (stats.streakDays >= 365) add(BadgeId.TIME_365)

            if (stats.successfulSosCount >= 1) add(BadgeId.SOS_1)
            if (stats.successfulSosCount >= 10) add(BadgeId.SOS_10)
            if (stats.successfulSosCount >= 50) add(BadgeId.SOS_50)
            if (stats.successfulSosCount >= 100) add(BadgeId.SOS_100)
            if (stats.maxSosUrgeDrop >= 5) add(BadgeId.SOS_DROP_5)

            if (stats.thoughtRecordCount >= 10) add(BadgeId.PRAC_THOUGHT_10)
            if (stats.riskSituationCount >= 1) add(BadgeId.PRAC_RISK_MAP)
            if (stats.ifThenExecutedCount >= 10) add(BadgeId.PRAC_PLAN_10)
            if (stats.futureLetterCount >= 1) add(BadgeId.PRAC_LETTER_1)
            if (stats.replacementActionCount >= 10) add(BadgeId.PRAC_REPLACE_10)

            if (stats.chainAnalysisCount >= 1) add(BadgeId.REC_CHAIN_1)
            if (stats.totalCompletedHealings >= 1) add(BadgeId.REC_HEAL_1)
            val preLevel = stats.preDemotionLevelIndex
            if (preLevel != null && stats.currentLevelIndex >= preLevel) {
                add(BadgeId.REC_COMEBACK)
            }
            if (stats.consecutiveHealingsWithoutDemotion >= 3) add(BadgeId.REC_PHOENIX_3)

            if (stats.onboardingCompleted) add(BadgeId.EXP_ONBOARDING)
            if (stats.checkInCount >= 1) add(BadgeId.EXP_CHECKIN)
            if (stats.anySosAttemptCount >= 1) add(BadgeId.EXP_SOS)
            if (stats.mindfulnessCount >= 1) add(BadgeId.EXP_MINDFULNESS)
            if (stats.journalCount >= 1) add(BadgeId.EXP_JOURNAL)
            if (stats.cbtAnyCount >= 1) add(BadgeId.EXP_CBT)
            if (stats.reportViewed) add(BadgeId.EXP_REPORT)
        }
        return candidates.filterNot { it in alreadyUnlocked }.distinct()
    }
}
