package com.xiuxin.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun XiuxinTheme(
    themeMode: ThemeMode = ThemeMode.STARRY,
    content: @Composable () -> Unit
) {
    val xiuxinColors = when (themeMode) {
        ThemeMode.STARRY -> StarryColors
        ThemeMode.INK -> InkColors
    }

    val colorScheme = when (themeMode) {
        ThemeMode.STARRY -> darkColorScheme(
            primary = xiuxinColors.primary,
            onPrimary = xiuxinColors.background,
            secondary = xiuxinColors.secondary,
            tertiary = xiuxinColors.accentGold,
            background = xiuxinColors.background,
            onBackground = xiuxinColors.textPrimary,
            surface = xiuxinColors.surface,
            onSurface = xiuxinColors.textPrimary,
            surfaceVariant = xiuxinColors.surfaceElevated,
            onSurfaceVariant = xiuxinColors.textSecondary,
            outline = xiuxinColors.border,
            error = xiuxinColors.danger
        )
        ThemeMode.INK -> lightColorScheme(
            primary = xiuxinColors.primary,
            onPrimary = xiuxinColors.background,
            secondary = xiuxinColors.secondary,
            tertiary = xiuxinColors.accentGold,
            background = xiuxinColors.background,
            onBackground = xiuxinColors.textPrimary,
            surface = xiuxinColors.surface,
            onSurface = xiuxinColors.textPrimary,
            surfaceVariant = xiuxinColors.surfaceElevated,
            onSurfaceVariant = xiuxinColors.textSecondary,
            outline = xiuxinColors.border,
            error = xiuxinColors.danger
        )
    }

    CompositionLocalProvider(LocalXiuxinColors provides xiuxinColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = XiuxinTypography,
            content = content
        )
    }
}
