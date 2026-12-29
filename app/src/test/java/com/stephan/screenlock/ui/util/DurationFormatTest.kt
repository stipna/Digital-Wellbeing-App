package com.stephan.screenlock.ui.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatTest {
    @Test
    fun `kurzes Format`() {
        assertEquals("0m", formatMinutesShort(0f))
        assertEquals("1h 0m", formatMinutesShort(59.9f))
        assertEquals("2h 14m", formatMinutesShort(134f))
    }

    @Test
    fun `langes Format laesst leere Teile weg`() {
        assertEquals("1 Stunde 1 Minute", formatMinutesLong(61f))
        assertEquals("45 Minuten", formatMinutesLong(45f))
        assertEquals("2 Stunden", formatMinutesLong(120f))
        assertEquals("2 Stunden 5 Minuten", formatMinutesLong(125f))
    }
}
