package com.xiuxin.app.guard

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.xiuxin.app.MainActivity
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.data.blocklist.BlocklistManager
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.BlockLog
import com.xiuxin.app.domain.repository.CultivationRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

object GuardStatusTracker {
    private val _serviceConnected = MutableStateFlow(false)
    val serviceConnected: StateFlow<Boolean> = _serviceConnected.asStateFlow()

    fun setConnected(connected: Boolean) {
        _serviceConnected.value = connected
    }

    fun isAccessibilityEnabledInSystem(context: Context): Boolean {
        val expectedComponent = "${context.packageName}/${XiuxinAccessibilityService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expectedComponent, ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}

@AndroidEntryPoint
class XiuxinAccessibilityService : AccessibilityService() {

    @Inject lateinit var blocklistManager: BlocklistManager
    @Inject lateinit var settingsRepo: SettingsRepository
    @Inject lateinit var cultivationRepo: CultivationRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val matcher = GuardMatcher(debounceWindowMs = 30_000L)
    private var lastScanMillis: Long = 0L
    @Volatile
    private var cachedViewIdOverrides: Map<String, String> = emptyMap()

    override fun onServiceConnected() {
        super.onServiceConnected()
        GuardStatusTracker.setConnected(true)
        scope.launch {
            blocklistManager.reload()
            cachedViewIdOverrides = settingsRepo.settingsFlow.first().browserViewIdOverrides
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui" || pkg.contains("launcher")) {
            return
        }

        val now = System.currentTimeMillis()
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && now - lastScanMillis < 500L) {
            return
        }
        lastScanMillis = now

        val root = rootInActiveWindow ?: return
        val adapter = BrowserAdapterRegistry.findAdapter(pkg)
        val cachedOverrides = cachedViewIdOverrides
        val url = adapter?.extractUrl(
            root = root,
            pkg = pkg,
            overrideViewId = cachedOverrides[pkg]
        )
        val texts = if (url == null) collectTexts(root, maxNodes = 80) else emptyList()

        scope.launch {
            val settings = settingsRepo.settingsFlow.first()
            cachedViewIdOverrides = settings.browserViewIdOverrides
            val ruleSnapshot = blocklistManager.snapshot.value.copy(
                keywordMinHits = settings.keywordMinHits
            )

            val match = matcher.evaluate(
                packageName = pkg,
                extractedUrl = url,
                pageTexts = texts,
                rules = ruleSnapshot,
                nowMillis = now
            )

            if (match != null) {
                cultivationRepo.insertBlockLog(
                    BlockLog(
                        timestamp = now,
                        matchType = match.matchType,
                        sourcePkg = match.sourcePkg
                    )
                )
                withContext(Dispatchers.Main) {
                    performGlobalAction(GLOBAL_ACTION_HOME)
                    val intent = Intent(this@XiuxinAccessibilityService, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(XiuxinNotificationManager.EXTRA_OPEN_SOS_FROM_GUARD, true)
                    }
                    startActivity(intent)
                }
            }
        }
    }

    private fun collectTexts(node: AccessibilityNodeInfo?, maxNodes: Int): List<String> {
        if (node == null) return emptyList()
        val result = mutableListOf<String>()
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(node)
        var visited = 0
        while (queue.isNotEmpty() && visited < maxNodes) {
            val cur = queue.removeFirst()
            visited++
            cur.text?.toString()?.trim()?.takeIf { it.length >= 2 }?.let { result.add(it) }
            cur.contentDescription?.toString()?.trim()?.takeIf { it.length >= 2 }?.let { result.add(it) }
            for (i in 0 until cur.childCount) {
                cur.getChild(i)?.let { queue.add(it) }
            }
        }
        return result
    }

    override fun onInterrupt() {
        GuardStatusTracker.setConnected(false)
    }

    override fun onDestroy() {
        GuardStatusTracker.setConnected(false)
        scope.cancel()
        super.onDestroy()
    }
}
