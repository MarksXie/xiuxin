package com.xiuxin.app.domain.rules

import com.xiuxin.app.domain.model.XpEventType
import kotlin.math.max

object XpRules {
    const val CHECK_IN_XP = 10
    const val BREATHING_XP = 5
    const val URGE_SURFING_XP = 15
    const val JOURNAL_XP = 10
    const val THOUGHT_RECORD_XP = 20
    const val RISK_MAP_CREATE_XP = 30
    const val RISK_MAP_UPDATE_XP = 10
    const val IF_THEN_CREATE_XP = 15
    const val IF_THEN_EXECUTE_XP = 10
    const val REPLACEMENT_ADD_XP = 5
    const val FUTURE_LETTER_XP = 20
    const val CHAIN_ANALYSIS_XP = 30

    const val SOS_MIN_DURATION_MS = 5L * 60_000L
    const val SOS_BASE_XP = 50
    const val SOS_DROP_BONUS_PER_POINT = 5

    val STREAK_MILESTONES: List<Pair<Int, Int>> = listOf(
        7 to 50,
        30 to 100,
        90 to 200,
        180 to 300,
        365 to 500
    )

    fun calculateSosOutcome(
        startAt: Long,
        endAt: Long,
        urgeBefore: Int?,
        urgeAfter: Int?
    ): Pair<Boolean, Int> {
        val duration = (endAt - startAt).coerceAtLeast(0L)
        if (duration < SOS_MIN_DURATION_MS || urgeBefore == null || urgeAfter == null) {
            return false to 0
        }
        val drop = max(0, urgeBefore - urgeAfter)
        val xp = SOS_BASE_XP + drop * SOS_DROP_BONUS_PER_POINT
        return true to xp
    }

    fun fixedXpFor(type: XpEventType): Int = when (type) {
        XpEventType.CHECK_IN -> CHECK_IN_XP
        XpEventType.BREATHING -> BREATHING_XP
        XpEventType.URGE_SURFING -> URGE_SURFING_XP
        XpEventType.JOURNAL -> JOURNAL_XP
        XpEventType.THOUGHT_RECORD -> THOUGHT_RECORD_XP
        XpEventType.RISK_MAP_CREATE -> RISK_MAP_CREATE_XP
        XpEventType.RISK_MAP_UPDATE -> RISK_MAP_UPDATE_XP
        XpEventType.IF_THEN_CREATE -> IF_THEN_CREATE_XP
        XpEventType.IF_THEN_EXECUTE -> IF_THEN_EXECUTE_XP
        XpEventType.REPLACEMENT_ADD -> REPLACEMENT_ADD_XP
        XpEventType.FUTURE_LETTER -> FUTURE_LETTER_XP
        XpEventType.CHAIN_ANALYSIS -> CHAIN_ANALYSIS_XP
        else -> 0
    }
}
