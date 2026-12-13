package com.xiuxin.app.feature.common

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.domain.usecase.ActionOutcome

@Composable
fun OutcomeDialog(
    outcome: ActionOutcome?,
    onDismiss: () -> Unit
) {
    if (outcome == null) return
    val colors = LocalXiuxinColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = when {
                    outcome.leveledUp -> "境界突破：${outcome.newLevel.fullName}"
                    outcome.healingCompleted -> "闭关修复圆满"
                    outcome.newlyUnlockedBadges.isNotEmpty() -> "解锁新徽章"
                    else -> "修行记录"
                },
                color = colors.accentGold,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (outcome.message.isNotBlank()) {
                    Text(outcome.message, color = colors.textPrimary)
                }
                if (outcome.xpGained > 0) {
                    Text("本次累计获得 +${outcome.xpGained} 经验", color = colors.primary)
                }
                if (outcome.leveledUp) {
                    Text(
                        "从 ${outcome.previousLevel.fullName} 进阶至 ${outcome.newLevel.fullName}，自控力与新习惯回路正在稳固。",
                        color = colors.textSecondary
                    )
                }
                if (outcome.healingCompleted) {
                    Text("道心裂痕已修复完毕，能量球重归圆融。", color = colors.success)
                }
                if (outcome.newlyUnlockedBadges.isNotEmpty()) {
                    Text("新获得徽章：", color = colors.accentGold, fontWeight = FontWeight.SemiBold)
                    outcome.newlyUnlockedBadges.forEach { badge ->
                        Text("· ${badge.title}（+${badge.xpReward} 经验）", color = colors.textPrimary)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("收下", color = colors.primary)
            }
        }
    )
}
