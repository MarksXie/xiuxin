package com.xiuxin.app.core.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.domain.model.XpEventType
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.XpRules
import com.xiuxin.app.domain.usecase.StateEvaluator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PlanDoneActionReceiver : BroadcastReceiver() {

    @Inject lateinit var repo: CultivationRepository
    @Inject lateinit var evaluator: StateEvaluator
    @Inject lateinit var notificationManager: XiuxinNotificationManager

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MARK_PLAN_DONE) return
        val planId = intent.getLongExtra(EXTRA_PLAN_ID, -1L)
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        if (planId <= 0) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                repo.incrementIfThenExecuted(planId)
                evaluator.recordXpAndEvaluate(
                    type = XpEventType.IF_THEN_EXECUTE,
                    amount = XpRules.IF_THEN_EXECUTE_XP,
                    refId = "plan_exec_${planId}_${System.currentTimeMillis()}"
                )
                if (notifId > 0) {
                    notificationManager.cancelNotification(notifId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_PLAN_DONE = "com.xiuxin.app.ACTION_MARK_PLAN_DONE"
        const val EXTRA_PLAN_ID = "extra_plan_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
