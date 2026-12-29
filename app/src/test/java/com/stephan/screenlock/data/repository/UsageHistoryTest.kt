package com.stephan.screenlock.data.repository

import com.stephan.screenlock.data.local.dao.DailyUsageRow
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageHistoryTest {
    private val today = LocalDate.of(2026, 3, 10)

    private fun row(app: String, daysAgo: Long, minutes: Float) =
        DailyUsageRow(app, today.minusDays(daysAgo).toString(), minutes)

    private fun history(limits: Map<String, Int>, vararg rows: DailyUsageRow) =
        UsageHistory(rows.toList(), limits, today)

    @Test
    fun `Serie zaehlt ab gestern bis zum erreichten Limit`() {
        val history = history(mapOf("a" to 30), row("a", 5, 10f), row("a", 4, 30f), row("a", 2, 29f), row("a", 0, 90f))
        assertEquals(3, history.streakDays())
    }

    @Test
    fun `Serie beginnt fruehestens am ersten aufgezeichneten Tag`() {
        assertEquals(2, history(mapOf("a" to 30), row("a", 2, 10f)).streakDays())
        assertEquals(0, history(mapOf("a" to 30)).streakDays())
    }

    @Test
    fun `Ohne Limits gibt es keine Serie`() {
        assertEquals(0, history(emptyMap(), row("a", 5, 10f)).streakDays())
    }

    @Test
    fun `Serie je App ignoriert andere Apps`() {
        val history = history(mapOf("a" to 30, "b" to 30), row("a", 3, 5f), row("b", 1, 40f))
        assertEquals(0, history.streakDays())
        assertEquals(mapOf("a" to 3, "b" to 0), history.habitRows().associate { it.packageName to it.streakDays })
    }

    @Test
    fun `Limit gilt ab der angezeigten Minute als erreicht`() {
        assertTrue(UsageHistory.isLimitReached(30f, 30))
        assertTrue(UsageHistory.isLimitReached(29.7f, 30))
        assertFalse(UsageHistory.isLimitReached(29.4f, 30))
    }

    @Test
    fun `Wochensummen trennen laufende Woche und Vorwoche`() {
        val week = history(mapOf("a" to 60), row("a", 0, 10f), row("a", 6, 20f), row("a", 7, 40f), row("a", 13, 5f), row("a", 14, 99f))
            .weekAggregate()
        assertEquals(listOf(20f, 0f, 0f, 0f, 0f, 0f, 10f), week.dailyTotals)
        assertEquals(30f, week.totalMinutes, 0f)
        assertEquals(45f, week.previousTotalMinutes!!, 0f)
    }

    @Test
    fun `Ohne Vorwoche gibt es keinen Vergleich und keine Wertung frueherer Tage`() {
        val week = history(mapOf("a" to 15), row("a", 1, 20f), row("a", 0, 10f)).weekAggregate()
        assertNull(week.previousTotalMinutes)
        assertEquals(List(5) { DayMark.NOT_TRACKED } + DayMark.LIMIT_REACHED + DayMark.KEPT, week.dayMarks)
    }

    @Test
    fun `Monat mittelt ueber 30 Tage`() {
        val history = history(emptyMap(), row("a", 0, 60f), row("a", 29, 30f), row("a", 30, 45f))
        assertEquals(3f, history.monthlyUsage().single().avgMinutesPerDay, 0.001f)
        assertEquals(MonthAggregate(90f, 45f), history.monthAggregate())
    }

    @Test
    fun `Prozentwert braucht einen Vergleichswert`() {
        assertEquals(-18, percentChange(82f, 100f))
        assertNull(percentChange(50f, 0f))
        assertNull(percentChange(50f, null))
    }
}
