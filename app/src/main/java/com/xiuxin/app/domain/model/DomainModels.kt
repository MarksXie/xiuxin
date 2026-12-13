package com.xiuxin.app.domain.model

enum class XpEventType(
    val displayName: String,
    val acceleratesHealing: Boolean
) {
    CHECK_IN("每日打卡", false),
    BREATHING("呼吸练习", true),
    URGE_SURFING("冲浪式应对 / 身体扫描", true),
    JOURNAL("写日记", true),
    THOUGHT_RECORD("想法记录", true),
    RISK_MAP_CREATE("高危情境地图（新建）", true),
    RISK_MAP_UPDATE("高危情境地图（更新）", true),
    IF_THEN_CREATE("如果……就……预案（新建）", true),
    IF_THEN_EXECUTE("如果……就……预案（执行）", true),
    REPLACEMENT_ADD("替代行为清单新增", true),
    FUTURE_LETTER("给未来自己的信", true),
    SOS_SUCCESS("扛过冲动", true),
    CHAIN_ANALYSIS("完整行为链分析", true),
    STREAK_MILESTONE("连续天数里程碑", false),
    BADGE_UNLOCK("徽章解锁", false),
    DEMOTION("境界滑落", false)
}

data class XpEvent(
    val id: Long = 0,
    val type: XpEventType,
    val amount: Int,
    val timestamp: Long,
    val refId: String = ""
)

enum class TriggerTag(val label: String) {
    LATE_NIGHT("深夜"),
    ALONE("独处"),
    BORED("无聊"),
    STRESS("压力"),
    TIRED("疲惫"),
    LOW_MOOD("情绪低落"),
    SAW_TRIGGER("看到诱因内容"),
    ALCOHOL("酒后"),
    OTHER("其他")
}

data class Relapse(
    val id: Long = 0,
    val occurredAt: Long,
    val logicalDate: String,
    val urge: Int,
    val triggerTags: List<String>,
    val fullAnalysisDone: Boolean = false
)

data class ChainAnalysis(
    val relapseId: Long,
    val situation: String,
    val thought: String,
    val emotion: String,
    val behavior: String,
    val consequence: String,
    val nextPlan: String
)

data class Crack(
    val id: Long = 0,
    val relapseId: Long,
    val createdAt: Long,
    val expiresAt: Long
)

enum class HealingStatus {
    ACTIVE,
    COMPLETED,
    BROKEN
}

data class HealingSession(
    val id: Long = 0,
    val startAt: Long,
    val lastUpdatedAt: Long,
    val remainingMs: Long,
    val status: HealingStatus
)

enum class SosSource {
    HOME_BUTTON,
    ACCESSIBILITY_GUARD
}

data class SosSession(
    val id: Long = 0,
    val source: SosSource,
    val startAt: Long,
    val endAt: Long,
    val urgeBefore: Int?,
    val urgeAfter: Int?,
    val success: Boolean,
    val xpAwarded: Int
)

data class CheckIn(
    val logicalDate: String,
    val timestamp: Long,
    val mood: Int,
    val energy: Int,
    val urge: Int,
    val note: String
)

enum class CognitiveDistortion(val label: String) {
    RATIONALIZATION("合理化"),
    JUST_THIS_ONCE("就这一次"),
    CATASTROPHIZING("灾难化"),
    ALL_OR_NOTHING("非黑即白"),
    EMOTIONAL_REASONING("情绪化推理"),
    SHOULD_STATEMENTS("应该思维")
}

data class ThoughtRecord(
    val id: Long = 0,
    val createdAt: Long,
    val situation: String,
    val automaticThought: String,
    val emotion: String,
    val emotionIntensityBefore: Int,
    val distortions: List<String>,
    val alternativeThought: String,
    val emotionIntensityAfter: Int
)

enum class RiskCategory(val label: String) {
    TIME("时间"),
    PLACE("地点"),
    EMOTION("情绪"),
    STATE("状态"),
    SCENE("场景")
}

data class RiskSituation(
    val id: Long = 0,
    val category: RiskCategory,
    val description: String,
    val dangerLevel: Int,
    val sortOrder: Int
)

data class IfThenPlan(
    val id: Long = 0,
    val riskSituationId: Long?,
    val ifText: String,
    val thenText: String,
    val reminderHour: Int?,
    val reminderMinute: Int?,
    val repeatDaysOfWeek: List<Int>,
    val enabled: Boolean,
    val executedCount: Int = 0
)

enum class ReplacementCategory(val label: String) {
    BODY("身体"),
    ENVIRONMENT("环境"),
    SOCIAL("社交"),
    CREATIVE("创造")
}

data class ReplacementAction(
    val id: Long = 0,
    val content: String,
    val category: ReplacementCategory,
    val estimatedMinutes: Int
)

data class FutureLetter(
    val id: Long = 0,
    val createdAt: Long,
    val title: String,
    val content: String,
    val stateScore: Int
)

data class JournalEntry(
    val id: Long = 0,
    val createdAt: Long,
    val logicalDate: String,
    val title: String,
    val content: String
)

enum class MatchType {
    APP,
    DOMAIN,
    KEYWORD
}

data class BlockLog(
    val id: Long = 0,
    val timestamp: Long,
    val matchType: MatchType,
    val sourcePkg: String,
    val markedFalsePositive: Boolean = false
)

data class UserValueItem(
    val id: Long = 0,
    val valueName: String,
    val statement: String
)

data class ProsConsRecord(
    val quitBenefits: String = "",
    val quitCosts: String = "",
    val keepBenefits: String = "",
    val keepCosts: String = ""
)

data class ReportRecord(
    val id: Long = 0,
    val periodType: String,
    val periodKey: String,
    val createdAt: Long,
    val statsJson: String,
    val aiText: String,
    val status: String
)
