package com.xiuxin.app.feature.report

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.xiuxin.app.core.components.XiuxinCard
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.domain.usecase.CalendarDaySummary
import com.xiuxin.app.domain.usecase.GrowthPoint
import com.xiuxin.app.domain.usecase.UrgePoint
import java.time.YearMonth

@Composable
fun ReportScreen(
    onOpenBadges: () -> Unit,
    onCreatePlanForSlot: (String) -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val colors = LocalXiuxinColors.current
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val qwenEnabled by viewModel.qwenEnabled.collectAsStateWithLifecycle()

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedSlotPrompt by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadReportData()
    }

    if (selectedSlotPrompt != null) {
        AlertDialog(
            onDismissRequest = { selectedSlotPrompt = null },
            containerColor = colors.surface,
            title = { Text("针对高危时段建预案", color = colors.textPrimary) },
            text = { Text("是否为「${selectedSlotPrompt}」新建一条“如果……就……”应对预案？", color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    val slot = selectedSlotPrompt!!
                    selectedSlotPrompt = null
                    onCreatePlanForSlot(slot)
                }) {
                    Text("去创建", color = colors.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedSlotPrompt = null }) {
                    Text("取消", color = colors.textSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("观照 · 复盘报告", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = onOpenBadges) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = colors.accentGold)
                Spacer(Modifier.width(6.dp))
                Text("徽章墙")
            }
        }

        val bundle = stats
        if (bundle == null) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.primary)
            }
            return
        }

        // 1. 修行日历
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("修行日历（${currentMonth.year}-${currentMonth.monthValue.toString().padStart(2, '0')}）", color = colors.primary, fontWeight = FontWeight.Bold)
                    Row {
                        TextButton(onClick = { currentMonth = currentMonth.minusMonths(1) }) { Text("上月") }
                        TextButton(onClick = { currentMonth = currentMonth.plusMonths(1) }) { Text("下月") }
                    }
                }
                CultivationCalendarGrid(currentMonth, bundle.calendarDays)
            }
        }

        // 2. 高危时段热力图 (7 x 24)
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("高危时段热力图（星期 × 24 小时）", color = colors.primary, fontWeight = FontWeight.Bold)
                Text("来源：破戒、拦截与紧急冷静；点击任意格子可一键新建预案。", color = colors.textSecondary, fontSize = 12.sp)
                HighRiskHeatmapGrid(
                    matrix = bundle.heatmapMatrix,
                    onCellClick = { dayIndex, hour ->
                        val days = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
                        selectedSlotPrompt = "${days[dayIndex]} ${hour.toString().padStart(2, '0')}:00 前后"
                    }
                )
            }
        }

        // 3. 触发因素排行
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("触发因素排行", color = colors.primary, fontWeight = FontWeight.Bold)
                if (bundle.triggerRanking.isEmpty()) {
                    Text("暂无复盘记录", color = colors.textSecondary, fontSize = 13.sp)
                } else {
                    val total = bundle.triggerRanking.sumOf { it.second }.coerceAtLeast(1)
                    bundle.triggerRanking.take(6).forEach { (tag, count) ->
                        val ratio = count / total.toFloat()
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(tag, color = colors.textPrimary, fontSize = 13.sp)
                                Text("${count} 次 (${(ratio * 100).toInt()}%)", color = colors.textSecondary, fontSize = 12.sp)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = colors.warning,
                                trackColor = colors.surfaceElevated
                            )
                        }
                    }
                }
            }
        }

        // 4. 冲动消退曲线 (Vico)
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("冲动消退曲线（冷静前 vs 冷静后）", color = colors.primary, fontWeight = FontWeight.Bold)
                if (bundle.urgeCurve.isEmpty()) {
                    Text("完成带有前后打分的紧急冷静后，将在此绘制冲动回落趋势。", color = colors.textSecondary, fontSize = 13.sp)
                } else {
                    UrgeVicoChart(bundle.urgeCurve)
                }
            }
        }

        // 5. 境界成长曲线 (Vico)
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("境界成长曲线", color = colors.primary, fontWeight = FontWeight.Bold)
                if (bundle.growthCurve.isEmpty()) {
                    Text("暂无经验记录，完成首次打卡或练习即可开启成长曲线。", color = colors.textSecondary, fontSize = 13.sp)
                } else {
                    GrowthVicoChart(bundle.growthCurve)
                    val milestones = bundle.growthCurve.filter { it.markerType != null }.takeLast(4)
                    if (milestones.isNotEmpty()) {
                        Text(
                            text = "近期节点：" + milestones.joinToString(" · ") {
                                val tag = if (it.markerType == "BREAKTHROUGH") "突破" else "降级"
                                "${it.label}($tag)"
                            },
                            color = colors.accentGold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 6. 千问周报与月报
        XiuxinCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("千问周期总结（周报 / 月报）", color = colors.accentGold, fontWeight = FontWeight.Bold)
                    if (qwenEnabled) {
                        Row {
                            TextButton(onClick = { viewModel.triggerGenerateReport("WEEKLY") }) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("周报")
                            }
                            TextButton(onClick = { viewModel.triggerGenerateReport("MONTHLY") }) {
                                Text("月报")
                            }
                        }
                    }
                }

                if (!qwenEnabled) {
                    Text(
                        "千问辅助总结当前处于关闭状态。如需启用，可在「我的 -> 千问配置」中阅读数据说明并填入百炼 API Key。",
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                } else if (reports.isEmpty()) {
                    Text("尚未生成周报/月报，周一与每月 1 号联网时自动生成，或点击右上角手动生成。", color = colors.textSecondary, fontSize = 13.sp)
                } else {
                    reports.take(3).forEach { rep ->
                        Surface(
                            color = colors.surfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${if (rep.periodType == "MONTHLY") "月报" else "周报"} ${rep.periodKey}", color = colors.primary, fontWeight = FontWeight.SemiBold)
                                    Text(if (rep.status == "SUCCESS") "已生成" else "生成失败", color = if (rep.status == "SUCCESS") colors.success else colors.danger, fontSize = 12.sp)
                                }
                                Text(rep.aiText, color = colors.textPrimary, fontSize = 13.sp, lineHeight = 20.sp)
                                if (rep.status != "SUCCESS") {
                                    TextButton(onClick = { viewModel.triggerGenerateReport(rep.periodType) }) {
                                        Text("重新生成")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun CultivationCalendarGrid(
    month: YearMonth,
    daysMap: Map<java.time.LocalDate, CalendarDaySummary>
) {
    val colors = LocalXiuxinColors.current
    val firstDay = month.atDay(1)
    val startOffset = firstDay.dayOfWeek.value - 1 // 0=Mon..6=Sun
    val daysInMonth = month.lengthOfMonth()
    val totalCells = startOffset + daysInMonth
    val rows = (totalCells + 6) / 7

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { d ->
                Text(d, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = colors.textSecondary, fontSize = 11.sp)
            }
        }
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in 0 until 7) {
                    val cellIdx = r * 7 + c
                    val dayNum = cellIdx - startOffset + 1
                    if (dayNum in 1..daysInMonth) {
                        val date = month.atDay(dayNum)
                        val summary = daysMap[date]
                        val count = summary?.positiveCount ?: 0
                        val bg = when {
                            count == 0 -> colors.surfaceElevated
                            count <= 2 -> colors.primary.copy(alpha = 0.3f)
                            count <= 4 -> colors.primary.copy(alpha = 0.6f)
                            else -> colors.primary.copy(alpha = 0.9f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(bg, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$dayNum", color = colors.textPrimary, fontSize = 11.sp)
                            if (summary?.hasRelapse == true) {
                                Canvas(Modifier.fillMaxSize()) {
                                    drawLine(
                                        color = colors.danger,
                                        start = Offset(4f, size.height - 4f),
                                        end = Offset(size.width - 4f, 4f),
                                        strokeWidth = 3f
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HighRiskHeatmapGrid(
    matrix: Array<IntArray>,
    onCellClick: (dayIndex: Int, hour: Int) -> Unit
) {
    val colors = LocalXiuxinColors.current
    val maxCount = matrix.maxOfOrNull { row -> row.maxOrNull() ?: 0 }?.coerceAtLeast(1) ?: 1
    val dayNames = listOf("一", "二", "三", "四", "五", "六", "日")

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Spacer(Modifier.width(18.dp))
            listOf("0", "6", "12", "18", "23").forEach { h ->
                Text(h, color = colors.textSecondary, fontSize = 10.sp)
            }
        }
        for (d in 0 until 7) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(dayNames[d], color = colors.textSecondary, fontSize = 10.sp, modifier = Modifier.width(16.dp))
                for (h in 0 until 24) {
                    val v = matrix[d][h]
                    val alpha = if (v == 0) 0.12f else (0.25f + 0.75f * (v / maxCount.toFloat()))
                    val cellColor = if (v == 0) colors.surfaceElevated else colors.danger.copy(alpha = alpha)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .background(cellColor, RoundedCornerShape(2.dp))
                            .clickable { onCellClick(d, h) }
                    )
                }
            }
        }
    }
}

@Composable
private fun UrgeVicoChart(points: List<UrgePoint>) {
    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(points) {
        modelProducer.runTransaction {
            lineSeries {
                series(points.map { it.beforeAvg.toDouble() })
                series(points.map { it.afterAvg.toDouble() })
            }
        }
    }
    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(),
            startAxis = VerticalAxis.rememberStart(),
            bottomAxis = HorizontalAxis.rememberBottom()
        ),
        modelProducer = modelProducer,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    )
}

@Composable
private fun GrowthVicoChart(points: List<GrowthPoint>) {
    val modelProducer = remember { CartesianChartModelProducer() }
    LaunchedEffect(points) {
        modelProducer.runTransaction {
            lineSeries {
                series(points.map { it.cumulativeXp.toDouble() })
            }
        }
    }
    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(),
            startAxis = VerticalAxis.rememberStart(),
            bottomAxis = HorizontalAxis.rememberBottom()
        ),
        modelProducer = modelProducer,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    )
}
