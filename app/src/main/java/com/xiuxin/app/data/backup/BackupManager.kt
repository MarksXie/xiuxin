package com.xiuxin.app.data.backup

import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.xiuxin.app.core.icon.DisguiseIcon
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.data.db.*
import com.xiuxin.app.data.repo.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAt: Long,
    val settings: BackupSettingsDto,
    val xpEvents: List<BackupXpEventDto>,
    val relapses: List<BackupRelapseDto>,
    val chainAnalyses: List<BackupChainDto>,
    val cracks: List<BackupCrackDto>,
    val healings: List<BackupHealingDto>,
    val sosSessions: List<BackupSosDto>,
    val checkIns: List<BackupCheckInDto>,
    val thoughtRecords: List<BackupThoughtDto>,
    val riskSituations: List<BackupRiskDto>,
    val ifThenPlans: List<BackupIfThenDto>,
    val replacements: List<BackupReplacementDto>,
    val futureLetters: List<BackupLetterDto>,
    val journals: List<BackupJournalDto>,
    val blockLogs: List<BackupBlockLogDto>,
    val badgeUnlocks: List<BackupBadgeDto>,
    val reports: List<BackupReportDto>,
    val userValues: List<BackupValueDto>,
    val prosCons: BackupProsConsDto?,
    val guardRules: List<BackupGuardRuleDto>
)

/** 注意：千问 API 密钥与自动备份密码绝不进备份 */
@Serializable
data class BackupSettingsDto(
    val themeMode: String,
    val disguiseIcon: String,
    val onboardingCompleted: Boolean,
    val firstInstallMillis: Long,
    val preDemotionLevelIndex: Int?,
    val consecutiveHealingsWithoutDemotion: Int,
    val remindCheckIn: Boolean,
    val checkInHour: Int,
    val checkInMinute: Int,
    val remindIfThen: Boolean,
    val remindHighRisk: Boolean,
    val remindHealing: Boolean,
    val remindReport: Boolean,
    val remindMilestone: Boolean,
    val qwenModel: String,
    val qwenCultivationTone: Boolean,
    val keywordMinHits: Int
)

