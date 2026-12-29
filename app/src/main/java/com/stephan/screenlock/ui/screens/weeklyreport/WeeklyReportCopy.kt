package com.stephan.screenlock.ui.screens.weeklyreport

import com.stephan.screenlock.data.repository.DayMark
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

    fun headline(report: WeeklyReport): String {
        val tracked = report.dayMarks.count { it != DayMark.NOT_TRACKED }
        val reached = report.dayMarks.count { it == DayMark.LIMIT_REACHED }
        val delta = report.deltaMinutes ?: 0f
        return when {
            tracked == 0 -> "Noch keine Daten für diese Woche"
            tracked == 7 && reached == 0 -> "Alle Limits eingehalten"
            delta <= -60f -> "Eine deutlich ruhigere Woche"
            delta < 0f -> "Eine ruhigere Woche als zuvor"
            delta > 60f -> "Eine unruhigere Woche als zuvor"
            reached >= 4 -> "Eine fordernde Woche"
            else -> "Eine ausgeglichene Woche"
        }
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

    private fun timeInsightTitle(report: WeeklyReport): String {
        val delta = report.deltaMinutes ?: 0f
        return when {
            report.deltaMinutes == null -> "Deine Bildschirmzeit"
            delta < 0f -> "Weniger Bildschirmzeit"
            delta > 0f -> "Mehr Bildschirmzeit"
            else -> "Gleichbleibende Bildschirmzeit"
        }
    }

    private fun timeInsightBody(report: WeeklyReport): String {
        val total = formatHoursAndMinutes(report.totalMinutes)
        val comparison = report.deltaMinutes?.let { "${formatSignedHoursAndMinutes(it)} im Vergleich zur Vorwoche" }
            ?: "der Vergleich startet nächste Woche"
        return "$total in Apps mit Zeitlimit, $comparison."
    }

    private fun unlockInsightTitle(report: WeeklyReport): String {
        val delta = report.deltaUnlocks ?: 0
        return when {
            report.deltaUnlocks == null -> "Bewusst geöffnet"
            delta < 0 -> "Seltener trotzdem geöffnet"
            delta > 0 -> "Häufiger trotzdem geöffnet"
            else -> "Gleich oft trotzdem geöffnet"
        }
    }

    private fun unlockInsightBody(report: WeeklyReport): String {
        val comparison = when (val delta = report.deltaUnlocks) {
            null -> "der Vergleich startet nächste Woche"
            0 -> "genau wie in der Vorwoche"
            else -> "${if (delta > 0) "+" else "−"}${abs(delta)}× im Vergleich zur Vorwoche"
        }
        return "${report.unlocks}× den Reflexionsbildschirm bestätigt, $comparison."
    }

    private fun formatSignedHoursAndMinutes(deltaMinutes: Float): String {
        val sign = if (deltaMinutes >= 0) "+" else "−"
        return "$sign${formatHoursAndMinutes(abs(deltaMinutes))}"
    }
}
