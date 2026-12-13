package com.xiuxin.app

import com.xiuxin.app.domain.model.CultivationLevels
import com.xiuxin.app.domain.model.Realm
import com.xiuxin.app.domain.rules.RealmRules
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RealmRulesTest {

    @Test
    fun `has 42 levels with exact thresholds`() {
        assertEquals(42, CultivationLevels.ALL.size)
        assertEquals("炼气一层", CultivationLevels.ALL.first().fullName)
        assertEquals(0, CultivationLevels.ALL.first().minXp)
        assertEquals("渡劫大圆满", CultivationLevels.ALL[40].fullName)
        assertEquals(15000, CultivationLevels.ALL[40].minXp)
        assertEquals("飞升", CultivationLevels.ALL[41].fullName)
        assertEquals(16000, CultivationLevels.ALL[41].minXp)
    }

    @Test
    fun `levelForXp maps boundary values accurately`() {
        assertEquals("炼气一层", RealmRules.levelForXp(0).fullName)
        assertEquals("炼气一层", RealmRules.levelForXp(19).fullName)
        assertEquals("炼气二层", RealmRules.levelForXp(20).fullName)
        assertEquals("炼气九层", RealmRules.levelForXp(399).fullName)
        assertEquals("筑基初期", RealmRules.levelForXp(400).fullName)
        assertEquals("飞升", RealmRules.levelForXp(16000).fullName)
        assertEquals("飞升", RealmRules.levelForXp(99999).fullName)
    }

    @Test
    fun `option C demotion rules work as confirmed`() {
        // 炼气一层保底在 0
        assertEquals(0, RealmRules.demoteTarget(RealmRules.levelForXp(10)).index)
        assertEquals(-10, RealmRules.demoteXpDelta(10))

        // 炼气五层(110) -> 炼气四层(75)
        val qi5 = RealmRules.levelForXp(130)
        assertEquals("炼气五层", qi5.fullName)
        val qi4 = RealmRules.demoteTarget(qi5)
        assertEquals("炼气四层", qi4.fullName)
        assertEquals(75, 130 + RealmRules.demoteXpDelta(130))

        // 筑基初期(400)保底：不跌回炼气九层，退回400起点
        val zhuji1 = RealmRules.levelForXp(450)
        assertEquals("筑基初期", zhuji1.fullName)
        assertEquals("筑基初期", RealmRules.demoteTarget(zhuji1).fullName)
        assertEquals(400, 450 + RealmRules.demoteXpDelta(450))

        // 筑基大圆满(750) -> 筑基后期(620)
        val zhuji4 = RealmRules.levelForXp(800)
        assertEquals("筑基大圆满", zhuji4.fullName)
        assertEquals("筑基后期", RealmRules.demoteTarget(zhuji4).fullName)
        assertEquals(620, 800 + RealmRules.demoteXpDelta(800))

        // 金丹初期(900)保底：停在金丹初期，退回900起点
        val jindan1 = RealmRules.levelForXp(980)
        assertEquals("金丹初期", jindan1.fullName)
        assertEquals("金丹初期", RealmRules.demoteTarget(jindan1).fullName)
        assertEquals(900, 980 + RealmRules.demoteXpDelta(980))

        // 飞升(16000) -> 渡劫大圆满(15000)（选项C特例）
        val ascension = RealmRules.levelForXp(16500)
        assertEquals(Realm.ASCENSION, ascension.realm)
        val demotedFromAscension = RealmRules.demoteTarget(ascension)
        assertEquals("渡劫大圆满", demotedFromAscension.fullName)
        assertEquals(15000, 16500 + RealmRules.demoteXpDelta(16500))
    }
}
