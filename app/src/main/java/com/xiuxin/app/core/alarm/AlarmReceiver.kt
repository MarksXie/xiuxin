package com.xiuxin.app.core.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.HealingStatus
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.CrackAndHealingRules
import com.xiuxin.app.domain.time.LogicalClock
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var notificationManager: XiuxinNotificationManager
    @Inject lateinit var settingsRepo: SettingsRepository
    @Inject lateinit var cultivationRepo: CultivationRepository
    @Inject lateinit var scheduler: AlarmScheduler
    @Inject lateinit var clock: LogicalClock

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(EXTRA_TYPE) ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = settingsRepo.settingsFlow.first()
                when (type) {
                    TYPE_CHECKIN -> {
                        if (settings.remindCheckIn) {
                            val today = clock.currentLogicalDate().toString()
                            if (cultivationRepo.getCheckInByDate(today) == null) {
                                notificationManager.showDailyCheckInReminder()
                            }
                        }
                    }
                    TYPE_PLAN -> {
                        if (settings.remindIfThen) {
                            val planId = intent.getLongExtra(EXTRA_PLAN_ID, -1L)
                            val plan = cultivationRepo.getIfThenPlanById(planId)
                            if (plan != null && plan.enabled) {
                                notificationManager.showIfThenPlanReminder(plan.id, plan.ifText, plan.thenText)
                            }
                        }
                    }
                    TYPE_HIGH_RISK -> {
                        if (settings.remindHighRisk) {
                            val label = intent.getStringExtra(EXTRA_LABEL) ?: "高关注时段"
                            notificationManager.showHighRiskWarning(label)
                        }
                    }
                    TYPE_HEALING -> {
                        if (settings.remindHealing) {
                            val healing = CrackAndHealingRules.syncHealing(
                                cultivationRepo.getLatestHealing(),
                                clock.nowMillis()
                            )
                            if (healing != null && healing.status == HealingStatus.ACTIVE) {
                                val hours = ((healing.remainingMs + 3599_999L) / 3600_000L).coerceAtLeast(1L)
                                notificationManager.showHealingProgress(hours)
                            }
                        }
                    }
                }
                scheduler.rescheduleAll()
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_ALARM = "com.xiuxin.app.ACTION_ALARM"
        const val EXTRA_TYPE = "alarm_type"
        const val EXTRA_PLAN_ID = "plan_id"
        const val EXTRA_LABEL = "alarm_label"

        const val TYPE_CHECKIN = "CHECKIN"
        const val TYPE_PLAN = "PLAN"
        const val TYPE_HIGH_RISK = "HIGH_RISK"
        const val TYPE_HEALING = "HEALING"
    }
}
