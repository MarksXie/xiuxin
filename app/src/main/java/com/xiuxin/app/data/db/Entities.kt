package com.xiuxin.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "xp_events")
data class XpEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amount: Int,
    val timestamp: Long,
    val refId: String
)

@Entity(tableName = "relapses")
data class RelapseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val occurredAt: Long,
    val logicalDate: String,
    val urge: Int,
    val triggerTagsJson: String,
    val fullAnalysisDone: Boolean
)

@Entity(tableName = "chain_analyses")
data class ChainAnalysisEntity(
    @PrimaryKey val relapseId: Long,
    val situation: String,
    val thought: String,
    val emotion: String,
    val behavior: String,
    val consequence: String,
    val nextPlan: String
)

@Entity(tableName = "cracks")
data class CrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val relapseId: Long,
    val createdAt: Long,
    val expiresAt: Long
)

@Entity(tableName = "healings")
data class HealingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startAt: Long,
    val lastUpdatedAt: Long,
    val remainingMs: Long,
    val status: String
)

@Entity(tableName = "sos_sessions")
data class SosSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val startAt: Long,
    val endAt: Long,
    val urgeBefore: Int?,
    val urgeAfter: Int?,
    val success: Boolean,
    val xpAwarded: Int
)

@Entity(tableName = "check_ins")
data class CheckInEntity(
    @PrimaryKey val logicalDate: String,
    val timestamp: Long,
    val mood: Int,
    val energy: Int,
    val urge: Int,
    val note: String
)

@Entity(tableName = "thought_records")
data class ThoughtRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val situation: String,
    val automaticThought: String,
    val emotion: String,
    val emotionIntensityBefore: Int,
    val distortionsJson: String,
    val alternativeThought: String,
    val emotionIntensityAfter: Int
)

@Entity(tableName = "risk_situations")
data class RiskSituationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val description: String,
    val dangerLevel: Int,
    val sortOrder: Int
)

@Entity(tableName = "if_then_plans")
data class IfThenPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val riskSituationId: Long?,
    val ifText: String,
    val thenText: String,
    val reminderHour: Int?,
    val reminderMinute: Int?,
    val repeatDaysJson: String,
    val enabled: Boolean,
    val executedCount: Int
)

@Entity(tableName = "replacements")
data class ReplacementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val category: String,
    val estimatedMinutes: Int
)

@Entity(tableName = "future_letters")
data class LetterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val title: String,
    val content: String,
    val stateScore: Int
)

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val logicalDate: String,
    val title: String,
    val content: String
)

@Entity(tableName = "block_logs")
data class BlockLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val matchType: String,
    val sourcePkg: String,
    val markedFalsePositive: Boolean
)

@Entity(tableName = "badge_unlocks")
data class BadgeUnlockEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAt: Long
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val periodType: String,
    val periodKey: String,
    val createdAt: Long,
    val statsJson: String,
    val aiText: String,
    val status: String
)

@Entity(tableName = "user_values")
data class UserValueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val valueName: String,
    val statement: String
)

@Entity(tableName = "pros_cons")
data class ProsConsEntity(
    @PrimaryKey val id: Int = 1,
    val quitBenefits: String,
    val quitCosts: String,
    val keepBenefits: String,
    val keepCosts: String
)

@Entity(tableName = "guard_rules")
data class GuardRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleType: String, // "DOMAIN_BLACK", "KEYWORD_BLACK", "KEYWORD_WHITE", "DOMAIN_WHITE", "APP_BLACK"
    val value: String
)