@Serializable data class BackupXpEventDto(val id: Long, val type: String, val amount: Int, val timestamp: Long, val refId: String)
@Serializable data class BackupRelapseDto(val id: Long, val occurredAt: Long, val logicalDate: String, val urge: Int, val triggerTagsJson: String, val fullAnalysisDone: Boolean)
@Serializable data class BackupChainDto(val relapseId: Long, val situation: String, val thought: String, val emotion: String, val behavior: String, val consequence: String, val nextPlan: String)
@Serializable data class BackupCrackDto(val id: Long, val relapseId: Long, val createdAt: Long, val expiresAt: Long)
@Serializable data class BackupHealingDto(val id: Long, val startAt: Long, val lastUpdatedAt: Long, val remainingMs: Long, val status: String)
@Serializable data class BackupSosDto(val id: Long, val source: String, val startAt: Long, val endAt: Long, val urgeBefore: Int?, val urgeAfter: Int?, val success: Boolean, val xpAwarded: Int)
@Serializable data class BackupCheckInDto(val logicalDate: String, val timestamp: Long, val mood: Int, val energy: Int, val urge: Int, val note: String)
@Serializable data class BackupThoughtDto(val id: Long, val createdAt: Long, val situation: String, val automaticThought: String, val emotion: String, val emotionIntensityBefore: Int, val distortionsJson: String, val alternativeThought: String, val emotionIntensityAfter: Int)
@Serializable data class BackupRiskDto(val id: Long, val category: String, val description: String, val dangerLevel: Int, val sortOrder: Int)
@Serializable data class BackupIfThenDto(val id: Long, val riskSituationId: Long?, val ifText: String, val thenText: String, val reminderHour: Int?, val reminderMinute: Int?, val repeatDaysJson: String, val enabled: Boolean, val executedCount: Int)
@Serializable data class BackupReplacementDto(val id: Long, val content: String, val category: String, val estimatedMinutes: Int)
@Serializable data class BackupLetterDto(val id: Long, val createdAt: Long, val title: String, val content: String, val stateScore: Int)
@Serializable data class BackupJournalDto(val id: Long, val createdAt: Long, val logicalDate: String, val title: String, val content: String)
@Serializable data class BackupBlockLogDto(val id: Long, val timestamp: Long, val matchType: String, val sourcePkg: String, val markedFalsePositive: Boolean)
@Serializable data class BackupBadgeDto(val badgeId: String, val unlockedAt: Long)
@Serializable data class BackupReportDto(val id: Long, val periodType: String, val periodKey: String, val createdAt: Long, val statsJson: String, val aiText: String, val status: String)
@Serializable data class BackupValueDto(val valueName: String, val statement: String)
@Serializable data class BackupProsConsDto(val quitBenefits: String, val quitCosts: String, val keepBenefits: String, val keepCosts: String)
@Serializable data class BackupGuardRuleDto(val ruleType: String, val value: String)

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: XiuxinDatabase,
    private val settingsRepo: SettingsRepository
) {
    private val json = Json { ignoreUnknownKeys = true }

    private fun shouldUseArgon2(): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        return !info.lowMemory && info.totalMem > 2L * 1024 * 1024 * 1024
    }

    suspend fun createEncryptedBytes(password: String): ByteArray = withContext(Dispatchers.IO) {
        val payload = buildPayload()
        val rawJson = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
        BackupCrypto.encrypt(rawJson, password, useArgon2 = shouldUseArgon2())
    }

    suspend fun exportToUri(uri: Uri, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = createEncryptedBytes(password)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: error("无法打开导出路径")
        }
    }

    suspend fun importFromUri(uri: Uri, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val encrypted = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("无法读取备份文件")
            val plain = BackupCrypto.decrypt(encrypted, password)
            val payload = json.decodeFromString<BackupPayload>(String(plain, Charsets.UTF_8))
            restorePayload(payload)
        }
    }

    suspend fun runAutoBackupRolling(password: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "backups")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "xiuxin_auto_${System.currentTimeMillis()}.xxbk")
            val bytes = createEncryptedBytes(password)
            file.writeBytes(bytes)

            val all = dir.listFiles { f -> f.isFile && f.name.endsWith(".xxbk") }
                ?.sortedByDescending { it.lastModified() }
                .orEmpty()
            all.drop(4).forEach { it.delete() }
            file
        }
    }

    fun listAutoBackups(): List<File> {
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, "backups")
        return dir.listFiles { f -> f.isFile && f.name.endsWith(".xxbk") }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
    }

    internal suspend fun buildPayload(): BackupPayload {
        val dao = db.dao()
        val s = settingsRepo.settingsFlow.first()
        val snap = settingsRepo.getSnapshot()
        return BackupPayload(
            exportedAt = System.currentTimeMillis(),
            settings = BackupSettingsDto(
                themeMode = s.themeMode.name,
                disguiseIcon = s.disguiseIcon.id,
                onboardingCompleted = s.onboardingCompleted,
                firstInstallMillis = s.firstInstallMillis,
                preDemotionLevelIndex = snap.preDemotionLevelIndex,
                consecutiveHealingsWithoutDemotion = snap.consecutiveHealingsWithoutDemotion,
                remindCheckIn = s.remindCheckIn,
                checkInHour = s.checkInHour,
                checkInMinute = s.checkInMinute,
                remindIfThen = s.remindIfThen,
                remindHighRisk = s.remindHighRisk,
                remindHealing = s.remindHealing,
                remindReport = s.remindReport,
                remindMilestone = s.remindMilestone,
                qwenModel = s.qwenModel,
                qwenCultivationTone = s.qwenCultivationTone,
                keywordMinHits = s.keywordMinHits
            ),
            xpEvents = dao.getAllXpEvents().map { BackupXpEventDto(it.id, it.type, it.amount, it.timestamp, it.refId) },
            relapses = dao.getAllRelapses().map { BackupRelapseDto(it.id, it.occurredAt, it.logicalDate, it.urge, it.triggerTagsJson, it.fullAnalysisDone) },
            chainAnalyses = dao.getAllChainAnalyses().map { BackupChainDto(it.relapseId, it.situation, it.thought, it.emotion, it.behavior, it.consequence, it.nextPlan) },
            cracks = dao.getAllCracks().map { BackupCrackDto(it.id, it.relapseId, it.createdAt, it.expiresAt) },
            healings = dao.getAllHealings().map { BackupHealingDto(it.id, it.startAt, it.lastUpdatedAt, it.remainingMs, it.status) },
            sosSessions = dao.getAllSosSessions().map { BackupSosDto(it.id, it.source, it.startAt, it.endAt, it.urgeBefore, it.urgeAfter, it.success, it.xpAwarded) },
            checkIns = dao.getAllCheckIns().map { BackupCheckInDto(it.logicalDate, it.timestamp, it.mood, it.energy, it.urge, it.note) },
            thoughtRecords = dao.getAllThoughtRecords().map { BackupThoughtDto(it.id, it.createdAt, it.situation, it.automaticThought, it.emotion, it.emotionIntensityBefore, it.distortionsJson, it.alternativeThought, it.emotionIntensityAfter) },
            riskSituations = dao.getAllRiskSituations().map { BackupRiskDto(it.id, it.category, it.description, it.dangerLevel, it.sortOrder) },
            ifThenPlans = dao.getAllIfThenPlans().map { BackupIfThenDto(it.id, it.riskSituationId, it.ifText, it.thenText, it.reminderHour, it.reminderMinute, it.repeatDaysJson, it.enabled, it.executedCount) },
            replacements = dao.getAllReplacements().map { BackupReplacementDto(it.id, it.content, it.category, it.estimatedMinutes) },
            futureLetters = dao.getAllFutureLetters().map { BackupLetterDto(it.id, it.createdAt, it.title, it.content, it.stateScore) },
            journals = dao.getAllJournals().map { BackupJournalDto(it.id, it.createdAt, it.logicalDate, it.title, it.content) },
            blockLogs = dao.getAllBlockLogs().map { BackupBlockLogDto(it.id, it.timestamp, it.matchType, it.sourcePkg, it.markedFalsePositive) },
            badgeUnlocks = dao.getAllBadgeUnlocks().map { BackupBadgeDto(it.badgeId, it.unlockedAt) },
            reports = dao.getAllReports().map { BackupReportDto(it.id, it.periodType, it.periodKey, it.createdAt, it.statsJson, it.aiText, it.status) },
            userValues = dao.getAllUserValues().map { BackupValueDto(it.valueName, it.statement) },
            prosCons = dao.getProsCons()?.let { BackupProsConsDto(it.quitBenefits, it.quitCosts, it.keepBenefits, it.keepCosts) },
            guardRules = dao.getAllGuardRules().map { BackupGuardRuleDto(it.ruleType, it.value) }
        )
    }

    private suspend fun restorePayload(payload: BackupPayload) {
        val dao = db.dao()
        db.withTransaction {
            dao.clearXpEvents()
            dao.clearRelapses()
            dao.clearChainAnalyses()
            dao.clearAllCracks()
            dao.clearHealings()
            dao.clearSosSessions()
            dao.clearCheckIns()
            dao.clearThoughtRecords()
            dao.clearRiskSituations()
            dao.clearIfThenPlans()
            dao.clearReplacements()
            dao.clearFutureLetters()
            dao.clearJournals()
            dao.clearBlockLogs()
            dao.clearBadgeUnlocks()
            dao.clearReports()
            dao.clearUserValues()
            dao.clearProsCons()
            dao.clearGuardRules()

            dao.insertAllXpEvents(payload.xpEvents.map { XpEventEntity(it.id, it.type, it.amount, it.timestamp, it.refId) })
            dao.insertAllRelapses(payload.relapses.map { RelapseEntity(it.id, it.occurredAt, it.logicalDate, it.urge, it.triggerTagsJson, it.fullAnalysisDone) })
            dao.insertAllChainAnalyses(payload.chainAnalyses.map { ChainAnalysisEntity(it.relapseId, it.situation, it.thought, it.emotion, it.behavior, it.consequence, it.nextPlan) })
            dao.insertAllCracks(payload.cracks.map { CrackEntity(it.id, it.relapseId, it.createdAt, it.expiresAt) })
            dao.insertAllHealings(payload.healings.map { HealingEntity(it.id, it.startAt, it.lastUpdatedAt, it.remainingMs, it.status) })
            dao.insertAllSosSessions(payload.sosSessions.map { SosSessionEntity(it.id, it.source, it.startAt, it.endAt, it.urgeBefore, it.urgeAfter, it.success, it.xpAwarded) })
            dao.insertAllCheckIns(payload.checkIns.map { CheckInEntity(it.logicalDate, it.timestamp, it.mood, it.energy, it.urge, it.note) })
            dao.insertAllThoughtRecords(payload.thoughtRecords.map { ThoughtRecordEntity(it.id, it.createdAt, it.situation, it.automaticThought, it.emotion, it.emotionIntensityBefore, it.distortionsJson, it.alternativeThought, it.emotionIntensityAfter) })
            dao.insertAllRiskSituations(payload.riskSituations.map { RiskSituationEntity(it.id, it.category, it.description, it.dangerLevel, it.sortOrder) })
            dao.insertAllIfThenPlans(payload.ifThenPlans.map { IfThenPlanEntity(it.id, it.riskSituationId, it.ifText, it.thenText, it.reminderHour, it.reminderMinute, it.repeatDaysJson, it.enabled, it.executedCount) })
            dao.insertAllReplacements(payload.replacements.map { ReplacementEntity(it.id, it.content, it.category, it.estimatedMinutes) })
            dao.insertAllFutureLetters(payload.futureLetters.map { LetterEntity(it.id, it.createdAt, it.title, it.content, it.stateScore) })
            dao.insertAllJournals(payload.journals.map { JournalEntity(it.id, it.createdAt, it.logicalDate, it.title, it.content) })
            dao.insertAllBlockLogs(payload.blockLogs.map { BlockLogEntity(it.id, it.timestamp, it.matchType, it.sourcePkg, it.markedFalsePositive) })
            dao.insertBadgeUnlocks(payload.badgeUnlocks.map { BadgeUnlockEntity(it.badgeId, it.unlockedAt) })
            dao.insertAllReports(payload.reports.map { ReportEntity(it.id, it.periodType, it.periodKey, it.createdAt, it.statsJson, it.aiText, it.status) })
            dao.insertUserValues(payload.userValues.map { UserValueEntity(valueName = it.valueName, statement = it.statement) })
            payload.prosCons?.let { dao.saveProsCons(ProsConsEntity(1, it.quitBenefits, it.quitCosts, it.keepBenefits, it.keepCosts)) }
            dao.insertAllGuardRules(payload.guardRules.map { GuardRuleEntity(ruleType = it.ruleType, value = it.value) })
        }

        val s = payload.settings
        settingsRepo.setThemeMode(runCatching { ThemeMode.valueOf(s.themeMode) }.getOrDefault(ThemeMode.STARRY))
        settingsRepo.setDisguiseIcon(DisguiseIcon.fromId(s.disguiseIcon))
        settingsRepo.setOnboardingCompleted(s.onboardingCompleted)
        settingsRepo.setPreDemotionLevelIndex(s.preDemotionLevelIndex)
        settingsRepo.setConsecutiveHealingsWithoutDemotion(s.consecutiveHealingsWithoutDemotion)
        settingsRepo.setReminderSwitches(
            checkIn = s.remindCheckIn,
            checkInHour = s.checkInHour,
            checkInMinute = s.checkInMinute,
            ifThen = s.remindIfThen,
            highRisk = s.remindHighRisk,
            healing = s.remindHealing,
            report = s.remindReport,
            milestone = s.remindMilestone
        )
        settingsRepo.setQwenConfig(model = s.qwenModel, cultivationTone = s.qwenCultivationTone)
        settingsRepo.setKeywordMinHits(s.keywordMinHits)
    }
}
