package com.xiuxin.app.domain.rules

import com.xiuxin.app.domain.model.CultivationLevel
import com.xiuxin.app.domain.model.CultivationLevels
import com.xiuxin.app.domain.model.Realm

object RealmRules {

    fun levelForXp(totalXp: Int): CultivationLevel {
        val safeXp = totalXp.coerceAtLeast(0)
        var matched = CultivationLevels.ALL.first()
        for (level in CultivationLevels.ALL) {
            if (safeXp >= level.minXp) {
                matched = level
            } else {
                break
            }
        }
        return matched
    }

    fun nextLevel(current: CultivationLevel): CultivationLevel? {
        return CultivationLevels.ALL.getOrNull(current.index + 1)
    }

    fun progressInLevel(totalXp: Int): Float {
        val safeXp = totalXp.coerceAtLeast(0)
        val current = levelForXp(safeXp)
        val next = nextLevel(current) ?: return 1f
        val span = (next.minXp - current.minXp).coerceAtLeast(1)
        return ((safeXp - current.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * 降级边界规则（已确认选项 C）：
     * - 炼气一层：保底不降
     * - 炼气二～九层：降一层
     * - 筑基～渡劫的初期：境界稳固保护，停在当前大境界初期，经验退回初期起点
     * - 筑基～渡劫的中期/后期/大圆满：降一个小阶段，经验退回目标阶段起点
     * - 飞升：跌回渡劫大圆满（15000 经验起点）
     */
    fun demoteTarget(current: CultivationLevel): CultivationLevel {
        return when {
            current.index <= 0 -> CultivationLevels.ALL[0]
            current.realm == Realm.ASCENSION -> {
                CultivationLevels.ALL.last { it.realm == Realm.TRIBULATION }
            }
            current.isInitialOfBigRealm -> current
            else -> CultivationLevels.ALL[current.index - 1]
        }
    }

    fun demoteXpDelta(currentTotalXp: Int): Int {
        val safeXp = currentTotalXp.coerceAtLeast(0)
        val current = levelForXp(safeXp)
        val target = demoteTarget(current)
        return (target.minXp - safeXp).coerceAtMost(0)
    }
}
