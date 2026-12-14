package com.xiuxin.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.xiuxin.app.core.alarm.AlarmScheduler
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.core.time.SystemTimeTickSource
import com.xiuxin.app.data.blocklist.BlocklistManager
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.StateEvaluator
import com.xiuxin.app.overlay.AppVisibilityTracker
import com.xiuxin.app.overlay.FloatingOrbController
import com.xiuxin.app.worker.WorkScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class XiuxinApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var notificationManager: XiuxinNotificationManager
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var blocklistManager: BlocklistManager
    @Inject lateinit var evaluator: StateEvaluator
    @Inject lateinit var alarmScheduler: AlarmScheduler
    @Inject lateinit var workScheduler: WorkScheduler
    @Inject lateinit var clock: LogicalClock
    @Inject lateinit var systemTimeTickSource: SystemTimeTickSource

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        systemTimeTickSource.register(this)
        AppVisibilityTracker.onVisibilityChanged = { systemTimeTickSource.pulse() }
        registerActivityLifecycleCallbacks(AppVisibilityTracker)
        notificationManager.ensureChannels()
        workScheduler.ensurePeriodicWorks()
        appScope.launch {
            settingsRepository.ensureFirstInstallInitialized(clock.nowMillis())
            blocklistManager.reload()
            evaluator.syncTimeDrivenState()
            alarmScheduler.rescheduleAll()
            val settings = settingsRepository.settingsFlow.first()
            if (settings.floatingOrbEnabled) {
                FloatingOrbController.startIfPermitted(this@XiuxinApplication)
            }
        }
    }
}
