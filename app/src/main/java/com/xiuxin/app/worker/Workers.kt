package com.xiuxin.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.xiuxin.app.core.alarm.AlarmScheduler
import com.xiuxin.app.core.alarm.StoredHighRiskSlot
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.data.backup.BackupManager
import com.xiuxin.app.data.qwen.QwenClient
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.ReportRecord
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.HeatmapRules
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ComputeReportStatsUseCase
import com.xiuxin.app.domain.usecase.StateEvaluator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@HiltWorker
class CrackHealingSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val evaluator: StateEvaluator,
    private val settingsRepo: SettingsRepository,
    private val notificationManager: XiuxinNotificationManager
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val outcome = evaluator.syncTimeDrivenState()
        val settings = settingsRepo.settingsFlow.first()
        if (settings.remindMilestone && outcome.leveledUp) {
            notificationManager.showMilestoneOrBreakthrough(
                "境界提升",
                "已步入「${outcome.newLevel.fullName}」"
            )
        }
        return Result.success()
    }
}

@HiltWorker
class AutoBackupWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val settingsRepo: SettingsRepository,
    private val backupManager: BackupManager
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val settings = settingsRepo.settingsFlow.first()
        if (!settings.autoBackupEnabled) return Result.success()
        val pwd = settingsRepo.getAutoBackupPasswordDecrypted() ?: return Result.success()
        backupManager.runAutoBackupRolling(pwd)
        return Result.success()
    }
}

@HiltWorker
class HighRiskRecalcWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repo: CultivationRepository,
    private val settingsRepo: SettingsRepository,
    private val clock: LogicalClock,
    private val alarmScheduler: AlarmScheduler
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val snap = settingsRepo.getSnapshot()
        val now = clock.nowMillis()
        val relapses = repo.getAllRelapses()
        val blockLogs = repo.getAllBlockLogs().filter { !it.markedFalsePositive }
        val sos = repo.getAllSosSessions()
        val timestamps = buildList {
            addAll(relapses.map { it.occurredAt })
            addAll(blockLogs.map { it.timestamp })
            addAll(sos.map { it.startAt })
        }
        val slots = HeatmapRules.topHighRiskSlots(
            timestamps = timestamps,
            firstInstallMillis = snap.firstInstallMillis,
            nowMillis = now,
            zoneId = clock.zoneId(),
            maxSlots = 3
        ).map { StoredHighRiskSlot(it.dayOfWeek, it.hour, it.count) }
        settingsRepo.setHighRiskSlotsJson(Json.encodeToString(slots))
        alarmScheduler.rescheduleAll()
        return Result.success()
    }
}

@HiltWorker
class ReportGenerationWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repo: CultivationRepository,
    private val settingsRepo: SettingsRepository,
    private val computeReportStats: ComputeReportStatsUseCase,
    private val qwenClient: QwenClient,
    private val clock: LogicalClock,
    private val notificationManager: XiuxinNotificationManager
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val settings = settingsRepo.settingsFlow.first()
        if (!settings.qwenEnabled) return Result.success()
        val apiKey = settingsRepo.getQwenApiKeyDecrypted() ?: return Result.success()

        val today = LocalDate.now(clock.zoneId())
        val isManual = inputData.getBoolean(KEY_MANUAL, false)
        val periodType = inputData.getString(KEY_PERIOD_TYPE) ?: run {
            when {
                today.dayOfMonth == 1 -> "MONTHLY"
                today.dayOfWeek == DayOfWeek.MONDAY -> "WEEKLY"
                else -> return Result.success()
            }
        }
        val windowDays = if (periodType == "MONTHLY") 30L else 7L
        val periodLabel = if (periodType == "MONTHLY") "月报" else "周报"
        val periodKey = if (periodType == "MONTHLY") {
            "${today.year}-${today.monthValue.toString().padStart(2, '0')}"
        } else {
            val week = today.get(WeekFields.ISO.weekOfWeekBasedYear())
            "${today.year}-W${week.toString().padStart(2, '0')}"
        }

        val snap = settingsRepo.getSnapshot()
        val bundle = computeReportStats(snap.firstInstallMillis, periodLabel, windowDays)
        val res = qwenClient.generateReportSummary(
            apiKey = apiKey,
            model = settings.qwenModel,
            cultivationTone = settings.qwenCultivationTone,
            stats = bundle.anonymizedStats
        )

        val record = if (res.isSuccess) {
            ReportRecord(
                periodType = periodType,
                periodKey = periodKey,
                createdAt = clock.nowMillis(),
                statsJson = bundle.anonymizedStatsJson,
                aiText = res.getOrThrow(),
                status = "SUCCESS"
            )
        } else {
            ReportRecord(
                periodType = periodType,
                periodKey = periodKey,
                createdAt = clock.nowMillis(),
                statsJson = bundle.anonymizedStatsJson,
                aiText = res.exceptionOrNull()?.message ?: "生成失败",
                status = "FAILED"
            )
        }
        repo.insertReport(record)

        if (res.isSuccess && settings.remindReport && !isManual) {
            notificationManager.showReportGenerated(periodLabel)
        }
        return if (res.isSuccess) Result.success() else Result.retry()
    }

    companion object {
        const val KEY_MANUAL = "manual"
        const val KEY_PERIOD_TYPE = "period_type"
    }
}

@Singleton
class WorkScheduler @Inject constructor(
    private val context: Context
) {
    fun ensurePeriodicWorks() {
        val wm = WorkManager.getInstance(context)

        wm.enqueueUniquePeriodicWork(
            "crack_healing_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<CrackHealingSyncWorker>(6, TimeUnit.HOURS).build()
        )

        wm.enqueueUniquePeriodicWork(
            "auto_backup_weekly",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<AutoBackupWorker>(7, TimeUnit.DAYS).build()
        )

        wm.enqueueUniquePeriodicWork(
            "high_risk_recalc_weekly",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<HighRiskRecalcWorker>(7, TimeUnit.DAYS).build()
        )

        val reportConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        wm.enqueueUniquePeriodicWork(
            "report_generation_daily_check",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<ReportGenerationWorker>(1, TimeUnit.DAYS)
                .setConstraints(reportConstraints)
                .build()
        )
    }

    fun triggerImmediateReport(periodType: String) {
        val data = workDataOf(
            ReportGenerationWorker.KEY_MANUAL to true,
            ReportGenerationWorker.KEY_PERIOD_TYPE to periodType
        )
        val req = OneTimeWorkRequestBuilder<ReportGenerationWorker>()
            .setInputData(data)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(context).enqueue(req)
    }
}
