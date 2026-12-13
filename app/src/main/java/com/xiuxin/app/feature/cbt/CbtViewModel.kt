package com.xiuxin.app.feature.cbt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.core.alarm.AlarmScheduler
import com.xiuxin.app.domain.model.*
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.XpRules
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ActionOutcome
import com.xiuxin.app.domain.usecase.StateEvaluator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CbtViewModel @Inject constructor(
    private val repo: CultivationRepository,
    private val evaluator: StateEvaluator,
    private val alarmScheduler: AlarmScheduler,
    private val clock: LogicalClock
) : ViewModel() {

    val thoughtRecords = repo.observeThoughtRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val riskSituations = repo.observeRiskSituations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ifThenPlans = repo.observeIfThenPlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val replacements = repo.observeReplacements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val futureLetters = repo.observeFutureLetters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userValues = repo.observeUserValues()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prosCons = repo.observeProsCons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProsConsRecord())

    private val _outcome = MutableStateFlow<ActionOutcome?>(null)
    val outcome = _outcome.asStateFlow()

    fun dismissOutcome() {
        _outcome.value = null
    }

    fun addThoughtRecord(
        situation: String,
        automaticThought: String,
        emotion: String,
        before: Int,
        distortions: List<String>,
        alternativeThought: String,
        after: Int
    ) {
        viewModelScope.launch {
            val id = repo.insertThoughtRecord(
                ThoughtRecord(
                    createdAt = clock.nowMillis(),
                    situation = situation.trim(),
                    automaticThought = automaticThought.trim(),
                    emotion = emotion.trim(),
                    emotionIntensityBefore = before.coerceIn(0, 100),
                    distortions = distortions,
                    alternativeThought = alternativeThought.trim(),
                    emotionIntensityAfter = after.coerceIn(0, 100)
                )
            )
            _outcome.value = evaluator.recordXpAndEvaluate(
                XpEventType.THOUGHT_RECORD,
                XpRules.THOUGHT_RECORD_XP,
                "thought_$id"
            ).copy(message = "已保存想法记录")
        }
    }

    fun saveRiskSituation(
        id: Long,
        category: RiskCategory,
        description: String,
        dangerLevel: Int
    ) {
        viewModelScope.launch {
            val currentList = riskSituations.value
            val sortOrder = if (id == 0L) currentList.size else {
                currentList.firstOrNull { it.id == id }?.sortOrder ?: currentList.size
            }
            val (savedId, isNew) = repo.insertOrUpdateRiskSituation(
                RiskSituation(
                    id = id,
                    category = category,
                    description = description.trim(),
                    dangerLevel = dangerLevel.coerceIn(1, 5),
                    sortOrder = sortOrder
                )
            )
            val type = if (isNew) XpEventType.RISK_MAP_CREATE else XpEventType.RISK_MAP_UPDATE
            val xp = XpRules.fixedXpFor(type)
            _outcome.value = evaluator.recordXpAndEvaluate(
                type,
                xp,
                "risk_${savedId}_${clock.nowMillis()}"
            ).copy(message = if (isNew) "已新增高危情境" else "已更新高危情境")
        }
    }

    fun moveRiskSituation(index: Int, delta: Int) {
        val list = riskSituations.value.toMutableList()
        val target = index + delta
        if (index !in list.indices || target !in list.indices) return
        val item = list.removeAt(index)
        list.add(target, item)
        viewModelScope.launch {
            repo.updateRiskSortOrders(list)
        }
    }

    fun deleteRiskSituation(id: Long) {
        viewModelScope.launch { repo.deleteRiskSituation(id) }
    }

    fun saveIfThenPlan(
        id: Long,
        riskSituationId: Long?,
        ifText: String,
        thenText: String,
        reminderHour: Int?,
        reminderMinute: Int?,
        repeatDays: List<Int>,
        enabled: Boolean
    ) {
        viewModelScope.launch {
            val existing = if (id > 0) repo.getIfThenPlanById(id) else null
            val (savedId, isNew) = repo.insertOrUpdateIfThenPlan(
                IfThenPlan(
                    id = id,
                    riskSituationId = riskSituationId,
                    ifText = ifText.trim(),
                    thenText = thenText.trim(),
                    reminderHour = reminderHour,
                    reminderMinute = reminderMinute,
                    repeatDaysOfWeek = repeatDays,
                    enabled = enabled,
                    executedCount = existing?.executedCount ?: 0
                )
            )
            alarmScheduler.rescheduleAll()
            if (isNew) {
                _outcome.value = evaluator.recordXpAndEvaluate(
                    XpEventType.IF_THEN_CREATE,
                    XpRules.IF_THEN_CREATE_XP,
                    "plan_$savedId"
                ).copy(message = "已创建“如果……就……”预案")
            }
        }
    }

    fun toggleIfThenPlan(plan: IfThenPlan) {
        viewModelScope.launch {
            repo.insertOrUpdateIfThenPlan(plan.copy(enabled = !plan.enabled))
            alarmScheduler.rescheduleAll()
        }
    }

    fun markIfThenExecuted(planId: Long) {
        viewModelScope.launch {
            repo.incrementIfThenExecuted(planId)
            _outcome.value = evaluator.recordXpAndEvaluate(
                XpEventType.IF_THEN_EXECUTE,
                XpRules.IF_THEN_EXECUTE_XP,
                "plan_exec_${planId}_${clock.nowMillis()}"
            ).copy(message = "已记录执行预案")
        }
    }

    fun deleteIfThenPlan(id: Long) {
        viewModelScope.launch {
            repo.deleteIfThenPlan(id)
            alarmScheduler.cancelPlanAlarms(id)
        }
    }

    fun addReplacement(content: String, category: ReplacementCategory, minutes: Int) {
        viewModelScope.launch {
            val id = repo.insertReplacement(
                ReplacementAction(
                    content = content.trim(),
                    category = category,
                    estimatedMinutes = minutes.coerceAtLeast(1)
                )
            )
            _outcome.value = evaluator.recordXpAndEvaluate(
                XpEventType.REPLACEMENT_ADD,
                XpRules.REPLACEMENT_ADD_XP,
                "replace_$id"
            ).copy(message = "已添加到替代行为清单")
        }
    }

    fun deleteReplacement(id: Long) {
        viewModelScope.launch { repo.deleteReplacement(id) }
    }

    fun addFutureLetter(title: String, content: String, stateScore: Int) {
        viewModelScope.launch {
            val id = repo.insertFutureLetter(
                FutureLetter(
                    createdAt = clock.nowMillis(),
                    title = title.trim(),
                    content = content.trim(),
                    stateScore = stateScore.coerceIn(1, 10)
                )
            )
            _outcome.value = evaluator.recordXpAndEvaluate(
                XpEventType.FUTURE_LETTER,
                XpRules.FUTURE_LETTER_XP,
                "letter_$id"
            ).copy(message = "已封存给未来自己的信")
        }
    }

    fun deleteFutureLetter(id: Long) {
        viewModelScope.launch { repo.deleteFutureLetter(id) }
    }

    fun saveValuesAndProsCons(values: List<UserValueItem>, pc: ProsConsRecord) {
        viewModelScope.launch {
            repo.replaceUserValues(values)
            repo.saveProsCons(pc)
        }
    }
}
