package com.stephan.screenlock.data.repository

import com.stephan.screenlock.data.local.dao.AppLimitDao
import com.stephan.screenlock.data.local.dao.BypassEventDao
import com.stephan.screenlock.data.local.dao.UsageSessionDao
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class AppWeeklyUsage(
    val packageName: String,
    val dailyMinutes: List<Float>, // Laenge 7, 0=vor 6 Tagen...6=heute
    val totalMinutes: Float,
    val dailyLimitMinutes: Int?
)

/** Home-Ring (3b): heutige Summe ueber alle limitierten Apps gegen die Summe ihrer Einzellimits. */
data class DailySummary(val todayMinutes: Float, val limitMinutesSum: Int)

data class TopAppUsage(val packageName: String, val todayMinutes: Float, val limitMinutes: Int)

/** Statistik-Hero und Wochendiagramm (3c), summiert ueber alle aufgezeichneten Apps. */
data class WeekAggregate(
    val dailyTotals: List<Float>, // Laenge 7, 0=vor 6 Tagen...6=heute
    val totalMinutes: Float,
    val previousTotalMinutes: Float?, // null = noch keine Vorwoche aufgezeichnet
    val dayMarks: List<DayMark> // Laenge 7
)

data class MonthAggregate(val totalMinutes: Float, val previousTotalMinutes: Float?)

data class AppMonthlyUsage(val packageName: String, val avgMinutesPerDay: Float)

/** 3g: Eine Gewohnheit ist hier ein Zeitlimit, das eingehalten wird. */
data class HabitRow(val packageName: String, val limitMinutes: Int, val doneToday: Boolean, val streakDays: Int)

/** 3i Wochenbericht. Differenzen sind null, solange es keine Vorwoche gibt. */
data class WeeklyReport(
    val totalMinutes: Float,
    val deltaMinutes: Float?,
    val unlocks: Int,
    val deltaUnlocks: Int?,
    val dayMarks: List<DayMark>
)

/** Verbindet Room mit der Auswertung in [UsageHistory]. */
class StatisticsRepository(
    usageSessionDao: UsageSessionDao,
    appLimitDao: AppLimitDao,
    private val bypassEventDao: BypassEventDao
) {
    private val history: Flow<UsageHistory> =
        combine(usageSessionDao.getDailyUsage(), appLimitDao.getAll()) { rows, limits ->
            UsageHistory(rows, limits.associate { it.packageName to it.dailyLimitMinutes }, LocalDate.now())
        }

    fun currentStreakDays(): Flow<Int> = history.map { it.streakDays() }
    fun todaySummary(): Flow<DailySummary> = history.map { it.todaySummary() }
    fun topLimitedAppsToday(limit: Int): Flow<List<TopAppUsage>> = history.map { it.topLimitedAppsToday(limit) }
    fun habitRows(): Flow<List<HabitRow>> = history.map { it.habitRows() }
    fun weeklyUsage(): Flow<List<AppWeeklyUsage>> = history.map { it.weeklyUsage() }
    fun weekAggregate(): Flow<WeekAggregate> = history.map { it.weekAggregate() }
    fun monthlyUsage(): Flow<List<AppMonthlyUsage>> = history.map { it.monthlyUsage() }
    fun monthAggregate(): Flow<MonthAggregate> = history.map { it.monthAggregate() }

    fun weeklyReport(): Flow<WeeklyReport> = combine(
        weekAggregate(),
        bypassEventDao.countBetween(startOfDay(daysAgo = 6), startOfDay(daysAgo = -1)),
        bypassEventDao.countBetween(startOfDay(daysAgo = 13), startOfDay(daysAgo = 6))
    ) { week, unlocks, previousUnlocks ->
        WeeklyReport(
            totalMinutes = week.totalMinutes,
            deltaMinutes = week.previousTotalMinutes?.let { week.totalMinutes - it },
            unlocks = unlocks,
            deltaUnlocks = week.previousTotalMinutes?.let { unlocks - previousUnlocks },
            dayMarks = week.dayMarks
        )
    }

    private fun startOfDay(daysAgo: Long): Long =
        LocalDate.now().minusDays(daysAgo).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
