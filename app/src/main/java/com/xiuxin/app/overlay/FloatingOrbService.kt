package com.xiuxin.app.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.xiuxin.app.MainActivity
import com.xiuxin.app.core.notification.XiuxinNotificationManager
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.data.repo.AppSettings
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.CultivationLevels
import com.xiuxin.app.domain.model.CultivationState
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.time.TimeTickSource
import com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase
import com.xiuxin.app.domain.usecase.StateEvaluator
import com.xiuxin.app.guard.GuardStatusTracker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

object FloatingOrbController {
    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun startIfPermitted(context: Context) {
        if (!canDrawOverlays(context)) return
        val intent = Intent(context, FloatingOrbService::class.java)
        ContextCompat.startForegroundService(context, intent)
    }

    fun stop(context: Context) {
        context.stopService(Intent(context, FloatingOrbService::class.java))
    }
}

@AndroidEntryPoint
class FloatingOrbService : Service() {

    @Inject lateinit var observeCultivationState: ObserveCultivationStateUseCase
    @Inject lateinit var settingsRepo: SettingsRepository
    @Inject lateinit var notificationManager: XiuxinNotificationManager
    @Inject lateinit var timeTickSource: TimeTickSource
    @Inject lateinit var evaluator: StateEvaluator
    @Inject lateinit var clock: LogicalClock

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var orbView: FloatingOrbView
    private lateinit var orbLayoutParams: WindowManager.LayoutParams

    private var cardBackdrop: FrameLayout? = null

    private val handler = Handler(Looper.getMainLooper())
    private var currentIdleAlpha: Float = FloatingOrbMath.DEFAULT_IDLE_ALPHA
    private var currentSettings: AppSettings = AppSettings()
    private var currentCultivation: CultivationState = CultivationState(
        totalXp = 0,
        level = CultivationLevels.ALL.first(),
        nextLevel = CultivationLevels.ALL[1],
        levelProgress = 0f,
        streakDays = 0,
        activeCracksCount = 0,
        healingSession = null,
        checkedInToday = false
    )
    private var currentGuardConnected: Boolean = false
    private var edgeMarginPx: Int = 16
    private var currentOrbSizePx: Int = 140
    private var snapAnimator: ValueAnimator? = null

