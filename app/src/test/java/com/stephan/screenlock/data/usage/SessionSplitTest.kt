package com.stephan.screenlock.data.usage

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionSplitTest {
    private val zone = ZoneId.of("Europe/Berlin")
    private fun at(text: String) = LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `Sitzung am selben Tag bleibt ganz`() {
        val start = at("2026-03-10T10:00")
        val end = at("2026-03-10T10:30")
        assertEquals(listOf(start..end), splitAtMidnight(start, end, zone))
    }

    @Test
    fun `Sitzung ueber Mitternacht wird geteilt`() {
        val start = at("2026-03-10T23:50")
        val midnight = at("2026-03-11T00:00")
        val end = at("2026-03-11T00:20")
        assertEquals(listOf(start..midnight, midnight..end), splitAtMidnight(start, end, zone))
        assertEquals(listOf(start..midnight), splitAtMidnight(start, midnight, zone))
    }

    @Test
    fun `Mehrere Tage und Zeitumstellung verlieren keine Zeit`() {
        val start = at("2026-03-28T22:00")
        val end = at("2026-03-30T01:00")
        val parts = splitAtMidnight(start, end, zone)
        assertEquals(listOf(2L, 23L, 1L), parts.map { (it.last - it.first) / 3_600_000 })
    }

    @Test
    fun `Leere Sitzung ergibt nichts`() {
        assertEquals(emptyList<LongRange>(), splitAtMidnight(5, 5, zone))
    }
}
