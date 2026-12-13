package com.xiuxin.app.core.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.xiuxin.app.MainActivity
import com.xiuxin.app.R
import com.xiuxin.app.core.alarm.PlanDoneActionReceiver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class XiuxinNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun ensureChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(
                CHANNEL_DAILY_REMINDER,
                "日常记录提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "每日状态记录定时提醒" },
            NotificationChannel(
                CHANNEL_PLAN_REMINDER,
                "计划执行提醒",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "预设应对计划定时提醒" },
            NotificationChannel(
                CHANNEL_HIGH_RISK,
                "时段关注提醒",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "历史高频波动时段前提示" },
            NotificationChannel(
                CHANNEL_PROGRESS,
                "状态与周期小结",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "状态修复进度、报告生成与节点更新" },
            NotificationChannel(
                CHANNEL_FLOATING_ORB,
                "状态浮球组件",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "全局悬浮状态球常驻运行通知"
                setShowBadge(false)
            }
        )
        channels.forEach { manager.createNotificationChannel(it) }
    }

    fun buildFloatingOrbForegroundNotification(): Notification {
        ensureChannels()
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_ROUTE, ROUTE_HOME)
        }
        val pending = PendingIntent.getActivity(
            context,
            ID_FLOATING_ORB,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_FLOATING_ORB)
            .setSmallIcon(R.drawable.ic_launcher_fg_default)
            .setContentTitle("状态浮球运行中")
            .setContentText("点击打开应用，随时可在设置中关闭")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setContentIntent(pending)
            .build()
    }

    fun showDailyCheckInReminder() {
        showSimpleNotification(
            id = ID_DAILY_CHECKIN,
            channelId = CHANNEL_DAILY_REMINDER,
            title = "今日状态记录",
            body = "花一分钟记录今天的感受与精力变化吧。",
            route = ROUTE_CHECKIN
        )
    }

    fun showIfThenPlanReminder(planId: Long, ifText: String, thenText: String) {
        if (!hasPostPermission()) return
        ensureChannels()

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_ROUTE, ROUTE_PLANS)
        }
        val openPending = PendingIntent.getActivity(
            context,
            (ID_PLAN_BASE + planId).toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneIntent = Intent(context, PlanDoneActionReceiver::class.java).apply {
            action = PlanDoneActionReceiver.ACTION_MARK_PLAN_DONE
            putExtra(PlanDoneActionReceiver.EXTRA_PLAN_ID, planId)
            putExtra(PlanDoneActionReceiver.EXTRA_NOTIFICATION_ID, (ID_PLAN_BASE + planId).toInt())
        }
        val donePending = PendingIntent.getBroadcast(
            context,
            (ID_PLAN_DONE_BASE + planId).toInt(),
            doneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PLAN_REMINDER)
            .setSmallIcon(R.drawable.ic_launcher_fg_default)
            .setContentTitle("计划提醒")
            .setContentText("如果$ifText，就$thenText")
            .setStyle(NotificationCompat.BigTextStyle().bigText("如果$ifText，就$thenText"))
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "已执行", donePending)
            .build()

        NotificationManagerCompat.from(context).notify((ID_PLAN_BASE + planId).toInt(), notification)
    }

    fun showHighRiskWarning(hourLabel: String) {
        showSimpleNotification(
            id = ID_HIGH_RISK,
            channelId = CHANNEL_HIGH_RISK,
            title = "时段关注提醒",
            body = "即将进入历史波动较多的时段（$hourLabel），可以提前安排一件轻松的小事。",
            route = ROUTE_HOME
        )
    }

    fun showHealingProgress(remainingHours: Long) {
        showSimpleNotification(
            id = ID_HEALING_PROGRESS,
            channelId = CHANNEL_PROGRESS,
            title = "状态修复进度",
            body = "当前还需约 ${remainingHours} 小时恢复平稳，完成一次正向练习可缩短 6 小时。",
            route = ROUTE_HOME
        )
    }

    fun showReportGenerated(periodLabel: String) {
        showSimpleNotification(
            id = ID_REPORT,
            channelId = CHANNEL_PROGRESS,
            title = "周期小结已生成",
            body = "最新的${periodLabel}复盘数据已整理完成，点击查看。",
            route = ROUTE_REPORT
        )
    }

    fun showMilestoneOrBreakthrough(title: String, body: String) {
        showSimpleNotification(
            id = ID_MILESTONE,
            channelId = CHANNEL_PROGRESS,
            title = title,
            body = body,
            route = ROUTE_HOME
        )
    }

    fun cancelNotification(id: Int) {
        NotificationManagerCompat.from(context).cancel(id)
    }

    private fun showSimpleNotification(
        id: Int,
        channelId: String,
        title: String,
        body: String,
        route: String
    ) {
        if (!hasPostPermission()) return
        ensureChannels()
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_ROUTE, route)
        }
        val pending = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_fg_default)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    private fun hasPostPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    companion object {
        const val CHANNEL_DAILY_REMINDER = "xiuxin_daily_reminder"
        const val CHANNEL_PLAN_REMINDER = "xiuxin_plan_reminder"
        const val CHANNEL_HIGH_RISK = "xiuxin_high_risk"
        const val CHANNEL_PROGRESS = "xiuxin_progress"
        const val CHANNEL_FLOATING_ORB = "xiuxin_floating_orb"

        const val EXTRA_NAV_ROUTE = "extra_nav_route"
        const val EXTRA_OPEN_SOS_FROM_GUARD = "extra_open_sos_from_guard"
        const val EXTRA_OPEN_SOS_DIRECT = "extra_open_sos_direct"

        const val ROUTE_HOME = "home"
        const val ROUTE_CHECKIN = "checkin"
        const val ROUTE_PLANS = "cbt_plans"
        const val ROUTE_REPORT = "report"

        private const val ID_DAILY_CHECKIN = 1001
        private const val ID_HIGH_RISK = 1002
        private const val ID_HEALING_PROGRESS = 1003
        private const val ID_REPORT = 1004
        private const val ID_MILESTONE = 1005
        private const val ID_FLOATING_ORB = 1006
        private const val ID_PLAN_BASE = 2000L
        private const val ID_PLAN_DONE_BASE = 3000L
    }
}
