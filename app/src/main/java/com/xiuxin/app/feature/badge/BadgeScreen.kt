package com.xiuxin.app.feature.badge

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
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
import com.xiuxin.app.domain.model.BadgeCategory
import com.xiuxin.app.domain.model.BadgeId
import com.xiuxin.app.domain.model.BadgeUnlock
import com.xiuxin.app.domain.repository.CultivationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class BadgeViewModel @Inject constructor(
    repo: CultivationRepository
) : ViewModel() {
    val unlocks: StateFlow<List<BadgeUnlock>> = repo.observeBadgeUnlocks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgeScreen(
    onBack: () -> Unit,
    viewModel: BadgeViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val unlocks by viewModel.unlocks.collectAsStateWithLifecycle()
    val unlockedMap = remember(unlocks) { unlocks.associateBy { it.badgeId } }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = { Text("成就徽章墙 (${unlockedMap.size}/${BadgeId.entries.size})", color = colors.textPrimary) },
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
            BadgeCategory.entries.forEach { cat ->
                item {
                    Text(
                        text = cat.label,
                        color = colors.accentGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                val list = BadgeId.entries.filter { it.category == cat }
                items(list, key = { it.name }) { badge ->
                    val unlocked = unlockedMap[badge] != null
                    XiuxinCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (unlocked) colors.accentGold else colors.textSecondary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    badge.title,
                                    color = if (unlocked) colors.textPrimary else colors.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(badge.description, color = colors.textSecondary, fontSize = 12.sp)
                            }
                            Text(
                                text = if (unlocked) "已解锁" else "+${badge.xpReward} 经验",
                                color = if (unlocked) colors.success else colors.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