    private val dimRunnable = Runnable {
        if (::orbView.isInitialized && cardBackdrop == null) {
            orbView.animate().alpha(currentIdleAlpha).setDuration(300).start()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            scope.launch { settingsRepo.setFloatingOrbEnabled(false) }
            stopSelf()
            return
        }

        val notif = notificationManager.buildFloatingOrbForegroundNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NOTIF_ID,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID, notif)
        }

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        edgeMarginPx = dpToPx(8)
        initOrbWindow()
        observeStates()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            scope.launch { settingsRepo.setFloatingOrbEnabled(false) }
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initOrbWindow() {
        orbView = FloatingOrbView(this)
        val dm = resources.displayMetrics
        currentOrbSizePx = dpToPx(FloatingOrbSize.MEDIUM.dp)
        val initialX = dm.widthPixels - currentOrbSizePx - edgeMarginPx
        val initialY = (dm.heightPixels * 0.38f).roundToInt()

        orbLayoutParams = WindowManager.LayoutParams(
            currentOrbSizePx,
            currentOrbSizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
        }

        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var downRawX = 0f
        var downRawY = 0f
        var startParamX = 0
        var startParamY = 0
        var dragging = false
        var lastTapTime = 0L
        var singleTapRunnable: Runnable? = null

        orbView.setOnTouchListener { _, event ->
            val metrics = resources.displayMetrics
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    snapAnimator?.cancel()
                    cancelIdleDim()
                    orbView.alpha = 1f
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startParamX = orbLayoutParams.x
                    startParamY = orbLayoutParams.y
                    dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downRawX
                    val dy = event.rawY - downRawY
                    if (!dragging && (abs(dx) > touchSlop || abs(dy) > touchSlop)) {
                        dragging = true
                        singleTapRunnable?.let { handler.removeCallbacks(it) }
                        singleTapRunnable = null
                    }
                    if (dragging) {
                        orbLayoutParams.x = (startParamX + dx).roundToInt()
                            .coerceIn(0, (metrics.widthPixels - currentOrbSizePx).coerceAtLeast(0))
                        orbLayoutParams.y = (startParamY + dy).roundToInt()
                            .coerceIn(edgeMarginPx * 2, (metrics.heightPixels - currentOrbSizePx - edgeMarginPx * 2).coerceAtLeast(0))
                        runCatching { windowManager.updateViewLayout(orbView, orbLayoutParams) }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging) {
                        val (targetX, isLeft) = FloatingOrbMath.snapToEdgeX(
                            currentX = orbLayoutParams.x,
                            viewWidth = currentOrbSizePx,
                            screenWidth = metrics.widthPixels,
                            marginPx = edgeMarginPx
                        )
                        animateSnapX(orbLayoutParams.x, targetX)
                        val yRatio = (orbLayoutParams.y.toFloat() / metrics.heightPixels.coerceAtLeast(1)).coerceIn(0.05f, 0.85f)
                        scope.launch { settingsRepo.setFloatingOrbPosition(isLeft, yRatio) }
                        scheduleIdleDim()
                    } else if (event.actionMasked == MotionEvent.ACTION_UP) {
                        val now = System.currentTimeMillis()
                        if (now - lastTapTime <= DOUBLE_TAP_WINDOW_MS) {
                            singleTapRunnable?.let { handler.removeCallbacks(it) }
                            singleTapRunnable = null
                            lastTapTime = 0L
                            openSosDirectly()
                            scheduleIdleDim()
                        } else {
                            lastTapTime = now
                            val task = Runnable {
                                toggleExpandedCard()
                            }
                            singleTapRunnable = task
                            handler.postDelayed(task, DOUBLE_TAP_WINDOW_MS)
                        }
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(orbView, orbLayoutParams)
        scheduleIdleDim()
    }

    private fun observeStates() {
        var appliedInitialPos = false
        var lastObservedLogicalDate = clock.currentLogicalDate()
        scope.launch {
            combine(
                observeCultivationState(),
                settingsRepo.settingsFlow,
                AppVisibilityTracker.isAppInForeground,
                GuardStatusTracker.serviceConnected
            ) { cultivation, settings, inForeground, guardConnected ->
                CombinedOverlayState(cultivation, settings, inForeground, guardConnected)
            }.collect { state ->
                if (!state.settings.floatingOrbEnabled || !Settings.canDrawOverlays(this@FloatingOrbService)) {
                    stopSelf()
                    return@collect
                }
                val nowLogicalDate = clock.currentLogicalDate()
                if (nowLogicalDate != lastObservedLogicalDate) {
                    lastObservedLogicalDate = nowLogicalDate
                    launch(Dispatchers.IO) { evaluator.syncTimeDrivenState() }
                }
                currentCultivation = state.cultivation
                currentSettings = state.settings
                currentGuardConnected = state.guardConnected
                currentIdleAlpha = state.settings.floatingOrbIdleAlpha

                val dm = resources.displayMetrics
                val newSizePx = dpToPx(state.settings.floatingOrbSize.dp)
                val sizeChanged = newSizePx != currentOrbSizePx
                if (sizeChanged || !appliedInitialPos) {
                    currentOrbSizePx = newSizePx
                    orbLayoutParams.width = newSizePx
                    orbLayoutParams.height = newSizePx
                    orbLayoutParams.x = if (state.settings.floatingOrbLeftEdge) {
                        edgeMarginPx
                    } else {
                        (dm.widthPixels - newSizePx - edgeMarginPx).coerceAtLeast(edgeMarginPx)
                    }
                    orbLayoutParams.y = (dm.heightPixels * state.settings.floatingOrbYRatio).roundToInt()
                        .coerceIn(edgeMarginPx * 2, (dm.heightPixels - newSizePx - edgeMarginPx * 2).coerceAtLeast(edgeMarginPx * 2))
                    appliedInitialPos = true
                    runCatching { windowManager.updateViewLayout(orbView, orbLayoutParams) }
                }

                orbView.updateState(
                    level = state.cultivation.level,
                    themeMode = state.settings.themeMode,
                    levelProgress = state.cultivation.levelProgress,
                    streakDays = state.cultivation.streakDays,
                    crackCount = state.cultivation.activeCracksCount,
                    isHealing = state.cultivation.healingSession != null,
                    healingRemainingMs = state.cultivation.healingSession?.remainingMs
                )

                if (state.inForeground) {
                    dismissExpandedCard()
                    orbView.visibility = View.GONE
                } else {
                    if (orbView.visibility != View.VISIBLE) {
                        orbView.visibility = View.VISIBLE
                        orbView.alpha = 1f
                        timeTickSource.pulse()
                        scheduleIdleDim()
                    }
                }
            }
        }
    }

    private fun animateSnapX(fromX: Int, toX: Int) {
        snapAnimator?.cancel()
        snapAnimator = ValueAnimator.ofInt(fromX, toX).apply {
            duration = 220L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                orbLayoutParams.x = anim.animatedValue as Int
                runCatching { windowManager.updateViewLayout(orbView, orbLayoutParams) }
            }
            start()
        }
    }

    private fun toggleExpandedCard() {
        if (cardBackdrop != null) {
            dismissExpandedCard()
            scheduleIdleDim()
            return
        }
        timeTickSource.pulse()
        cancelIdleDim()
        orbView.alpha = 1f

        val isInk = currentSettings.themeMode == ThemeMode.INK
        val bgColor = if (isInk) Color.parseColor("#F7F2E8") else Color.parseColor("#EE101A2E")
        val borderColor = if (isInk) Color.parseColor("#B8860B") else Color.parseColor("#64DFDF")
        val titleColor = if (isInk) Color.parseColor("#1F2421") else Color.parseColor("#F0F4FA")
        val subColor = if (isInk) Color.parseColor("#5C635E") else Color.parseColor("#9DB0C8")
        val accentColor = if (isInk) Color.parseColor("#B8860B") else Color.parseColor("#E9C46A")
        val primaryColor = if (isInk) Color.parseColor("#263238") else Color.parseColor("#64DFDF")

        val dm = resources.displayMetrics
        val cardWidth = dpToPx(248)
        val estimatedHeight = dpToPx(268)
        val (cardX, cardY) = FloatingOrbMath.computeCardPosition(
            orbX = orbLayoutParams.x,
            orbY = orbLayoutParams.y,
            orbSizePx = currentOrbSizePx,
            cardWidth = cardWidth,
            cardHeight = estimatedHeight,
            screenWidth = dm.widthPixels,
            screenHeight = dm.heightPixels,
            marginPx = dpToPx(10)
        )

        val backdrop = FrameLayout(this).apply {
            setBackgroundColor(Color.argb(60, 0, 0, 0))
            setOnClickListener {
                dismissExpandedCard()
                scheduleIdleDim()
            }
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = dpToPx(14)
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply {
                setColor(bgColor)
                cornerRadius = dpToPx(16).toFloat()
                setStroke(dpToPx(1), borderColor)
            }
            setOnClickListener { /* 阻止穿透到遮罩 */ }
        }

        val nextXp = currentCultivation.nextLevel?.minXp
        val xpDesc = if (nextXp != null) "${currentCultivation.totalXp} / $nextXp" else "${currentCultivation.totalXp}"
        card.addView(makeText("${currentCultivation.level.fullName} · 已坚持 ${currentCultivation.streakDays} 天", 15f, accentColor, true))
        card.addView(makeText("修炼经验：$xpDesc", 13f, titleColor, false))
        card.addView(makeText("今日打卡：${if (currentCultivation.checkedInToday) "已完成" else "待打卡"}", 13f, subColor, false))

        val sysGuardOn = currentGuardConnected || GuardStatusTracker.isAccessibilityEnabledInSystem(this)
        card.addView(makeText("守护状态：${if (sysGuardOn) "运行中" else "未开启"}", 13f, subColor, false))

        val healing = currentCultivation.healingSession
        if (healing != null) {
            val hours = ((healing.remainingMs + 3_599_999L) / 3_600_000L).coerceAtLeast(1L)
            card.addView(makeText("闭关疗伤：剩余约 ${hours} 小时", 13f, Color.parseColor("#FFF4A261"), true))
        }

        card.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, dpToPx(8))
        })

        // 快捷按钮 2x2
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(makeActionBtn("紧急冷静", primaryColor, isInk) {
            dismissExpandedCard()
            openSosDirectly()
        }, LinearLayout.LayoutParams(0, dpToPx(38), 1f).apply { marginEnd = dpToPx(6) })

        row1.addView(makeActionBtn(if (currentCultivation.checkedInToday) "查看打卡" else "去打卡", accentColor, isInk) {
            dismissExpandedCard()
            openRoute(XiuxinNotificationManager.ROUTE_CHECKIN)
        }, LinearLayout.LayoutParams(0, dpToPx(38), 1f))
        card.addView(row1)

        val row2 = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dpToPx(6) }
        }
        row2.addView(makeActionBtn("进入首页", titleColor, isInk, outline = true) {
            dismissExpandedCard()
            openRoute(XiuxinNotificationManager.ROUTE_HOME)
        }, LinearLayout.LayoutParams(0, dpToPx(36), 1f).apply { marginEnd = dpToPx(6) })

        row2.addView(makeActionBtn("关闭悬浮球", Color.parseColor("#FFE76F51"), isInk, outline = true) {
            dismissExpandedCard()
            scope.launch {
                settingsRepo.setFloatingOrbEnabled(false)
                stopSelf()
            }
        }, LinearLayout.LayoutParams(0, dpToPx(36), 1f))
        card.addView(row2)

        val cardParams = FrameLayout.LayoutParams(cardWidth, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
            leftMargin = cardX
            topMargin = cardY
        }
        backdrop.addView(card, cardParams)

        val backdropParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        cardBackdrop = backdrop
        windowManager.addView(backdrop, backdropParams)
    }

    private fun makeText(text: String, sp: Float, color: Int, bold: Boolean): TextView {
        return TextView(this).apply {
            this.text = text
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dpToPx(2), 0, dpToPx(2))
        }
    }

    private fun makeActionBtn(
        label: String,
        accent: Int,
        isInk: Boolean,
        outline: Boolean = false,
        onClick: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(dpToPx(6), 0, dpToPx(6), 0)
            setTextColor(
                if (outline) accent else if (isInk) Color.WHITE else Color.parseColor("#070B14")
            )
            background = GradientDrawable().apply {
                cornerRadius = dpToPx(10).toFloat()
                if (outline) {
                    setColor(Color.TRANSPARENT)
                    setStroke(dpToPx(1), accent)
                } else {
                    setColor(accent)
                }
            }
            setOnClickListener { onClick() }
        }
    }

    private fun dismissExpandedCard() {
        val view = cardBackdrop ?: return
        cardBackdrop = null
        runCatching { windowManager.removeViewImmediate(view) }
    }

    private fun openSosDirectly() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(XiuxinNotificationManager.EXTRA_OPEN_SOS_DIRECT, true)
        }
        startActivity(intent)
    }

    private fun openRoute(route: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(XiuxinNotificationManager.EXTRA_NAV_ROUTE, route)
        }
        startActivity(intent)
    }

    private fun scheduleIdleDim() {
        handler.removeCallbacks(dimRunnable)
        handler.postDelayed(dimRunnable, 3000L)
    }

    private fun cancelIdleDim() {
        handler.removeCallbacks(dimRunnable)
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).roundToInt()
    }

    override fun onDestroy() {
        cancelIdleDim()
        snapAnimator?.cancel()
        dismissExpandedCard()
        if (::orbView.isInitialized && ::windowManager.isInitialized) {
            runCatching { windowManager.removeViewImmediate(orbView) }
        }
        scope.cancel()
        super.onDestroy()
    }

    private data class CombinedOverlayState(
        val cultivation: CultivationState,
        val settings: AppSettings,
        val inForeground: Boolean,
        val guardConnected: Boolean
    )

    companion object {
        private const val NOTIF_ID = 4001
        private const val DOUBLE_TAP_WINDOW_MS = 230L
    }
}
