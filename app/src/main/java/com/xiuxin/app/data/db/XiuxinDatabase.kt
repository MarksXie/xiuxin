package com.xiuxin.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        XpEventEntity::class,
        RelapseEntity::class,
        ChainAnalysisEntity::class,
        CrackEntity::class,
        HealingEntity::class,
        SosSessionEntity::class,
        CheckInEntity::class,
        ThoughtRecordEntity::class,
        RiskSituationEntity::class,
        IfThenPlanEntity::class,
        ReplacementEntity::class,
        LetterEntity::class,
        JournalEntity::class,
        BlockLogEntity::class,
        BadgeUnlockEntity::class,
        ReportEntity::class,
        UserValueEntity::class,
        ProsConsEntity::class,
        GuardRuleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class XiuxinDatabase : RoomDatabase() {
    abstract fun dao(): XiuxinDao
}
