package com.xiuxin.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.CultivationLevels
import com.xiuxin.app.domain.model.CultivationState
import com.xiuxin.app.domain.model.HealingStatus
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.HomeDashboardStats
import com.xiuxin.app.domain.rules.HomeStatsRules
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.time.TimeTickSource
import com.xiuxin.app.domain.usecase.ObserveCultivationStateUseCase
import com.xiuxin.app.domain.usecase.StateEvaluator
import com.xiuxin.app.guard.GuardStatusTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val cultivation: CultivationState = CultivationState(
        totalXp = 0,
        level = CultivationLevels.ALL.first(),
        nextLevel = CultivationLevels.ALL[1],
        levelProgress = 0f,
        streakDays = 0,
        activeCracksCount = 0,
        healingSession = null,
        checkedInToday = false
    ),
    val dashboard: HomeDashboardStats = HomeDashboardStats(0, 0, 0, 1, 0, 1),
    val mottos: List<String> = DEFAULT_MOTTOS,
    val guardConnected: Boolean = false,
    val healingJustCompleted: Boolean = false
)

private val DEFAULT_MOTTOS = listOf(
    "欲望不是我的主人，我在夺回自己的人生。",
    "每一次稳住冲动，都在强化全新的自控回路。",
    "不必与念头争辩，像看海浪一样观察它自然退潮。",
    "真正的强大，是在独处时依然选择忠于自己的价值。"
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    observeCultivationState: ObserveCultivationStateUseCase,
    repo: CultivationRepository,
    settingsRepo: SettingsRepository,
    private val evaluator: StateEvaluator,
    private val clock: LogicalClock,
    private val timeTickSource: TimeTickSource
) : ViewModel() {

    private var prevHealingActive = false
    private val _healingJustCompleted = MutableStateFlow(false)

    private val rawDataFlow = combine(
        observeCultivationState(),
        repo.observeRelapses(),
        repo.observeCheckIns(),
        repo.observeSosSessions(),
        repo.observeUserValues()
    ) { cultivation, relapses, checkIns, sos, values ->
        HomeRawBundle(cultivation, relapses, checkIns, sos, values)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        rawDataFlow,
        settingsRepo.settingsFlow,
        GuardStatusTracker.serviceConnected,
        _healingJustCompleted,
        timeTickSource.ticks
    ) { bundle, settings, guardConnected, healedAnim, _ ->
        val nowActive = bundle.cultivation.healingSession?.status == HealingStatus.ACTIVE
        if (prevHealingActive && !nowActive && bundle.cultivation.activeCracksCount >= 0) {
            _healingJustCompleted.value = true
        }
        prevHealingActive = nowActive

        val installMillis = settings.firstInstallMillis.takeIf { it > 0L } ?: clock.nowMillis()
        val dashboard = HomeStatsRules.compute(
            clock = clock,
            firstInstallMillis = installMillis,
            relapses = bundle.relapses,
            checkIns = bundle.checkIns,
            sosSessions = bundle.sos
        )
        val userMottos = bundle.values.mapNotNull { v ->
            v.statement.takeIf { it.isNotBlank() }?.let { "${v.valueName}：$it" }
        }
        HomeUiState(
            cultivation = bundle.cultivation,
            dashboard = dashboard,
            mottos = DEFAULT_MOTTOS + userMottos,
            guardConnected = guardConnected,
            healingJustCompleted = healedAnim
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun refreshState() {
        timeTickSource.pulse()
        viewModelScope.launch {
            evaluator.syncTimeDrivenState()
        }
    }

    fun consumeHealingAnim() {
        _healingJustCompleted.value = false
    }

    private data class HomeRawBundle(
        val cultivation: CultivationState,
        val relapses: List<com.xiuxin.app.domain.model.Relapse>,
        val checkIns: List<com.xiuxin.app.domain.model.CheckIn>,
        val sos: List<com.xiuxin.app.domain.model.SosSession>,
        val values: List<com.xiuxin.app.domain.model.UserValueItem>
    )
}
