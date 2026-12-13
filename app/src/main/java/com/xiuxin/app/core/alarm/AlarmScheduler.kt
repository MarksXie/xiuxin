package com.xiuxin.app.core.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.IfThenPlan
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.HighRiskSlot
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class StoredHighRiskSlot(
    val dayOfWeek: Int,
    val hour: Int,
    val count: Int
)

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepo: SettingsRepository,
    private val cultivationRepo: CultivationRepository
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val json = Json { ignoreUnknownKeys = true }

    fun canScheduleExact(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    suspend fun rescheduleAll() {
        val settings = settingsRepo.settingsFlow.first()

        // 1. 每日打卡提醒
        if (settings.remindCheckIn) {
            scheduleDailyCheckIn(settings.checkInHour, settings.checkInMinute)
        } else {
            cancelPending(REQ_DAILY_CHECKIN, AlarmReceiver.TYPE_CHECKIN)
        }

        // 2. 闭关疗伤每日进度提醒 (默认 10:00)
        if (settings.remindHealing) {
            scheduleDailyAt(REQ_HEALING_DAILY, AlarmReceiver.TYPE_HEALING, 10, 0)
        } else {
            cancelPending(REQ_HEALING_DAILY, AlarmReceiver.TYPE_HEALING)
        }

        // 3. "如果……就……" 预案提醒
        val plans = cultivationRepo.getAllIfThenPlans()
        plans.forEach { plan ->
            cancelPlanAlarms(plan.id)
            if (settings.remindIfThen && plan.enabled && plan.reminderHour != null && plan.reminderMinute != null) {
                schedulePlanAlarms(plan)
            }
        }

        // 4. 高危时段预警（提前30分钟）
        for (idx in 0 until 3) {
            cancelPending(REQ_HIGH_RISK_BASE + idx, AlarmReceiver.TYPE_HIGH_RISK)
        }
        if (settings.remindHighRisk) {
            val slots = runCatching {
                json.decodeFromString<List<StoredHighRiskSlot>>(settings.highRiskSlotsJson)
            }.getOrDefault(emptyList())
            slots.take(3).forEachIndexed { idx, slot ->
                val domainSlot = HighRiskSlot(slot.dayOfWeek, slot.hour, slot.count)
                val (dayOfWeek, h, m) = domainSlot.warningDayAndTime()
                scheduleWeeklyAt(
                    requestCode = REQ_HIGH_RISK_BASE + idx,
                    type = AlarmReceiver.TYPE_HIGH_RISK,
                    dayOfWeek = dayOfWeek,
                    hour = h,
                    minute = m,
                    extraLabel = "${slot.hour.toString().padStart(2, '0')}:00"
                )
            }
        }
    }

    fun scheduleDailyCheckIn(hour: Int, minute: Int) {
        scheduleDailyAt(REQ_DAILY_CHECKIN, AlarmReceiver.TYPE_CHECKIN, hour, minute)
    }

    fun schedulePlanAlarms(plan: IfThenPlan) {
        val h = plan.reminderHour ?: return
        val m = plan.reminderMinute ?: return
        val days = if (plan.repeatDaysOfWeek.isEmpty()) listOf(1, 2, 3, 4, 5, 6, 7) else plan.repeatDaysOfWeek
        days.forEach { day ->
            val req = (REQ_PLAN_BASE + plan.id * 10 + day).toInt()
            scheduleWeeklyAt(
                requestCode = req,
                type = AlarmReceiver.TYPE_PLAN,
                dayOfWeek = day,
                hour = h,
                minute = m,
                planId = plan.id
            )
        }
    }

    fun cancelPlanAlarms(planId: Long) {
        for (day in 1..7) {
            val req = (REQ_PLAN_BASE + planId * 10 + day).toInt()
            cancelPending(req, AlarmReceiver.TYPE_PLAN, planId)
        }
    }

    private fun scheduleDailyAt(requestCode: Int, type: String, hour: Int, minute: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM
            putExtra(AlarmReceiver.EXTRA_TYPE, type)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setExactSafely(cal.timeInMillis, pi)
    }

    private fun scheduleWeeklyAt(
        requestCode: Int,
        type: String,
        dayOfWeek: Int, // 1=Mon..7=Sun
        hour: Int,
        minute: Int,
        planId: Long = -1L,
        extraLabel: String = ""
    ) {
        val calDay = if (dayOfWeek == 7) Calendar.SUNDAY else dayOfWeek + 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, calDay)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM
            putExtra(AlarmReceiver.EXTRA_TYPE, type)
            if (planId > 0) putExtra(AlarmReceiver.EXTRA_PLAN_ID, planId)
            if (extraLabel.isNotEmpty()) putExtra(AlarmReceiver.EXTRA_LABEL, extraLabel)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setExactSafely(cal.timeInMillis, pi)
    }

    private fun setExactSafely(triggerAtMillis: Long, pi: PendingIntent) {
        if (canScheduleExact()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancelPending(requestCode: Int, type: String, planId: Long = -1L) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM
            putExtra(AlarmReceiver.EXTRA_TYPE, type)
            if (planId > 0) putExtra(AlarmReceiver.EXTRA_PLAN_ID, planId)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) alarmManager.cancel(pi)
    }

    companion object {
        private const val REQ_DAILY_CHECKIN = 100
        private const val REQ_HEALING_DAILY = 101
        private const val REQ_HIGH_RISK_BASE = 200
        private const val REQ_PLAN_BASE = 5000L
    }
}
