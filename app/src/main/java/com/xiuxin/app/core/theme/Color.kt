package com.xiuxin.app.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class XiuxinColors(
    val mode: ThemeMode,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val primary: Color,
    val secondary: Color,
    val accentGold: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
    val orbCyan: Color,
    val orbGold: Color,
    val orbViolet: Color,
    val orbCrimson: Color,
    val crackColor: Color
)

val StarryColors = XiuxinColors(
    mode = ThemeMode.STARRY,
    background = Color(0xFF070B14),
    surface = Color(0xFF101829),
    surfaceElevated = Color(0xFF17233B),
    primary = Color(0xFF64DFDF),
    secondary = Color(0xFF80A4ED),
    accentGold = Color(0xFFE9C46A),
    textPrimary = Color(0xFFF0F4FA),
    textSecondary = Color(0xFF94A3B8),
    border = Color(0xFF23324D),
    danger = Color(0xFFE76F51),
    success = Color(0xFF52B788),
    warning = Color(0xFFF4A261),
    orbCyan = Color(0xFF56CFE1),
    orbGold = Color(0xFFFFD166),
    orbViolet = Color(0xFF9D75CB),
    orbCrimson = Color(0xFFEF476F),
    crackColor = Color(0xFFFF8A65)
)

val InkColors = XiuxinColors(
    mode = ThemeMode.INK,
    background = Color(0xFFF5F0E6),
    surface = Color(0xFFEDE5D5),
    surfaceElevated = Color(0xFFE3D8C5),
    primary = Color(0xFF263238),
    secondary = Color(0xFF546E7A),
    accentGold = Color(0xFFB8860B),
    textPrimary = Color(0xFF1F2421),
    textSecondary = Color(0xFF5C635E),
    border = Color(0xFFCCC0AA),
    danger = Color(0xFFB23A2E),
    success = Color(0xFF2E6F5E),
    warning = Color(0xFFC27D38),
    orbCyan = Color(0xFF455A64),
    orbGold = Color(0xFFC99E32),
    orbViolet = Color(0xFF6D597A),
    orbCrimson = Color(0xFFC0392B),
    crackColor = Color(0xFFB23A2E)
)

val LocalXiuxinColors = staticCompositionLocalOf { StarryColors }
