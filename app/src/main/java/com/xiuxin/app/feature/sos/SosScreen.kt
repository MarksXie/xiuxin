package com.xiuxin.app.feature.sos

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.domain.model.SosSource
import com.xiuxin.app.feature.common.OutcomeDialog
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private val FALLBACK_REPLACEMENTS = listOf(
    "立刻起身喝一杯温水，去窗边远眺 2 分钟",
    "离开当前座位或房间，到客厅做 15 个深蹲",
    "把手机放到另一个房间，洗一把冷水脸",
    "戴上耳机听一首节奏明快的纯音乐"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosScreen(
    source: SosSource,
    onClose: () -> Unit,
    onRelapseClick: () -> Unit,
    viewModel: SosViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val context = LocalContext.current
    val support by viewModel.supportContent.collectAsStateWithLifecycle()
    val outcome by viewModel.outcome.collectAsStateWithLifecycle()

    var step by remember { mutableIntStateOf(0) } // 0..5
    var urgeBefore by remember { mutableStateOf<Int?>(null) }
    var tempUrgeBefore by remember { mutableFloatStateOf(6f) }
    var tempUrgeAfter by remember { mutableFloatStateOf(3f) }
    var elapsedSec by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsedSec++
        }
    }

    OutcomeDialog(
        outcome = outcome,
        onDismiss = {
            viewModel.clearOutcome()
            onClose()
        }
    )

    val titleText = if (source == SosSource.ACCESSIBILITY_GUARD) "静心片刻" else "紧急冷静"

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(titleText, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            "步骤 ${step} / 5 · 已持续 ${elapsedSec / 60}分${(elapsedSec % 60).toString().padStart(2, '0')}秒",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "关闭", tint = colors.textSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (step) {
                0 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("⓪ 给此刻的冲动打个分", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("先如实觉察现在的强度（1～10 分），满 5 分钟且完成前后打分即可结算扛过冲动经验。", color = colors.textSecondary)
                            Text(
                                "${tempUrgeBefore.roundToInt()} / 10",
                                color = colors.accentGold,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Slider(value = tempUrgeBefore, onValueChange = { tempUrgeBefore = it }, valueRange = 1f..10f, steps = 8)
                            Button(
                                onClick = {
                                    urgeBefore = tempUrgeBefore.roundToInt()
                                    step = 1
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("确认打分，进入呼吸练习")
                            }
                        }
                    }
                }

                1 -> {
                    BreathingStepCard(context = context, onNext = { step = 2 })
                }

                2 -> {
                    val randomLetter = remember(support.letters) { support.letters.randomOrNull() }
                    val randomValue = remember(support.values) { support.values.randomOrNull() }
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("② 价值与自我提醒", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            if (randomLetter != null) {
                                Text("给未来自己的信 · ${randomLetter.title}", color = colors.accentGold, fontWeight = FontWeight.SemiBold)
                                Text(randomLetter.content, color = colors.textPrimary, lineHeight = 22.sp)
                            } else if (randomValue != null) {
                                Text("你重视的价值：${randomValue.valueName}", color = colors.accentGold, fontWeight = FontWeight.SemiBold)
                                Text(randomValue.statement, color = colors.textPrimary, lineHeight = 22.sp)
                            } else {
                                Text(
                                    "冲动只是大脑发出的一道短暂信号，它来得快、退得也快。你不必立刻照单全收，给自己 5 分钟，就足以找回选择权。",
                                    color = colors.textPrimary,
                                    lineHeight = 22.sp
                                )
                            }
                            Button(onClick = { step = 3 }, modifier = Modifier.fillMaxWidth()) {
                                Text("继续：冲浪式应对")
                            }
                        }
                    }
                }

                3 -> {
                    UrgeSurfingStepCard(onNext = { step = 4 })
                }

                4 -> {
                    var pickIndex by remember { mutableIntStateOf(0) }
                    val items = remember(support.replacements) {
                        if (support.replacements.isNotEmpty()) {
                            support.replacements.map { "${it.content}（${it.category.label} · 约 ${it.estimatedMinutes} 分钟）" }
                        } else {
                            FALLBACK_REPLACEMENTS
                        }
                    }
                    val currentText = items[pickIndex % items.size]
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("④ 替代行为抽卡", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("用一件具体的行动把注意力从屏幕上移开：", color = colors.textSecondary)
                            Surface(
                                color = colors.surfaceElevated,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentText,
                                    color = colors.accentGold,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { pickIndex++ },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("换一张")
                                }
                                Button(
                                    onClick = { step = 5 },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("去做这件事 -> 打分")
                                }
                            }
                        }
                    }
                }

                5 -> {
                    val fiveMinReached = elapsedSec >= 300
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("⑤ 再次评估冲动强度", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            if (!fiveMinReached) {
                                Text(
                                    "当前已用时 ${elapsedSec / 60}分${elapsedSec % 60}秒，距离满 5 分钟还差 ${300 - elapsedSec} 秒。建议再观察一小会再提交，或直接结束记录。",
                                    color = colors.warning,
                                    fontSize = 13.sp
                                )
                            } else {
                                Text("已超过 5 分钟窗口，看看浪潮退去了多少：", color = colors.success, fontSize = 13.sp)
                            }
                            Text(
                                "${tempUrgeAfter.roundToInt()} / 10",
                                color = colors.primary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Slider(value = tempUrgeAfter, onValueChange = { tempUrgeAfter = it }, valueRange = 1f..10f, steps = 8)
                            Button(
                                onClick = {
                                    viewModel.finishSession(
                                        source = source,
                                        urgeBefore = urgeBefore,
                                        urgeAfter = tempUrgeAfter.roundToInt()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("完成冷静并结算")
                            }
                        }
                    }
                }
            }

            // 底部统一：跳过 & 我没扛住入口
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step < 5) {
                    TextButton(onClick = { step++ }) {
                        Text("跳过这一步", color = colors.textSecondary)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                TextButton(onClick = onRelapseClick) {
                    Text("我没扛住，记录一下", color = colors.danger)
                }
            }
        }
    }
}

