package com.xiuxin.app.feature.relapse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.domain.model.TriggerTag
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RelapseScreen(
    onFinished: () -> Unit,
    viewModel: RelapseViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val letters by viewModel.letters.collectAsStateWithLifecycle()
    val values by viewModel.values.collectAsStateWithLifecycle()
    val relapseOutcome by viewModel.relapseOutcome.collectAsStateWithLifecycle()
    val chainOutcome by viewModel.chainOutcome.collectAsStateWithLifecycle()

    var step by remember { mutableIntStateOf(1) } // 1..4
    val selectedTags = remember { mutableStateListOf<String>() }
    var urgeScore by remember { mutableFloatStateOf(7f) }
    var hoursAgo by remember { mutableIntStateOf(0) }

    // Chain analysis fields
    var situation by remember { mutableStateOf("") }
    var thought by remember { mutableStateOf("") }
    var emotion by remember { mutableStateOf("") }
    var behavior by remember { mutableStateOf("") }
    var consequence by remember { mutableStateOf("") }
    var nextPlan by remember { mutableStateOf("") }
    var autoCreatePlan by remember { mutableStateOf(true) }

    LaunchedEffect(relapseOutcome) {
        if (relapseOutcome != null && step == 2) {
            step = 3
        }
    }

    LaunchedEffect(chainOutcome) {
        if (chainOutcome != null && step == 3) {
            step = 4
        }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("破戒复盘 ($step / 4)", color = colors.textPrimary) },
                navigationIcon = {
                    IconButton(onClick = onFinished) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = colors.textPrimary)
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
                1 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("自我关怀", color = colors.accentGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "“这一刻感到难受是正常的，说明你在乎。一次失误不会抹掉你已经走过的路。深呼吸，我们一起看看发生了什么。”",
                                color = colors.textPrimary,
                                fontSize = 16.sp,
                                lineHeight = 24.sp
                            )
                            Text(
                                "科学规律表明：自我接纳比严厉自责更能防止陷入“破戒效应”。",
                                color = colors.textSecondary,
                                fontSize = 13.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = { step = 2 }) {
                                    Text("跳过", color = colors.textSecondary)
                                }
                                Button(onClick = { step = 2 }) {
                                    Text("开始简版复盘")
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val occurredMillis = remember(hoursAgo) {
                        viewModel.nowMillis() - hoursAgo * 3600_000L
                    }
                    val formattedTime = remember(occurredMillis) {
                        DateTimeFormatter.ofPattern("MM-dd HH:mm")
                            .withZone(ZoneId.systemDefault())
                            .format(Instant.ofEpochMilli(occurredMillis))
                    }

                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("简版复盘（必填）", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("触发因素（可多选）：", color = colors.textPrimary, fontWeight = FontWeight.Medium)

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TriggerTag.entries.forEach { tag ->
                                    val selected = tag.label in selectedTags
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (selected) selectedTags.remove(tag.label)
                                            else selectedTags.add(tag.label)
                                        },
                                        label = { Text(tag.label) }
                                    )
                                }
                            }

                            Text("当时冲动强度：${urgeScore.roundToInt()} / 10", color = colors.textPrimary)
                            Slider(value = urgeScore, onValueChange = { urgeScore = it }, valueRange = 1f..10f, steps = 8)

                            Text("发生时间（支持补填，按凌晨 4:00 归日）：$formattedTime", color = colors.textSecondary, fontSize = 13.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(0 to "刚刚", 1 to "1小时前", 3 to "3小时前", 8 to "8小时前", 24 to "昨天").forEach { (h, label) ->
                                    FilterChip(
                                        selected = hoursAgo == h,
                                        onClick = { hoursAgo = h },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.submitBriefRelapse(
                                        occurredAtMillis = occurredMillis,
                                        urge = urgeScore.roundToInt(),
                                        tags = selectedTags.toList()
                                    )
                                },
                                enabled = selectedTags.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (selectedTags.isEmpty()) "请至少选一个触发因素" else "保存简版复盘")
                            }
                        }
                    }
                }

                3 -> {
                    val outcome = relapseOutcome
                    if (outcome != null) {
                        XiuxinCard {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("当前状态更新", color = colors.warning, fontWeight = FontWeight.Bold)
                                Text("· 连续天数已重置为 0，已进入 72 小时闭关疗伤", color = colors.textPrimary, fontSize = 13.sp)
                                if (outcome.ruleResult.demoted) {
                                    Text(
                                        "· 触发降级（${outcome.ruleResult.demoteReason}）：${outcome.ruleResult.previousLevel.fullName} -> ${outcome.ruleResult.newLevel.fullName}",
                                        color = colors.danger,
                                        fontSize = 13.sp
                                    )
                                } else {
                                    Text("· 首次/非疗伤期裂痕不降级，完成正向练习每次缩短 6 小时", color = colors.textSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("完整行为链分析（可选，+30 经验）", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            OutlinedTextField(value = situation, onValueChange = { situation = it }, label = { Text("1. 触发情境") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = thought, onValueChange = { thought = it }, label = { Text("2. 当时冒出的想法") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = emotion, onValueChange = { emotion = it }, label = { Text("3. 情绪与身体感受") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = behavior, onValueChange = { behavior = it }, label = { Text("4. 具体行为") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = consequence, onValueChange = { consequence = it }, label = { Text("5. 事后感受与后果") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = nextPlan, onValueChange = { nextPlan = it }, label = { Text("6. 下次我会……") }, modifier = Modifier.fillMaxWidth())

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = autoCreatePlan, onCheckedChange = { autoCreatePlan = it })
                                Text("同时生成一条“如果……就……”预案（+15 经验）", color = colors.textPrimary, fontSize = 13.sp)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = { step = 4 }) {
                                    Text("跳过行为链", color = colors.textSecondary)
                                }
                                Button(
                                    onClick = {
                                        val id = relapseOutcome?.relapseId ?: return@Button
                                        viewModel.submitChainAnalysis(
                                            relapseId = id,
                                            situation = situation,
                                            thought = thought,
                                            emotion = emotion,
                                            behavior = behavior,
                                            consequence = consequence,
                                            nextPlan = nextPlan,
                                            createIfThenPlan = autoCreatePlan
                                        )
                                    },
                                    enabled = situation.isNotBlank() && nextPlan.isNotBlank()
                                ) {
                                    Text("提交行为链 (+30)")
                                }
                            }
                        }
                    }
                }

                4 -> {
                    val letter = remember(letters) { letters.randomOrNull() }
                    val valueItem = remember(values) { values.randomOrNull() }
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("带着觉察重新出发", color = colors.accentGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            if (chainOutcome != null && chainOutcome!!.xpGained > 0) {
                                Text("本次复盘获得 +${chainOutcome!!.xpGained} 经验，已自动加速疗伤进度。", color = colors.success)
                            }
                            if (valueItem != null) {
                                Text("你珍视的价值：${valueItem.valueName}", color = colors.primary, fontWeight = FontWeight.SemiBold)
                                Text(valueItem.statement, color = colors.textPrimary)
                            }
                            if (letter != null) {
                                Text("曾写给自己的信：${letter.title}", color = colors.primary, fontWeight = FontWeight.SemiBold)
                                Text(letter.content, color = colors.textPrimary)
                            }
                            if (valueItem == null && letter == null) {
                                Text("每一次诚实复盘，都在削弱自动化的旧习惯回路。现在休息一下，照常继续接下来的生活。", color = colors.textPrimary)
                            }
                            Button(onClick = onFinished, modifier = Modifier.fillMaxWidth()) {
                                Text("回到首页")
                            }
                        }
                    }
                }
            }
        }
    }
}
