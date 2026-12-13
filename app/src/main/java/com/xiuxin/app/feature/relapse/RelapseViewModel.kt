package com.xiuxin.app.feature.relapse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.domain.model.ChainAnalysis
import com.xiuxin.app.domain.model.FutureLetter
import com.xiuxin.app.domain.model.UserValueItem
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ActionOutcome
import com.xiuxin.app.domain.usecase.CompleteChainAnalysisUseCase
import com.xiuxin.app.domain.usecase.RelapseOutcome
import com.xiuxin.app.domain.usecase.ReportRelapseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RelapseViewModel @Inject constructor(
    repo: CultivationRepository,
    private val reportRelapse: ReportRelapseUseCase,
    private val completeChainAnalysis: CompleteChainAnalysisUseCase,
    private val clock: LogicalClock
) : ViewModel() {

    val letters: StateFlow<List<FutureLetter>> = repo.observeFutureLetters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val values: StateFlow<List<UserValueItem>> = repo.observeUserValues()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _relapseOutcome = MutableStateFlow<RelapseOutcome?>(null)
    val relapseOutcome: StateFlow<RelapseOutcome?> = _relapseOutcome.asStateFlow()

    private val _chainOutcome = MutableStateFlow<ActionOutcome?>(null)
    val chainOutcome: StateFlow<ActionOutcome?> = _chainOutcome.asStateFlow()

    fun nowMillis(): Long = clock.nowMillis()

    fun submitBriefRelapse(occurredAtMillis: Long, urge: Int, tags: List<String>) {
        viewModelScope.launch {
            _relapseOutcome.value = reportRelapse(occurredAtMillis, urge, tags)
        }
    }

    fun submitChainAnalysis(
        relapseId: Long,
        situation: String,
        thought: String,
        emotion: String,
        behavior: String,
        consequence: String,
        nextPlan: String,
        createIfThenPlan: Boolean
    ) {
        viewModelScope.launch {
            _chainOutcome.value = completeChainAnalysis(
                ChainAnalysis(
                    relapseId = relapseId,
                    situation = situation,
                    thought = thought,
                    emotion = emotion,
                    behavior = behavior,
                    consequence = consequence,
                    nextPlan = nextPlan
                ),
                alsoCreatePlan = createIfThenPlan
            )
        }
    }
}
