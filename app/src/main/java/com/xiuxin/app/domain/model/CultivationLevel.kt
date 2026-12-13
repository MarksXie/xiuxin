package com.xiuxin.app.domain.model

enum class Realm(
    val order: Int,
    val displayName: String,
    val stageCount: Int
) {
    QI_REFINING(0, "炼气", 9),
    FOUNDATION(1, "筑基", 4),
    GOLDEN_CORE(2, "金丹", 4),
    NASCENT_SOUL(3, "元婴", 4),
    SOUL_FORMATION(4, "化神", 4),
    VOID_REFINING(5, "炼虚", 4),
    BODY_INTEGRATION(6, "合体", 4),
    MAHAYANA(7, "大乘", 4),
    TRIBULATION(8, "渡劫", 4),
    ASCENSION(9, "飞升", 1)
}

data class CultivationLevel(
    val index: Int,
    val realm: Realm,
    val stageIndex: Int,
    val stageName: String,
    val minXp: Int
) {
    val fullName: String
        get() = if (realm == Realm.ASCENSION) "飞升" else "${realm.displayName}$stageName"

    val isInitialOfBigRealm: Boolean
        get() = realm != Realm.QI_REFINING && realm != Realm.ASCENSION && stageIndex == 0
}

object CultivationLevels {
    val ALL: List<CultivationLevel> = buildList {
        val qiXp = listOf(0, 20, 45, 75, 110, 150, 195, 245, 300)
        val qiNames = listOf("一层", "二层", "三层", "四层", "五层", "六层", "七层", "八层", "九层")
        qiXp.forEachIndexed { idx, xp ->
            add(CultivationLevel(size, Realm.QI_REFINING, idx, qiNames[idx], xp))
        }

        val stageNames = listOf("初期", "中期", "后期", "大圆满")
        val realmXp = listOf(
            Realm.FOUNDATION to listOf(400, 500, 620, 750),
            Realm.GOLDEN_CORE to listOf(900, 1060, 1240, 1440),
            Realm.NASCENT_SOUL to listOf(1660, 1900, 2160, 2440),
            Realm.SOUL_FORMATION to listOf(2750, 3080, 3440, 3820),
            Realm.VOID_REFINING to listOf(4240, 4680, 5160, 5660),
            Realm.BODY_INTEGRATION to listOf(6200, 6780, 7400, 8060),
            Realm.MAHAYANA to listOf(8760, 9500, 10300, 11140),
            Realm.TRIBULATION to listOf(12040, 13000, 14000, 15000)
        )
        realmXp.forEach { (realm, thresholds) ->
            thresholds.forEachIndexed { idx, xp ->
                add(CultivationLevel(size, realm, idx, stageNames[idx], xp))
            }
        }

        add(CultivationLevel(size, Realm.ASCENSION, 0, "圆满", 16000))
    }

    init {
        require(ALL.size == 42) { "CultivationLevels must contain exactly 42 levels" }
    }
}
