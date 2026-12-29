package com.stephan.screenlock.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class AppWeeklyUsageTest {
    private fun usage(total: Float, previous: Float) =
        AppWeeklyUsage("app", List(7) { 0f }, total, previous, null)

    @Test
    fun `Abweichung bis eine Minute gilt als unveraendert`() {
        assertEquals(WeekTrend.FLAT, usage(101f, 100f).trend())
        assertEquals(WeekTrend.UP, usage(102f, 100f).trend())
        assertEquals(WeekTrend.DOWN, usage(98f, 100f).trend())
    }

    @Test
    fun `Prozentwert ohne Vorwoche ist null`() {
        assertEquals(0f, usage(50f, 0f).trendPercent(), 0f)
        assertEquals(-18f, usage(82f, 100f).trendPercent(), 0.01f)
    }
}
