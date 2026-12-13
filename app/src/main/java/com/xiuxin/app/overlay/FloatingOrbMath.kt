package com.xiuxin.app.overlay

enum class FloatingOrbSize(
    val id: String,
    val label: String,
    val dp: Int
) {
    SMALL("small", "小 (44dp)", 44),
    MEDIUM("medium", "中 (52dp)", 52),
    LARGE("large", "大 (60dp)", 60);

    companion object {
        fun fromId(id: String): FloatingOrbSize = entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

object FloatingOrbMath {
    const val MIN_IDLE_ALPHA = 0.3f
    const val MAX_IDLE_ALPHA = 0.9f
    const val DEFAULT_IDLE_ALPHA = 0.55f

    fun formatCompactBadge(streakDays: Int, healingRemainingMs: Long?): String {
        if (healingRemainingMs != null && healingRemainingMs > 0L) {
            val hours = ((healingRemainingMs + 3_599_999L) / 3_600_000L).coerceAtLeast(1L)
            return "${hours}h"
        }
        return "${streakDays.coerceAtLeast(0)}d"
    }

    fun snapToEdgeX(
        currentX: Int,
        viewWidth: Int,
        screenWidth: Int,
        marginPx: Int
    ): Pair<Int, Boolean> {
        val center = currentX + viewWidth / 2
        val isLeft = center < screenWidth / 2
        val targetX = if (isLeft) {
            marginPx
        } else {
            (screenWidth - viewWidth - marginPx).coerceAtLeast(marginPx)
        }
        return targetX to isLeft
    }

    fun clampIdleAlpha(alpha: Float): Float = alpha.coerceIn(MIN_IDLE_ALPHA, MAX_IDLE_ALPHA)

    fun computeCardPosition(
        orbX: Int,
        orbY: Int,
        orbSizePx: Int,
        cardWidth: Int,
        cardHeight: Int,
        screenWidth: Int,
        screenHeight: Int,
        marginPx: Int
    ): Pair<Int, Int> {
        val orbCenterX = orbX + orbSizePx / 2
        val rawX = if (orbCenterX < screenWidth / 2) {
            orbX + orbSizePx + marginPx
        } else {
            orbX - cardWidth - marginPx
        }
        val safeX = rawX.coerceIn(marginPx, (screenWidth - cardWidth - marginPx).coerceAtLeast(marginPx))
        val rawY = orbY - (cardHeight - orbSizePx) / 2
        val safeY = rawY.coerceIn(marginPx * 2, (screenHeight - cardHeight - marginPx * 2).coerceAtLeast(marginPx * 2))
        return safeX to safeY
    }
}
