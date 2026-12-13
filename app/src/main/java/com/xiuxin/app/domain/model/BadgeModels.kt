package com.xiuxin.app.domain.model

enum class BadgeCategory(val label: String) {
    TIME("时间"),
    COPING("应对"),
    PRACTICE("练习"),
    RECOVERY("复原"),
    EXPLORE("探索")
}

enum class BadgeId(
    val category: BadgeCategory,
    val title: String,
    val description: String,
    val xpReward: Int
) {
    // 时间
    TIME_7(BadgeCategory.TIME, "七日筑心", "连续 7 天未破戒", 30),
    TIME_30(BadgeCategory.TIME, "月满无漏", "连续 30 天未破戒", 50),
    TIME_90(BadgeCategory.TIME, "百日筑基", "连续 90 天未破戒", 80),
    TIME_180(BadgeCategory.TIME, "半载修行", "连续 180 天未破戒", 100),
    TIME_365(BadgeCategory.TIME, "周天圆满", "连续 365 天未破戒", 100),

    // 应对
    SOS_1(BadgeCategory.COPING, "初斩心魔", "成功扛过冲动 1 次", 20),
    SOS_10(BadgeCategory.COPING, "心如止水", "成功扛过冲动 10 次", 40),
    SOS_50(BadgeCategory.COPING, "心魔克星", "成功扛过冲动 50 次", 80),
    SOS_100(BadgeCategory.COPING, "万魔不侵", "成功扛过冲动 100 次", 100),
    SOS_DROP_5(BadgeCategory.COPING, "浪平风止", "单次冷静中冲动强度下降至少 5 分", 30),

    // 练习
    PRAC_THOUGHT_10(BadgeCategory.PRACTICE, "明心见性", "完成 10 篇想法记录", 40),
    PRAC_RISK_MAP(BadgeCategory.PRACTICE, "知己知彼", "建立高危情境地图", 20),
    PRAC_PLAN_10(BadgeCategory.PRACTICE, "言出必行", "执行 10 次如果……就……预案", 40),
    PRAC_LETTER_1(BadgeCategory.PRACTICE, "鸿雁传书", "写下第一封给未来自己的信", 20),
    PRAC_REPLACE_10(BadgeCategory.PRACTICE, "百宝囊", "替代行为清单满 10 条", 20),

    // 复原
    REC_CHAIN_1(BadgeCategory.RECOVERY, "知耻后勇", "第一次完成完整行为链复盘", 30),
    REC_HEAL_1(BadgeCategory.RECOVERY, "破镜重圆", "完成一次闭关疗伤修复", 30),
    REC_COMEBACK(BadgeCategory.RECOVERY, "卷土重来", "降级后重新升回原来的阶段", 50),
    REC_PHOENIX_3(BadgeCategory.RECOVERY, "浴火重生", "连续 3 次修复成功且中间未降级", 60),

    // 探索
    EXP_ONBOARDING(BadgeCategory.EXPLORE, "初入仙门", "完成新用户引导", 20),
    EXP_CHECKIN(BadgeCategory.EXPLORE, "初心初记", "首次完成每日打卡", 10),
    EXP_SOS(BadgeCategory.EXPLORE, "临危不乱", "首次体验紧急冷静流程", 10),
    EXP_MINDFULNESS(BadgeCategory.EXPLORE, "观息入静", "首次完成独立正念练习", 10),
    EXP_JOURNAL(BadgeCategory.EXPLORE, "笔墨存心", "首次写下修行日记", 10),
    EXP_CBT(BadgeCategory.EXPLORE, "格物致知", "首次完成认知行为练习", 10),
    EXP_REPORT(BadgeCategory.EXPLORE, "观照全局", "首次查看复盘报告", 10)
}

data class BadgeUnlock(
    val badgeId: BadgeId,
    val unlockedAt: Long
)

data class CultivationState(
    val totalXp: Int,
    val level: CultivationLevel,
    val nextLevel: CultivationLevel?,
    val levelProgress: Float,
    val streakDays: Int,
    val activeCracksCount: Int,
    val healingSession: HealingSession?,
    val checkedInToday: Boolean
)
