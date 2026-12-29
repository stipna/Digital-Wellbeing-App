package com.stephan.screenlock.data.repository

import com.stephan.screenlock.data.local.dao.DailyUsageRow
import java.time.LocalDate
import kotlin.math.roundToInt

enum class DayMark { KEPT, LIMIT_REACHED, NOT_TRACKED }

/**
 * Tagesminuten je App samt aktuellen Limits, ausgewertet zum Tag [today].
 * Reine Berechnung ohne Room, damit sie testbar bleibt.
 *
 * Fruehere Limits sind nicht gespeichert, daher gilt das heutige Limit auch
 * fuer vergangene Tage.
 */
class UsageHistory(rows: List<DailyUsageRow>, private val limits: Map<String, Int>, private val today: LocalDate) {

    private val minutesByApp: Map<String, Map<LocalDate, Float>> = rows.groupBy { it.packageName }
        .mapValues { (_, appRows) -> appRows.associate { LocalDate.parse(it.day) to it.minutes } }

    private val firstDay: LocalDate? = rows.minOfOrNull { it.day }?.let(LocalDate::parse)

    fun minutes(packageName: String, daysAgo: Int): Float =
        minutesByApp[packageName]?.get(today.minusDays(daysAgo.toLong())) ?: 0f

    private fun total(daysAgo: Int): Float = minutesByApp.keys.map { minutes(it, daysAgo) }.sum()

    private fun total(packageName: String, daysAgo: IntRange): Float = daysAgo.map { minutes(packageName, it) }.sum()

    /** Tage vor der ersten Aufzeichnung und ohne Limit zaehlen weder als eingehalten noch als verfehlt. */
    fun dayMark(daysAgo: Int, packages: Set<String> = limits.keys): DayMark {
        val firstDay = firstDay
        val day = today.minusDays(daysAgo.toLong())
        return when {
            packages.isEmpty() || firstDay == null || day < firstDay -> DayMark.NOT_TRACKED
            packages.any { app -> limits[app]?.let { isLimitReached(minutes(app, daysAgo), it) } == true } -> DayMark.LIMIT_REACHED
            else -> DayMark.KEPT
        }
    }

    /** Ab gestern rueckwaerts. Der laufende Tag kann das Limit noch erreichen. */
    fun streakDays(packages: Set<String> = limits.keys): Int =
        generateSequence(1) { it + 1 }.takeWhile { dayMark(it, packages) == DayMark.KEPT }.count()

    fun todaySummary() = DailySummary(
        todayMinutes = limits.keys.map { minutes(it, 0) }.sum(),
        limitMinutesSum = limits.values.sum()
    )

    fun topLimitedAppsToday(count: Int): List<TopAppUsage> =
        limits.map { (app, limit) -> TopAppUsage(app, minutes(app, 0), limit) }
            .sortedByDescending { it.todayMinutes }
            .take(count)

    fun habitRows(): List<HabitRow> = limits.map { (app, limit) ->
        HabitRow(app, limit, !isLimitReached(minutes(app, 0), limit), streakDays(setOf(app)))
    }

    fun weeklyUsage(): List<AppWeeklyUsage> = minutesByApp.keys.map { app ->
        val daily = WEEK.map { minutes(app, it) }
        AppWeeklyUsage(app, daily, daily.sum(), limits[app])
    }.filter { it.totalMinutes > 0f }.sortedByDescending { it.totalMinutes }

    fun weekAggregate(): WeekAggregate {
        val daily = WEEK.map { total(it) }
        return WeekAggregate(
            dailyTotals = daily,
            totalMinutes = daily.sum(),
            previousTotalMinutes = PREVIOUS_WEEK.map { total(it) }.sum().takeIf { hasDataBefore(WEEK.count()) },
            dayMarks = WEEK.map { dayMark(it) }
        )
    }

    fun monthlyUsage(): List<AppMonthlyUsage> = minutesByApp.keys.map { app ->
        AppMonthlyUsage(app, total(app, MONTH) / MONTH.count())
    }.filter { it.avgMinutesPerDay > 0f }.sortedByDescending { it.avgMinutesPerDay }

    fun monthAggregate() = MonthAggregate(
        totalMinutes = MONTH.map { total(it) }.sum(),
        previousTotalMinutes = PREVIOUS_MONTH.map { total(it) }.sum().takeIf { hasDataBefore(MONTH.count()) }
    )

    private fun hasDataBefore(days: Int): Boolean = firstDay != null && firstDay <= today.minusDays(days.toLong())

    companion object {
        private val WEEK = 6 downTo 0
        private val PREVIOUS_WEEK = 7..13
        private val MONTH = 0..29
        private val PREVIOUS_MONTH = 30..59

        /** Auf ganze Minuten, wie angezeigt. Beim Limit greift die Sperre, exakte Sekunden schwanken. */
        fun isLimitReached(minutes: Float, limitMinutes: Int): Boolean = minutes.roundToInt() >= limitMinutes
    }
}

/** null ohne Vergleichszeitraum. */
fun percentChange(current: Float, previous: Float?): Int? =
    if (previous == null || previous <= 0f) null else ((current - previous) / previous * 100f).roundToInt()
