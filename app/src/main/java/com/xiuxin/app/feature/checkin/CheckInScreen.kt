package com.xiuxin.app.feature.checkin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.domain.model.CheckIn
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ActionOutcome
import com.xiuxin.app.domain.usecase.SubmitCheckInUseCase
import com.xiuxin.app.feature.common.OutcomeDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class CheckInViewModel @Inject constructor(
    repo: CultivationRepository,
    private val submitCheckIn: SubmitCheckInUseCase,
    private val clock: LogicalClock
) : ViewModel() {

    val checkIns: StateFlow<List<CheckIn>> = repo.observeCheckIns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logicalDateToday: String get() = clock.currentLogicalDate().toString()

    private val _outcome = MutableStateFlow<ActionOutcome?>(null)
    val outcome: StateFlow<ActionOutcome?> = _outcome.asStateFlow()

    fun submit(mood: Int, energy: Int, urge: Int, note: String) {
        viewModelScope.launch {
            _outcome.value = submitCheckIn(mood, energy, urge, note)
        }
    }

    fun dismissOutcome() {
        _outcome.value = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInScreen(
    onBack: () -> Unit,
    viewModel: CheckInViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val history by viewModel.checkIns.collectAsStateWithLifecycle()
    val outcome by viewModel.outcome.collectAsStateWithLifecycle()
    val today = viewModel.logicalDateToday
    val alreadyDone = history.any { it.logicalDate == today }

    var mood by remember { mutableFloatStateOf(3f) }
    var energy by remember { mutableFloatStateOf(3f) }
    var urge by remember { mutableFloatStateOf(2f) }
    var note by remember { mutableStateOf("") }

    OutcomeDialog(outcome = outcome, onDismiss = { viewModel.dismissOutcome() })

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("每日打卡（$today）", color = colors.textPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = colors.textPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                XiuxinCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (alreadyDone) "今日已完成记录（凌晨 4:00 切换新的一天）" else "记录今天的状态（+10 经验，每天一次）",
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )

                        ScoreSlider("心情", mood, { mood = it }, "低落", "平稳愉悦")
                        ScoreSlider("精力", energy, { energy = it }, "疲惫", "充沛")
                        ScoreSlider("冲动强度", urge, { urge = it }, "平静", "强烈")

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("一句话随笔（可选）") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )

                        Button(
                            onClick = {
                                viewModel.submit(
                                    mood.roundToInt(),
                                    energy.roundToInt(),
                                    urge.roundToInt(),
                                    note
                                )
                            },
                            enabled = !alreadyDone,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (alreadyDone) "今日已打卡" else "完成打卡")
                        }
                    }
                }
            }

            item {
                Text(
                    "历史记录",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            items(history, key = { it.logicalDate }) { item ->
                XiuxinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.logicalDate, color = colors.primary, fontWeight = FontWeight.Medium)
                        Text(
                            "心情 ${item.mood} · 精力 ${item.energy} · 冲动 ${item.urge}",
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                    if (item.note.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(item.note, color = colors.textPrimary, fontSize = 14.sp)
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun ScoreSlider(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
    lowLabel: String,
    highLabel: String
) {
    val colors = LocalXiuxinColors.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = colors.textPrimary, fontWeight = FontWeight.Medium)
            Text("${value.roundToInt()} / 5", color = colors.primary, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 1f..5f,
            steps = 3
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(lowLabel, color = colors.textSecondary, fontSize = 11.sp)
            Text(highLabel, color = colors.textSecondary, fontSize = 11.sp)
        }
    }
}
