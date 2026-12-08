package com.writeandlearn.app

import com.writeandlearn.app.data.recognition.StylusPoint
import com.writeandlearn.app.data.recognition.StylusStroke
import com.writeandlearn.app.ui.components.appendFilteredPoint
import com.writeandlearn.app.ui.components.eraseNear
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SPenCanvasMathTest {

    @Test
    fun appendFilteredPoint_filtersSubPixelJitterAndSmoothsValidMoves() {
        val points = mutableListOf<StylusPoint>()

        assertTrue(appendFilteredPoint(points, 100f, 100f, 0.5f, 1L, force = true))
        assertEquals(1, points.size)

        // < 1.5px 抖动点应被过滤
        assertFalse(appendFilteredPoint(points, 100.8f, 100.8f, 0.6f, 2L))
        assertEquals(1, points.size)

        // 有效位移点应被保留并平滑
        assertTrue(appendFilteredPoint(points, 110f, 100f, 0.9f, 3L))
        assertEquals(2, points.size)
        assertEquals(107.5f, points[1].x, 0.01f)
        assertEquals(100f, points[1].y, 0.01f)

        // force = true 时即使位移很小也保留收笔点
        assertTrue(appendFilteredPoint(points, 107.9f, 100.2f, 0.4f, 4L, force = true))
        assertEquals(3, points.size)
    }

    @Test
    fun eraseNear_removesOnlyStrokesWithinRadius() {
        val nearStroke = StylusStroke(
            points = listOf(StylusPoint(50f, 50f), StylusPoint(60f, 60f)),
            colorArgb = 0xFF000000L,
            baseWidthPx = 8f
        )
        val farStroke = StylusStroke(
            points = listOf(StylusPoint(200f, 200f), StylusPoint(220f, 220f)),
            colorArgb = 0xFF000000L,
            baseWidthPx = 8f
        )

        val remaining = eraseNear(listOf(nearStroke, farStroke), x = 55f, y = 55f, radius = 34f)
        assertEquals(1, remaining.size)
        assertEquals(farStroke, remaining.first())
    }
}
