package com.xiuxin.app.feature.mindfulness

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.domain.model.XpEventType
import com.xiuxin.app.domain.rules.XpRules
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ActionOutcome
import com.xiuxin.app.domain.usecase.StateEvaluator
import com.xiuxin.app.feature.common.OutcomeDialog
import com.xiuxin.app.feature.sos.BreathingStepCard
import com.xiuxin.app.feature.sos.UrgeSurfingStepCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MindfulnessViewModel @Inject constructor(
    private val evaluator: StateEvaluator,
    private val clock: LogicalClock
) : ViewModel() {

    private val _outcome = MutableStateFlow<ActionOutcome?>(null)
    val outcome = _outcome.asStateFlow()

    fun completeBreathing() {
        viewModelScope.launch {
            _outcome.value = evaluator.recordXpAndEvaluate(
                XpEventType.BREATHING,
                XpRules.BREATHING_XP,
                "breath_${clock.nowMillis()}"
            ).copy(message = "完成一次 4-7-8 呼吸练习")
        }
    }

    fun completeSurfingOrScan() {
        viewModelScope.launch {
            _outcome.value = evaluator.recordXpAndEvaluate(
                XpEventType.URGE_SURFING,
                XpRules.URGE_SURFING_XP,
                "surf_${clock.nowMillis()}"
            ).copy(message = "完成冲浪式应对 / 身体扫描练习")
        }
    }

    fun dismissOutcome() {
        _outcome.value = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindfulnessScreen(
    onBack: () -> Unit,
    viewModel: MindfulnessViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val context = LocalContext.current
    val outcome by viewModel.outcome.collectAsStateWithLifecycle()
    var mode by remember { mutableIntStateOf(0) } // 0: 呼吸, 1: 冲浪/身体扫描

    OutcomeDialog(outcome = outcome, onDismiss = { viewModel.dismissOutcome() })

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("正念练习", color = colors.textPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = colors.textPrimary)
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    label = { Text("4-7-8 呼吸 (+5)") }
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    label = { Text("冲浪 / 身体扫描 (+15)") }
                )
            }

            if (mode == 0) {
                BreathingStepCard(context = context, onNext = { viewModel.completeBreathing() })
            } else {
                UrgeSurfingStepCard(onNext = { viewModel.completeSurfingOrScan() })
                XiuxinCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("身体扫描引导", color = colors.primary, fontWeight = FontWeight.Bold)
                        Text(
                            "闭上眼睛，将注意力从头顶缓慢移到面部、肩颈、胸腹、双手与双脚，不评判任何紧绷或烦躁，只如实感受呼吸时身体的微小起伏。",
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}
