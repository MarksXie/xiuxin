package com.xiuxin.app.orb

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import kotlin.math.cos
import kotlin.math.sin

object CrackGeometry {
    fun buildCrackPaths(
        center: Offset,
        radius: Float,
        crackCount: Int,
        shrinkProgress: Float = 0f // 0 = 完整裂痕, 1 = 修复消失
    ): List<Path> {
        val visibleCount = crackCount.coerceIn(0, 3)
        if (visibleCount == 0 || shrinkProgress >= 1f) return emptyList()

        val angles = listOf(-0.6f, 1.55f, 3.65f)
        val scale = (1f - shrinkProgress).coerceIn(0f, 1f)

        return (0 until visibleCount).map { idx ->
            val baseAngle = angles[idx]
            val path = Path()
            val startR = radius * 0.12f
            val p0 = Offset(
                center.x + cos(baseAngle) * startR,
                center.y + sin(baseAngle) * startR
            )
            path.moveTo(p0.x, p0.y)

            val segments = 5
            for (s in 1..segments) {
                val frac = (s / segments.toFloat()) * scale
                val r = radius * (0.14f + 0.78f * frac)
                val jitter = if (s % 2 == 0) 0.14f else -0.14f
                val angle = baseAngle + jitter + idx * 0.05f
                path.lineTo(
                    center.x + cos(angle) * r,
                    center.y + sin(angle) * r
                )
            }
            path
        }
    }
}
