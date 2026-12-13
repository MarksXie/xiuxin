package com.xiuxin.app.feature.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.data.repo.SettingsRepository
import com.xiuxin.app.domain.model.ReportRecord
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ComputeReportStatsUseCase
import com.xiuxin.app.domain.usecase.ReportStatsBundle
import com.xiuxin.app.domain.usecase.StateEvaluator
import com.xiuxin.app.worker.WorkScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repo: CultivationRepository,
    private val settingsRepo: SettingsRepository,
    private val computeReportStats: ComputeReportStatsUseCase,
    private val evaluator: StateEvaluator,
    private val workScheduler: WorkScheduler,
    private val clock: LogicalClock
) : ViewModel() {

    private val _stats = MutableStateFlow<ReportStatsBundle?>(null)
    val stats: StateFlow<ReportStatsBundle?> = _stats.asStateFlow()

    val reports: StateFlow<List<ReportRecord>> = repo.observeReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val qwenEnabled: StateFlow<Boolean> = settingsRepo.settingsFlow
        .map { it.qwenEnabled }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun loadReportData() {
        viewModelScope.launch {
            settingsRepo.setReportViewed(true)
            evaluator.syncTimeDrivenState()
            val snap = settingsRepo.getSnapshot()
            _stats.value = computeReportStats(snap.firstInstallMillis)
        }
    }

    fun triggerGenerateReport(periodType: String) {
        workScheduler.triggerImmediateReport(periodType)
    }
}
