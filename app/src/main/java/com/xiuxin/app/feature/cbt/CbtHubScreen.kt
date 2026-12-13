package com.xiuxin.app.feature.cbt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.theme.LocalXiuxinColors

@Composable
fun CbtHubScreen(
    onOpenThoughtRecord: () -> Unit,
    onOpenRiskMap: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenReplacements: () -> Unit,
    onOpenLetters: () -> Unit,
    onOpenMindfulness: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenValuesProsCons: () -> Unit
) {
    val colors = LocalXiuxinColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("修法 · 科学练习与日常工具", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("每一项主动行动都会强化新的行为回路，并在闭关疗伤期间缩短 6 小时修复时间。", color = colors.textSecondary, fontSize = 13.sp)

        HubItem(Icons.Default.Psychology, "① 想法记录（+20 经验）", "识别自动思维与思维误区，建立理性替代想法", onOpenThoughtRecord)
        HubItem(Icons.Default.Map, "② 高危情境地图（+30 / +10 经验）", "梳理时间、地点、情绪、状态与场景风险并排序", onOpenRiskMap)
        HubItem(Icons.Default.Rule, "③ “如果……就……”预案（+15 / +10 经验）", "绑定高危情境与可执行动作，支持定时提醒与打卡", onOpenPlans)
        HubItem(Icons.Default.ListAlt, "④ 替代行为清单（+5 经验）", "按身体、环境、社交、创造储备健康替代行动", onOpenReplacements)
        HubItem(Icons.Default.Mail, "⑤ 给未来自己的信（+20 经验）", "冲动或低谷时与更清醒的自己对话", onOpenLetters)
        HubItem(Icons.Default.Air, "正念练习（呼吸 +5 / 冲浪 +15）", "独立进行 4-7-8 呼吸或冲浪式应对训练", onOpenMindfulness)
        HubItem(Icons.Default.Book, "修行日记（+10 经验）", "纯本机加密记录每天的心得与觉察", onOpenJournal)
        HubItem(Icons.Default.Balance, "价值观澄清与利弊权衡", "随时回顾或更新你的核心价值与四格利弊表", onOpenValuesProsCons)
    }
}

@Composable
private fun HubItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalXiuxinColors.current
    XiuxinCard(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = colors.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = colors.textSecondary)
        }
    }
}
