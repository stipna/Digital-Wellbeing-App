package com.stephan.screenlock.ui.screens.weeklyreport

import com.stephan.screenlock.data.repository.WeeklyReport
import com.stephan.screenlock.ui.util.formatHoursAndMinutes
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

/**
 * Generierte Kopie fuer 3i (Wochenbericht) — README: "keep that generation
 * in one place and write it as copy, not as string templates with numbers
 * jammed in." Alle Varianten sind fertige deutsche Saetze, keine Zahlen im
 * Fliesstext ausser wo das Original-Design selbst Zahlen zeigt (Insights).
 */
object WeeklyReportCopy {

    fun rangeLabel(): String {
        val end = LocalDate.now()
        val start = end.minusDays(6)
        val monthName = end.format(DateTimeFormatter.ofPattern("MMMM", Locale.GERMAN))
        return if (start.month == end.month) {
            "${start.dayOfMonth}.–${end.dayOfMonth}. $monthName"
        } else {
            val startMonth = start.format(DateTimeFormatter.ofPattern("MMMM", Locale.GERMAN))
            "${start.dayOfMonth}. $startMonth – ${end.dayOfMonth}. $monthName"
        }
    }

    fun headline(report: WeeklyReport): String = when {
        report.daysWithinLimit == 7 -> "Deine bisher konsequenteste Woche"
        report.deltaMinutes <= -60f -> "Deine ruhigste Woche seit Langem"
        report.deltaMinutes < 0f -> "Eine ruhigere Woche als sonst"
        report.deltaMinutes > 60f -> "Eine unruhigere Woche als sonst"
        report.daysWithinLimit <= 3 -> "Eine fordernde Woche"
        else -> "Eine ausgeglichene Woche"
    }

    fun insights(report: WeeklyReport): List<Insight> {
        val timeInsight = Insight(
            title = timeInsightTitle(report),
            body = timeInsightBody(report)
        )
        val unlockInsight = Insight(
            title = unlockInsightTitle(report),
            body = unlockInsightBody(report)
        )
        return listOf(timeInsight, unlockInsight)
    }

    private fun timeInsightTitle(report: WeeklyReport): String = when {
        report.deltaMinutes < 0f -> "Weniger Bildschirmzeit"
        report.deltaMinutes > 0f -> "Mehr Bildschirmzeit"
        else -> "Gleichbleibende Bildschirmzeit"
    }

    private fun timeInsightBody(report: WeeklyReport): String {
        val total = formatHoursAndMinutes(report.totalMinutes)
        val delta = formatSignedHoursAndMinutes(report.deltaMinutes)
        return "$total insgesamt diese Woche, $delta im Vergleich zur Vorwoche."
    }

    private fun unlockInsightTitle(report: WeeklyReport): String = when {
        report.deltaUnlocks < 0 -> "Seltener entsperrt"
        report.deltaUnlocks > 0 -> "Häufiger entsperrt"
        else -> "Gleich oft entsperrt"
    }

    private fun unlockInsightBody(report: WeeklyReport): String {
        val deltaText = if (report.deltaUnlocks == 0) {
            "genau wie in der Vorwoche"
        } else {
            val sign = if (report.deltaUnlocks > 0) "+" else "−"
            "$sign${abs(report.deltaUnlocks)}× im Vergleich zur Vorwoche"
        }
        return "${report.unlocks}× diese Woche einen Reflexionsbildschirm bestätigt, $deltaText."
    }

    private fun formatSignedHoursAndMinutes(deltaMinutes: Float): String {
        val sign = if (deltaMinutes >= 0) "+" else "−"
        return "$sign${formatHoursAndMinutes(abs(deltaMinutes))}"
    }
}
