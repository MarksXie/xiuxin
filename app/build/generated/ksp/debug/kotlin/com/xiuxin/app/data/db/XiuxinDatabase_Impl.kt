package com.xiuxin.app.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class XiuxinDatabase_Impl : XiuxinDatabase() {
  private val _xiuxinDao: Lazy<XiuxinDao> = lazy {
    XiuxinDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "33418027e002adcc2eae8c379d6e9630", "fba66faf7ab442cc81b313f6589f3239") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `xp_events` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type` TEXT NOT NULL, `amount` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `refId` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `relapses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `occurredAt` INTEGER NOT NULL, `logicalDate` TEXT NOT NULL, `urge` INTEGER NOT NULL, `triggerTagsJson` TEXT NOT NULL, `fullAnalysisDone` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `chain_analyses` (`relapseId` INTEGER NOT NULL, `situation` TEXT NOT NULL, `thought` TEXT NOT NULL, `emotion` TEXT NOT NULL, `behavior` TEXT NOT NULL, `consequence` TEXT NOT NULL, `nextPlan` TEXT NOT NULL, PRIMARY KEY(`relapseId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `cracks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `relapseId` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `expiresAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `healings` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `startAt` INTEGER NOT NULL, `lastUpdatedAt` INTEGER NOT NULL, `remainingMs` INTEGER NOT NULL, `status` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `sos_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `source` TEXT NOT NULL, `startAt` INTEGER NOT NULL, `endAt` INTEGER NOT NULL, `urgeBefore` INTEGER, `urgeAfter` INTEGER, `success` INTEGER NOT NULL, `xpAwarded` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `check_ins` (`logicalDate` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `mood` INTEGER NOT NULL, `energy` INTEGER NOT NULL, `urge` INTEGER NOT NULL, `note` TEXT NOT NULL, PRIMARY KEY(`logicalDate`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `thought_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `situation` TEXT NOT NULL, `automaticThought` TEXT NOT NULL, `emotion` TEXT NOT NULL, `emotionIntensityBefore` INTEGER NOT NULL, `distortionsJson` TEXT NOT NULL, `alternativeThought` TEXT NOT NULL, `emotionIntensityAfter` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `risk_situations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `category` TEXT NOT NULL, `description` TEXT NOT NULL, `dangerLevel` INTEGER NOT NULL, `sortOrder` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `if_then_plans` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `riskSituationId` INTEGER, `ifText` TEXT NOT NULL, `thenText` TEXT NOT NULL, `reminderHour` INTEGER, `reminderMinute` INTEGER, `repeatDaysJson` TEXT NOT NULL, `enabled` INTEGER NOT NULL, `executedCount` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `replacements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `content` TEXT NOT NULL, `category` TEXT NOT NULL, `estimatedMinutes` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `future_letters` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `stateScore` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `journals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `createdAt` INTEGER NOT NULL, `logicalDate` TEXT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `block_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `matchType` TEXT NOT NULL, `sourcePkg` TEXT NOT NULL, `markedFalsePositive` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `badge_unlocks` (`badgeId` TEXT NOT NULL, `unlockedAt` INTEGER NOT NULL, PRIMARY KEY(`badgeId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `reports` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `periodType` TEXT NOT NULL, `periodKey` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `statsJson` TEXT NOT NULL, `aiText` TEXT NOT NULL, `status` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `user_values` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `valueName` TEXT NOT NULL, `statement` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `pros_cons` (`id` INTEGER NOT NULL, `quitBenefits` TEXT NOT NULL, `quitCosts` TEXT NOT NULL, `keepBenefits` TEXT NOT NULL, `keepCosts` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `guard_rules` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `ruleType` TEXT NOT NULL, `value` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '33418027e002adcc2eae8c379d6e9630')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `xp_events`")
        connection.execSQL("DROP TABLE IF EXISTS `relapses`")
        connection.execSQL("DROP TABLE IF EXISTS `chain_analyses`")
        connection.execSQL("DROP TABLE IF EXISTS `cracks`")
        connection.execSQL("DROP TABLE IF EXISTS `healings`")
        connection.execSQL("DROP TABLE IF EXISTS `sos_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `check_ins`")
        connection.execSQL("DROP TABLE IF EXISTS `thought_records`")
        connection.execSQL("DROP TABLE IF EXISTS `risk_situations`")
        connection.execSQL("DROP TABLE IF EXISTS `if_then_plans`")
        connection.execSQL("DROP TABLE IF EXISTS `replacements`")
        connection.execSQL("DROP TABLE IF EXISTS `future_letters`")
        connection.execSQL("DROP TABLE IF EXISTS `journals`")
        connection.execSQL("DROP TABLE IF EXISTS `block_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `badge_unlocks`")
        connection.execSQL("DROP TABLE IF EXISTS `reports`")
        connection.execSQL("DROP TABLE IF EXISTS `user_values`")
        connection.execSQL("DROP TABLE IF EXISTS `pros_cons`")
        connection.execSQL("DROP TABLE IF EXISTS `guard_rules`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsXpEvents: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsXpEvents.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsXpEvents.put("type", TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsXpEvents.put("amount", TableInfo.Column("amount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsXpEvents.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsXpEvents.put("refId", TableInfo.Column("refId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysXpEvents: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesXpEvents: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoXpEvents: TableInfo = TableInfo("xp_events", _columnsXpEvents, _foreignKeysXpEvents, _indicesXpEvents)
        val _existingXpEvents: TableInfo = read(connection, "xp_events")
        if (!_infoXpEvents.equals(_existingXpEvents)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |xp_events(com.xiuxin.app.data.db.XpEventEntity).
              | Expected:
              |""".trimMargin() + _infoXpEvents + """
              |
              | Found:
              |""".trimMargin() + _existingXpEvents)
        }
        val _columnsRelapses: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRelapses.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRelapses.put("occurredAt", TableInfo.Column("occurredAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRelapses.put("logicalDate", TableInfo.Column("logicalDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRelapses.put("urge", TableInfo.Column("urge", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRelapses.put("triggerTagsJson", TableInfo.Column("triggerTagsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRelapses.put("fullAnalysisDone", TableInfo.Column("fullAnalysisDone", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRelapses: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRelapses: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoRelapses: TableInfo = TableInfo("relapses", _columnsRelapses, _foreignKeysRelapses, _indicesRelapses)
        val _existingRelapses: TableInfo = read(connection, "relapses")
        if (!_infoRelapses.equals(_existingRelapses)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |relapses(com.xiuxin.app.data.db.RelapseEntity).
              | Expected:
              |""".trimMargin() + _infoRelapses + """
              |
              | Found:
              |""".trimMargin() + _existingRelapses)
        }
        val _columnsChainAnalyses: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsChainAnalyses.put("relapseId", TableInfo.Column("relapseId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChainAnalyses.put("situation", TableInfo.Column("situation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChainAnalyses.put("thought", TableInfo.Column("thought", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChainAnalyses.put("emotion", TableInfo.Column("emotion", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChainAnalyses.put("behavior", TableInfo.Column("behavior", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChainAnalyses.put("consequence", TableInfo.Column("consequence", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsChainAnalyses.put("nextPlan", TableInfo.Column("nextPlan", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysChainAnalyses: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesChainAnalyses: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoChainAnalyses: TableInfo = TableInfo("chain_analyses", _columnsChainAnalyses, _foreignKeysChainAnalyses, _indicesChainAnalyses)
        val _existingChainAnalyses: TableInfo = read(connection, "chain_analyses")
        if (!_infoChainAnalyses.equals(_existingChainAnalyses)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |chain_analyses(com.xiuxin.app.data.db.ChainAnalysisEntity).
              | Expected:
              |""".trimMargin() + _infoChainAnalyses + """
              |
              | Found:
              |""".trimMargin() + _existingChainAnalyses)
        }
        val _columnsCracks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCracks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCracks.put("relapseId", TableInfo.Column("relapseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCracks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCracks.put("expiresAt", TableInfo.Column("expiresAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCracks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCracks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCracks: TableInfo = TableInfo("cracks", _columnsCracks, _foreignKeysCracks, _indicesCracks)
        val _existingCracks: TableInfo = read(connection, "cracks")
        if (!_infoCracks.equals(_existingCracks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |cracks(com.xiuxin.app.data.db.CrackEntity).
              | Expected:
              |""".trimMargin() + _infoCracks + """
              |
              | Found:
              |""".trimMargin() + _existingCracks)
        }
        val _columnsHealings: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHealings.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHealings.put("startAt", TableInfo.Column("startAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHealings.put("lastUpdatedAt", TableInfo.Column("lastUpdatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHealings.put("remainingMs", TableInfo.Column("remainingMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHealings.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHealings: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHealings: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoHealings: TableInfo = TableInfo("healings", _columnsHealings, _foreignKeysHealings, _indicesHealings)
        val _existingHealings: TableInfo = read(connection, "healings")
        if (!_infoHealings.equals(_existingHealings)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |healings(com.xiuxin.app.data.db.HealingEntity).
              | Expected:
              |""".trimMargin() + _infoHealings + """
              |
              | Found:
              |""".trimMargin() + _existingHealings)
        }
        val _columnsSosSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSosSessions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSosSessions.put("source", TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSosSessions.put("startAt", TableInfo.Column("startAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSosSessions.put("endAt", TableInfo.Column("endAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSosSessions.put("urgeBefore", TableInfo.Column("urgeBefore", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSosSessions.put("urgeAfter", TableInfo.Column("urgeAfter", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSosSessions.put("success", TableInfo.Column("success", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSosSessions.put("xpAwarded", TableInfo.Column("xpAwarded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSosSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSosSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSosSessions: TableInfo = TableInfo("sos_sessions", _columnsSosSessions, _foreignKeysSosSessions, _indicesSosSessions)
        val _existingSosSessions: TableInfo = read(connection, "sos_sessions")
        if (!_infoSosSessions.equals(_existingSosSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |sos_sessions(com.xiuxin.app.data.db.SosSessionEntity).
              | Expected:
              |""".trimMargin() + _infoSosSessions + """
              |
              | Found:
              |""".trimMargin() + _existingSosSessions)
        }
        val _columnsCheckIns: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCheckIns.put("logicalDate", TableInfo.Column("logicalDate", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCheckIns.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCheckIns.put("mood", TableInfo.Column("mood", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCheckIns.put("energy", TableInfo.Column("energy", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCheckIns.put("urge", TableInfo.Column("urge", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCheckIns.put("note", TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCheckIns: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCheckIns: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoCheckIns: TableInfo = TableInfo("check_ins", _columnsCheckIns, _foreignKeysCheckIns, _indicesCheckIns)
        val _existingCheckIns: TableInfo = read(connection, "check_ins")
        if (!_infoCheckIns.equals(_existingCheckIns)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |check_ins(com.xiuxin.app.data.db.CheckInEntity).
              | Expected:
              |""".trimMargin() + _infoCheckIns + """
              |
              | Found:
              |""".trimMargin() + _existingCheckIns)
        }
        val _columnsThoughtRecords: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsThoughtRecords.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("situation", TableInfo.Column("situation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("automaticThought", TableInfo.Column("automaticThought", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("emotion", TableInfo.Column("emotion", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("emotionIntensityBefore", TableInfo.Column("emotionIntensityBefore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("distortionsJson", TableInfo.Column("distortionsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("alternativeThought", TableInfo.Column("alternativeThought", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsThoughtRecords.put("emotionIntensityAfter", TableInfo.Column("emotionIntensityAfter", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysThoughtRecords: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesThoughtRecords: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoThoughtRecords: TableInfo = TableInfo("thought_records", _columnsThoughtRecords, _foreignKeysThoughtRecords, _indicesThoughtRecords)
        val _existingThoughtRecords: TableInfo = read(connection, "thought_records")
        if (!_infoThoughtRecords.equals(_existingThoughtRecords)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |thought_records(com.xiuxin.app.data.db.ThoughtRecordEntity).
              | Expected:
              |""".trimMargin() + _infoThoughtRecords + """
              |
              | Found:
              |""".trimMargin() + _existingThoughtRecords)
        }
        val _columnsRiskSituations: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRiskSituations.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRiskSituations.put("category", TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRiskSituations.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRiskSituations.put("dangerLevel", TableInfo.Column("dangerLevel", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRiskSituations.put("sortOrder", TableInfo.Column("sortOrder", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRiskSituations: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRiskSituations: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoRiskSituations: TableInfo = TableInfo("risk_situations", _columnsRiskSituations, _foreignKeysRiskSituations, _indicesRiskSituations)
        val _existingRiskSituations: TableInfo = read(connection, "risk_situations")
        if (!_infoRiskSituations.equals(_existingRiskSituations)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |risk_situations(com.xiuxin.app.data.db.RiskSituationEntity).
              | Expected:
              |""".trimMargin() + _infoRiskSituations + """
              |
              | Found:
              |""".trimMargin() + _existingRiskSituations)
        }
        val _columnsIfThenPlans: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsIfThenPlans.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("riskSituationId", TableInfo.Column("riskSituationId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("ifText", TableInfo.Column("ifText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("thenText", TableInfo.Column("thenText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("reminderHour", TableInfo.Column("reminderHour", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("reminderMinute", TableInfo.Column("reminderMinute", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("repeatDaysJson", TableInfo.Column("repeatDaysJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("enabled", TableInfo.Column("enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsIfThenPlans.put("executedCount", TableInfo.Column("executedCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysIfThenPlans: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesIfThenPlans: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoIfThenPlans: TableInfo = TableInfo("if_then_plans", _columnsIfThenPlans, _foreignKeysIfThenPlans, _indicesIfThenPlans)
        val _existingIfThenPlans: TableInfo = read(connection, "if_then_plans")
        if (!_infoIfThenPlans.equals(_existingIfThenPlans)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |if_then_plans(com.xiuxin.app.data.db.IfThenPlanEntity).
              | Expected:
              |""".trimMargin() + _infoIfThenPlans + """
              |
              | Found:
              |""".trimMargin() + _existingIfThenPlans)
        }
        val _columnsReplacements: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReplacements.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReplacements.put("content", TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReplacements.put("category", TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReplacements.put("estimatedMinutes", TableInfo.Column("estimatedMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReplacements: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesReplacements: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoReplacements: TableInfo = TableInfo("replacements", _columnsReplacements, _foreignKeysReplacements, _indicesReplacements)
        val _existingReplacements: TableInfo = read(connection, "replacements")
        if (!_infoReplacements.equals(_existingReplacements)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |replacements(com.xiuxin.app.data.db.ReplacementEntity).
              | Expected:
              |""".trimMargin() + _infoReplacements + """
              |
              | Found:
              |""".trimMargin() + _existingReplacements)
        }
        val _columnsFutureLetters: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFutureLetters.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFutureLetters.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFutureLetters.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFutureLetters.put("content", TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFutureLetters.put("stateScore", TableInfo.Column("stateScore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFutureLetters: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFutureLetters: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoFutureLetters: TableInfo = TableInfo("future_letters", _columnsFutureLetters, _foreignKeysFutureLetters, _indicesFutureLetters)
        val _existingFutureLetters: TableInfo = read(connection, "future_letters")
        if (!_infoFutureLetters.equals(_existingFutureLetters)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |future_letters(com.xiuxin.app.data.db.LetterEntity).
              | Expected:
              |""".trimMargin() + _infoFutureLetters + """
              |
              | Found:
              |""".trimMargin() + _existingFutureLetters)
        }
        val _columnsJournals: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsJournals.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournals.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournals.put("logicalDate", TableInfo.Column("logicalDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournals.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournals.put("content", TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysJournals: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesJournals: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoJournals: TableInfo = TableInfo("journals", _columnsJournals, _foreignKeysJournals, _indicesJournals)
        val _existingJournals: TableInfo = read(connection, "journals")
        if (!_infoJournals.equals(_existingJournals)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |journals(com.xiuxin.app.data.db.JournalEntity).
              | Expected:
              |""".trimMargin() + _infoJournals + """
              |
              | Found:
              |""".trimMargin() + _existingJournals)
        }
        val _columnsBlockLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBlockLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBlockLogs.put("timestamp", TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBlockLogs.put("matchType", TableInfo.Column("matchType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBlockLogs.put("sourcePkg", TableInfo.Column("sourcePkg", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBlockLogs.put("markedFalsePositive", TableInfo.Column("markedFalsePositive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBlockLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBlockLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoBlockLogs: TableInfo = TableInfo("block_logs", _columnsBlockLogs, _foreignKeysBlockLogs, _indicesBlockLogs)
        val _existingBlockLogs: TableInfo = read(connection, "block_logs")
        if (!_infoBlockLogs.equals(_existingBlockLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |block_logs(com.xiuxin.app.data.db.BlockLogEntity).
              | Expected:
              |""".trimMargin() + _infoBlockLogs + """
              |
              | Found:
              |""".trimMargin() + _existingBlockLogs)
        }
        val _columnsBadgeUnlocks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBadgeUnlocks.put("badgeId", TableInfo.Column("badgeId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBadgeUnlocks.put("unlockedAt", TableInfo.Column("unlockedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBadgeUnlocks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBadgeUnlocks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoBadgeUnlocks: TableInfo = TableInfo("badge_unlocks", _columnsBadgeUnlocks, _foreignKeysBadgeUnlocks, _indicesBadgeUnlocks)
        val _existingBadgeUnlocks: TableInfo = read(connection, "badge_unlocks")
        if (!_infoBadgeUnlocks.equals(_existingBadgeUnlocks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |badge_unlocks(com.xiuxin.app.data.db.BadgeUnlockEntity).
              | Expected:
              |""".trimMargin() + _infoBadgeUnlocks + """
              |
              | Found:
              |""".trimMargin() + _existingBadgeUnlocks)
        }
        val _columnsReports: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReports.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReports.put("periodType", TableInfo.Column("periodType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReports.put("periodKey", TableInfo.Column("periodKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReports.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReports.put("statsJson", TableInfo.Column("statsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReports.put("aiText", TableInfo.Column("aiText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReports.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReports: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesReports: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoReports: TableInfo = TableInfo("reports", _columnsReports, _foreignKeysReports, _indicesReports)
        val _existingReports: TableInfo = read(connection, "reports")
        if (!_infoReports.equals(_existingReports)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |reports(com.xiuxin.app.data.db.ReportEntity).
              | Expected:
              |""".trimMargin() + _infoReports + """
              |
              | Found:
              |""".trimMargin() + _existingReports)
        }
        val _columnsUserValues: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUserValues.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserValues.put("valueName", TableInfo.Column("valueName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserValues.put("statement", TableInfo.Column("statement", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUserValues: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUserValues: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoUserValues: TableInfo = TableInfo("user_values", _columnsUserValues, _foreignKeysUserValues, _indicesUserValues)
        val _existingUserValues: TableInfo = read(connection, "user_values")
        if (!_infoUserValues.equals(_existingUserValues)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |user_values(com.xiuxin.app.data.db.UserValueEntity).
              | Expected:
              |""".trimMargin() + _infoUserValues + """
              |
              | Found:
              |""".trimMargin() + _existingUserValues)
        }
        val _columnsProsCons: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsProsCons.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProsCons.put("quitBenefits", TableInfo.Column("quitBenefits", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProsCons.put("quitCosts", TableInfo.Column("quitCosts", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProsCons.put("keepBenefits", TableInfo.Column("keepBenefits", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProsCons.put("keepCosts", TableInfo.Column("keepCosts", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysProsCons: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesProsCons: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoProsCons: TableInfo = TableInfo("pros_cons", _columnsProsCons, _foreignKeysProsCons, _indicesProsCons)
        val _existingProsCons: TableInfo = read(connection, "pros_cons")
        if (!_infoProsCons.equals(_existingProsCons)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |pros_cons(com.xiuxin.app.data.db.ProsConsEntity).
              | Expected:
              |""".trimMargin() + _infoProsCons + """
              |
              | Found:
              |""".trimMargin() + _existingProsCons)
        }
        val _columnsGuardRules: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGuardRules.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGuardRules.put("ruleType", TableInfo.Column("ruleType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGuardRules.put("value", TableInfo.Column("value", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGuardRules: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGuardRules: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoGuardRules: TableInfo = TableInfo("guard_rules", _columnsGuardRules, _foreignKeysGuardRules, _indicesGuardRules)
        val _existingGuardRules: TableInfo = read(connection, "guard_rules")
        if (!_infoGuardRules.equals(_existingGuardRules)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |guard_rules(com.xiuxin.app.data.db.GuardRuleEntity).
              | Expected:
              |""".trimMargin() + _infoGuardRules + """
              |
              | Found:
              |""".trimMargin() + _existingGuardRules)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "xp_events", "relapses", "chain_analyses", "cracks", "healings", "sos_sessions", "check_ins", "thought_records", "risk_situations", "if_then_plans", "replacements", "future_letters", "journals", "block_logs", "badge_unlocks", "reports", "user_values", "pros_cons", "guard_rules")
  }

  public override fun clearAllTables() {
    super.performClear(false, "xp_events", "relapses", "chain_analyses", "cracks", "healings", "sos_sessions", "check_ins", "thought_records", "risk_situations", "if_then_plans", "replacements", "future_letters", "journals", "block_logs", "badge_unlocks", "reports", "user_values", "pros_cons", "guard_rules")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(XiuxinDao::class, XiuxinDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun dao(): XiuxinDao = _xiuxinDao.value
}
