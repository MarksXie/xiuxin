package com.xiuxin.app.feature.sos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.domain.model.FutureLetter
import com.xiuxin.app.domain.model.ReplacementAction
import com.xiuxin.app.domain.model.SosSource
import com.xiuxin.app.domain.model.UserValueItem
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ActionOutcome
import com.xiuxin.app.domain.usecase.CompleteSosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SosSupportContent(
    val letters: List<FutureLetter> = emptyList(),
    val values: List<UserValueItem> = emptyList(),
    val replacements: List<ReplacementAction> = emptyList()
)

@HiltViewModel
class SosViewModel @Inject constructor(
    private val repo: CultivationRepository,
    private val completeSos: CompleteSosUseCase,
    private val clock: LogicalClock
) : ViewModel() {

    val supportContent: StateFlow<SosSupportContent> = combine(
        repo.observeFutureLetters(),
        repo.observeUserValues(),
        repo.observeReplacements()
    ) { letters, values, replacements ->
        SosSupportContent(letters, values, replacements)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SosSupportContent())

    private val _outcome = MutableStateFlow<ActionOutcome?>(null)
    val outcome: StateFlow<ActionOutcome?> = _outcome.asStateFlow()

    val startAtMillis: Long = clock.nowMillis()

    fun finishSession(source: SosSource, urgeBefore: Int?, urgeAfter: Int?) {
        viewModelScope.launch {
            _outcome.value = completeSos(
                source = source,
                startAt = startAtMillis,
                endAt = clock.nowMillis(),
                urgeBefore = urgeBefore,
                urgeAfter = urgeAfter
            )
        }
    }

    fun clearOutcome() {
        _outcome.value = null
    }
}
