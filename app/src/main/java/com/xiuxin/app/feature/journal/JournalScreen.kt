package com.xiuxin.app.feature.journal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
import com.xiuxin.app.domain.model.JournalEntry
import com.xiuxin.app.domain.model.XpEventType
import com.xiuxin.app.domain.repository.CultivationRepository
import com.xiuxin.app.domain.rules.XpRules
import com.xiuxin.app.domain.time.LogicalClock
import com.xiuxin.app.domain.usecase.ActionOutcome
import com.xiuxin.app.domain.usecase.StateEvaluator
import com.xiuxin.app.feature.common.OutcomeDialog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val repo: CultivationRepository,
    private val evaluator: StateEvaluator,
    private val clock: LogicalClock
) : ViewModel() {

    val entries: StateFlow<List<JournalEntry>> = repo.observeJournalEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _outcome = MutableStateFlow<ActionOutcome?>(null)
    val outcome = _outcome.asStateFlow()

    fun addEntry(title: String, content: String) {
        viewModelScope.launch {
            val now = clock.nowMillis()
            val id = repo.insertJournalEntry(
                JournalEntry(
                    createdAt = now,
                    logicalDate = clock.toLogicalDate(now).toString(),
                    title = title.trim().ifBlank { "修行随笔" },
                    content = content.trim()
                )
            )
            _outcome.value = evaluator.recordXpAndEvaluate(
                XpEventType.JOURNAL,
                XpRules.JOURNAL_XP,
                "journal_$id"
            ).copy(message = "日记已加密保存")
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch { repo.deleteJournalEntry(id) }
    }

    fun dismissOutcome() {
        _outcome.value = null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    onBack: () -> Unit,
    viewModel: JournalViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val outcome by viewModel.outcome.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    OutcomeDialog(outcome = outcome, onDismiss = { viewModel.dismissOutcome() })

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("修行日记", color = colors.textPrimary) },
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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("写日记 (+10 经验，仅存于本机加密数据库)", color = colors.textSecondary, fontSize = 12.sp)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("标题（可选）") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("今日觉察与心得") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                        Button(
                            onClick = {
                                viewModel.addEntry(title, content)
                                title = ""; content = ""
                            },
                            enabled = content.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("保存日记")
                        }
                    }
                }
            }

            items(entries, key = { it.id }) { entry ->
                XiuxinCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, color = colors.primary, fontWeight = FontWeight.Bold)
                            Text(entry.logicalDate, color = colors.textSecondary, fontSize = 11.sp)
                        }
                        IconButton(onClick = { viewModel.deleteEntry(entry.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除", tint = colors.danger)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(entry.content, color = colors.textPrimary)
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
