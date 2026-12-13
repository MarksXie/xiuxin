package com.xiuxin.app.feature.onboarding

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.icon.AppIconManager
import com.xiuxin.app.core.icon.DisguiseIcon
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.XpRules
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.StateEvaluator
import com.xiuxin.app.overlay.FloatingOrbController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private val VALUE_CARDS = listOf(
    "健康与精力", "亲密关系", "事业与专注", "内心自由",
    "自尊与坦荡", "家庭责任", "学习成长", "时间掌控",
    "创造力", "真实社交", "情绪平稳", "长期主义"
)

private val RECOMMENDED_REPLACEMENTS = listOf(
    ReplacementAction(content = "立刻起身倒水并到窗边远眺 3 分钟", category = ReplacementCategory.BODY, estimatedMinutes = 3),
    ReplacementAction(content = "离开卧室，去做 20 个俯卧撑或深蹲", category = ReplacementCategory.BODY, estimatedMinutes = 5),
    ReplacementAction(content = "把手机放到客厅充电，拿起纸质书", category = ReplacementCategory.ENVIRONMENT, estimatedMinutes = 15),
    ReplacementAction(content = "洗一把冷水脸并整理桌面", category = ReplacementCategory.ENVIRONMENT, estimatedMinutes = 5),
    ReplacementAction(content = "给信任的朋友或家人发一条日常问候", category = ReplacementCategory.SOCIAL, estimatedMinutes = 5),
    ReplacementAction(content = "写一段日记或练字一页", category = ReplacementCategory.CREATIVE, estimatedMinutes = 15)
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val repo: CultivationRepository,
    private val settingsRepo: SettingsRepository,
    private val evaluator: StateEvaluator,
    private val appIconManager: AppIconManager,
    private val clock: LogicalClock
) : ViewModel() {

    fun saveValues(items: List<UserValueItem>) {
        viewModelScope.launch { repo.replaceUserValues(items) }
    }

    fun saveProsCons(pc: ProsConsRecord) {
        viewModelScope.launch { repo.saveProsCons(pc) }
    }

    fun saveFirstLetter(title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            val id = repo.insertFutureLetter(
                FutureLetter(
                    createdAt = clock.nowMillis(),
                    title = title.trim(),
                    content = content.trim(),
                    stateScore = 8
                )
            )
            evaluator.recordXpAndEvaluate(XpEventType.FUTURE_LETTER, XpRules.FUTURE_LETTER_XP, "letter_$id")
        }
    }

    fun saveReplacements(list: List<ReplacementAction>) {
        viewModelScope.launch {
            list.forEach { action ->
                val id = repo.insertReplacement(action)
                evaluator.recordXpAndEvaluate(XpEventType.REPLACEMENT_ADD, XpRules.REPLACEMENT_ADD_XP, "replace_$id")
            }
        }
    }

    fun applyThemeAndIcon(theme: ThemeMode, icon: DisguiseIcon) {
        viewModelScope.launch {
            settingsRepo.setThemeMode(theme)
            settingsRepo.setDisguiseIcon(icon)
            appIconManager.applyDisguiseIcon(icon)
        }
    }

    fun finishOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            settingsRepo.setOnboardingCompleted(true)
            evaluator.syncTimeDrivenState()
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val context = LocalContext.current

    var step by remember { mutableIntStateOf(1) } // 1..7

    val selectedValues = remember { mutableStateListOf<String>() }
    val valueStatements = remember { mutableStateMapOf<String, String>() }

    var quitBenefits by remember { mutableStateOf("") }
    var quitCosts by remember { mutableStateOf("") }
    var keepBenefits by remember { mutableStateOf("") }
    var keepCosts by remember { mutableStateOf("") }

    var letterTitle by remember { mutableStateOf("致未来的自己") }
    var letterContent by remember { mutableStateOf("") }

    val selectedReplIndices = remember { mutableStateListOf(0, 1, 2) }

    var chosenTheme by remember { mutableStateOf(ThemeMode.STARRY) }
    var chosenIcon by remember { mutableStateOf(DisguiseIcon.DEFAULT) }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("初入仙门 ($step / 7)", color = colors.textPrimary) },
                actions = {
                    TextButton(onClick = { viewModel.finishOnboarding(onFinished) }) {
                        Text("跳过引导", color = colors.textSecondary)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (step) {
                1 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("欢迎来到「修心」", color = colors.accentGold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("这是一套结合认知行为疗法（CBT）、正念复发预防与修仙成长反馈的个人行为重塑工具。", color = colors.textPrimary)
                            Text("· 所有日记、记录与数据全部加密保存在你自己的手机本地。", color = colors.success, fontSize = 13.sp)
                            Text("· 经验只来自你主动去做的积极行动，一次失误不会抹去之前的积累。", color = colors.textSecondary, fontSize = 13.sp)
                            Button(onClick = { step = 2 }, modifier = Modifier.fillMaxWidth()) {
                                Text("开始设定（约 3 分钟）")
                            }
                        }
                    }
                }

                2 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("② 价值观澄清（选 3 项）", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("在冲动或迷茫时，你真正想守护什么？", color = colors.textSecondary, fontSize = 13.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                VALUE_CARDS.forEach { card ->
                                    val sel = card in selectedValues
                                    FilterChip(
                                        selected = sel,
                                        onClick = {
                                            if (sel) selectedValues.remove(card)
                                            else if (selectedValues.size < 3) selectedValues.add(card)
                                        },
                                        label = { Text(card) }
                                    )
                                }
                            }
                            selectedValues.forEach { v ->
                                OutlinedTextField(
                                    value = valueStatements[v].orEmpty(),
                                    onValueChange = { valueStatements[v] = it },
                                    label = { Text("戒除旧习惯与「$v」的关系") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Button(
                                onClick = {
                                    viewModel.saveValues(
                                        selectedValues.map {
                                            UserValueItem(valueName = it, statement = valueStatements[it].orEmpty().ifBlank { "为了更好地守护$it" })
                                        }
                                    )
                                    step = 3
                                },
                                enabled = selectedValues.size == 3,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (selectedValues.size < 3) "请选择 3 项（已选 ${selectedValues.size}/3）" else "保存并继续")
                            }
                        }
                    }
                }

                3 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("③ 利弊权衡四格表", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("动摇时回头看一看这张表，有助于清醒决策。", color = colors.textSecondary, fontSize = 13.sp)
                            OutlinedTextField(value = quitBenefits, onValueChange = { quitBenefits = it }, label = { Text("改变的好处") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = quitCosts, onValueChange = { quitCosts = it }, label = { Text("改变需要付出的努力") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = keepBenefits, onValueChange = { keepBenefits = it }, label = { Text("维持现状的短期满足") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = keepCosts, onValueChange = { keepCosts = it }, label = { Text("维持现状的长期代价") }, modifier = Modifier.fillMaxWidth())
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { step = 4 }) { Text("跳过") }
                                Button(onClick = {
                                    viewModel.saveProsCons(ProsConsRecord(quitBenefits, quitCosts, keepBenefits, keepCosts))
                                    step = 4
                                }) { Text("保存并继续") }
                            }
                        }
                    }
                }

                4 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("④ 写第一封给未来自己的信（可跳过）", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("当你下次触发紧急冷静流程时，系统会向你展示这封信。", color = colors.textSecondary, fontSize = 13.sp)
                            OutlinedTextField(value = letterTitle, onValueChange = { letterTitle = it }, label = { Text("标题") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = letterContent, onValueChange = { letterContent = it }, label = { Text("写给那时正在挣扎的自己几句话") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { step = 5 }) { Text("跳过") }
                                Button(
                                    onClick = {
                                        viewModel.saveFirstLetter(letterTitle, letterContent)
                                        step = 5
                                    },
                                    enabled = letterContent.isNotBlank()
                                ) { Text("封存 (+20) 并继续") }
                            }
                        }
                    }
                }

                5 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("⑤ 建立第一份替代行为清单（至少选 3 项）", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            RECOMMENDED_REPLACEMENTS.forEachIndexed { idx, item ->
                                val sel = idx in selectedReplIndices
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Checkbox(
                                        checked = sel,
                                        onCheckedChange = {
                                            if (sel) selectedReplIndices.remove(idx) else selectedReplIndices.add(idx)
                                        }
                                    )
                                    Column(Modifier.padding(top = 10.dp)) {
                                        Text(item.content, color = colors.textPrimary, fontSize = 14.sp)
                                        Text("${item.category.label} · 约 ${item.estimatedMinutes} 分钟", color = colors.textSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.saveReplacements(selectedReplIndices.map { RECOMMENDED_REPLACEMENTS[it] })
                                    step = 6
                                },
                                enabled = selectedReplIndices.size >= 3,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("加入清单并继续")
                            }
                        }
                    }
                }

                6 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("⑥ 权限与系统保活引导", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("为避免国产系统后台清理导致无障碍守护或定时提醒失效，建议依次配置以下几项：", color = colors.textSecondary, fontSize = 13.sp)

                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("1. 开启无障碍服务（修心专注守护）") }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                OutlinedButton(
                                    onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("2. 授予通知权限") }
                            }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                    data = Uri.parse("package:${context.packageName}")
                                                }
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("3. 允许精确闹钟提醒") }
                            }

                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("4. 忽略电池优化（保活）") }

                            OutlinedButton(
                                onClick = { FloatingOrbController.openOverlayPermissionSettings(context) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("5. 悬浮窗权限（可选，用于全局状态小球）") }

                            Text(
                                "各厂商补充提示：\n· 小米/红米：系统设置 -> 应用设置 -> 授权管理 -> 自启动 -> 开启修心，并在最近任务中下拉加锁。\n· 华为/荣耀：手机管家 -> 应用启动管理 -> 关闭自动管理，开启允许自启动与后台活动。\n· OPPO/一加/真我：应用管理 -> 耗电管理 -> 允许完全后台行为 + 自启动。\n· vivo/iQOO：i管家 -> 应用管理 -> 权限管理 -> 自启动 + 高耗电允许。",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )

                            Button(onClick = { step = 7 }, modifier = Modifier.fillMaxWidth()) {
                                Text("下一步：选择主题与伪装图标")
                            }
                        }
                    }
                }

                7 -> {
                    XiuxinCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("⑦ 选择主题与伪装图标", color = colors.primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("视觉主题：", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemeMode.entries.forEach { t ->
                                    FilterChip(
                                        selected = chosenTheme == t,
                                        onClick = { chosenTheme = t },
                                        label = { Text(t.label) }
                                    )
                                }
                            }
                            Text("桌面伪装名称与图标：", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DisguiseIcon.entries.forEach { icon ->
                                    FilterChip(
                                        selected = chosenIcon == icon,
                                        onClick = { chosenIcon = icon },
                                        label = { Text(icon.displayName) }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.applyThemeAndIcon(chosenTheme, chosenIcon)
                                    viewModel.finishOnboarding(onFinished)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("进入修心首页（炼气一层）")
                            }
                        }
                    }
                }
            }
        }
    }
}
