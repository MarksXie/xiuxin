package com.xiuxin.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.core.theme.XiuxinTheme
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.navigation.XiuxinRootNav
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var settingsRepository: SettingsRepository

    private var pendingGuardSos by mutableStateOf(false)
    private var pendingDirectSos by mutableStateOf(false)
    private var pendingNavRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)

        setContent {
            val settings by settingsRepository.settingsFlow.collectAsStateWithLifecycle(
                initialValue = null
            )
            val loaded = settings
            if (loaded != null) {
                XiuxinTheme(themeMode = loaded.themeMode) {
                    XiuxinRootNav(
                        onboardingCompleted = loaded.onboardingCompleted,
                        pendingGuardSos = pendingGuardSos,
                        pendingDirectSos = pendingDirectSos,
                        pendingNavRoute = pendingNavRoute,
                        onConsumedLaunchAction = {
                            pendingGuardSos = false
                            pendingDirectSos = false
                            pendingNavRoute = null
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(XiuxinNotificationManager.EXTRA_OPEN_SOS_FROM_GUARD, false)) {
            pendingGuardSos = true
        }
        if (intent.getBooleanExtra(XiuxinNotificationManager.EXTRA_OPEN_SOS_DIRECT, false)) {
            pendingDirectSos = true
        }
        val route = intent.getStringExtra(XiuxinNotificationManager.EXTRA_NAV_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingNavRoute = route
        }
    }
}
