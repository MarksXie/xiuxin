package com.xiuxin.app.feature.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xiuxin.app.R
import com.xiuxin.app.core.theme.LocalXiuxinColors
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.guard.GuardStatusTracker
import com.xiuxin.app.orb.CultivationOrb
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    onOpenSos: () -> Unit,
    onOpenCheckIn: () -> Unit,
    onOpenRelapse: () -> Unit,
    onOpenMindfulness: () -> Unit,
    onOpenJournal: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalXiuxinColors.current
    val context = LocalContext.current
    val isInk = colors.mode == ThemeMode.INK

    val systemGuardOn = remember(state.guardConnected) {
        state.guardConnected || GuardStatusTracker.isAccessibilityEnabledInSystem(context)
    }

    var mottoIndex by remember { mutableIntStateOf(0) }
    var showXpRuleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshState()
    }

    if (showXpRuleDialog) {
        AlertDialog(
            onDismissRequest = { showXpRuleDialog = false },
            containerColor = colors.surface,
            title = { Text("修炼经验与 42 级境界", color = colors.accentGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "· 经验只来自主动去做的积极行为（打卡 +10、呼吸 +5、冲浪 +15、日记 +10、想法记录 +20、预案 +15/+10、扛过冲动 +50 起），每日不设上限。\n" +
                        "· 共 10 大境界 42 级（炼气 9 层 -> 筑基 -> 金丹 -> 元婴 -> 化神 -> 炼虚 -> 合体 -> 大乘 -> 渡劫 -> 飞升 16000）。\n" +
                        "· 首次破戒不降级，进入 72 小时闭关疗伤（完成积极练习每次 -6 小时，打卡除外）。",
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showXpRuleDialog = false }) {
                    Text("知道了", color = colors.primary)
                }
            }
        )
    }

    val goldTextBrush = remember(isInk) {
        if (isInk) {
            Brush.verticalGradient(listOf(Color(0xFFB8860B), Color(0xFF8B5E00), Color(0xFFD4AF37)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFFFF3C4), Color(0xFFF6C760), Color(0xFFC98B27)))
        }
    }

    val cardBg = if (isInk) Color(0xCCFAF6EE) else Color(0xAA0C172B)
    val cardBorder = if (isInk) Color(0x88B8860B) else Color(0x664DA6FF)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. 高清意境底图 + 渐变对比遮罩
        Image(
            painter = painterResource(id = if (isInk) R.drawable.bg_home_ink else R.drawable.bg_home_starry),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isInk) {
                            listOf(
                                Color(0x66F5F0E6),
                                Color(0x33F5F0E6),
                                Color(0x99EDE5D5),
                                Color(0xDDEEE6D6)
                            )
                        } else {
                            listOf(
                                Color(0x88050A14),
                                Color(0x33070D1A),
                                Color(0xAA070E1C),
                                Color(0xEE050912)
                            )
                        }
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 2. 顶部格言条 & 守护胶囊
            val currentMotto = state.mottos[mottoIndex % state.mottos.size]
            Text(
                text = currentMotto,
                color = if (isInk) Color(0xFF2B2D2A) else Color(0xFFE5ECF6),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { mottoIndex++ }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    onClick = {
                        if (!systemGuardOn) {
                            runCatching { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = cardBg,
                    border = BorderStroke(
                        1.dp,
                        if (systemGuardOn) colors.success.copy(alpha = 0.5f) else colors.warning.copy(alpha = 0.7f)
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (systemGuardOn) Icons.Default.Shield else Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = if (systemGuardOn) colors.success else colors.warning,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (systemGuardOn) "专注守护运行中" else "守护未开启 · 点击去开启",
                            color = colors.textPrimary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // 3. 中央英雄区：发光星环融合动态境界能量球 + 超大烫金天数
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(246.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        HeroStarRing(isInk = isInk)
                        CultivationOrb(
                            level = state.cultivation.level,
                            crackCount = state.cultivation.activeCracksCount,
                            isHealing = state.cultivation.healingSession != null,
                            healingJustCompleted = state.healingJustCompleted,
                            size = 210.dp
                        )

                        // 中心叠显：已坚持 X 天
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "已坚持",
                                color = if (isInk) Color(0xFF1F2421) else Color(0xFFF3F6FA),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = if (isInk) Color(0xCCFFFFFF) else Color(0xDD000000),
                                        blurRadius = 10f
                                    )
                                )
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${state.dashboard.currentStreakDays}",
                                    style = TextStyle(
                                        brush = goldTextBrush,
                                        fontSize = 62.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        shadow = Shadow(
                                            color = if (isInk) Color(0x66FFFFFF) else Color(0xCC000000),
                                            offset = Offset(0f, 4f),
                                            blurRadius = 12f
                                        )
                                    )
                                )
                                Text(
                                    text = "天",
                                    color = if (isInk) Color(0xFF8B5E00) else Color(0xFFF6D782),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = if (isInk) Color(0xAAFFFFFF) else Color(0xCC000000),
                                            blurRadius = 8f
                                        )
                                    )
                                )
                            }
                        }
                    }

                    // 境界与自律标语
                    val statusDesc = if (state.cultivation.healingSession != null) "闭关疗伤中" else "自律进阶中"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = (if (isInk) Color(0xFF5C635E) else Color(0xFF9DB0C8)).copy(alpha = 0.45f)
                        )
                        Text(
                            text = "${state.cultivation.level.fullName} · $statusDesc",
                            color = if (isInk) Color(0xFF263238) else Color(0xFFE8EFF9),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = (if (isInk) Color(0xFF5C635E) else Color(0xFF9DB0C8)).copy(alpha = 0.45f)
                        )
                    }
                }
            }

            // 4. 炫光「修炼经验」进度卡片（对应参考图“净之气”）
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = cardBg,
                border = BorderStroke(1.2.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    MountainCardTint(
                        color = if (isInk) Color(0x20263238) else Color(0x334CA6FF),
                        modifier = Modifier.matchParentSize()
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(
                                            color = (if (isInk) colors.accentGold else Color(0xFF2196F3)).copy(alpha = 0.18f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (isInk) colors.accentGold else Color(0xFF5CD6FF),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "修炼经验",
                                    color = colors.textPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { showXpRuleDialog = true },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.HelpOutline,
                                        contentDescription = "规则说明",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${state.cultivation.totalXp}",
                                style = TextStyle(
                                    brush = goldTextBrush,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        // 流光进度条
                        GlowXpProgressBar(
                            progress = state.cultivation.levelProgress,
                            isInk = isInk
                        )

                        val next = state.cultivation.nextLevel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "当前：${state.cultivation.level.fullName}",
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = if (next != null) {
                                    "下一阶段 ${next.fullName}（还差 ${(next.minXp - state.cultivation.totalXp).coerceAtLeast(0)}）"
                                } else {
                                    "已登极境 · 习惯稳固"
                                },
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // 5. 2 + 3 玻璃拟态数据卡网格（本机真实统计）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CalendarMonth,
                    iconTint = if (isInk) colors.primary else Color(0xFF72B5FF),
                    title = "历史最长",
                    valueText = "${state.dashboard.longestStreakDays}",
                    unitText = "天",
                    goldBrush = goldTextBrush,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    isInk = isInk
                )
                GlassStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.EventAvailable,
                    iconTint = if (isInk) colors.primary else Color(0xFF72B5FF),
                    title = "累计打卡",
                    valueText = "${state.dashboard.totalCheckInDays}",
                    unitText = "天",
                    goldBrush = goldTextBrush,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    isInk = isInk
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.PersonAdd,
                    iconTint = if (isInk) colors.primary else Color(0xFF72B5FF),
                    title = "加入修心",
                    valueText = "${state.dashboard.joinedDays}",
                    unitText = "天",
                    goldBrush = goldTextBrush,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    isInk = isInk,
                    compact = true
                )
                GlassStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.EmojiEvents,
                    iconTint = if (isInk) colors.accentGold else Color(0xFF72B5FF),
                    title = "扛过冲动",
                    valueText = "${state.dashboard.successfulSosCount}",
                    unitText = "次",
                    goldBrush = goldTextBrush,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    isInk = isInk,
                    compact = true
                )
                GlassStatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Spa,
                    iconTint = if (isInk) colors.success else Color(0xFF72B5FF),
                    title = "累计平稳",
                    valueText = "${state.dashboard.totalCleanDays}",
                    unitText = "天",
                    goldBrush = goldTextBrush,
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    isInk = isInk,
                    compact = true
                )
            }

            // 6. 底部金色麦穗荣耀横幅
            GloryLaurelBanner(
                text = "正在成为更强的自己",
                goldBrush = goldTextBrush,
                isInk = isInk
            )

            // 7. 闭关疗伤进度条（仅疗伤中出现）
            val healing = state.cultivation.healingSession
            if (healing != null) {
                val totalMinutes = (healing.remainingMs / 60_000L).coerceAtLeast(1L)
                val hours = totalMinutes / 60L
                val mins = totalMinutes % 60L
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("闭关疗伤中", color = colors.warning, fontWeight = FontWeight.Bold)
                            Text(
                                "30天窗口裂痕：${state.cultivation.activeCracksCount} / 3",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Text(
                            "剩余约 ${hours} 小时 ${mins} 分钟修复完成，完成一次积极练习 -6 小时（每日打卡除外）。",
                            color = colors.textPrimary,
                            fontSize = 12.sp
                        )
                        LinearProgressIndicator(
                            progress = { (1f - healing.remainingMs / (72f * 3600_000f)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.warning,
                            trackColor = colors.surfaceElevated
                        )
                    }
                }
            }

            // 8. 常驻紧急冷静主按钮
            Button(
                onClick = onOpenSos,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInk) colors.primary else Color(0xFF39A9FF),
                    contentColor = if (isInk) colors.background else Color(0xFF040A14)
                )
            ) {
                Icon(Icons.Default.SelfImprovement, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "紧急冷静（先稳住这 5 分钟）",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // 9. 2×2 快捷行动区
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassActionTile(
                    modifier = Modifier.weight(1f),
                    icon = if (state.cultivation.checkedInToday) Icons.Default.CheckCircle else Icons.Default.EditCalendar,
                    iconTint = if (state.cultivation.checkedInToday) colors.success else colors.primary,
                    title = if (state.cultivation.checkedInToday) "今日已打卡" else "每日打卡",
                    subtitle = "+10 经验",
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    onClick = onOpenCheckIn
                )
                GlassActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Healing,
                    iconTint = colors.danger,
                    title = "记录破戒",
                    subtitle = "诚实面对与复盘",
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    onClick = onOpenRelapse
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Air,
                    iconTint = colors.secondary,
                    title = "正念练习",
                    subtitle = "呼吸 +5 / 冲浪 +15",
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    onClick = onOpenMindfulness
                )
                GlassActionTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Book,
                    iconTint = colors.accentGold,
                    title = "修行日记",
                    subtitle = "写日记 +10 经验",
                    cardBg = cardBg,
                    cardBorder = cardBorder,
                    onClick = onOpenJournal
                )
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun HeroStarRing(isInk: Boolean) {
    val transition = rememberInfiniteTransition(label = "hero_ring")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "ring_rot"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val ringR = size.minDimension / 2f * 0.88f

        // 外光晕
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isInk) {
                    listOf(Color.Transparent, Color(0x28B8860B), Color.Transparent)
                } else {
                    listOf(Color.Transparent, Color(0x454DA6FF), Color.Transparent)
                },
                center = center,
                radius = ringR * 1.15f
            ),
            radius = ringR * 1.15f,
            center = center
        )

        // 旋转流光主星环
        rotate(degrees = angle, pivot = center) {
            val ringColors = if (isInk) {
                listOf(Color(0x00B8860B), Color(0xCCB8860B), Color(0x44263238), Color(0xCCD4AF37), Color(0x00B8860B))
            } else {
                listOf(Color(0x2238B6FF), Color(0xFF64DFDF), Color(0x5538B6FF), Color(0xFF90E0EF), Color(0x2238B6FF))
            }
            drawCircle(
                brush = Brush.sweepGradient(ringColors, center),
                radius = ringR,
                center = center,
                style = Stroke(width = 6f)
            )
            drawCircle(
                brush = Brush.sweepGradient(ringColors.reversed(), center),
                radius = ringR * 0.94f,
                center = center,
                style = Stroke(width = 2.5f)
            )

            // 环上闪烁星芒
            for (i in 0 until 6) {
                val rad = (i * 60f) * (PI / 180f).toFloat()
                val px = center.x + cos(rad) * ringR
                val py = center.y + sin(rad) * ringR
                drawCircle(
                    color = if (isInk) Color(0xFFD4AF37) else Color(0xFFE0FBFC),
                    radius = if (i % 2 == 0) 4.5f else 2.8f,
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
private fun GlowXpProgressBar(progress: Float, isInk: Boolean) {
    val safeProgress = progress.coerceIn(0.03f, 1f)
    val trackColor = if (isInk) Color(0x33263238) else Color(0x551B2E4B)
    val barColors = if (isInk) {
        listOf(Color(0xFF2E6F5E), Color(0xFFB8860B), Color(0xFFD4AF37))
    } else {
        listOf(Color(0xFF1E88E5), Color(0xFF48CAE4), Color(0xFFA8F9FF))
    }
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val h = size.height
        val radius = CornerRadius(h / 2f, h / 2f)
        drawRoundRect(color = trackColor, cornerRadius = radius)
        val fillW = (size.width * safeProgress).coerceAtLeast(h)
        drawRoundRect(
            brush = Brush.horizontalGradient(barColors),
            size = androidx.compose.ui.geometry.Size(fillW, h),
            cornerRadius = radius
        )
        // 末端高光点
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = h * 0.28f,
            center = Offset((fillW - h * 0.45f).coerceAtLeast(h * 0.4f), h / 2f)
        )
    }
}

@Composable
private fun GlassStatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    valueText: String,
    unitText: String,
    goldBrush: Brush,
    cardBg: Color,
    cardBorder: Color,
    isInk: Boolean,
    compact: Boolean = false
) {
    val colors = LocalXiuxinColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Box {
            MountainCardTint(
                color = if (isInk) Color(0x18263238) else Color(0x284DA6FF),
                modifier = Modifier.matchParentSize()
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp),
                modifier = Modifier.padding(
                    horizontal = if (compact) 10.dp else 14.dp,
                    vertical = if (compact) 10.dp else 12.dp
                )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(if (compact) 18.dp else 22.dp)
                )
                Column {
                    Text(
                        text = title,
                        color = colors.textSecondary,
                        fontSize = if (compact) 11.sp else 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = valueText,
                            style = TextStyle(
                                brush = goldBrush,
                                fontSize = if (compact) 19.sp else 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = unitText,
                            color = colors.textPrimary,
                            fontSize = if (compact) 11.sp else 12.sp,
                            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MountainCardTint(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.48f, h)
            lineTo(w * 0.68f, h * 0.36f)
            lineTo(w * 0.80f, h * 0.64f)
            lineTo(w * 0.90f, h * 0.28f)
            lineTo(w, h * 0.58f)
            lineTo(w, h)
            close()
        }
        drawPath(path, color = color)
    }
}

@Composable
private fun GloryLaurelBanner(
    text: String,
    goldBrush: Brush,
    isInk: Boolean
) {
    val crownColor = if (isInk) Color(0xFFB8860B) else Color(0xFFF6C760)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 小王冠
        Canvas(modifier = Modifier.size(width = 44.dp, height = 18.dp)) {
            val path = Path().apply {
                moveTo(4f, size.height)
                lineTo(0f, 4f)
                lineTo(size.width * 0.28f, size.height * 0.6f)
                lineTo(size.width * 0.5f, 0f)
                lineTo(size.width * 0.72f, size.height * 0.6f)
                lineTo(size.width, 4f)
                lineTo(size.width - 4f, size.height)
                close()
            }
            drawPath(path, color = crownColor)
        }
        Spacer(Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            LaurelBranch(mirror = false, color = crownColor)
            Text(
                text = text,
                style = TextStyle(
                    brush = goldBrush,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            LaurelBranch(mirror = true, color = crownColor)
        }
    }
}

@Composable
private fun LaurelBranch(mirror: Boolean, color: Color) {
    Canvas(modifier = Modifier.size(width = 28.dp, height = 34.dp)) {
        val dir = if (mirror) -1f else 1f
        val startX = if (mirror) size.width * 0.2f else size.width * 0.8f
        val path = Path().apply {
            moveTo(startX, size.height * 0.92f)
            quadraticTo(
                size.width * 0.5f - dir * size.width * 0.45f,
                size.height * 0.5f,
                startX - dir * size.width * 0.25f,
                size.height * 0.08f
            )
        }
        drawPath(path, color = color, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
        for (i in 1..4) {
            val t = i / 5f
            val y = size.height * (0.9f - t * 0.75f)
            val x = size.width * 0.5f - dir * size.width * 0.16f
            drawOval(
                color = color,
                topLeft = Offset(x - 4f, y - 3f),
                size = androidx.compose.ui.geometry.Size(8f, 5f)
            )
        }
    }
}

@Composable
private fun GlassActionTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    cardBg: Color,
    cardBorder: Color,
    onClick: () -> Unit
) {
    val colors = LocalXiuxinColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = iconTint)
            Spacer(Modifier.height(6.dp))
            Text(title, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = colors.textSecondary, fontSize = 12.sp)
        }
    }
}
