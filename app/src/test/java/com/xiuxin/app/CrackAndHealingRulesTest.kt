package com.xiuxin.app

import com.xiuxin.app.domain.model.Crack
import com.xiuxin.app.domain.model.HealingSession
import com.xiuxin.app.domain.model.HealingStatus
import com.xiuxin.app.domain.model.XpEventType
import com.xiuxin.app.domain.rules.CrackAndHealingRules
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CrackAndHealingRulesTest {

    private val hourMs = 3600_000L
    private val dayMs = 24L * hourMs

    @Test
    fun `first relapse creates 1 crack and 72h healing without demotion`() {
        val now = 1_000_000L
        val res = CrackAndHealingRules.handleRelapse(
            relapseId = 1L,
            nowMillis = now,
            existingCracks = emptyList(),
            currentHealing = null,
            currentTotalXp = 800
        )

        assertFalse(res.demoted)
        assertEquals(0, res.demoteXpDelta)
        assertNotNull(res.newCrack)
        assertEquals(now + 30L * dayMs, res.newCrack!!.expiresAt)
        assertEquals(72L * hourMs, res.newHealing.remainingMs)
        assertEquals(HealingStatus.ACTIVE, res.newHealing.status)
    }

    @Test
    fun `daily checkin does not accelerate healing while positive actions reduce 6h`() {
        val start = 1_000_000L
        val session = HealingSession(
            id = 1L,
            startAt = start,
            lastUpdatedAt = start,
            remainingMs = 72L * hourMs,
            status = HealingStatus.ACTIVE
        )

        val checkInRes = CrackAndHealingRules.applyPositiveActionToHealing(
            session = session,
            eventType = XpEventType.CHECK_IN,
            xpAwarded = 10,
            nowMillis = start + 1000L
        )
        assertNull(checkInRes)

        // 12 次积极练习 * 6 小时 = 72 小时直接修复圆满
        var current = session
        for (i in 1..12) {
            val adv = CrackAndHealingRules.applyPositiveActionToHealing(
                session = current,
                eventType = XpEventType.JOURNAL,
                xpAwarded = 10,
                nowMillis = start + i * 1000L
            )!!
            current = adv.updatedHealing
            if (i < 12) assertFalse(adv.justCompleted)
            else assertTrue(adv.justCompleted)
        }
        assertEquals(HealingStatus.COMPLETED, current.status)
        assertEquals(0L, current.remainingMs)
    }

    @Test
    fun `relapse during active healing demotes and restarts 72h`() {
        val start = 1_000_000L
        val activeHealing = HealingSession(
            id = 1L,
            startAt = start,
            lastUpdatedAt = start,
            remainingMs = 40L * hourMs,
            status = HealingStatus.ACTIVE
        )
        val res = CrackAndHealingRules.handleRelapse(
            relapseId = 2L,
            nowMillis = start + 5 * hourMs,
            existingCracks = listOf(Crack(1L, 1L, start, start + 30 * dayMs)),
            currentHealing = activeHealing,
            currentTotalXp = 800 // 筑基大圆满(750)
        )

        assertTrue(res.demoted)
        assertEquals("筑基后期", res.newLevel.fullName)
        assertEquals(620, 800 + res.demoteXpDelta)
        assertEquals(HealingStatus.BROKEN, res.previousHealingBroken?.status)
        assertEquals(72L * hourMs, res.newHealing.remainingMs)
    }

    @Test
    fun `3 cracks in 30 days demotes and clears cracks while expired cracks do not count`() {
        val t0 = 10_000_000L
        // 即使旧裂痕对应的疗伤已修复，只要在30天窗口内，依然计入裂痕数量
        val crack1 = Crack(1L, 1L, t0, t0 + 30 * dayMs)
        val crack2 = Crack(2L, 2L, t0 + 5 * dayMs, t0 + 35 * dayMs)

        // 第20天第3次破戒（当前未在疗伤）-> 累计3道裂痕触发降级并清零裂痕
        val res3 = CrackAndHealingRules.handleRelapse(
            relapseId = 3L,
            nowMillis = t0 + 20 * dayMs,
            existingCracks = listOf(crack1, crack2),
            currentHealing = HealingSession(2L, t0 + 5 * dayMs, t0 + 8 * dayMs, 0L, HealingStatus.COMPLETED),
            currentTotalXp = 800
        )
        assertTrue(res3.demoted)
        assertTrue(res3.clearExistingCracks)
        assertNull(res3.newCrack)

        // 如果第1道裂痕已经满30天过期，则在第31天破戒不会达到3道
        val resExpired = CrackAndHealingRules.handleRelapse(
            relapseId = 4L,
            nowMillis = t0 + 31 * dayMs,
            existingCracks = listOf(crack1, crack2),
            currentHealing = HealingSession(2L, t0 + 5 * dayMs, t0 + 8 * dayMs, 0L, HealingStatus.COMPLETED),
            currentTotalXp = 800
        )
        assertFalse(resExpired.demoted)
        assertFalse(resExpired.clearExistingCracks)
        assertNotNull(resExpired.newCrack)
    }
}
