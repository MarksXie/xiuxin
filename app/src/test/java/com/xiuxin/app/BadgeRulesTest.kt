package com.xiuxin.app

import com.xiuxin.app.domain.model.BadgeId
import com.xiuxin.app.domain.rules.BadgeRules
import com.xiuxin.app.domain.rules.BadgeStatsSnapshot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BadgeRulesTest {

    @Test
    fun `evaluates all 5 categories without duplicating unlocked badges`() {
        val snapshot = BadgeStatsSnapshot(
            streakDays = 30,
            successfulSosCount = 10,
            maxSosUrgeDrop = 6,
            thoughtRecordCount = 10,
            riskSituationCount = 1,
            ifThenExecutedCount = 10,
            futureLetterCount = 1,
            replacementActionCount = 10,
            chainAnalysisCount = 1,
            totalCompletedHealings = 3,
            consecutiveHealingsWithoutDemotion = 3,
            currentLevelIndex = 12,
            preDemotionLevelIndex = 12,
            onboardingCompleted = true,
            checkInCount = 1,
            anySosAttemptCount = 1,
            mindfulnessCount = 1,
            journalCount = 1,
            cbtAnyCount = 1,
            reportViewed = true
        )

        val unlocked = BadgeRules.evaluateNewUnlocks(
            alreadyUnlocked = setOf(BadgeId.TIME_7),
            stats = snapshot
        )

        assertTrue(BadgeId.TIME_7 !in unlocked)
        assertTrue(BadgeId.TIME_30 in unlocked)
        assertTrue(BadgeId.SOS_10 in unlocked)
        assertTrue(BadgeId.SOS_DROP_5 in unlocked)
        assertTrue(BadgeId.PRAC_THOUGHT_10 in unlocked)
        assertTrue(BadgeId.PRAC_PLAN_10 in unlocked)
        assertTrue(BadgeId.REC_COMEBACK in unlocked)
        assertTrue(BadgeId.REC_PHOENIX_3 in unlocked)
        assertTrue(BadgeId.EXP_ONBOARDING in unlocked)
        assertTrue(BadgeId.EXP_REPORT in unlocked)

        val secondPass = BadgeRules.evaluateNewUnlocks(
            alreadyUnlocked = unlocked.toSet() + BadgeId.TIME_7,
            stats = snapshot
        )
        assertEquals(emptyList<BadgeId>(), secondPass)
    }
}
