package com.xiuxin.app.overlay

import android.content.Context
import android.graphics.*
import android.view.View
import androidx.compose.ui.graphics.toArgb
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.domain.model.CultivationLevel
import com.xiuxin.app.domain.model.CultivationLevels
import com.xiuxin.app.domain.model.Realm
import com.xiuxin.app.orb.OrbParameters
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class FloatingOrbView(context: Context) : View(context) {

    private var level: CultivationLevel = CultivationLevels.ALL.first()
    private var themeMode: ThemeMode = ThemeMode.STARRY
    private var levelProgress: Float = 0f
    private var badgeText: String = "0d"
    private var crackCount: Int = 0
    private var isHealing: Boolean = false
    private var healingProgress: Float = 0f

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val ringProgressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val crackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val arcRect = RectF()
    private val crackPath = Path()

    fun updateState(
        level: CultivationLevel,
        themeMode: ThemeMode,
        levelProgress: Float,
        streakDays: Int,
        crackCount: Int,
        isHealing: Boolean,
        healingRemainingMs: Long?
    ) {
        this.level = level
        this.themeMode = themeMode
        this.levelProgress = levelProgress.coerceIn(0f, 1f)
        this.badgeText = FloatingOrbMath.formatCompactBadge(streakDays, healingRemainingMs)
        this.crackCount = crackCount
        this.isHealing = isHealing
        this.healingProgress = if (isHealing && healingRemainingMs != null) {
            (1f - healingRemainingMs / (72f * 3_600_000f)).coerceIn(0.03f, 1f)
        } else {
            0f
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cx = w / 2f
        val cy = h / 2f
        val minDim = min(w, h)
        val strokeWidth = (minDim * 0.075f).coerceAtLeast(3f)
        val ringRadius = minDim / 2f - strokeWidth
        val orbRadius = ringRadius - strokeWidth * 1.15f

        val params = OrbParameters.resolve(level, themeMode)
        val coreArgb = params.coreColor.toArgb()
        val secArgb = params.secondaryColor.toArgb()
        val rimArgb = params.rimColor.toArgb()

        // 1. 底部微暗衬底增强不同壁纸上的可见度
        corePaint.shader = null
        corePaint.color = if (themeMode == ThemeMode.STARRY) Color.argb(190, 8, 14, 28) else Color.argb(215, 244, 239, 230)
        canvas.drawCircle(cx, cy, orbRadius + strokeWidth * 0.4f, corePaint)

        // 2. 迷你能量球渐变核
        corePaint.shader = RadialGradient(
            cx - orbRadius * 0.25f,
            cy - orbRadius * 0.25f,
            orbRadius * 1.15f,
            intArrayOf(rimArgb, coreArgb, secArgb),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        corePaint.alpha = (225 * params.condensation.coerceIn(0.55f, 1f)).toInt()
        canvas.drawCircle(cx, cy, orbRadius, corePaint)
        corePaint.shader = null
        corePaint.alpha = 255

        // 3. 境界极简特征点缀
        accentPaint.strokeWidth = strokeWidth * 0.45f
        accentPaint.color = rimArgb
        accentPaint.alpha = 170
        when (level.realm) {
            Realm.GOLDEN_CORE, Realm.MAHAYANA -> {
                arcRect.set(cx - orbRadius * 0.72f, cy - orbRadius * 0.72f, cx + orbRadius * 0.72f, cy + orbRadius * 0.72f)
                canvas.drawArc(arcRect, -35f, 110f, false, accentPaint)
            }
            Realm.SOUL_FORMATION, Realm.TRIBULATION -> {
                arcRect.set(cx - orbRadius * 0.85f, cy - orbRadius * 0.35f, cx + orbRadius * 0.85f, cy + orbRadius * 0.35f)
                canvas.drawOval(arcRect, accentPaint)
            }
            else -> Unit
        }
        accentPaint.alpha = 255

        // 4. 疗伤裂纹
        if (isHealing) {
            val count = crackCount.coerceIn(1, 3)
            crackPaint.color = if (themeMode == ThemeMode.STARRY) Color.parseColor("#FFFF8A65") else Color.parseColor("#FFB23A2E")
            crackPaint.strokeWidth = (minDim * 0.04f).coerceAtLeast(2f)
            val angles = floatArrayOf(-0.6f, 1.55f, 3.65f)
            for (i in 0 until count) {
                val baseAngle = angles[i]
                crackPath.reset()
                crackPath.moveTo(cx + cos(baseAngle) * orbRadius * 0.2f, cy + sin(baseAngle) * orbRadius * 0.2f)
                for (s in 1..3) {
                    val frac = s / 3f
                    val r = orbRadius * (0.24f + 0.68f * frac)
                    val a = baseAngle + if (s % 2 == 0) 0.18f else -0.18f
                    crackPath.lineTo(cx + cos(a) * r, cy + sin(a) * r)
                }
                canvas.drawPath(crackPath, crackPaint)
            }
        }

        // 5. 外圈细进度环
        ringTrackPaint.strokeWidth = strokeWidth
        ringTrackPaint.color = if (themeMode == ThemeMode.STARRY) Color.argb(70, 255, 255, 255) else Color.argb(65, 38, 50, 56)
        arcRect.set(cx - ringRadius, cy - ringRadius, cx + ringRadius, cy + ringRadius)
        canvas.drawCircle(cx, cy, ringRadius, ringTrackPaint)

        ringProgressPaint.strokeWidth = strokeWidth
        ringProgressPaint.color = if (isHealing) {
            Color.parseColor("#FFF4A261")
        } else {
            rimArgb
        }
        val sweep = 360f * (if (isHealing) healingProgress else levelProgress).coerceIn(0.04f, 1f)
        canvas.drawArc(arcRect, -90f, sweep, false, ringProgressPaint)

        // 6. 中心极简中性数字（如 12d / 42h）
        textPaint.textSize = minDim * 0.27f
        textPaint.color = if (themeMode == ThemeMode.STARRY) Color.WHITE else Color.parseColor("#FF1A1F1C")
        textPaint.setShadowLayer(
            4f,
            0f,
            1f,
            if (themeMode == ThemeMode.STARRY) Color.argb(220, 0, 0, 0) else Color.argb(200, 255, 255, 255)
        )
        val fm = textPaint.fontMetrics
        val textY = cy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(badgeText, cx, textY, textPaint)
    }
}
