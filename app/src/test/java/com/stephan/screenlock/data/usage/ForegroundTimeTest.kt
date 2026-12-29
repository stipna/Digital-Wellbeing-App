package com.stephan.screenlock.data.usage

import org.junit.Assert.assertEquals
import org.junit.Test

class ForegroundTimeTest {
    private fun open(at: Long) = ForegroundChange(at, true)
    private fun close(at: Long) = ForegroundChange(at, false)

    @Test
    fun `summiert abgeschlossene und laufende Spannen`() {
        assertEquals(50L, foregroundMillis(listOf(open(100), close(130), open(180)), 0, 200, null))
    }

    @Test
    fun `ueber Mitternacht offene App zaehlt ab Mitternacht`() {
        assertEquals(40L, foregroundMillis(listOf(close(140)), 100, 200, null))
        assertEquals(100L, foregroundMillis(emptyList(), 100, 200, openSince = 50))
    }

    @Test
    fun `gerade geoeffnete App ohne Ereignisse zaehlt nicht ab Mitternacht`() {
        assertEquals(0L, foregroundMillis(emptyList(), 100, 200, null))
        assertEquals(10L, foregroundMillis(emptyList(), 100, 200, openSince = 190))
    }

    @Test
    fun `doppeltes Oeffnen verliert keine Zeit`() {
        assertEquals(60L, foregroundMillis(listOf(open(100), open(120), close(160)), 0, 200, null))
    }
}
