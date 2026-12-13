package com.xiuxin.app.orb

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.domain.model.CultivationLevel
import com.xiuxin.app.domain.model.Realm
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CultivationOrb(
    level: CultivationLevel,
    crackCount: Int,
    isHealing: Boolean,
    healingJustCompleted: Boolean = false,
    size: Dp = 240.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalXiuxinColors.current
    val params = remember(level, colors.mode) { OrbParameters.resolve(level, colors.mode) }

    val infiniteTransition = rememberInfiniteTransition(label = "orb_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_pulse"
    )

    // 修复动画（裂痕消散）
    val repairAnim = remember { Animatable(0f) }
    LaunchedEffect(healingJustCompleted) {
        if (healingJustCompleted) {
            repairAnim.snapTo(0f)
            repairAnim.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
        } else {
            repairAnim.snapTo(0f)
        }
    }

    // 帧率监测：低端机连续 60 帧超时则自动降级到纯画布
    var allowAgsl by remember { mutableStateOf(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) }
    var lastFrameTimeNanos by remember { mutableLongStateOf(0L) }
    var slowFrameCount by remember { mutableIntStateOf(0) }
    var sampledFrames by remember { mutableIntStateOf(0) }

    LaunchedEffect(phase) {
        if (allowAgsl) {
            val now = System.nanoTime()
            if (lastFrameTimeNanos != 0L) {
                val deltaMs = (now - lastFrameTimeNanos) / 1_000_000f
                if (deltaMs > 30f) slowFrameCount++
                sampledFrames++
                if (sampledFrames >= 60) {
                    if (slowFrameCount > 24) {
                        allowAgsl = false
                    }
                    sampledFrames = 0
                    slowFrameCount = 0
                }
            }
            lastFrameTimeNanos = now
        }
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = (this.size.minDimension / 2f) * 0.56f * pulse
            val timeSec = phase

            // 1. 飞升境界：消散成星河 / 墨河
            if (level.realm == Realm.ASCENSION) {
                drawAscensionRiver(center, baseRadius, params, timeSec, colors.mode)
            } else {
                // 外层光晕
                val auraRadius = baseRadius * params.auraRadiusFactor
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            params.coreColor.copy(alpha = params.auraAlpha),
                            params.secondaryColor.copy(alpha = params.auraAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = auraRadius
                    ),
                    radius = auraRadius,
                    center = center
                )

                // 核心球体：Android 13+ AGSL 着色器或纯画布降级
                val voidAlpha = if (level.realm == Realm.VOID_REFINING) 0.58f else 1f
                if (allowAgsl && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val shaderBrush = OrbShaderFactory.createBrush(
                        isInkTheme = colors.mode == ThemeMode.INK,
                        width = this.size.width,
                        height = this.size.height,
                        timeSec = timeSec,
                        coreColor = params.coreColor,
                        secColor = params.secondaryColor,
                        condensation = params.condensation,
                        voidAlpha = voidAlpha
                    )
                    drawRect(brush = shaderBrush)
                } else {
                    drawFallbackCore(center, baseRadius, params, voidAlpha)
                }

                // 境界专属形态细节
                drawRealmSpecificDetails(
                    realm = level.realm,
                    center = center,
                    radius = baseRadius,
                    params = params,
                    phase = phase,
                    themeMode = colors.mode
                )
            }

            // 周围灵气粒子
            drawParticles(center, baseRadius, params, phase)

            // 裂痕渲染（疗伤中展示裂痕，修复瞬间播放消散动画）
            val visibleCracks = if (isHealing || healingJustCompleted) {
                crackCount.coerceAtLeast(1)
            } else {
                0
            }
            if (visibleCracks > 0) {
                val paths = CrackGeometry.buildCrackPaths(
                    center = center,
                    radius = baseRadius,
                    crackCount = visibleCracks,
                    shrinkProgress = if (healingJustCompleted) repairAnim.value else 0f
                )
                val crackAlpha = if (healingJustCompleted) (1f - repairAnim.value) else 0.9f
                paths.forEach { path ->
                    drawPath(
                        path = path,
                        color = colors.crackColor.copy(alpha = crackAlpha),
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = crackAlpha * 0.5f),
                        style = Stroke(width = 1.2f, cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawFallbackCore(
    center: Offset,
    radius: Float,
    params: OrbVisualParams,
    voidAlpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                params.rimColor.copy(alpha = 0.95f * params.condensation * voidAlpha),
                params.coreColor.copy(alpha = 0.9f * params.condensation * voidAlpha),
                params.secondaryColor.copy(alpha = 0.72f * params.condensation * voidAlpha),
                Color.Transparent
            ),
            center = Offset(center.x - radius * 0.22f, center.y - radius * 0.22f),
            radius = radius * 1.15f
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawRealmSpecificDetails(
    realm: Realm,
    center: Offset,
    radius: Float,
    params: OrbVisualParams,
    phase: Float,
    themeMode: ThemeMode
) {
    when (realm) {
        Realm.QI_REFINING -> {
            // 雾状灵气涡旋
            for (i in 0..2) {
                val a = phase + i * 2.09f
                val offset = Offset(center.x + cos(a) * radius * 0.28f, center.y + sin(a) * radius * 0.28f)
                drawCircle(
                    color = params.rimColor.copy(alpha = 0.16f * params.condensation),
                    radius = radius * 0.45f,
                    center = offset
                )
            }
        }
        Realm.FOUNDATION -> {
            // 清晰边缘光球
            drawCircle(
                color = params.rimColor.copy(alpha = 0.75f),
                radius = radius,
                center = center,
                style = Stroke(width = 3f)
            )
        }
        Realm.GOLDEN_CORE -> {
            // 表面流动纹理 + 金边
            rotate(degrees = phase * 57.3f, pivot = center) {
                drawArc(
                    color = params.rimColor.copy(alpha = 0.8f),
                    startAngle = 15f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.82f, center.y - radius * 0.82f),
                    size = Size(radius * 1.64f, radius * 1.64f),
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = params.secondaryColor.copy(alpha = 0.65f),
                    startAngle = 195f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.66f, center.y - radius * 0.66f),
                    size = Size(radius * 1.32f, radius * 1.32f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                )
            }
        }
        Realm.NASCENT_SOUL -> {
            // 丹丸中盘坐小人影轮廓
            val headR = radius * 0.14f
            drawCircle(
                color = params.rimColor.copy(alpha = 0.9f),
                radius = headR,
                center = Offset(center.x, center.y - radius * 0.16f)
            )
            val bodyPath = Path().apply {
                moveTo(center.x, center.y - radius * 0.02f)
                lineTo(center.x - radius * 0.24f, center.y + radius * 0.28f)
                lineTo(center.x + radius * 0.24f, center.y + radius * 0.28f)
                close()
            }
            drawPath(bodyPath, color = params.rimColor.copy(alpha = 0.85f))
        }
        Realm.SOUL_FORMATION -> {
            // 外圈星环 / 墨环
            rotate(degrees = -22f + phase * 18f, pivot = center) {
                drawOval(
                    color = params.rimColor.copy(alpha = 0.75f),
                    topLeft = Offset(center.x - radius * 1.45f, center.y - radius * 0.42f),
                    size = Size(radius * 2.9f, radius * 0.84f),
                    style = Stroke(width = 3.2f)
                )
            }
        }
        Realm.VOID_REFINING -> {
            // 半透明虚化 / 飞白笔触弧线
            for (i in 0..3) {
                val r = radius * (0.85f + i * 0.09f)
                drawArc(
                    color = params.rimColor.copy(alpha = 0.35f - i * 0.06f),
                    startAngle = phase * 40f + i * 75f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2, r * 2),
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                )
            }
        }
        Realm.BODY_INTEGRATION -> {
            // 双色阴阳流转
            rotate(degrees = phase * 45f, pivot = center) {
                drawArc(
                    color = params.coreColor.copy(alpha = 0.85f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius * 0.92f, center.y - radius * 0.92f),
                    size = Size(radius * 1.84f, radius * 1.84f)
                )
                drawArc(
                    color = params.secondaryColor.copy(alpha = 0.85f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius * 0.92f, center.y - radius * 0.92f),
                    size = Size(radius * 1.84f, radius * 1.84f)
                )
            }
        }
        Realm.MAHAYANA -> {
            // 多层脉动光晕波纹
            for (i in 1..3) {
                val wave = ((phase / (2 * PI).toFloat() + i * 0.33f) % 1f)
                val ringR = radius * (1.0f + wave * 0.55f)
                drawCircle(
                    color = params.rimColor.copy(alpha = (1f - wave) * 0.5f),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = 2.5f)
                )
            }
        }
        Realm.TRIBULATION -> {
            // 外圈紫电 / 朱砂雷纹闪烁
            val boltColor = if (themeMode == ThemeMode.STARRY) Color(0xFFE0AAFF) else Color(0xFFC0392B)
            for (i in 0 until 6) {
                val angle = phase * 1.5f + i * (PI / 3).toFloat()
                val r1 = radius * 1.02f
                val r2 = radius * 1.24f
                val r3 = radius * 1.38f
                val p1 = Offset(center.x + cos(angle) * r1, center.y + sin(angle) * r1)
                val p2 = Offset(center.x + cos(angle + 0.14f) * r2, center.y + sin(angle + 0.14f) * r2)
                val p3 = Offset(center.x + cos(angle - 0.08f) * r3, center.y + sin(angle - 0.08f) * r3)
                val path = Path().apply {
                    moveTo(p1.x, p1.y)
                    lineTo(p2.x, p2.y)
                    lineTo(p3.x, p3.y)
                }
                drawPath(path, color = boltColor.copy(alpha = 0.85f), style = Stroke(width = 3f, cap = StrokeCap.Round))
            }
        }
        Realm.ASCENSION -> Unit
    }
}

private fun DrawScope.drawAscensionRiver(
    center: Offset,
    radius: Float,
    params: OrbVisualParams,
    phase: Float,
    themeMode: ThemeMode
) {
    // 消散为星河 / 墨河
    val bandColor = if (themeMode == ThemeMode.STARRY) params.coreColor else params.coreColor.copy(alpha = 0.7f)
    for (i in 0 until 60) {
        val t = (i / 60f) * 2f - 1f
        val x = center.x + t * radius * 1.65f
        val y = center.y + sin(t * 3.5f + phase) * radius * 0.42f + cos(i * 1.7f) * radius * 0.18f
        val r = 2.5f + (i % 4) * 1.8f
        val c = if (i % 3 == 0) params.secondaryColor else bandColor
        drawCircle(
            color = c.copy(alpha = 0.78f * (1f - kotlin.math.abs(t) * 0.45f)),
            radius = r,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawParticles(
    center: Offset,
    radius: Float,
    params: OrbVisualParams,
    phase: Float
) {
    for (i in 0 until params.particleCount) {
        val speed = if (i % 2 == 0) 1f else -0.7f
        val angle = phase * speed + i * 2.399f // 黄金角分布
        val dist = radius * (1.08f + ((i % 7) / 7f) * 0.48f)
        val x = center.x + cos(angle) * dist
        val y = center.y + sin(angle) * dist
        val pSize = if (i % 5 == 0) 3.8f else 2.2f
        drawCircle(
            color = params.rimColor.copy(alpha = 0.42f * params.brightness),
            radius = pSize,
            center = Offset(x, y)
        )
    }
}
