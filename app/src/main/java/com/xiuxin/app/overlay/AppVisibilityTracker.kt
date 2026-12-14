package com.xiuxin.app.overlay

import android.app.Activity
import android.app.Application
import android.os.Bundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AppVisibilityTracker : Application.ActivityLifecycleCallbacks {
    private val _isAppInForeground = MutableStateFlow(false)
    val isAppInForeground: StateFlow<Boolean> = _isAppInForeground.asStateFlow()

    @Volatile
    var onVisibilityChanged: (() -> Unit)? = null

    private var startedCount = 0

    override fun onActivityStarted(activity: Activity) {
        startedCount++
        if (startedCount > 0 && !_isAppInForeground.value) {
            _isAppInForeground.value = true
            onVisibilityChanged?.invoke()
        }
    }

    override fun onActivityStopped(activity: Activity) {
        startedCount = (startedCount - 1).coerceAtLeast(0)
        if (startedCount == 0 && _isAppInForeground.value) {
            _isAppInForeground.value = false
            onVisibilityChanged?.invoke()
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
