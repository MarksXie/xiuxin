package com.xiuxin.app.feature.settings

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.icon.DisguiseIcon
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.data.blocklist.BlocklistManager
import com.xiuxin.app.domain.model.BlockLog
import com.xiuxin.app.guard.BrowserAdapterRegistry
import com.xiuxin.app.guard.GuardStatusTracker
import com.xiuxin.app.overlay.FloatingOrbController
import com.xiuxin.app.overlay.FloatingOrbSize
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onOpenOnboarding: () -> Unit,
    onOpenValuesProsCons: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val rules by viewModel.guardRules.collectAsStateWithLifecycle()
    val blockLogs by viewModel.blockLogs.collectAsStateWithLifecycle()
    val statusMsg by viewModel.statusMessage.collectAsStateWithLifecycle()
    val domainCount by viewModel.domainCount.collectAsStateWithLifecycle()

    // Dialog states
    var showQwenDisclosure by remember { mutableStateOf(false) }
    var qwenKeyInput by remember { mutableStateOf("") }
    var qwenModelInput by remember(settings.qwenModel) { mutableStateOf(settings.qwenModel) }
    var qwenTone by remember(settings.qwenCultivationTone) { mutableStateOf(settings.qwenCultivationTone) }

    var showExportPwdDialog by remember { mutableStateOf(false) }
    var showImportPwdDialog by remember { mutableStateOf(false) }
    var showAutoBackupDialog by remember { mutableStateOf(false) }
    var backupPwdInput by remember { mutableStateOf("") }
    var pendingPassword by remember { mutableStateOf("") }

    var newRuleType by remember { mutableStateOf(BlocklistManager.TYPE_DOMAIN_BLACK) }
    var newRuleValue by remember { mutableStateOf("") }
    var fpLogTarget by remember { mutableStateOf<BlockLog?>(null) }
    var fpWhitelistInput by remember { mutableStateOf("") }
    var showOverlayPermDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null && pendingPassword.isNotBlank()) {
            viewModel.exportBackup(uri, pendingPassword)
            pendingPassword = ""
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && pendingPassword.isNotBlank()) {
            viewModel.importBackup(uri, pendingPassword)
            pendingPassword = ""
        }
    }

    if (statusMsg != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearStatusMessage() },
            containerColor = colors.surface,
            title = { Text("提示", color = colors.textPrimary) },
            text = { Text(statusMsg!!, color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearStatusMessage() }) {
                    Text("确定", color = colors.primary)
                }
            }
        )
    }

    if (showQwenDisclosure) {
        AlertDialog(
            onDismissRequest = { showQwenDisclosure = false },
            containerColor = colors.surface,
            title = { Text("开启千问辅助总结前的数据说明", color = colors.accentGold) },
            text = {
                Text(
                    "启用后，每周一及每月 1 号联网时仅会向阿里云百炼发送纯统计数字：破戒次数、触发标签计数、冲动打分均值、最高危时段、练习次数、打卡情绪均值、当前境界与连续天数。\n\n绝不上传任何日记、想法记录或未来信原文；您的 API Key 经 Android Keystore 加密保存，不进备份。",
                    color = colors.textPrimary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showQwenDisclosure = false
                    viewModel.saveQwenConfig(
                        enabled = true,
                        model = qwenModelInput,
                        cultivationTone = qwenTone,
                        apiKeyPlain = qwenKeyInput.takeIf { it.isNotBlank() }
                    )
                }) { Text("同意并开启", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showQwenDisclosure = false }) { Text("取消") }
            }
        )
    }

    if (showExportPwdDialog || showImportPwdDialog || showAutoBackupDialog) {
        val title = when {
            showExportPwdDialog -> "设置导出加密密码"
            showImportPwdDialog -> "输入备份解密密码"
            else -> "设置每周自动备份密码"
        }
        AlertDialog(
            onDismissRequest = {
                showExportPwdDialog = false; showImportPwdDialog = false; showAutoBackupDialog = false; backupPwdInput = ""
            },
            containerColor = colors.surface,
            title = { Text(title, color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("密码将用于 Argon2id/PBKDF2 + AES-256-GCM 加密。请务必牢记，一旦遗忘无法找回。", color = colors.warning, fontSize = 12.sp)
                    OutlinedTextField(
                        value = backupPwdInput,
                        onValueChange = { backupPwdInput = it },
                        label = { Text("备份密码") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pwd = backupPwdInput
                        backupPwdInput = ""
                        when {
                            showExportPwdDialog -> {
                                showExportPwdDialog = false
                                pendingPassword = pwd
                                exportLauncher.launch("xiuxin_backup_${System.currentTimeMillis()}.xxbk")
                            }
                            showImportPwdDialog -> {
                                showImportPwdDialog = false
                                pendingPassword = pwd
                                importLauncher.launch(arrayOf("*/*"))
                            }
                            showAutoBackupDialog -> {
                                showAutoBackupDialog = false
                                viewModel.configureAutoBackup(true, pwd)
                            }
                        }
                    },
                    enabled = backupPwdInput.length >= 4
                ) { Text("确定", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showExportPwdDialog = false; showImportPwdDialog = false; showAutoBackupDialog = false; backupPwdInput = ""
                }) { Text("取消") }
            }
        )
    }

    if (showOverlayPermDialog) {
        AlertDialog(
            onDismissRequest = { showOverlayPermDialog = false },
            containerColor = colors.surface,
            title = { Text("需要悬浮窗权限", color = colors.textPrimary) },
            text = {
                Text(
                    "全局悬浮状态球需要“显示在其他应用上层”权限才能在桌面与其他应用上方显示。授权后返回再打开开关即可。",
                    color = colors.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showOverlayPermDialog = false
                    FloatingOrbController.openOverlayPermissionSettings(context)
                }) { Text("前往授权", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayPermDialog = false }) { Text("取消") }
            }
        )
    }

    if (fpLogTarget != null) {
        AlertDialog(
            onDismissRequest = { fpLogTarget = null },
            containerColor = colors.surface,
            title = { Text("标记误报并加入白名单", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("来源包名：${fpLogTarget!!.sourcePkg}", color = colors.textSecondary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = fpWhitelistInput,
                        onValueChange = { fpWhitelistInput = it },
                        label = { Text("可选：添加白名单域名或关键词") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.markFalsePositive(fpLogTarget!!, fpWhitelistInput)
                    fpLogTarget = null; fpWhitelistInput = ""
                }) { Text("确认标记", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { fpLogTarget = null }) { Text("取消") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("我的 · 设置与守护", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)

        // 1. 外观与伪装
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("主题与隐私伪装", color = colors.primary, fontWeight = FontWeight.Bold)
                Text("视觉主题：", color = colors.textSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { t ->
                        FilterChip(
                            selected = settings.themeMode == t,
                            onClick = { viewModel.setTheme(t) },
                            label = { Text(t.label) }
                        )
                    }
                }
                Text("桌面伪装名称与图标：", color = colors.textSecondary, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DisguiseIcon.entries.forEach { icon ->
                        FilterChip(
                            selected = settings.disguiseIcon == icon,
                            onClick = { viewModel.setDisguiseIcon(icon) },
                            label = { Text(icon.displayName) }
                        )
                    }
                }
            }
        }

        // 1.5 全局悬浮状态球
        val hasOverlayPerm = FloatingOrbController.canDrawOverlays(context)
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("全局悬浮状态球", color = colors.primary, fontWeight = FontWeight.Bold)
                Text(
                    "在桌面和其他应用上方显示迷你境界能量球与极简数字（进入本应用内自动隐藏）。\n手势：单击展开状态浮卡 · 双击直达紧急冷静 · 拖拽吸附边缘。",
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
                ReminderSwitch("开启悬浮状态球", settings.floatingOrbEnabled) { wantEnable ->
                    if (wantEnable) {
                        if (FloatingOrbController.canDrawOverlays(context)) {
                            viewModel.setFloatingOrbEnabled(true)
                            FloatingOrbController.startIfPermitted(context)
                        } else {
                            showOverlayPermDialog = true
                        }
                    } else {
                        viewModel.setFloatingOrbEnabled(false)
                        FloatingOrbController.stop(context)
                    }
                }
                if (!hasOverlayPerm) {
                    OutlinedButton(
                        onClick = { FloatingOrbController.openOverlayPermissionSettings(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("去授予「显示在其他应用上层」权限")
                    }
                }
                Text("小球尺寸：", color = colors.textSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FloatingOrbSize.entries.forEach { sizeOption ->
                        FilterChip(
                            selected = settings.floatingOrbSize == sizeOption,
                            onClick = { viewModel.setFloatingOrbSize(sizeOption) },
                            label = { Text(sizeOption.label) }
                        )
                    }
                }
                Text(
                    "静止 3 秒后透明度：${(settings.floatingOrbIdleAlpha * 100).toInt()}%",
                    color = colors.textPrimary,
                    fontSize = 13.sp
                )
                Slider(
                    value = settings.floatingOrbIdleAlpha,
                    onValueChange = { viewModel.setFloatingOrbIdleAlpha(it) },
                    valueRange = 0.3f..0.9f
                )
            }
        }

        // 2. 环境控制与名单
        val sysGuard = GuardStatusTracker.isAccessibilityEnabledInSystem(context)
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("环境控制（无障碍守护）", color = colors.primary, fontWeight = FontWeight.Bold)
                Text(
                    "无障碍状态：${if (sysGuard) "已开启" else "未开启"} · 当前域名库：${domainCount} 条",
                    color = if (sysGuard) colors.success else colors.warning,
                    fontSize = 13.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                    }) { Text("无障碍设置") }
                    Button(onClick = { viewModel.updateStevenBlackList() }) {
                        Text("从 GitHub 更新名单")
                    }
                }

                Text("关键词防误伤最少命中次数：${settings.keywordMinHits}", color = colors.textPrimary, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..4).forEach { h ->
                        FilterChip(
                            selected = settings.keywordMinHits == h,
                            onClick = { viewModel.setKeywordMinHits(h) },
                            label = { Text("${h} 次") }
                        )
                    }
                }

                Text("自定义规则（App 包名 / 域名 / 关键词 / 白名单）：", color = colors.textSecondary, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        BlocklistManager.TYPE_DOMAIN_BLACK to "黑名单域名",
                        BlocklistManager.TYPE_DOMAIN_WHITE to "白名单域名",
                        BlocklistManager.TYPE_KEYWORD_BLACK to "黑名单关键词",
                        BlocklistManager.TYPE_KEYWORD_WHITE to "白名单关键词",
                        BlocklistManager.TYPE_APP_BLACK to "拦截App包名"
                    ).forEach { (type, label) ->
                        FilterChip(selected = newRuleType == type, onClick = { newRuleType = type }, label = { Text(label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newRuleValue,
                        onValueChange = { newRuleValue = it },
                        label = { Text("输入规则值") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = { viewModel.addGuardRule(newRuleType, newRuleValue); newRuleValue = "" },
                        enabled = newRuleValue.isNotBlank()
                    ) { Text("添加") }
                }

                rules.take(10).forEach { r ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("[${r.ruleType}] ${r.value}", color = colors.textPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.deleteGuardRule(r.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = colors.danger)
                        }
                    }
                }

                // 浏览器地址栏 ViewId 自定义
                Text("浏览器地址栏 ID 覆盖（改版兜底）：", color = colors.textSecondary, fontSize = 12.sp)
                BrowserAdapterRegistry.supportedBrowsersSummary.forEach { (pkg, name) ->
                    var idText by remember(settings.browserViewIdOverrides[pkg]) {
                        mutableStateOf(settings.browserViewIdOverrides[pkg].orEmpty())
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = idText,
                            onValueChange = { idText = it },
                            label = { Text("$name ($pkg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        TextButton(onClick = { viewModel.setBrowserOverride(pkg, idText) }) { Text("保存") }
                    }
                }

                // 近期拦截日志（不含网址）
                if (blockLogs.isNotEmpty()) {
                    Text("近期拦截日志（仅记命中类型与包名，点击可标误报）：", color = colors.textSecondary, fontSize = 12.sp)
                    val fmt = remember { DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(ZoneId.systemDefault()) }
                    blockLogs.take(5).forEach { log ->
                        TextButton(
                            onClick = { if (!log.markedFalsePositive) fpLogTarget = log },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "${fmt.format(Instant.ofEpochMilli(log.timestamp))} · ${log.matchType.name} · ${log.sourcePkg}" +
                                    if (log.markedFalsePositive) " [已标误报]" else " [标为误报]",
                                color = if (log.markedFalsePositive) colors.textSecondary else colors.warning,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // 3. 提醒开关
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("提醒设置（全中性文案）", color = colors.primary, fontWeight = FontWeight.Bold)
                ReminderSwitch("每日打卡（${settings.checkInHour.toString().padStart(2, '0')}:${settings.checkInMinute.toString().padStart(2, '0')}）", settings.remindCheckIn) {
                    viewModel.updateReminder(checkIn = it)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        viewModel.updateReminder(checkInHour = (settings.checkInHour + 1) % 24)
                    }) { Text("打卡小时 +1") }
                    OutlinedButton(onClick = {
                        viewModel.updateReminder(checkInMinute = (settings.checkInMinute + 15) % 60)
                    }) { Text("打卡分钟 +15") }
                }
                ReminderSwitch("“如果……就……”预案提醒", settings.remindIfThen) { viewModel.updateReminder(ifThen = it) }
                ReminderSwitch("高危时段提前 30 分钟预警", settings.remindHighRisk) { viewModel.updateReminder(highRisk = it) }
                ReminderSwitch("闭关疗伤每日进度", settings.remindHealing) { viewModel.updateReminder(healing = it) }
                ReminderSwitch("周期报告生成通知", settings.remindReport) { viewModel.updateReminder(report = it) }
                ReminderSwitch("里程碑与境界突破通知", settings.remindMilestone) { viewModel.updateReminder(milestone = it) }
            }
        }

        // 4. 千问辅助总结配置
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("千问周期总结（默认关闭）", color = colors.accentGold, fontWeight = FontWeight.Bold)
                ReminderSwitch("启用千问周报/月报", settings.qwenEnabled) { wantEnable ->
                    if (wantEnable) showQwenDisclosure = true
                    else viewModel.saveQwenConfig(false, qwenModelInput, qwenTone, null)
                }
                OutlinedTextField(
                    value = qwenKeyInput,
                    onValueChange = { qwenKeyInput = it },
                    label = { Text(if (settings.hasQwenApiKey) "百炼 API Key（已加密保存，留空不改）" else "输入阿里云百炼 API Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = qwenModelInput,
                    onValueChange = { qwenModelInput = it },
                    label = { Text("模型名称（默认 qwen-plus）") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                ReminderSwitch("使用温和修仙口吻", qwenTone) { qwenTone = it }
                Button(
                    onClick = {
                        viewModel.saveQwenConfig(
                            enabled = settings.qwenEnabled,
                            model = qwenModelInput,
                            cultivationTone = qwenTone,
                            apiKeyPlain = qwenKeyInput.takeIf { it.isNotBlank() }
                        )
                        qwenKeyInput = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("保存千问参数") }
            }
        }

        // 5. 加密备份与引导入口
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("加密备份与个人基石", color = colors.primary, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { showExportPwdDialog = true }, modifier = Modifier.weight(1f)) {
                        Text("导出加密备份")
                    }
                    OutlinedButton(onClick = { showImportPwdDialog = true }, modifier = Modifier.weight(1f)) {
                        Text("导入恢复")
                    }
                }
                ReminderSwitch("每周自动本地加密备份（保留近 4 份）", settings.autoBackupEnabled) { enable ->
                    if (enable) showAutoBackupDialog = true
                    else viewModel.configureAutoBackup(false, null)
                }
                HorizontalDivider(color = colors.border)
                OutlinedButton(onClick = onOpenValuesProsCons, modifier = Modifier.fillMaxWidth()) {
                    Text("编辑价值观与利弊权衡表")
                }
                OutlinedButton(onClick = onOpenOnboarding, modifier = Modifier.fillMaxWidth()) {
                    Text("重新进入新用户引导与保活教程")
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ReminderSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalXiuxinColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
