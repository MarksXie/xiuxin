package com.xiuxin.app.feature.cbt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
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
import com.xiuxin.app.domain.model.*
import com.xiuxin.app.feature.common.OutcomeDialog
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CbtScaffold(
    title: String,
    onBack: () -> Unit,
    viewModel: CbtViewModel,
    content: @Composable (PaddingValues) -> Unit
) {
    val colors = LocalXiuxinColors.current
    val outcome by viewModel.outcome.collectAsStateWithLifecycle()
    OutcomeDialog(outcome = outcome, onDismiss = { viewModel.dismissOutcome() })
    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text(title, color = colors.textPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = colors.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
            )
        },
        content = content
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThoughtRecordScreen(
    onBack: () -> Unit,
    viewModel: CbtViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val records by viewModel.thoughtRecords.collectAsStateWithLifecycle()

    var situation by remember { mutableStateOf("") }
    var autoThought by remember { mutableStateOf("") }
    var emotion by remember { mutableStateOf("") }
    var before by remember { mutableFloatStateOf(70f) }
    val selectedDistortions = remember { mutableStateListOf<String>() }
    var altThought by remember { mutableStateOf("") }
    var after by remember { mutableFloatStateOf(35f) }

    CbtScaffold("① 想法记录", onBack, viewModel) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                XiuxinCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = situation, onValueChange = { situation = it }, label = { Text("触发情境") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = autoThought, onValueChange = { autoThought = it }, label = { Text("自动冒出的想法") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = emotion, onValueChange = { emotion = it }, label = { Text("主要情绪（如焦虑/空虚/烦躁）") }, modifier = Modifier.fillMaxWidth())
                        Text("情绪强度（前）：${before.roundToInt()} / 100", color = colors.textPrimary)
                        Slider(value = before, onValueChange = { before = it }, valueRange = 0f..100f)

                        Text("思维误区卡片（多选）：", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CognitiveDistortion.entries.forEach { d ->
                                val selected = d.label in selectedDistortions
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        if (selected) selectedDistortions.remove(d.label)
                                        else selectedDistortions.add(d.label)
                                    },
                                    label = { Text(d.label) }
                                )
                            }
                        }

                        OutlinedTextField(value = altThought, onValueChange = { altThought = it }, label = { Text("客观、理性的替代想法") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Text("重新打分的情绪强度：${after.roundToInt()} / 100", color = colors.textPrimary)
                        Slider(value = after, onValueChange = { after = it }, valueRange = 0f..100f)

                        Button(
                            onClick = {
                                viewModel.addThoughtRecord(
                                    situation, autoThought, emotion,
                                    before.roundToInt(), selectedDistortions.toList(),
                                    altThought, after.roundToInt()
                                )
                                situation = ""; autoThought = ""; emotion = ""; altThought = ""
                                selectedDistortions.clear()
                            },
                            enabled = situation.isNotBlank() && autoThought.isNotBlank() && altThought.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("保存想法记录 (+20 经验)")
                        }
                    }
                }
            }

            items(records, key = { it.id }) { item ->
                XiuxinCard {
                    Text(item.situation, color = colors.primary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("自动想法：${item.automaticThought}", color = colors.textSecondary, fontSize = 13.sp)
                    Text("替代想法：${item.alternativeThought}", color = colors.textPrimary, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${item.emotion}：${item.emotionIntensityBefore} -> ${item.emotionIntensityAfter} | ${item.distortions.joinToString("、")}",
                        color = colors.accentGold,
                        fontSize = 12.sp
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiskMapScreen(
    onBack: () -> Unit,
    viewModel: CbtViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val items by viewModel.riskSituations.collectAsStateWithLifecycle()

    var editingId by remember { mutableLongStateOf(0L) }
    var category by remember { mutableStateOf(RiskCategory.TIME) }
    var description by remember { mutableStateOf("") }
    var dangerLevel by remember { mutableFloatStateOf(3f) }

    CbtScaffold("② 高危情境地图", onBack, viewModel) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                XiuxinCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (editingId == 0L) "新增高危情境 (+30 经验)" else "更新高危情境 (+10 经验)", color = colors.primary, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RiskCategory.entries.forEach { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                            }
                        }
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("情境描述（如：深夜独自刷手机）") }, modifier = Modifier.fillMaxWidth())
                        Text("危险程度：${dangerLevel.roundToInt()} / 5", color = colors.textPrimary)
                        Slider(value = dangerLevel, onValueChange = { dangerLevel = it }, valueRange = 1f..5f, steps = 3)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (editingId != 0L) {
                                OutlinedButton(onClick = { editingId = 0L; description = "" }) {
                                    Text("取消编辑")
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.saveRiskSituation(editingId, category, description, dangerLevel.roundToInt())
                                    editingId = 0L; description = ""
                                },
                                enabled = description.isNotBlank(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (editingId == 0L) "添加" else "保存更新")
                            }
                        }
                    }
                }
            }

            itemsIndexed(items, key = { _, it -> it.id }) { idx, item ->
                XiuxinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("[${item.category.label}] 危险度 ${item.dangerLevel}/5", color = colors.warning, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(item.description, color = colors.textPrimary, fontSize = 15.sp)
                        }
                        Row {
                            IconButton(onClick = { viewModel.moveRiskSituation(idx, -1) }, enabled = idx > 0) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "上移", tint = colors.textSecondary)
                            }
                            IconButton(onClick = { viewModel.moveRiskSituation(idx, 1) }, enabled = idx < items.lastIndex) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "下移", tint = colors.textSecondary)
                            }
                            IconButton(onClick = {
                                editingId = item.id
                                category = item.category
                                description = item.description
                                dangerLevel = item.dangerLevel.toFloat()
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "编辑", tint = colors.primary)
                            }
                            IconButton(onClick = { viewModel.deleteRiskSituation(item.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "删除", tint = colors.danger)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IfThenPlanScreen(
    prefillIfText: String = "",
    onBack: () -> Unit,
    viewModel: CbtViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val plans by viewModel.ifThenPlans.collectAsStateWithLifecycle()
    val risks by viewModel.riskSituations.collectAsStateWithLifecycle()

    var selectedRiskId by remember { mutableStateOf<Long?>(null) }
    var ifText by remember(prefillIfText) { mutableStateOf(prefillIfText) }
    var thenText by remember { mutableStateOf("") }
    var hasReminder by remember { mutableStateOf(false) }
    var hour by remember { mutableIntStateOf(22) }
    var minute by remember { mutableIntStateOf(0) }
    val repeatDays = remember { mutableStateListOf<Int>() }

    CbtScaffold("③ “如果……就……”预案", onBack, viewModel) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                XiuxinCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("新建执行意图预案 (+15 经验)", color = colors.primary, fontWeight = FontWeight.Bold)
                        if (risks.isNotEmpty()) {
                            Text("关联高危情境（可选）：", color = colors.textSecondary, fontSize = 12.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = selectedRiskId == null, onClick = { selectedRiskId = null }, label = { Text("不关联") })
                                risks.forEach { r ->
                                    FilterChip(
                                        selected = selectedRiskId == r.id,
                                        onClick = {
                                            selectedRiskId = r.id
                                            if (ifText.isBlank()) ifText = r.description
                                        },
                                        label = { Text(r.description.take(12)) }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(value = ifText, onValueChange = { ifText = it }, label = { Text("如果……（触发条件）") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = thenText, onValueChange = { thenText = it }, label = { Text("就……（具体替代行动）") }, modifier = Modifier.fillMaxWidth())

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = hasReminder, onCheckedChange = { hasReminder = it })
                            Spacer(Modifier.width(8.dp))
                            Text("开启定时提醒（${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}）", color = colors.textPrimary)
                        }
                        if (hasReminder) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedButton(onClick = { hour = (hour + 1) % 24 }) { Text("小时 +1") }
                                OutlinedButton(onClick = { minute = (minute + 15) % 60 }) { Text("分钟 +15") }
                            }
                            val dayLabels = listOf(1 to "一", 2 to "二", 3 to "三", 4 to "四", 5 to "五", 6 to "六", 7 to "日")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                dayLabels.forEach { (d, name) ->
                                    val sel = d in repeatDays
                                    FilterChip(
                                        selected = sel,
                                        onClick = { if (sel) repeatDays.remove(d) else repeatDays.add(d) },
                                        label = { Text("周$name") }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.saveIfThenPlan(
                                    id = 0L,
                                    riskSituationId = selectedRiskId,
                                    ifText = ifText,
                                    thenText = thenText,
                                    reminderHour = if (hasReminder) hour else null,
                                    reminderMinute = if (hasReminder) minute else null,
                                    repeatDays = repeatDays.toList(),
                                    enabled = true
                                )
                                ifText = ""; thenText = ""; selectedRiskId = null; hasReminder = false; repeatDays.clear()
                            },
                            enabled = ifText.isNotBlank() && thenText.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("保存预案")
                        }
                    }
                }
            }

            items(plans, key = { it.id }) { plan ->
                XiuxinCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("如果 ${plan.ifText}", color = colors.primary, fontWeight = FontWeight.SemiBold)
                            Text("就 ${plan.thenText}", color = colors.textPrimary)
                            val rem = if (plan.reminderHour != null && plan.reminderMinute != null) {
                                "提醒 ${plan.reminderHour.toString().padStart(2, '0')}:${plan.reminderMinute.toString().padStart(2, '0')} · "
                            } else ""
                            Text("${rem}已执行 ${plan.executedCount} 次", color = colors.textSecondary, fontSize = 12.sp)
                        }
                        Switch(checked = plan.enabled, onCheckedChange = { viewModel.toggleIfThenPlan(plan) })
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.markIfThenExecuted(plan.id) }) {
                            Text("确认已执行 (+10)")
                        }
                        TextButton(onClick = { viewModel.deleteIfThenPlan(plan.id) }) {
                            Text("删除", color = colors.danger)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReplacementScreen(
    onBack: () -> Unit,
    viewModel: CbtViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val items by viewModel.replacements.collectAsStateWithLifecycle()
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ReplacementCategory.BODY) }
    var minutes by remember { mutableFloatStateOf(10f) }

    CbtScaffold("④ 替代行为清单", onBack, viewModel) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                XiuxinCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("添加替代行为 (+5 经验)", color = colors.primary, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("具体行动（如：快走 10 分钟 / 练字一页）") }, modifier = Modifier.fillMaxWidth())
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReplacementCategory.entries.forEach { c ->
                                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label) })
                            }
                        }
                        Text("预计耗时：${minutes.roundToInt()} 分钟", color = colors.textPrimary)
                        Slider(value = minutes, onValueChange = { minutes = it }, valueRange = 1f..60f)
                        Button(
                            onClick = {
                                viewModel.addReplacement(content, category, minutes.roundToInt())
                                content = ""
                            },
                            enabled = content.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("添加到清单")
                        }
                    }
                }
            }

            items(items, key = { it.id }) { item ->
                XiuxinCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.content, color = colors.textPrimary, fontWeight = FontWeight.Medium)
                            Text("${item.category.label} · 约 ${item.estimatedMinutes} 分钟", color = colors.textSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { viewModel.deleteReplacement(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = colors.danger)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun FutureLetterScreen(
    onBack: () -> Unit,
    viewModel: CbtViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val letters by viewModel.futureLetters.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var stateScore by remember { mutableFloatStateOf(8f) }

    CbtScaffold("⑤ 给未来自己的信", onBack, viewModel) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                XiuxinCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("写给未来陷入冲动或低谷时的自己 (+20 经验)", color = colors.primary, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("信件标题") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("正文内容") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                        Text("写信时我的清明/状态打分：${stateScore.roundToInt()} / 10", color = colors.textPrimary)
                        Slider(value = stateScore, onValueChange = { stateScore = it }, valueRange = 1f..10f, steps = 8)
                        Button(
                            onClick = {
                                viewModel.addFutureLetter(title, content, stateScore.roundToInt())
                                title = ""; content = ""
                            },
                            enabled = title.isNotBlank() && content.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("封存信件")
                        }
                    }
                }
            }

            items(letters, key = { it.id }) { letter ->
                XiuxinCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(letter.title, color = colors.accentGold, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.deleteFutureLetter(letter.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = colors.danger)
                        }
                    }
                    Text("写信时状态：${letter.stateScore}/10", color = colors.textSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(letter.content, color = colors.textPrimary)
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun ValuesProsConsScreen(
    onBack: () -> Unit,
    viewModel: CbtViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val existingValues by viewModel.userValues.collectAsStateWithLifecycle()
    val existingPc by viewModel.prosCons.collectAsStateWithLifecycle()

    var valueStatements by remember(existingValues) {
        mutableStateOf(existingValues.map { it.valueName to it.statement })
    }
    var quitBenefits by remember(existingPc) { mutableStateOf(existingPc.quitBenefits) }
    var quitCosts by remember(existingPc) { mutableStateOf(existingPc.quitCosts) }
    var keepBenefits by remember(existingPc) { mutableStateOf(existingPc.keepBenefits) }
    var keepCosts by remember(existingPc) { mutableStateOf(existingPc.keepCosts) }
    var savedTip by remember { mutableStateOf(false) }

    CbtScaffold("价值观与利弊权衡", onBack, viewModel) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            XiuxinCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("核心价值观", color = colors.accentGold, fontWeight = FontWeight.Bold)
                    if (valueStatements.isEmpty()) {
                        Text("尚未填写价值观，可从“我的 -> 重新进入引导”中快速选择。", color = colors.textSecondary)
                    } else {
                        valueStatements.forEachIndexed { idx, (name, stmt) ->
                            OutlinedTextField(
                                value = stmt,
                                onValueChange = { newText ->
                                    valueStatements = valueStatements.toMutableList().also {
                                        it[idx] = name to newText
                                    }
                                },
                                label = { Text("$name · 戒除它与这个价值的关系") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            XiuxinCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("利弊权衡四格表", color = colors.primary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = quitBenefits, onValueChange = { quitBenefits = it }, label = { Text("改变的好处") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = quitCosts, onValueChange = { quitCosts = it }, label = { Text("改变的难度/代价") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = keepBenefits, onValueChange = { keepBenefits = it }, label = { Text("维持现状的短期快感") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = keepCosts, onValueChange = { keepCosts = it }, label = { Text("维持现状的长期代价") }, modifier = Modifier.fillMaxWidth())
                }
            }

            if (savedTip) {
                Text("已保存更新", color = colors.success, fontWeight = FontWeight.Medium)
            }
            Button(
                onClick = {
                    viewModel.saveValuesAndProsCons(
                        valueStatements.map { UserValueItem(valueName = it.first, statement = it.second) },
                        ProsConsRecord(quitBenefits, quitCosts, keepBenefits, keepCosts)
                    )
                    savedTip = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存价值观与利弊表")
            }
        }
    }
}