@Composable
fun BreathingStepCard(context: Context, onNext: () -> Unit) {
    val colors = LocalXiuxinColors.current
    var cycleSec by remember { mutableIntStateOf(0) } // 4+7+8 = 19s per cycle
    var totalSec by remember { mutableIntStateOf(0) }

    val phaseInCycle = cycleSec % 19
    val (phaseLabel, targetScale) = when {
        phaseInCycle < 4 -> "吸气 4 秒" to 1.0f
        phaseInCycle < 11 -> "屏息 7 秒" to 1.0f
        else -> "缓缓呼气 8 秒" to 0.45f
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 900),
        label = "breath_scale"
    )

    LaunchedEffect(Unit) {
        while (true) {
            if (cycleSec % 19 == 0 || cycleSec % 19 == 4 || cycleSec % 19 == 11) {
                vibrateLight(context)
            }
            delay(1000)
            cycleSec++
            totalSec++
        }
    }

    XiuxinCard {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("① 4-7-8 呼吸练习", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("跟随圆圈节奏呼吸（约 1 分钟，已做 ${totalSec} 秒）", color = colors.textSecondary, fontSize = 13.sp)

            Box(modifier = Modifier.size(180.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxR = size.minDimension / 2f * 0.85f
                    drawCircle(
                        color = colors.primary.copy(alpha = 0.2f),
                        radius = maxR
                    )
                    drawCircle(
                        color = colors.primary.copy(alpha = 0.7f),
                        radius = maxR * animatedScale
                    )
                }
                Text(phaseLabel, color = colors.background, fontWeight = FontWeight.Bold)
            }

            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text("下一步：价值提醒")
            }
        }
    }
}

@Composable
fun UrgeSurfingStepCard(onNext: () -> Unit) {
    val colors = LocalXiuxinColors.current
    var durationMin by remember { mutableIntStateOf(5) }
    var remainingSec by remember { mutableIntStateOf(durationMin * 60) }
    var running by remember { mutableStateOf(true) }

    LaunchedEffect(durationMin) {
        remainingSec = durationMin * 60
    }

    LaunchedEffect(running) {
        while (running && remainingSec > 0) {
            delay(1000)
            remainingSec--
        }
    }

    val waveAnim = rememberInfiniteTransition(label = "wave")
    val wavePhase by waveAnim.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "wave_phase"
    )

    XiuxinCard {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("③ 冲浪式应对冲动", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("把冲动当成一道海浪：观察它的升起、顶峰与自然退潮，不需要和它搏斗。", color = colors.textSecondary, fontSize = 13.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 5, 10).forEach { m ->
                    FilterChip(
                        selected = durationMin == m,
                        onClick = { durationMin = m },
                        label = { Text("${m} 分钟") }
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val path = Path()
                val midY = size.height * 0.55f
                val amp = size.height * 0.28f
                val steps = 80
                for (i in 0..steps) {
                    val x = (i / steps.toFloat()) * size.width
                    val norm = i / steps.toFloat()
                    val envelope = sin(norm * PI).toFloat()
                    val y = midY - sin(norm * 2.5 * PI + wavePhase).toFloat() * amp * envelope
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = colors.primary, style = Stroke(width = 5f, cap = StrokeCap.Round))
            }

            Text(
                text = "倒计时 ${remainingSec / 60}:${(remainingSec % 60).toString().padStart(2, '0')}",
                color = colors.accentGold,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text("继续：替代行为")
            }
        }
    }
}

private fun vibrateLight(context: Context) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
