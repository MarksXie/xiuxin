package com.xiuxin.app.feature.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.core.alarm.AlarmScheduler
import com.xiuxin.app.core.icon.AppIconManager
import com.xiuxin.app.core.icon.DisguiseIcon
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.data.backup.BackupManager
import com.xiuxin.app.data.blocklist.BlocklistManager
import com.xiuxin.app.data.db.GuardRuleEntity
import com.xiuxin.app.data.db.XiuxinDao
import com.xiuxin.app.data.repo.AppSettings
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.BlockLog
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.overlay.FloatingOrbSize
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepo: SettingsRepository,
    private val dao: XiuxinDao,
    private val cultivationRepo: CultivationRepository,
    private val blocklistManager: BlocklistManager,
    private val backupManager: BackupManager,
    private val appIconManager: AppIconManager,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val guardRules: StateFlow<List<GuardRuleEntity>> = dao.observeGuardRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockLogs: StateFlow<List<BlockLog>> = cultivationRepo.observeBlockLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _domainCount = MutableStateFlow(0)
    val domainCount: StateFlow<Int> = _domainCount.asStateFlow()

    init {
        viewModelScope.launch {
            blocklistManager.reload()
            _domainCount.value = blocklistManager.getDomainCount()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { settingsRepo.setThemeMode(mode) }
    }

    fun setDisguiseIcon(icon: DisguiseIcon) {
        viewModelScope.launch {
            settingsRepo.setDisguiseIcon(icon)
            appIconManager.applyDisguiseIcon(icon)
            _statusMessage.value = "桌面图标与名称已切换为「${icon.displayName}」，部分桌面可能延迟几秒刷新。"
        }
    }

    fun updateReminder(
        checkIn: Boolean? = null,
        checkInHour: Int? = null,
        checkInMinute: Int? = null,
        ifThen: Boolean? = null,
        highRisk: Boolean? = null,
        healing: Boolean? = null,
        report: Boolean? = null,
        milestone: Boolean? = null
    ) {
        viewModelScope.launch {
            settingsRepo.setReminderSwitches(
                checkIn, checkInHour, checkInMinute, ifThen, highRisk, healing, report, milestone
            )
            alarmScheduler.rescheduleAll()
        }
    }

    fun saveQwenConfig(enabled: Boolean, model: String, cultivationTone: Boolean, apiKeyPlain: String?) {
        viewModelScope.launch {
            settingsRepo.setQwenConfig(enabled, model, cultivationTone, apiKeyPlain)
            _statusMessage.value = "千问配置已加密保存（API Key 绝不进入备份）"
        }
    }

    fun addGuardRule(type: String, value: String) {
        viewModelScope.launch {
            blocklistManager.addRule(type, value)
            _domainCount.value = blocklistManager.getDomainCount()
        }
    }

    fun deleteGuardRule(id: Long) {
        viewModelScope.launch {
            blocklistManager.deleteRule(id)
            _domainCount.value = blocklistManager.getDomainCount()
        }
    }

    fun setKeywordMinHits(hits: Int) {
        viewModelScope.launch { settingsRepo.setKeywordMinHits(hits) }
    }

    fun setBrowserOverride(pkg: String, viewId: String) {
        viewModelScope.launch {
            settingsRepo.setBrowserViewIdOverride(pkg, viewId)
            _statusMessage.value = "已更新浏览器地址栏 ID 配置"
        }
    }

    fun updateStevenBlackList() {
        viewModelScope.launch {
            _statusMessage.value = "正在从 GitHub 拉取最新 StevenBlack 名单……"
            val res = blocklistManager.updateFromGithub()
            _domainCount.value = blocklistManager.getDomainCount()
            _statusMessage.value = res.fold(
                onSuccess = { count -> "名单更新成功，本次解析 $count 条域名，当前共 ${_domainCount.value} 条。" },
                onFailure = { err -> "更新失败：${err.message}" }
            )
        }
    }

    fun markFalsePositive(log: BlockLog, whitelistValue: String) {
        viewModelScope.launch {
            cultivationRepo.markBlockLogFalsePositive(log.id)
            if (whitelistValue.isNotBlank()) {
                val ruleType = if (log.matchType.name == "DOMAIN") {
                    BlocklistManager.TYPE_DOMAIN_WHITE
                } else {
                    BlocklistManager.TYPE_KEYWORD_WHITE
                }
                blocklistManager.addRule(ruleType, whitelistValue)
            }
            _statusMessage.value = "已标记为误报"
        }
    }

    fun exportBackup(uri: Uri, password: String) {
        viewModelScope.launch {
            val res = backupManager.exportToUri(uri, password)
            _statusMessage.value = res.fold(
                onSuccess = { "加密备份导出成功（请牢记密码，遗忘后无法找回）" },
                onFailure = { "导出失败：${it.message}" }
            )
        }
    }

    fun importBackup(uri: Uri, password: String) {
        viewModelScope.launch {
            val res = backupManager.importFromUri(uri, password)
            _statusMessage.value = res.fold(
                onSuccess = { "备份恢复成功，所有记录与境界已还原" },
                onFailure = { "恢复失败（请确认密码是否正确）：${it.message}" }
            )
        }
    }

    fun configureAutoBackup(enabled: Boolean, passwordPlain: String?) {
        viewModelScope.launch {
            settingsRepo.setAutoBackupConfig(enabled, passwordPlain)
            _statusMessage.value = if (enabled) "每周自动加密备份已开启（保留最近 4 份）" else "已关闭自动备份"
        }
    }

    fun setFloatingOrbEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setFloatingOrbEnabled(enabled)
        }
    }

    fun setFloatingOrbSize(size: FloatingOrbSize) {
        viewModelScope.launch {
            settingsRepo.setFloatingOrbSize(size)
        }
    }

    fun setFloatingOrbIdleAlpha(alpha: Float) {
        viewModelScope.launch {
            settingsRepo.setFloatingOrbIdleAlpha(alpha)
        }
    }
}
