package com.xiuxin.app

import com.xiuxin.app.overlay.FloatingOrbMath
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FloatingOrbLogicTest {

    @Test
    fun `formatCompactBadge switches between streak days and ceiling healing hours`() {
        assertEquals("0d", FloatingOrbMath.formatCompactBadge(0, null))
        assertEquals("12d", FloatingOrbMath.formatCompactBadge(12, 0L))
        // 30分钟向上取整为 1h
        assertEquals("1h", FloatingOrbMath.formatCompactBadge(0, 30 * 60_000L))
        // 41小时10分向上取整为 42h
        assertEquals("42h", FloatingOrbMath.formatCompactBadge(0, 41 * 3600_000L + 10 * 60_000L))
    }

    @Test
    fun `snapToEdgeX snaps to nearest screen edge`() {
        val (leftX, isLeft1) = FloatingOrbMath.snapToEdgeX(
            currentX = 200,
            viewWidth = 120,
            screenWidth = 1080,
            marginPx = 16
        )
        assertTrue(isLeft1)
        assertEquals(16, leftX)

        val (rightX, isLeft2) = FloatingOrbMath.snapToEdgeX(
            currentX = 700,
            viewWidth = 120,
            screenWidth = 1080,
            marginPx = 16
        )
        assertEquals(false, isLeft2)
        assertEquals(1080 - 120 - 16, rightX)
    }

    @Test
    fun `clampIdleAlpha and computeCardPosition stay inside valid bounds`() {
        assertEquals(0.3f, FloatingOrbMath.clampIdleAlpha(0.1f))
        assertEquals(0.9f, FloatingOrbMath.clampIdleAlpha(1.0f))
        assertEquals(0.55f, FloatingOrbMath.clampIdleAlpha(0.55f))

        val (cx, cy) = FloatingOrbMath.computeCardPosition(
            orbX = 950,
            orbY = 20,
            orbSizePx = 120,
            cardWidth = 600,
            cardHeight = 700,
            screenWidth = 1080,
            screenHeight = 2400,
            marginPx = 20
        )
        assertTrue(cx >= 20 && cx + 600 <= 1080 - 20)
        assertTrue(cy >= 40 && cy + 700 <= 2400 - 40)
    }
}
