package com.xiuxin.app.`data`.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class XiuxinDao_Impl(
  __db: RoomDatabase,
) : XiuxinDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfXpEventEntity: EntityInsertAdapter<XpEventEntity>

  private val __insertAdapterOfRelapseEntity: EntityInsertAdapter<RelapseEntity>

  private val __insertAdapterOfChainAnalysisEntity: EntityInsertAdapter<ChainAnalysisEntity>

  private val __insertAdapterOfCrackEntity: EntityInsertAdapter<CrackEntity>

  private val __insertAdapterOfHealingEntity: EntityInsertAdapter<HealingEntity>

  private val __insertAdapterOfSosSessionEntity: EntityInsertAdapter<SosSessionEntity>

  private val __insertAdapterOfCheckInEntity: EntityInsertAdapter<CheckInEntity>

  private val __insertAdapterOfThoughtRecordEntity: EntityInsertAdapter<ThoughtRecordEntity>

  private val __insertAdapterOfRiskSituationEntity: EntityInsertAdapter<RiskSituationEntity>

  private val __insertAdapterOfIfThenPlanEntity: EntityInsertAdapter<IfThenPlanEntity>

  private val __insertAdapterOfReplacementEntity: EntityInsertAdapter<ReplacementEntity>

  private val __insertAdapterOfLetterEntity: EntityInsertAdapter<LetterEntity>

  private val __insertAdapterOfJournalEntity: EntityInsertAdapter<JournalEntity>

  private val __insertAdapterOfBlockLogEntity: EntityInsertAdapter<BlockLogEntity>

  private val __insertAdapterOfGuardRuleEntity: EntityInsertAdapter<GuardRuleEntity>

  private val __insertAdapterOfBadgeUnlockEntity: EntityInsertAdapter<BadgeUnlockEntity>

  private val __insertAdapterOfReportEntity: EntityInsertAdapter<ReportEntity>

  private val __insertAdapterOfUserValueEntity: EntityInsertAdapter<UserValueEntity>

  private val __insertAdapterOfProsConsEntity: EntityInsertAdapter<ProsConsEntity>

  private val __insertAdapterOfChainAnalysisEntity_1: EntityInsertAdapter<ChainAnalysisEntity>

  private val __insertAdapterOfHealingEntity_1: EntityInsertAdapter<HealingEntity>

  private val __insertAdapterOfCheckInEntity_1: EntityInsertAdapter<CheckInEntity>

  private val __insertAdapterOfRiskSituationEntity_1: EntityInsertAdapter<RiskSituationEntity>

  private val __insertAdapterOfIfThenPlanEntity_1: EntityInsertAdapter<IfThenPlanEntity>

  private val __insertAdapterOfReportEntity_1: EntityInsertAdapter<ReportEntity>

  private val __updateAdapterOfRiskSituationEntity: EntityDeleteOrUpdateAdapter<RiskSituationEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfXpEventEntity = object : EntityInsertAdapter<XpEventEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `xp_events` (`id`,`type`,`amount`,`timestamp`,`refId`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: XpEventEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.type)
        statement.bindLong(3, entity.amount.toLong())
        statement.bindLong(4, entity.timestamp)
        statement.bindText(5, entity.refId)
      }
    }
    this.__insertAdapterOfRelapseEntity = object : EntityInsertAdapter<RelapseEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `relapses` (`id`,`occurredAt`,`logicalDate`,`urge`,`triggerTagsJson`,`fullAnalysisDone`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RelapseEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.occurredAt)
        statement.bindText(3, entity.logicalDate)
        statement.bindLong(4, entity.urge.toLong())
        statement.bindText(5, entity.triggerTagsJson)
        val _tmp: Int = if (entity.fullAnalysisDone) 1 else 0
        statement.bindLong(6, _tmp.toLong())
      }
    }
    this.__insertAdapterOfChainAnalysisEntity = object : EntityInsertAdapter<ChainAnalysisEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `chain_analyses` (`relapseId`,`situation`,`thought`,`emotion`,`behavior`,`consequence`,`nextPlan`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ChainAnalysisEntity) {
        statement.bindLong(1, entity.relapseId)
        statement.bindText(2, entity.situation)
        statement.bindText(3, entity.thought)
        statement.bindText(4, entity.emotion)
        statement.bindText(5, entity.behavior)
        statement.bindText(6, entity.consequence)
        statement.bindText(7, entity.nextPlan)
      }
    }
    this.__insertAdapterOfCrackEntity = object : EntityInsertAdapter<CrackEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `cracks` (`id`,`relapseId`,`createdAt`,`expiresAt`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CrackEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.relapseId)
        statement.bindLong(3, entity.createdAt)
        statement.bindLong(4, entity.expiresAt)
      }
    }
    this.__insertAdapterOfHealingEntity = object : EntityInsertAdapter<HealingEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `healings` (`id`,`startAt`,`lastUpdatedAt`,`remainingMs`,`status`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HealingEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.startAt)
        statement.bindLong(3, entity.lastUpdatedAt)
        statement.bindLong(4, entity.remainingMs)
        statement.bindText(5, entity.status)
      }
    }
    this.__insertAdapterOfSosSessionEntity = object : EntityInsertAdapter<SosSessionEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `sos_sessions` (`id`,`source`,`startAt`,`endAt`,`urgeBefore`,`urgeAfter`,`success`,`xpAwarded`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SosSessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.source)
        statement.bindLong(3, entity.startAt)
        statement.bindLong(4, entity.endAt)
        val _tmpUrgeBefore: Int? = entity.urgeBefore
        if (_tmpUrgeBefore == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpUrgeBefore.toLong())
        }
        val _tmpUrgeAfter: Int? = entity.urgeAfter
        if (_tmpUrgeAfter == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpUrgeAfter.toLong())
        }
        val _tmp: Int = if (entity.success) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.xpAwarded.toLong())
      }
    }
    this.__insertAdapterOfCheckInEntity = object : EntityInsertAdapter<CheckInEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `check_ins` (`logicalDate`,`timestamp`,`mood`,`energy`,`urge`,`note`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CheckInEntity) {
        statement.bindText(1, entity.logicalDate)
        statement.bindLong(2, entity.timestamp)
        statement.bindLong(3, entity.mood.toLong())
        statement.bindLong(4, entity.energy.toLong())
        statement.bindLong(5, entity.urge.toLong())
        statement.bindText(6, entity.note)
      }
    }
    this.__insertAdapterOfThoughtRecordEntity = object : EntityInsertAdapter<ThoughtRecordEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `thought_records` (`id`,`createdAt`,`situation`,`automaticThought`,`emotion`,`emotionIntensityBefore`,`distortionsJson`,`alternativeThought`,`emotionIntensityAfter`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ThoughtRecordEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.createdAt)
        statement.bindText(3, entity.situation)
        statement.bindText(4, entity.automaticThought)
        statement.bindText(5, entity.emotion)
        statement.bindLong(6, entity.emotionIntensityBefore.toLong())
        statement.bindText(7, entity.distortionsJson)
        statement.bindText(8, entity.alternativeThought)
        statement.bindLong(9, entity.emotionIntensityAfter.toLong())
      }
    }
    this.__insertAdapterOfRiskSituationEntity = object : EntityInsertAdapter<RiskSituationEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `risk_situations` (`id`,`category`,`description`,`dangerLevel`,`sortOrder`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RiskSituationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.category)
        statement.bindText(3, entity.description)
        statement.bindLong(4, entity.dangerLevel.toLong())
        statement.bindLong(5, entity.sortOrder.toLong())
      }
    }
    this.__insertAdapterOfIfThenPlanEntity = object : EntityInsertAdapter<IfThenPlanEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `if_then_plans` (`id`,`riskSituationId`,`ifText`,`thenText`,`reminderHour`,`reminderMinute`,`repeatDaysJson`,`enabled`,`executedCount`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: IfThenPlanEntity) {
        statement.bindLong(1, entity.id)
        val _tmpRiskSituationId: Long? = entity.riskSituationId
        if (_tmpRiskSituationId == null) {
          statement.bindNull(2)
        } else {
          statement.bindLong(2, _tmpRiskSituationId)
        }
        statement.bindText(3, entity.ifText)
        statement.bindText(4, entity.thenText)
        val _tmpReminderHour: Int? = entity.reminderHour
        if (_tmpReminderHour == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpReminderHour.toLong())
        }
        val _tmpReminderMinute: Int? = entity.reminderMinute
        if (_tmpReminderMinute == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpReminderMinute.toLong())
        }
        statement.bindText(7, entity.repeatDaysJson)
        val _tmp: Int = if (entity.enabled) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        statement.bindLong(9, entity.executedCount.toLong())
      }
    }
    this.__insertAdapterOfReplacementEntity = object : EntityInsertAdapter<ReplacementEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `replacements` (`id`,`content`,`category`,`estimatedMinutes`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ReplacementEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.content)
        statement.bindText(3, entity.category)
        statement.bindLong(4, entity.estimatedMinutes.toLong())
      }
    }
    this.__insertAdapterOfLetterEntity = object : EntityInsertAdapter<LetterEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `future_letters` (`id`,`createdAt`,`title`,`content`,`stateScore`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LetterEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.createdAt)
        statement.bindText(3, entity.title)
        statement.bindText(4, entity.content)
        statement.bindLong(5, entity.stateScore.toLong())
      }
    }
    this.__insertAdapterOfJournalEntity = object : EntityInsertAdapter<JournalEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `journals` (`id`,`createdAt`,`logicalDate`,`title`,`content`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: JournalEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.createdAt)
        statement.bindText(3, entity.logicalDate)
        statement.bindText(4, entity.title)
        statement.bindText(5, entity.content)
      }
    }
    this.__insertAdapterOfBlockLogEntity = object : EntityInsertAdapter<BlockLogEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `block_logs` (`id`,`timestamp`,`matchType`,`sourcePkg`,`markedFalsePositive`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BlockLogEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.timestamp)
        statement.bindText(3, entity.matchType)
        statement.bindText(4, entity.sourcePkg)
        val _tmp: Int = if (entity.markedFalsePositive) 1 else 0
        statement.bindLong(5, _tmp.toLong())
      }
    }
    this.__insertAdapterOfGuardRuleEntity = object : EntityInsertAdapter<GuardRuleEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `guard_rules` (`id`,`ruleType`,`value`) VALUES (nullif(?, 0),?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GuardRuleEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.ruleType)
        statement.bindText(3, entity.value)
      }
    }
    this.__insertAdapterOfBadgeUnlockEntity = object : EntityInsertAdapter<BadgeUnlockEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `badge_unlocks` (`badgeId`,`unlockedAt`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BadgeUnlockEntity) {
        statement.bindText(1, entity.badgeId)
        statement.bindLong(2, entity.unlockedAt)
      }
    }
    this.__insertAdapterOfReportEntity = object : EntityInsertAdapter<ReportEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `reports` (`id`,`periodType`,`periodKey`,`createdAt`,`statsJson`,`aiText`,`status`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ReportEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.periodType)
        statement.bindText(3, entity.periodKey)
        statement.bindLong(4, entity.createdAt)
        statement.bindText(5, entity.statsJson)
        statement.bindText(6, entity.aiText)
        statement.bindText(7, entity.status)
      }
    }
    this.__insertAdapterOfUserValueEntity = object : EntityInsertAdapter<UserValueEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `user_values` (`id`,`valueName`,`statement`) VALUES (nullif(?, 0),?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: UserValueEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.valueName)
        statement.bindText(3, entity.statement)
      }
    }
    this.__insertAdapterOfProsConsEntity = object : EntityInsertAdapter<ProsConsEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `pros_cons` (`id`,`quitBenefits`,`quitCosts`,`keepBenefits`,`keepCosts`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ProsConsEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.quitBenefits)
        statement.bindText(3, entity.quitCosts)
        statement.bindText(4, entity.keepBenefits)
        statement.bindText(5, entity.keepCosts)
      }
    }
    this.__insertAdapterOfChainAnalysisEntity_1 = object : EntityInsertAdapter<ChainAnalysisEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `chain_analyses` (`relapseId`,`situation`,`thought`,`emotion`,`behavior`,`consequence`,`nextPlan`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ChainAnalysisEntity) {
        statement.bindLong(1, entity.relapseId)
        statement.bindText(2, entity.situation)
        statement.bindText(3, entity.thought)
        statement.bindText(4, entity.emotion)
        statement.bindText(5, entity.behavior)
        statement.bindText(6, entity.consequence)
        statement.bindText(7, entity.nextPlan)
      }
    }
    this.__insertAdapterOfHealingEntity_1 = object : EntityInsertAdapter<HealingEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `healings` (`id`,`startAt`,`lastUpdatedAt`,`remainingMs`,`status`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HealingEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.startAt)
        statement.bindLong(3, entity.lastUpdatedAt)
        statement.bindLong(4, entity.remainingMs)
        statement.bindText(5, entity.status)
      }
    }
    this.__insertAdapterOfCheckInEntity_1 = object : EntityInsertAdapter<CheckInEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `check_ins` (`logicalDate`,`timestamp`,`mood`,`energy`,`urge`,`note`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CheckInEntity) {
        statement.bindText(1, entity.logicalDate)
        statement.bindLong(2, entity.timestamp)
        statement.bindLong(3, entity.mood.toLong())
        statement.bindLong(4, entity.energy.toLong())
        statement.bindLong(5, entity.urge.toLong())
        statement.bindText(6, entity.note)
      }
    }
    this.__insertAdapterOfRiskSituationEntity_1 = object : EntityInsertAdapter<RiskSituationEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `risk_situations` (`id`,`category`,`description`,`dangerLevel`,`sortOrder`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RiskSituationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.category)
        statement.bindText(3, entity.description)
        statement.bindLong(4, entity.dangerLevel.toLong())
        statement.bindLong(5, entity.sortOrder.toLong())
      }
    }
    this.__insertAdapterOfIfThenPlanEntity_1 = object : EntityInsertAdapter<IfThenPlanEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `if_then_plans` (`id`,`riskSituationId`,`ifText`,`thenText`,`reminderHour`,`reminderMinute`,`repeatDaysJson`,`enabled`,`executedCount`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: IfThenPlanEntity) {
        statement.bindLong(1, entity.id)
        val _tmpRiskSituationId: Long? = entity.riskSituationId
        if (_tmpRiskSituationId == null) {
          statement.bindNull(2)
        } else {
          statement.bindLong(2, _tmpRiskSituationId)
        }
        statement.bindText(3, entity.ifText)
        statement.bindText(4, entity.thenText)
        val _tmpReminderHour: Int? = entity.reminderHour
        if (_tmpReminderHour == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpReminderHour.toLong())
        }
        val _tmpReminderMinute: Int? = entity.reminderMinute
        if (_tmpReminderMinute == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpReminderMinute.toLong())
        }
        statement.bindText(7, entity.repeatDaysJson)
        val _tmp: Int = if (entity.enabled) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        statement.bindLong(9, entity.executedCount.toLong())
      }
    }
    this.__insertAdapterOfReportEntity_1 = object : EntityInsertAdapter<ReportEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `reports` (`id`,`periodType`,`periodKey`,`createdAt`,`statsJson`,`aiText`,`status`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ReportEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.periodType)
        statement.bindText(3, entity.periodKey)
        statement.bindLong(4, entity.createdAt)
        statement.bindText(5, entity.statsJson)
        statement.bindText(6, entity.aiText)
        statement.bindText(7, entity.status)
      }
    }
    this.__updateAdapterOfRiskSituationEntity = object : EntityDeleteOrUpdateAdapter<RiskSituationEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `risk_situations` SET `id` = ?,`category` = ?,`description` = ?,`dangerLevel` = ?,`sortOrder` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: RiskSituationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.category)
        statement.bindText(3, entity.description)
        statement.bindLong(4, entity.dangerLevel.toLong())
        statement.bindLong(5, entity.sortOrder.toLong())
        statement.bindLong(6, entity.id)
      }
    }
  }

  public override suspend fun insertXpEvent(entity: XpEventEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfXpEventEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertRelapse(entity: RelapseEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfRelapseEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertChainAnalysis(entity: ChainAnalysisEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfChainAnalysisEntity.insert(_connection, entity)
  }

  public override suspend fun insertCrack(entity: CrackEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCrackEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun upsertHealing(entity: HealingEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfHealingEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertSosSession(entity: SosSessionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSosSessionEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertCheckIn(entity: CheckInEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfCheckInEntity.insert(_connection, entity)
  }

  public override suspend fun insertThoughtRecord(entity: ThoughtRecordEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfThoughtRecordEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertRiskSituation(entity: RiskSituationEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfRiskSituationEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertIfThenPlan(entity: IfThenPlanEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfIfThenPlanEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertReplacement(entity: ReplacementEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfReplacementEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertFutureLetter(entity: LetterEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfLetterEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertJournal(entity: JournalEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfJournalEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertBlockLog(entity: BlockLogEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfBlockLogEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertGuardRule(entity: GuardRuleEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfGuardRuleEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertBadgeUnlocks(items: List<BadgeUnlockEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfBadgeUnlockEntity.insert(_connection, items)
  }

  public override suspend fun insertReport(entity: ReportEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfReportEntity.insertAndReturnId(_connection, entity)
    _result
  }

  public override suspend fun insertUserValues(items: List<UserValueEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfUserValueEntity.insert(_connection, items)
  }

  public override suspend fun saveProsCons(entity: ProsConsEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfProsConsEntity.insert(_connection, entity)
  }

  public override suspend fun insertAllXpEvents(items: List<XpEventEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfXpEventEntity.insert(_connection, items)
  }

  public override suspend fun insertAllRelapses(items: List<RelapseEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRelapseEntity.insert(_connection, items)
  }

  public override suspend fun insertAllChainAnalyses(items: List<ChainAnalysisEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfChainAnalysisEntity_1.insert(_connection, items)
  }

  public override suspend fun insertAllCracks(items: List<CrackEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfCrackEntity.insert(_connection, items)
  }

  public override suspend fun insertAllHealings(items: List<HealingEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfHealingEntity_1.insert(_connection, items)
  }

  public override suspend fun insertAllSosSessions(items: List<SosSessionEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSosSessionEntity.insert(_connection, items)
  }

  public override suspend fun insertAllCheckIns(items: List<CheckInEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfCheckInEntity_1.insert(_connection, items)
  }

  public override suspend fun insertAllThoughtRecords(items: List<ThoughtRecordEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfThoughtRecordEntity.insert(_connection, items)
  }

  public override suspend fun insertAllRiskSituations(items: List<RiskSituationEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRiskSituationEntity_1.insert(_connection, items)
  }

  public override suspend fun insertAllIfThenPlans(items: List<IfThenPlanEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfIfThenPlanEntity_1.insert(_connection, items)
  }

  public override suspend fun insertAllReplacements(items: List<ReplacementEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfReplacementEntity.insert(_connection, items)
  }

  public override suspend fun insertAllFutureLetters(items: List<LetterEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfLetterEntity.insert(_connection, items)
  }

  public override suspend fun insertAllJournals(items: List<JournalEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfJournalEntity.insert(_connection, items)
  }

  public override suspend fun insertAllBlockLogs(items: List<BlockLogEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfBlockLogEntity.insert(_connection, items)
  }

  public override suspend fun insertAllGuardRules(items: List<GuardRuleEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfGuardRuleEntity.insert(_connection, items)
  }

  public override suspend fun insertAllReports(items: List<ReportEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfReportEntity_1.insert(_connection, items)
  }

  public override suspend fun updateRiskSituations(items: List<RiskSituationEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfRiskSituationEntity.handleMultiple(_connection, items)
  }

  public override fun observeXpEvents(): Flow<List<XpEventEntity>> {
    val _sql: String = "SELECT * FROM xp_events ORDER BY timestamp ASC"
    return createFlow(__db, false, arrayOf("xp_events")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfAmount: Int = getColumnIndexOrThrow(_stmt, "amount")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfRefId: Int = getColumnIndexOrThrow(_stmt, "refId")
        val _result: MutableList<XpEventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: XpEventEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpAmount: Int
          _tmpAmount = _stmt.getLong(_columnIndexOfAmount).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpRefId: String
          _tmpRefId = _stmt.getText(_columnIndexOfRefId)
          _item = XpEventEntity(_tmpId,_tmpType,_tmpAmount,_tmpTimestamp,_tmpRefId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllXpEvents(): List<XpEventEntity> {
    val _sql: String = "SELECT * FROM xp_events ORDER BY timestamp ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfAmount: Int = getColumnIndexOrThrow(_stmt, "amount")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfRefId: Int = getColumnIndexOrThrow(_stmt, "refId")
        val _result: MutableList<XpEventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: XpEventEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpAmount: Int
          _tmpAmount = _stmt.getLong(_columnIndexOfAmount).toInt()
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpRefId: String
          _tmpRefId = _stmt.getText(_columnIndexOfRefId)
          _item = XpEventEntity(_tmpId,_tmpType,_tmpAmount,_tmpTimestamp,_tmpRefId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun hasXpEventWithRefId(refId: String): Boolean {
    val _sql: String = "SELECT EXISTS(SELECT 1 FROM xp_events WHERE refId = ?)"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, refId)
        val _result: Boolean
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp != 0
        } else {
          _result = false
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeRelapses(): Flow<List<RelapseEntity>> {
    val _sql: String = "SELECT * FROM relapses ORDER BY occurredAt DESC"
    return createFlow(__db, false, arrayOf("relapses")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfUrge: Int = getColumnIndexOrThrow(_stmt, "urge")
        val _columnIndexOfTriggerTagsJson: Int = getColumnIndexOrThrow(_stmt, "triggerTagsJson")
        val _columnIndexOfFullAnalysisDone: Int = getColumnIndexOrThrow(_stmt, "fullAnalysisDone")
        val _result: MutableList<RelapseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RelapseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpUrge: Int
          _tmpUrge = _stmt.getLong(_columnIndexOfUrge).toInt()
          val _tmpTriggerTagsJson: String
          _tmpTriggerTagsJson = _stmt.getText(_columnIndexOfTriggerTagsJson)
          val _tmpFullAnalysisDone: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfFullAnalysisDone).toInt()
          _tmpFullAnalysisDone = _tmp != 0
          _item = RelapseEntity(_tmpId,_tmpOccurredAt,_tmpLogicalDate,_tmpUrge,_tmpTriggerTagsJson,_tmpFullAnalysisDone)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllRelapses(): List<RelapseEntity> {
    val _sql: String = "SELECT * FROM relapses ORDER BY occurredAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfUrge: Int = getColumnIndexOrThrow(_stmt, "urge")
        val _columnIndexOfTriggerTagsJson: Int = getColumnIndexOrThrow(_stmt, "triggerTagsJson")
        val _columnIndexOfFullAnalysisDone: Int = getColumnIndexOrThrow(_stmt, "fullAnalysisDone")
        val _result: MutableList<RelapseEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RelapseEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpUrge: Int
          _tmpUrge = _stmt.getLong(_columnIndexOfUrge).toInt()
          val _tmpTriggerTagsJson: String
          _tmpTriggerTagsJson = _stmt.getText(_columnIndexOfTriggerTagsJson)
          val _tmpFullAnalysisDone: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfFullAnalysisDone).toInt()
          _tmpFullAnalysisDone = _tmp != 0
          _item = RelapseEntity(_tmpId,_tmpOccurredAt,_tmpLogicalDate,_tmpUrge,_tmpTriggerTagsJson,_tmpFullAnalysisDone)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLatestRelapse(): RelapseEntity? {
    val _sql: String = "SELECT * FROM relapses ORDER BY occurredAt DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOccurredAt: Int = getColumnIndexOrThrow(_stmt, "occurredAt")
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfUrge: Int = getColumnIndexOrThrow(_stmt, "urge")
        val _columnIndexOfTriggerTagsJson: Int = getColumnIndexOrThrow(_stmt, "triggerTagsJson")
        val _columnIndexOfFullAnalysisDone: Int = getColumnIndexOrThrow(_stmt, "fullAnalysisDone")
        val _result: RelapseEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOccurredAt: Long
          _tmpOccurredAt = _stmt.getLong(_columnIndexOfOccurredAt)
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpUrge: Int
          _tmpUrge = _stmt.getLong(_columnIndexOfUrge).toInt()
          val _tmpTriggerTagsJson: String
          _tmpTriggerTagsJson = _stmt.getText(_columnIndexOfTriggerTagsJson)
          val _tmpFullAnalysisDone: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfFullAnalysisDone).toInt()
          _tmpFullAnalysisDone = _tmp != 0
          _result = RelapseEntity(_tmpId,_tmpOccurredAt,_tmpLogicalDate,_tmpUrge,_tmpTriggerTagsJson,_tmpFullAnalysisDone)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllChainAnalyses(): List<ChainAnalysisEntity> {
    val _sql: String = "SELECT * FROM chain_analyses"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfRelapseId: Int = getColumnIndexOrThrow(_stmt, "relapseId")
        val _columnIndexOfSituation: Int = getColumnIndexOrThrow(_stmt, "situation")
        val _columnIndexOfThought: Int = getColumnIndexOrThrow(_stmt, "thought")
        val _columnIndexOfEmotion: Int = getColumnIndexOrThrow(_stmt, "emotion")
        val _columnIndexOfBehavior: Int = getColumnIndexOrThrow(_stmt, "behavior")
        val _columnIndexOfConsequence: Int = getColumnIndexOrThrow(_stmt, "consequence")
        val _columnIndexOfNextPlan: Int = getColumnIndexOrThrow(_stmt, "nextPlan")
        val _result: MutableList<ChainAnalysisEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ChainAnalysisEntity
          val _tmpRelapseId: Long
          _tmpRelapseId = _stmt.getLong(_columnIndexOfRelapseId)
          val _tmpSituation: String
          _tmpSituation = _stmt.getText(_columnIndexOfSituation)
          val _tmpThought: String
          _tmpThought = _stmt.getText(_columnIndexOfThought)
          val _tmpEmotion: String
          _tmpEmotion = _stmt.getText(_columnIndexOfEmotion)
          val _tmpBehavior: String
          _tmpBehavior = _stmt.getText(_columnIndexOfBehavior)
          val _tmpConsequence: String
          _tmpConsequence = _stmt.getText(_columnIndexOfConsequence)
          val _tmpNextPlan: String
          _tmpNextPlan = _stmt.getText(_columnIndexOfNextPlan)
          _item = ChainAnalysisEntity(_tmpRelapseId,_tmpSituation,_tmpThought,_tmpEmotion,_tmpBehavior,_tmpConsequence,_tmpNextPlan)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getChainAnalysisCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM chain_analyses"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCracks(): Flow<List<CrackEntity>> {
    val _sql: String = "SELECT * FROM cracks ORDER BY createdAt ASC"
    return createFlow(__db, false, arrayOf("cracks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRelapseId: Int = getColumnIndexOrThrow(_stmt, "relapseId")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expiresAt")
        val _result: MutableList<CrackEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CrackEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRelapseId: Long
          _tmpRelapseId = _stmt.getLong(_columnIndexOfRelapseId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpExpiresAt: Long
          _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          _item = CrackEntity(_tmpId,_tmpRelapseId,_tmpCreatedAt,_tmpExpiresAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllCracks(): List<CrackEntity> {
    val _sql: String = "SELECT * FROM cracks ORDER BY createdAt ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRelapseId: Int = getColumnIndexOrThrow(_stmt, "relapseId")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expiresAt")
        val _result: MutableList<CrackEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CrackEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRelapseId: Long
          _tmpRelapseId = _stmt.getLong(_columnIndexOfRelapseId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpExpiresAt: Long
          _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          _item = CrackEntity(_tmpId,_tmpRelapseId,_tmpCreatedAt,_tmpExpiresAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeLatestHealing(): Flow<HealingEntity?> {
    val _sql: String = "SELECT * FROM healings ORDER BY id DESC LIMIT 1"
    return createFlow(__db, false, arrayOf("healings")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartAt: Int = getColumnIndexOrThrow(_stmt, "startAt")
        val _columnIndexOfLastUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "lastUpdatedAt")
        val _columnIndexOfRemainingMs: Int = getColumnIndexOrThrow(_stmt, "remainingMs")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: HealingEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpStartAt: Long
          _tmpStartAt = _stmt.getLong(_columnIndexOfStartAt)
          val _tmpLastUpdatedAt: Long
          _tmpLastUpdatedAt = _stmt.getLong(_columnIndexOfLastUpdatedAt)
          val _tmpRemainingMs: Long
          _tmpRemainingMs = _stmt.getLong(_columnIndexOfRemainingMs)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          _result = HealingEntity(_tmpId,_tmpStartAt,_tmpLastUpdatedAt,_tmpRemainingMs,_tmpStatus)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLatestHealing(): HealingEntity? {
    val _sql: String = "SELECT * FROM healings ORDER BY id DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartAt: Int = getColumnIndexOrThrow(_stmt, "startAt")
        val _columnIndexOfLastUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "lastUpdatedAt")
        val _columnIndexOfRemainingMs: Int = getColumnIndexOrThrow(_stmt, "remainingMs")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: HealingEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpStartAt: Long
          _tmpStartAt = _stmt.getLong(_columnIndexOfStartAt)
          val _tmpLastUpdatedAt: Long
          _tmpLastUpdatedAt = _stmt.getLong(_columnIndexOfLastUpdatedAt)
          val _tmpRemainingMs: Long
          _tmpRemainingMs = _stmt.getLong(_columnIndexOfRemainingMs)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          _result = HealingEntity(_tmpId,_tmpStartAt,_tmpLastUpdatedAt,_tmpRemainingMs,_tmpStatus)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllHealings(): List<HealingEntity> {
    val _sql: String = "SELECT * FROM healings ORDER BY id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartAt: Int = getColumnIndexOrThrow(_stmt, "startAt")
        val _columnIndexOfLastUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "lastUpdatedAt")
        val _columnIndexOfRemainingMs: Int = getColumnIndexOrThrow(_stmt, "remainingMs")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<HealingEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HealingEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpStartAt: Long
          _tmpStartAt = _stmt.getLong(_columnIndexOfStartAt)
          val _tmpLastUpdatedAt: Long
          _tmpLastUpdatedAt = _stmt.getLong(_columnIndexOfLastUpdatedAt)
          val _tmpRemainingMs: Long
          _tmpRemainingMs = _stmt.getLong(_columnIndexOfRemainingMs)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          _item = HealingEntity(_tmpId,_tmpStartAt,_tmpLastUpdatedAt,_tmpRemainingMs,_tmpStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getCompletedHealingCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM healings WHERE status = 'COMPLETED'"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSosSessions(): Flow<List<SosSessionEntity>> {
    val _sql: String = "SELECT * FROM sos_sessions ORDER BY startAt DESC"
    return createFlow(__db, false, arrayOf("sos_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfStartAt: Int = getColumnIndexOrThrow(_stmt, "startAt")
        val _columnIndexOfEndAt: Int = getColumnIndexOrThrow(_stmt, "endAt")
        val _columnIndexOfUrgeBefore: Int = getColumnIndexOrThrow(_stmt, "urgeBefore")
        val _columnIndexOfUrgeAfter: Int = getColumnIndexOrThrow(_stmt, "urgeAfter")
        val _columnIndexOfSuccess: Int = getColumnIndexOrThrow(_stmt, "success")
        val _columnIndexOfXpAwarded: Int = getColumnIndexOrThrow(_stmt, "xpAwarded")
        val _result: MutableList<SosSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SosSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpStartAt: Long
          _tmpStartAt = _stmt.getLong(_columnIndexOfStartAt)
          val _tmpEndAt: Long
          _tmpEndAt = _stmt.getLong(_columnIndexOfEndAt)
          val _tmpUrgeBefore: Int?
          if (_stmt.isNull(_columnIndexOfUrgeBefore)) {
            _tmpUrgeBefore = null
          } else {
            _tmpUrgeBefore = _stmt.getLong(_columnIndexOfUrgeBefore).toInt()
          }
          val _tmpUrgeAfter: Int?
          if (_stmt.isNull(_columnIndexOfUrgeAfter)) {
            _tmpUrgeAfter = null
          } else {
            _tmpUrgeAfter = _stmt.getLong(_columnIndexOfUrgeAfter).toInt()
          }
          val _tmpSuccess: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSuccess).toInt()
          _tmpSuccess = _tmp != 0
          val _tmpXpAwarded: Int
          _tmpXpAwarded = _stmt.getLong(_columnIndexOfXpAwarded).toInt()
          _item = SosSessionEntity(_tmpId,_tmpSource,_tmpStartAt,_tmpEndAt,_tmpUrgeBefore,_tmpUrgeAfter,_tmpSuccess,_tmpXpAwarded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllSosSessions(): List<SosSessionEntity> {
    val _sql: String = "SELECT * FROM sos_sessions ORDER BY startAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfStartAt: Int = getColumnIndexOrThrow(_stmt, "startAt")
        val _columnIndexOfEndAt: Int = getColumnIndexOrThrow(_stmt, "endAt")
        val _columnIndexOfUrgeBefore: Int = getColumnIndexOrThrow(_stmt, "urgeBefore")
        val _columnIndexOfUrgeAfter: Int = getColumnIndexOrThrow(_stmt, "urgeAfter")
        val _columnIndexOfSuccess: Int = getColumnIndexOrThrow(_stmt, "success")
        val _columnIndexOfXpAwarded: Int = getColumnIndexOrThrow(_stmt, "xpAwarded")
        val _result: MutableList<SosSessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SosSessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpStartAt: Long
          _tmpStartAt = _stmt.getLong(_columnIndexOfStartAt)
          val _tmpEndAt: Long
          _tmpEndAt = _stmt.getLong(_columnIndexOfEndAt)
          val _tmpUrgeBefore: Int?
          if (_stmt.isNull(_columnIndexOfUrgeBefore)) {
            _tmpUrgeBefore = null
          } else {
            _tmpUrgeBefore = _stmt.getLong(_columnIndexOfUrgeBefore).toInt()
          }
          val _tmpUrgeAfter: Int?
          if (_stmt.isNull(_columnIndexOfUrgeAfter)) {
            _tmpUrgeAfter = null
          } else {
            _tmpUrgeAfter = _stmt.getLong(_columnIndexOfUrgeAfter).toInt()
          }
          val _tmpSuccess: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSuccess).toInt()
          _tmpSuccess = _tmp != 0
          val _tmpXpAwarded: Int
          _tmpXpAwarded = _stmt.getLong(_columnIndexOfXpAwarded).toInt()
          _item = SosSessionEntity(_tmpId,_tmpSource,_tmpStartAt,_tmpEndAt,_tmpUrgeBefore,_tmpUrgeAfter,_tmpSuccess,_tmpXpAwarded)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCheckIns(): Flow<List<CheckInEntity>> {
    val _sql: String = "SELECT * FROM check_ins ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("check_ins")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfEnergy: Int = getColumnIndexOrThrow(_stmt, "energy")
        val _columnIndexOfUrge: Int = getColumnIndexOrThrow(_stmt, "urge")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<CheckInEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CheckInEntity
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpMood: Int
          _tmpMood = _stmt.getLong(_columnIndexOfMood).toInt()
          val _tmpEnergy: Int
          _tmpEnergy = _stmt.getLong(_columnIndexOfEnergy).toInt()
          val _tmpUrge: Int
          _tmpUrge = _stmt.getLong(_columnIndexOfUrge).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          _item = CheckInEntity(_tmpLogicalDate,_tmpTimestamp,_tmpMood,_tmpEnergy,_tmpUrge,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllCheckIns(): List<CheckInEntity> {
    val _sql: String = "SELECT * FROM check_ins ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfEnergy: Int = getColumnIndexOrThrow(_stmt, "energy")
        val _columnIndexOfUrge: Int = getColumnIndexOrThrow(_stmt, "urge")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<CheckInEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CheckInEntity
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpMood: Int
          _tmpMood = _stmt.getLong(_columnIndexOfMood).toInt()
          val _tmpEnergy: Int
          _tmpEnergy = _stmt.getLong(_columnIndexOfEnergy).toInt()
          val _tmpUrge: Int
          _tmpUrge = _stmt.getLong(_columnIndexOfUrge).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          _item = CheckInEntity(_tmpLogicalDate,_tmpTimestamp,_tmpMood,_tmpEnergy,_tmpUrge,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getCheckInByDate(logicalDate: String): CheckInEntity? {
    val _sql: String = "SELECT * FROM check_ins WHERE logicalDate = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, logicalDate)
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfMood: Int = getColumnIndexOrThrow(_stmt, "mood")
        val _columnIndexOfEnergy: Int = getColumnIndexOrThrow(_stmt, "energy")
        val _columnIndexOfUrge: Int = getColumnIndexOrThrow(_stmt, "urge")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: CheckInEntity?
        if (_stmt.step()) {
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpMood: Int
          _tmpMood = _stmt.getLong(_columnIndexOfMood).toInt()
          val _tmpEnergy: Int
          _tmpEnergy = _stmt.getLong(_columnIndexOfEnergy).toInt()
          val _tmpUrge: Int
          _tmpUrge = _stmt.getLong(_columnIndexOfUrge).toInt()
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          _result = CheckInEntity(_tmpLogicalDate,_tmpTimestamp,_tmpMood,_tmpEnergy,_tmpUrge,_tmpNote)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeThoughtRecords(): Flow<List<ThoughtRecordEntity>> {
    val _sql: String = "SELECT * FROM thought_records ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("thought_records")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfSituation: Int = getColumnIndexOrThrow(_stmt, "situation")
        val _columnIndexOfAutomaticThought: Int = getColumnIndexOrThrow(_stmt, "automaticThought")
        val _columnIndexOfEmotion: Int = getColumnIndexOrThrow(_stmt, "emotion")
        val _columnIndexOfEmotionIntensityBefore: Int = getColumnIndexOrThrow(_stmt, "emotionIntensityBefore")
        val _columnIndexOfDistortionsJson: Int = getColumnIndexOrThrow(_stmt, "distortionsJson")
        val _columnIndexOfAlternativeThought: Int = getColumnIndexOrThrow(_stmt, "alternativeThought")
        val _columnIndexOfEmotionIntensityAfter: Int = getColumnIndexOrThrow(_stmt, "emotionIntensityAfter")
        val _result: MutableList<ThoughtRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ThoughtRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpSituation: String
          _tmpSituation = _stmt.getText(_columnIndexOfSituation)
          val _tmpAutomaticThought: String
          _tmpAutomaticThought = _stmt.getText(_columnIndexOfAutomaticThought)
          val _tmpEmotion: String
          _tmpEmotion = _stmt.getText(_columnIndexOfEmotion)
          val _tmpEmotionIntensityBefore: Int
          _tmpEmotionIntensityBefore = _stmt.getLong(_columnIndexOfEmotionIntensityBefore).toInt()
          val _tmpDistortionsJson: String
          _tmpDistortionsJson = _stmt.getText(_columnIndexOfDistortionsJson)
          val _tmpAlternativeThought: String
          _tmpAlternativeThought = _stmt.getText(_columnIndexOfAlternativeThought)
          val _tmpEmotionIntensityAfter: Int
          _tmpEmotionIntensityAfter = _stmt.getLong(_columnIndexOfEmotionIntensityAfter).toInt()
          _item = ThoughtRecordEntity(_tmpId,_tmpCreatedAt,_tmpSituation,_tmpAutomaticThought,_tmpEmotion,_tmpEmotionIntensityBefore,_tmpDistortionsJson,_tmpAlternativeThought,_tmpEmotionIntensityAfter)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllThoughtRecords(): List<ThoughtRecordEntity> {
    val _sql: String = "SELECT * FROM thought_records ORDER BY createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfSituation: Int = getColumnIndexOrThrow(_stmt, "situation")
        val _columnIndexOfAutomaticThought: Int = getColumnIndexOrThrow(_stmt, "automaticThought")
        val _columnIndexOfEmotion: Int = getColumnIndexOrThrow(_stmt, "emotion")
        val _columnIndexOfEmotionIntensityBefore: Int = getColumnIndexOrThrow(_stmt, "emotionIntensityBefore")
        val _columnIndexOfDistortionsJson: Int = getColumnIndexOrThrow(_stmt, "distortionsJson")
        val _columnIndexOfAlternativeThought: Int = getColumnIndexOrThrow(_stmt, "alternativeThought")
        val _columnIndexOfEmotionIntensityAfter: Int = getColumnIndexOrThrow(_stmt, "emotionIntensityAfter")
        val _result: MutableList<ThoughtRecordEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ThoughtRecordEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpSituation: String
          _tmpSituation = _stmt.getText(_columnIndexOfSituation)
          val _tmpAutomaticThought: String
          _tmpAutomaticThought = _stmt.getText(_columnIndexOfAutomaticThought)
          val _tmpEmotion: String
          _tmpEmotion = _stmt.getText(_columnIndexOfEmotion)
          val _tmpEmotionIntensityBefore: Int
          _tmpEmotionIntensityBefore = _stmt.getLong(_columnIndexOfEmotionIntensityBefore).toInt()
          val _tmpDistortionsJson: String
          _tmpDistortionsJson = _stmt.getText(_columnIndexOfDistortionsJson)
          val _tmpAlternativeThought: String
          _tmpAlternativeThought = _stmt.getText(_columnIndexOfAlternativeThought)
          val _tmpEmotionIntensityAfter: Int
          _tmpEmotionIntensityAfter = _stmt.getLong(_columnIndexOfEmotionIntensityAfter).toInt()
          _item = ThoughtRecordEntity(_tmpId,_tmpCreatedAt,_tmpSituation,_tmpAutomaticThought,_tmpEmotion,_tmpEmotionIntensityBefore,_tmpDistortionsJson,_tmpAlternativeThought,_tmpEmotionIntensityAfter)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeRiskSituations(): Flow<List<RiskSituationEntity>> {
    val _sql: String = "SELECT * FROM risk_situations ORDER BY sortOrder ASC, id ASC"
    return createFlow(__db, false, arrayOf("risk_situations")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfDangerLevel: Int = getColumnIndexOrThrow(_stmt, "dangerLevel")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _result: MutableList<RiskSituationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RiskSituationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpDangerLevel: Int
          _tmpDangerLevel = _stmt.getLong(_columnIndexOfDangerLevel).toInt()
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          _item = RiskSituationEntity(_tmpId,_tmpCategory,_tmpDescription,_tmpDangerLevel,_tmpSortOrder)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllRiskSituations(): List<RiskSituationEntity> {
    val _sql: String = "SELECT * FROM risk_situations ORDER BY sortOrder ASC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfDangerLevel: Int = getColumnIndexOrThrow(_stmt, "dangerLevel")
        val _columnIndexOfSortOrder: Int = getColumnIndexOrThrow(_stmt, "sortOrder")
        val _result: MutableList<RiskSituationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RiskSituationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpDangerLevel: Int
          _tmpDangerLevel = _stmt.getLong(_columnIndexOfDangerLevel).toInt()
          val _tmpSortOrder: Int
          _tmpSortOrder = _stmt.getLong(_columnIndexOfSortOrder).toInt()
          _item = RiskSituationEntity(_tmpId,_tmpCategory,_tmpDescription,_tmpDangerLevel,_tmpSortOrder)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeIfThenPlans(): Flow<List<IfThenPlanEntity>> {
    val _sql: String = "SELECT * FROM if_then_plans ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("if_then_plans")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRiskSituationId: Int = getColumnIndexOrThrow(_stmt, "riskSituationId")
        val _columnIndexOfIfText: Int = getColumnIndexOrThrow(_stmt, "ifText")
        val _columnIndexOfThenText: Int = getColumnIndexOrThrow(_stmt, "thenText")
        val _columnIndexOfReminderHour: Int = getColumnIndexOrThrow(_stmt, "reminderHour")
        val _columnIndexOfReminderMinute: Int = getColumnIndexOrThrow(_stmt, "reminderMinute")
        val _columnIndexOfRepeatDaysJson: Int = getColumnIndexOrThrow(_stmt, "repeatDaysJson")
        val _columnIndexOfEnabled: Int = getColumnIndexOrThrow(_stmt, "enabled")
        val _columnIndexOfExecutedCount: Int = getColumnIndexOrThrow(_stmt, "executedCount")
        val _result: MutableList<IfThenPlanEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: IfThenPlanEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRiskSituationId: Long?
          if (_stmt.isNull(_columnIndexOfRiskSituationId)) {
            _tmpRiskSituationId = null
          } else {
            _tmpRiskSituationId = _stmt.getLong(_columnIndexOfRiskSituationId)
          }
          val _tmpIfText: String
          _tmpIfText = _stmt.getText(_columnIndexOfIfText)
          val _tmpThenText: String
          _tmpThenText = _stmt.getText(_columnIndexOfThenText)
          val _tmpReminderHour: Int?
          if (_stmt.isNull(_columnIndexOfReminderHour)) {
            _tmpReminderHour = null
          } else {
            _tmpReminderHour = _stmt.getLong(_columnIndexOfReminderHour).toInt()
          }
          val _tmpReminderMinute: Int?
          if (_stmt.isNull(_columnIndexOfReminderMinute)) {
            _tmpReminderMinute = null
          } else {
            _tmpReminderMinute = _stmt.getLong(_columnIndexOfReminderMinute).toInt()
          }
          val _tmpRepeatDaysJson: String
          _tmpRepeatDaysJson = _stmt.getText(_columnIndexOfRepeatDaysJson)
          val _tmpEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfEnabled).toInt()
          _tmpEnabled = _tmp != 0
          val _tmpExecutedCount: Int
          _tmpExecutedCount = _stmt.getLong(_columnIndexOfExecutedCount).toInt()
          _item = IfThenPlanEntity(_tmpId,_tmpRiskSituationId,_tmpIfText,_tmpThenText,_tmpReminderHour,_tmpReminderMinute,_tmpRepeatDaysJson,_tmpEnabled,_tmpExecutedCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllIfThenPlans(): List<IfThenPlanEntity> {
    val _sql: String = "SELECT * FROM if_then_plans ORDER BY id DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRiskSituationId: Int = getColumnIndexOrThrow(_stmt, "riskSituationId")
        val _columnIndexOfIfText: Int = getColumnIndexOrThrow(_stmt, "ifText")
        val _columnIndexOfThenText: Int = getColumnIndexOrThrow(_stmt, "thenText")
        val _columnIndexOfReminderHour: Int = getColumnIndexOrThrow(_stmt, "reminderHour")
        val _columnIndexOfReminderMinute: Int = getColumnIndexOrThrow(_stmt, "reminderMinute")
        val _columnIndexOfRepeatDaysJson: Int = getColumnIndexOrThrow(_stmt, "repeatDaysJson")
        val _columnIndexOfEnabled: Int = getColumnIndexOrThrow(_stmt, "enabled")
        val _columnIndexOfExecutedCount: Int = getColumnIndexOrThrow(_stmt, "executedCount")
        val _result: MutableList<IfThenPlanEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: IfThenPlanEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRiskSituationId: Long?
          if (_stmt.isNull(_columnIndexOfRiskSituationId)) {
            _tmpRiskSituationId = null
          } else {
            _tmpRiskSituationId = _stmt.getLong(_columnIndexOfRiskSituationId)
          }
          val _tmpIfText: String
          _tmpIfText = _stmt.getText(_columnIndexOfIfText)
          val _tmpThenText: String
          _tmpThenText = _stmt.getText(_columnIndexOfThenText)
          val _tmpReminderHour: Int?
          if (_stmt.isNull(_columnIndexOfReminderHour)) {
            _tmpReminderHour = null
          } else {
            _tmpReminderHour = _stmt.getLong(_columnIndexOfReminderHour).toInt()
          }
          val _tmpReminderMinute: Int?
          if (_stmt.isNull(_columnIndexOfReminderMinute)) {
            _tmpReminderMinute = null
          } else {
            _tmpReminderMinute = _stmt.getLong(_columnIndexOfReminderMinute).toInt()
          }
          val _tmpRepeatDaysJson: String
          _tmpRepeatDaysJson = _stmt.getText(_columnIndexOfRepeatDaysJson)
          val _tmpEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfEnabled).toInt()
          _tmpEnabled = _tmp != 0
          val _tmpExecutedCount: Int
          _tmpExecutedCount = _stmt.getLong(_columnIndexOfExecutedCount).toInt()
          _item = IfThenPlanEntity(_tmpId,_tmpRiskSituationId,_tmpIfText,_tmpThenText,_tmpReminderHour,_tmpReminderMinute,_tmpRepeatDaysJson,_tmpEnabled,_tmpExecutedCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getIfThenPlanById(id: Long): IfThenPlanEntity? {
    val _sql: String = "SELECT * FROM if_then_plans WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRiskSituationId: Int = getColumnIndexOrThrow(_stmt, "riskSituationId")
        val _columnIndexOfIfText: Int = getColumnIndexOrThrow(_stmt, "ifText")
        val _columnIndexOfThenText: Int = getColumnIndexOrThrow(_stmt, "thenText")
        val _columnIndexOfReminderHour: Int = getColumnIndexOrThrow(_stmt, "reminderHour")
        val _columnIndexOfReminderMinute: Int = getColumnIndexOrThrow(_stmt, "reminderMinute")
        val _columnIndexOfRepeatDaysJson: Int = getColumnIndexOrThrow(_stmt, "repeatDaysJson")
        val _columnIndexOfEnabled: Int = getColumnIndexOrThrow(_stmt, "enabled")
        val _columnIndexOfExecutedCount: Int = getColumnIndexOrThrow(_stmt, "executedCount")
        val _result: IfThenPlanEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRiskSituationId: Long?
          if (_stmt.isNull(_columnIndexOfRiskSituationId)) {
            _tmpRiskSituationId = null
          } else {
            _tmpRiskSituationId = _stmt.getLong(_columnIndexOfRiskSituationId)
          }
          val _tmpIfText: String
          _tmpIfText = _stmt.getText(_columnIndexOfIfText)
          val _tmpThenText: String
          _tmpThenText = _stmt.getText(_columnIndexOfThenText)
          val _tmpReminderHour: Int?
          if (_stmt.isNull(_columnIndexOfReminderHour)) {
            _tmpReminderHour = null
          } else {
            _tmpReminderHour = _stmt.getLong(_columnIndexOfReminderHour).toInt()
          }
          val _tmpReminderMinute: Int?
          if (_stmt.isNull(_columnIndexOfReminderMinute)) {
            _tmpReminderMinute = null
          } else {
            _tmpReminderMinute = _stmt.getLong(_columnIndexOfReminderMinute).toInt()
          }
          val _tmpRepeatDaysJson: String
          _tmpRepeatDaysJson = _stmt.getText(_columnIndexOfRepeatDaysJson)
          val _tmpEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfEnabled).toInt()
          _tmpEnabled = _tmp != 0
          val _tmpExecutedCount: Int
          _tmpExecutedCount = _stmt.getLong(_columnIndexOfExecutedCount).toInt()
          _result = IfThenPlanEntity(_tmpId,_tmpRiskSituationId,_tmpIfText,_tmpThenText,_tmpReminderHour,_tmpReminderMinute,_tmpRepeatDaysJson,_tmpEnabled,_tmpExecutedCount)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeReplacements(): Flow<List<ReplacementEntity>> {
    val _sql: String = "SELECT * FROM replacements ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("replacements")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfEstimatedMinutes: Int = getColumnIndexOrThrow(_stmt, "estimatedMinutes")
        val _result: MutableList<ReplacementEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ReplacementEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpEstimatedMinutes: Int
          _tmpEstimatedMinutes = _stmt.getLong(_columnIndexOfEstimatedMinutes).toInt()
          _item = ReplacementEntity(_tmpId,_tmpContent,_tmpCategory,_tmpEstimatedMinutes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllReplacements(): List<ReplacementEntity> {
    val _sql: String = "SELECT * FROM replacements ORDER BY id DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfEstimatedMinutes: Int = getColumnIndexOrThrow(_stmt, "estimatedMinutes")
        val _result: MutableList<ReplacementEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ReplacementEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpEstimatedMinutes: Int
          _tmpEstimatedMinutes = _stmt.getLong(_columnIndexOfEstimatedMinutes).toInt()
          _item = ReplacementEntity(_tmpId,_tmpContent,_tmpCategory,_tmpEstimatedMinutes)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeFutureLetters(): Flow<List<LetterEntity>> {
    val _sql: String = "SELECT * FROM future_letters ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("future_letters")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfStateScore: Int = getColumnIndexOrThrow(_stmt, "stateScore")
        val _result: MutableList<LetterEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LetterEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpStateScore: Int
          _tmpStateScore = _stmt.getLong(_columnIndexOfStateScore).toInt()
          _item = LetterEntity(_tmpId,_tmpCreatedAt,_tmpTitle,_tmpContent,_tmpStateScore)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllFutureLetters(): List<LetterEntity> {
    val _sql: String = "SELECT * FROM future_letters ORDER BY createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfStateScore: Int = getColumnIndexOrThrow(_stmt, "stateScore")
        val _result: MutableList<LetterEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LetterEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpStateScore: Int
          _tmpStateScore = _stmt.getLong(_columnIndexOfStateScore).toInt()
          _item = LetterEntity(_tmpId,_tmpCreatedAt,_tmpTitle,_tmpContent,_tmpStateScore)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeJournals(): Flow<List<JournalEntity>> {
    val _sql: String = "SELECT * FROM journals ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("journals")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _result: MutableList<JournalEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: JournalEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          _item = JournalEntity(_tmpId,_tmpCreatedAt,_tmpLogicalDate,_tmpTitle,_tmpContent)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllJournals(): List<JournalEntity> {
    val _sql: String = "SELECT * FROM journals ORDER BY createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfLogicalDate: Int = getColumnIndexOrThrow(_stmt, "logicalDate")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _result: MutableList<JournalEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: JournalEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpLogicalDate: String
          _tmpLogicalDate = _stmt.getText(_columnIndexOfLogicalDate)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          _item = JournalEntity(_tmpId,_tmpCreatedAt,_tmpLogicalDate,_tmpTitle,_tmpContent)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeBlockLogs(): Flow<List<BlockLogEntity>> {
    val _sql: String = "SELECT * FROM block_logs ORDER BY timestamp DESC"
    return createFlow(__db, false, arrayOf("block_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfMatchType: Int = getColumnIndexOrThrow(_stmt, "matchType")
        val _columnIndexOfSourcePkg: Int = getColumnIndexOrThrow(_stmt, "sourcePkg")
        val _columnIndexOfMarkedFalsePositive: Int = getColumnIndexOrThrow(_stmt, "markedFalsePositive")
        val _result: MutableList<BlockLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BlockLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpMatchType: String
          _tmpMatchType = _stmt.getText(_columnIndexOfMatchType)
          val _tmpSourcePkg: String
          _tmpSourcePkg = _stmt.getText(_columnIndexOfSourcePkg)
          val _tmpMarkedFalsePositive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfMarkedFalsePositive).toInt()
          _tmpMarkedFalsePositive = _tmp != 0
          _item = BlockLogEntity(_tmpId,_tmpTimestamp,_tmpMatchType,_tmpSourcePkg,_tmpMarkedFalsePositive)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllBlockLogs(): List<BlockLogEntity> {
    val _sql: String = "SELECT * FROM block_logs ORDER BY timestamp DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTimestamp: Int = getColumnIndexOrThrow(_stmt, "timestamp")
        val _columnIndexOfMatchType: Int = getColumnIndexOrThrow(_stmt, "matchType")
        val _columnIndexOfSourcePkg: Int = getColumnIndexOrThrow(_stmt, "sourcePkg")
        val _columnIndexOfMarkedFalsePositive: Int = getColumnIndexOrThrow(_stmt, "markedFalsePositive")
        val _result: MutableList<BlockLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BlockLogEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTimestamp: Long
          _tmpTimestamp = _stmt.getLong(_columnIndexOfTimestamp)
          val _tmpMatchType: String
          _tmpMatchType = _stmt.getText(_columnIndexOfMatchType)
          val _tmpSourcePkg: String
          _tmpSourcePkg = _stmt.getText(_columnIndexOfSourcePkg)
          val _tmpMarkedFalsePositive: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfMarkedFalsePositive).toInt()
          _tmpMarkedFalsePositive = _tmp != 0
          _item = BlockLogEntity(_tmpId,_tmpTimestamp,_tmpMatchType,_tmpSourcePkg,_tmpMarkedFalsePositive)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeGuardRules(): Flow<List<GuardRuleEntity>> {
    val _sql: String = "SELECT * FROM guard_rules ORDER BY id DESC"
    return createFlow(__db, false, arrayOf("guard_rules")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRuleType: Int = getColumnIndexOrThrow(_stmt, "ruleType")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _result: MutableList<GuardRuleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GuardRuleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRuleType: String
          _tmpRuleType = _stmt.getText(_columnIndexOfRuleType)
          val _tmpValue: String
          _tmpValue = _stmt.getText(_columnIndexOfValue)
          _item = GuardRuleEntity(_tmpId,_tmpRuleType,_tmpValue)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllGuardRules(): List<GuardRuleEntity> {
    val _sql: String = "SELECT * FROM guard_rules"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfRuleType: Int = getColumnIndexOrThrow(_stmt, "ruleType")
        val _columnIndexOfValue: Int = getColumnIndexOrThrow(_stmt, "value")
        val _result: MutableList<GuardRuleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GuardRuleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpRuleType: String
          _tmpRuleType = _stmt.getText(_columnIndexOfRuleType)
          val _tmpValue: String
          _tmpValue = _stmt.getText(_columnIndexOfValue)
          _item = GuardRuleEntity(_tmpId,_tmpRuleType,_tmpValue)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeBadgeUnlocks(): Flow<List<BadgeUnlockEntity>> {
    val _sql: String = "SELECT * FROM badge_unlocks ORDER BY unlockedAt DESC"
    return createFlow(__db, false, arrayOf("badge_unlocks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfBadgeId: Int = getColumnIndexOrThrow(_stmt, "badgeId")
        val _columnIndexOfUnlockedAt: Int = getColumnIndexOrThrow(_stmt, "unlockedAt")
        val _result: MutableList<BadgeUnlockEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BadgeUnlockEntity
          val _tmpBadgeId: String
          _tmpBadgeId = _stmt.getText(_columnIndexOfBadgeId)
          val _tmpUnlockedAt: Long
          _tmpUnlockedAt = _stmt.getLong(_columnIndexOfUnlockedAt)
          _item = BadgeUnlockEntity(_tmpBadgeId,_tmpUnlockedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllBadgeUnlocks(): List<BadgeUnlockEntity> {
    val _sql: String = "SELECT * FROM badge_unlocks"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfBadgeId: Int = getColumnIndexOrThrow(_stmt, "badgeId")
        val _columnIndexOfUnlockedAt: Int = getColumnIndexOrThrow(_stmt, "unlockedAt")
        val _result: MutableList<BadgeUnlockEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BadgeUnlockEntity
          val _tmpBadgeId: String
          _tmpBadgeId = _stmt.getText(_columnIndexOfBadgeId)
          val _tmpUnlockedAt: Long
          _tmpUnlockedAt = _stmt.getLong(_columnIndexOfUnlockedAt)
          _item = BadgeUnlockEntity(_tmpBadgeId,_tmpUnlockedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeReports(): Flow<List<ReportEntity>> {
    val _sql: String = "SELECT * FROM reports ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("reports")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPeriodType: Int = getColumnIndexOrThrow(_stmt, "periodType")
        val _columnIndexOfPeriodKey: Int = getColumnIndexOrThrow(_stmt, "periodKey")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfStatsJson: Int = getColumnIndexOrThrow(_stmt, "statsJson")
        val _columnIndexOfAiText: Int = getColumnIndexOrThrow(_stmt, "aiText")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<ReportEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ReportEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPeriodType: String
          _tmpPeriodType = _stmt.getText(_columnIndexOfPeriodType)
          val _tmpPeriodKey: String
          _tmpPeriodKey = _stmt.getText(_columnIndexOfPeriodKey)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpStatsJson: String
          _tmpStatsJson = _stmt.getText(_columnIndexOfStatsJson)
          val _tmpAiText: String
          _tmpAiText = _stmt.getText(_columnIndexOfAiText)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          _item = ReportEntity(_tmpId,_tmpPeriodType,_tmpPeriodKey,_tmpCreatedAt,_tmpStatsJson,_tmpAiText,_tmpStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllReports(): List<ReportEntity> {
    val _sql: String = "SELECT * FROM reports ORDER BY createdAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPeriodType: Int = getColumnIndexOrThrow(_stmt, "periodType")
        val _columnIndexOfPeriodKey: Int = getColumnIndexOrThrow(_stmt, "periodKey")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _columnIndexOfStatsJson: Int = getColumnIndexOrThrow(_stmt, "statsJson")
        val _columnIndexOfAiText: Int = getColumnIndexOrThrow(_stmt, "aiText")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<ReportEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ReportEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPeriodType: String
          _tmpPeriodType = _stmt.getText(_columnIndexOfPeriodType)
          val _tmpPeriodKey: String
          _tmpPeriodKey = _stmt.getText(_columnIndexOfPeriodKey)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          val _tmpStatsJson: String
          _tmpStatsJson = _stmt.getText(_columnIndexOfStatsJson)
          val _tmpAiText: String
          _tmpAiText = _stmt.getText(_columnIndexOfAiText)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          _item = ReportEntity(_tmpId,_tmpPeriodType,_tmpPeriodKey,_tmpCreatedAt,_tmpStatsJson,_tmpAiText,_tmpStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeUserValues(): Flow<List<UserValueEntity>> {
    val _sql: String = "SELECT * FROM user_values ORDER BY id ASC"
    return createFlow(__db, false, arrayOf("user_values")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfValueName: Int = getColumnIndexOrThrow(_stmt, "valueName")
        val _columnIndexOfStatement: Int = getColumnIndexOrThrow(_stmt, "statement")
        val _result: MutableList<UserValueEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: UserValueEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpValueName: String
          _tmpValueName = _stmt.getText(_columnIndexOfValueName)
          val _tmpStatement: String
          _tmpStatement = _stmt.getText(_columnIndexOfStatement)
          _item = UserValueEntity(_tmpId,_tmpValueName,_tmpStatement)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllUserValues(): List<UserValueEntity> {
    val _sql: String = "SELECT * FROM user_values ORDER BY id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfValueName: Int = getColumnIndexOrThrow(_stmt, "valueName")
        val _columnIndexOfStatement: Int = getColumnIndexOrThrow(_stmt, "statement")
        val _result: MutableList<UserValueEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: UserValueEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpValueName: String
          _tmpValueName = _stmt.getText(_columnIndexOfValueName)
          val _tmpStatement: String
          _tmpStatement = _stmt.getText(_columnIndexOfStatement)
          _item = UserValueEntity(_tmpId,_tmpValueName,_tmpStatement)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeProsCons(): Flow<ProsConsEntity?> {
    val _sql: String = "SELECT * FROM pros_cons WHERE id = 1 LIMIT 1"
    return createFlow(__db, false, arrayOf("pros_cons")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfQuitBenefits: Int = getColumnIndexOrThrow(_stmt, "quitBenefits")
        val _columnIndexOfQuitCosts: Int = getColumnIndexOrThrow(_stmt, "quitCosts")
        val _columnIndexOfKeepBenefits: Int = getColumnIndexOrThrow(_stmt, "keepBenefits")
        val _columnIndexOfKeepCosts: Int = getColumnIndexOrThrow(_stmt, "keepCosts")
        val _result: ProsConsEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpQuitBenefits: String
          _tmpQuitBenefits = _stmt.getText(_columnIndexOfQuitBenefits)
          val _tmpQuitCosts: String
          _tmpQuitCosts = _stmt.getText(_columnIndexOfQuitCosts)
          val _tmpKeepBenefits: String
          _tmpKeepBenefits = _stmt.getText(_columnIndexOfKeepBenefits)
          val _tmpKeepCosts: String
          _tmpKeepCosts = _stmt.getText(_columnIndexOfKeepCosts)
          _result = ProsConsEntity(_tmpId,_tmpQuitBenefits,_tmpQuitCosts,_tmpKeepBenefits,_tmpKeepCosts)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getProsCons(): ProsConsEntity? {
    val _sql: String = "SELECT * FROM pros_cons WHERE id = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfQuitBenefits: Int = getColumnIndexOrThrow(_stmt, "quitBenefits")
        val _columnIndexOfQuitCosts: Int = getColumnIndexOrThrow(_stmt, "quitCosts")
        val _columnIndexOfKeepBenefits: Int = getColumnIndexOrThrow(_stmt, "keepBenefits")
        val _columnIndexOfKeepCosts: Int = getColumnIndexOrThrow(_stmt, "keepCosts")
        val _result: ProsConsEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpQuitBenefits: String
          _tmpQuitBenefits = _stmt.getText(_columnIndexOfQuitBenefits)
          val _tmpQuitCosts: String
          _tmpQuitCosts = _stmt.getText(_columnIndexOfQuitCosts)
          val _tmpKeepBenefits: String
          _tmpKeepBenefits = _stmt.getText(_columnIndexOfKeepBenefits)
          val _tmpKeepCosts: String
          _tmpKeepCosts = _stmt.getText(_columnIndexOfKeepCosts)
          _result = ProsConsEntity(_tmpId,_tmpQuitBenefits,_tmpQuitCosts,_tmpKeepBenefits,_tmpKeepCosts)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markRelapseFullAnalysisDone(relapseId: Long) {
    val _sql: String = "UPDATE relapses SET fullAnalysisDone = 1 WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, relapseId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteExpiredCracks(nowMillis: Long) {
    val _sql: String = "DELETE FROM cracks WHERE expiresAt <= ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, nowMillis)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllCracks() {
    val _sql: String = "DELETE FROM cracks"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteRiskSituation(id: Long) {
    val _sql: String = "DELETE FROM risk_situations WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteIfThenPlan(id: Long) {
    val _sql: String = "DELETE FROM if_then_plans WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun incrementIfThenExecuted(id: Long) {
    val _sql: String = "UPDATE if_then_plans SET executedCount = executedCount + 1 WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteReplacement(id: Long) {
    val _sql: String = "DELETE FROM replacements WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteFutureLetter(id: Long) {
    val _sql: String = "DELETE FROM future_letters WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteJournal(id: Long) {
    val _sql: String = "DELETE FROM journals WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markBlockLogFalsePositive(id: Long) {
    val _sql: String = "UPDATE block_logs SET markedFalsePositive = 1 WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteGuardRule(id: Long) {
    val _sql: String = "DELETE FROM guard_rules WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearUserValues() {
    val _sql: String = "DELETE FROM user_values"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearXpEvents() {
    val _sql: String = "DELETE FROM xp_events"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearRelapses() {
    val _sql: String = "DELETE FROM relapses"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearChainAnalyses() {
    val _sql: String = "DELETE FROM chain_analyses"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearHealings() {
    val _sql: String = "DELETE FROM healings"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearSosSessions() {
    val _sql: String = "DELETE FROM sos_sessions"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearCheckIns() {
    val _sql: String = "DELETE FROM check_ins"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearThoughtRecords() {
    val _sql: String = "DELETE FROM thought_records"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearRiskSituations() {
    val _sql: String = "DELETE FROM risk_situations"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearIfThenPlans() {
    val _sql: String = "DELETE FROM if_then_plans"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearReplacements() {
    val _sql: String = "DELETE FROM replacements"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearFutureLetters() {
    val _sql: String = "DELETE FROM future_letters"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearJournals() {
    val _sql: String = "DELETE FROM journals"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearBlockLogs() {
    val _sql: String = "DELETE FROM block_logs"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearBadgeUnlocks() {
    val _sql: String = "DELETE FROM badge_unlocks"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearReports() {
    val _sql: String = "DELETE FROM reports"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearGuardRules() {
    val _sql: String = "DELETE FROM guard_rules"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearProsCons() {
    val _sql: String = "DELETE FROM pros_cons"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
