package com.stephan.screenlock.data.repository

import com.stephan.screenlock.data.local.dao.AppLimitDao
import com.stephan.screenlock.data.local.dao.BypassEventDao
import com.stephan.screenlock.data.local.dao.UsageSessionDao
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class AppWeeklyUsage(
    val packageName: String,
    val dailyMinutes: List<Float>, // Laenge 7, luecklos (Tage ohne Session = 0f)
    val totalMinutes: Float,
    val previousWeekTotalMinutes: Float,
    val dailyLimitMinutes: Int?
)

enum class WeekTrend { UP, DOWN, FLAT }

fun AppWeeklyUsage.trend(): WeekTrend = trendFor(totalMinutes, previousWeekTotalMinutes)

fun AppWeeklyUsage.trendPercent(): Float = trendPercentFor(totalMinutes, previousWeekTotalMinutes)

private fun trendFor(current: Float, previous: Float): WeekTrend {
    val diff = current - previous
    return when {
        diff > 1f -> WeekTrend.UP
        diff < -1f -> WeekTrend.DOWN
        else -> WeekTrend.FLAT
    }
}

private fun trendPercentFor(current: Float, previous: Float): Float =
    if (previous <= 0f) 0f else ((current - previous) / previous) * 100f

/** Home-Ring (3b): heutige Summe ueber alle limitierten Apps gegen die Summe ihrer Einzellimits. */
data class DailySummary(val todayMinutes: Float, val limitMinutesSum: Int)

data class TopAppUsage(val packageName: String, val todayMinutes: Float, val limitMinutes: Int)

/** Statistik-Hero + Wochendiagramm (3c): ueber ALLE erfassten Apps aggregiert. */
data class WeekAggregate(
    val dailyTotals: List<Float>, // Laenge 7, 0=vor 6 Tagen...6=heute, summiert ueber alle Apps
    val totalMinutes: Float,
    val previousWeekTotalMinutes: Float,
    val exceededDayIndices: Set<Int> // Index 0..6: an diesem Tag hat irgendeine limitierte App ihr Limit ueberschritten
)

fun WeekAggregate.trend(): WeekTrend = trendFor(totalMinutes, previousWeekTotalMinutes)
fun WeekAggregate.trendPercent(): Float = trendPercentFor(totalMinutes, previousWeekTotalMinutes)

data class AppMonthlyUsage(
    val packageName: String,
    val avgMinutesPerDay: Float,
    val previousAvgMinutesPerDay: Float
)

fun AppMonthlyUsage.trend(): WeekTrend = trendFor(avgMinutesPerDay, previousAvgMinutesPerDay)

/**
 * Eine Zeile fuer 3g (Gewohnheiten & Streak). Es gibt in diesem Projekt
 * keine eigene "Habit"-Entitaet — eine Gewohnheit ist hier ein Zeitlimit,
 * das eingehalten wird. streakDays zaehlt wie currentStreakDays(), aber nur
 * fuer DIESE eine App statt fuer "irgendein Limit ueberschritten".
 */
data class HabitRow(val packageName: String, val limitMinutes: Int, val doneToday: Boolean, val streakDays: Int)

/** 3i Wochenbericht. headline/insights sind generierte Kopie, siehe WeeklyReportViewModel. */
data class WeeklyReport(
    val totalMinutes: Float,
    val deltaMinutes: Float,
    val unlocks: Int,
    val deltaUnlocks: Int,
    val daysWithinLimit: Int,
    val dayMarks: List<Boolean>, // Laenge 7, true = an diesem Tag kein Limit ueberschritten
    val exceededDayIndices: Set<Int>
)

/**
 * Rollierendes 7-Tage-Fenster + Vorwoche + Streak, alle aus einer
 * gemeinsamen 60-Tage-Flow-Query (getDailyUsageSince) gemaess
 * claude/project-setup.md.
 */
class StatisticsRepository(
    private val usageSessionDao: UsageSessionDao,
    private val appLimitDao: AppLimitDao,
    private val bypassEventDao: BypassEventDao
) {
    companion object {
        const val HISTORY_WINDOW_DAYS = 60
        const val MONTH_WINDOW_DAYS = 30
    }

    // packageName -> (Tag "yyyy-MM-dd" -> Minuten) zusammen mit den aktuellen Limits.
    private val bucketedData: Flow<Pair<Map<String, Map<String, Float>>, Map<String, Int>>> =
        combine(
            usageSessionDao.getDailyUsageSince(windowStartMillis()),
            appLimitDao.getAll()
        ) { rows, limits ->
            val byPackage = rows.groupBy { it.packageName }
                .mapValues { (_, rowsForPackage) -> rowsForPackage.associate { it.day to it.minutes } }
            val limitByPackage = limits.associate { it.packageName to it.dailyLimitMinutes }
            byPackage to limitByPackage
        }

    fun weeklyUsage(): Flow<List<AppWeeklyUsage>> = bucketedData.map { (byPackage, limits) ->
        byPackage.map { (packageName, dayMinutes) ->
            val dailyMinutes = (6 downTo 0).map { offset -> dayMinutes[dayString(offset)] ?: 0f }
            val previousWeekTotal = (13 downTo 7)
                .sumOf { offset -> (dayMinutes[dayString(offset)] ?: 0f).toDouble() }
                .toFloat()
            AppWeeklyUsage(
                packageName = packageName,
                dailyMinutes = dailyMinutes,
                totalMinutes = dailyMinutes.sum(),
                previousWeekTotalMinutes = previousWeekTotal,
                dailyLimitMinutes = limits[packageName]
            )
        }
    }

    // Zaehlt rueckwaerts ab gestern (heutiger, noch laufender Tag zaehlt nicht mit),
    // bis ein Tag gefunden wird, an dem irgendeine limitierte App ihr Limit ueberschritten hat.
    fun currentStreakDays(): Flow<Int> = bucketedData.map { (byPackage, limits) ->
        var streak = 0
        var offset = 1
        while (offset <= HISTORY_WINDOW_DAYS) {
            val day = dayString(offset)
            val anyExceeded = limits.any { (packageName, limitMinutes) ->
                (byPackage[packageName]?.get(day) ?: 0f) > limitMinutes
            }
            if (anyExceeded) break
            streak++
            offset++
        }
        streak
    }

    fun todaySummary(): Flow<DailySummary> = bucketedData.map { (byPackage, limits) ->
        val today = dayString(0)
        val todayMinutes = limits.keys.sumOf { pkg -> (byPackage[pkg]?.get(today) ?: 0f).toDouble() }.toFloat()
        DailySummary(todayMinutes = todayMinutes, limitMinutesSum = limits.values.sum())
    }

    fun topLimitedAppsToday(limit: Int = 3): Flow<List<TopAppUsage>> = bucketedData.map { (byPackage, limits) ->
        val today = dayString(0)
        limits.map { (packageName, limitMinutes) ->
            TopAppUsage(packageName, byPackage[packageName]?.get(today) ?: 0f, limitMinutes)
        }.sortedByDescending { it.todayMinutes }.take(limit)
    }

    fun weekAggregate(): Flow<WeekAggregate> = bucketedData.map { (byPackage, limits) ->
        val dailyTotals = (6 downTo 0).map { offset ->
            val day = dayString(offset)
            byPackage.values.sumOf { (it[day] ?: 0f).toDouble() }.toFloat()
        }
        val previousWeekTotal = (13 downTo 7).sumOf { offset ->
            val day = dayString(offset)
            byPackage.values.sumOf { (it[day] ?: 0f).toDouble() }
        }.toFloat()
        val exceededDayIndices = (0..6).filter { index ->
            val offset = 6 - index
            val day = dayString(offset)
            limits.any { (packageName, limitMinutes) -> (byPackage[packageName]?.get(day) ?: 0f) > limitMinutes }
        }.toSet()
        WeekAggregate(
            dailyTotals = dailyTotals,
            totalMinutes = dailyTotals.sum(),
            previousWeekTotalMinutes = previousWeekTotal,
            exceededDayIndices = exceededDayIndices
        )
    }

    fun habitRows(limit: Int = 3): Flow<List<HabitRow>> = bucketedData.map { (byPackage, limits) ->
        limits.entries.take(limit).map { (packageName, limitMinutes) ->
            val dayMinutes = byPackage[packageName] ?: emptyMap()
            var streak = 0
            var offset = 1
            while (offset <= HISTORY_WINDOW_DAYS) {
                if ((dayMinutes[dayString(offset)] ?: 0f) > limitMinutes) break
                streak++
                offset++
            }
            val todayMinutes = dayMinutes[dayString(0)] ?: 0f
            HabitRow(packageName, limitMinutes, todayMinutes <= limitMinutes, streak)
        }
    }

    fun weeklyReport(): Flow<WeeklyReport> = combine(
        weekAggregate(),
        bypassEventDao.countBetween(weekStartMillis(0), weekStartMillis(-1)),
        bypassEventDao.countBetween(weekStartMillis(1), weekStartMillis(0))
    ) { aggregate, unlocksThisWeek, unlocksLastWeek ->
        val dayMarks = (0..6).map { it !in aggregate.exceededDayIndices }
        WeeklyReport(
            totalMinutes = aggregate.totalMinutes,
            deltaMinutes = aggregate.totalMinutes - aggregate.previousWeekTotalMinutes,
            unlocks = unlocksThisWeek,
            deltaUnlocks = unlocksThisWeek - unlocksLastWeek,
            daysWithinLimit = dayMarks.count { it },
            dayMarks = dayMarks,
            exceededDayIndices = aggregate.exceededDayIndices
        )
    }

    // weeksAgo=0 -> Start des rollierenden 7-Tage-Fensters (vor 6 Tagen, lokale Mitternacht),
    // weeksAgo=1 -> ein Fenster davor, weeksAgo=-1 -> "jetzt" (Fensterende, exklusiv).
    private fun weekStartMillis(weeksAgo: Int): Long =
        LocalDate.now()
            .minusDays((6 + weeksAgo * 7).toLong())
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    fun monthlyUsage(): Flow<List<AppMonthlyUsage>> = bucketedData.map { (byPackage, _) ->
        byPackage.map { (packageName, dayMinutes) ->
            val currentTotal = (0 until MONTH_WINDOW_DAYS)
                .sumOf { offset -> (dayMinutes[dayString(offset)] ?: 0f).toDouble() }
                .toFloat()
            val previousTotal = (MONTH_WINDOW_DAYS until MONTH_WINDOW_DAYS * 2)
                .sumOf { offset -> (dayMinutes[dayString(offset)] ?: 0f).toDouble() }
                .toFloat()
            AppMonthlyUsage(
                packageName = packageName,
                avgMinutesPerDay = currentTotal / MONTH_WINDOW_DAYS,
                previousAvgMinutesPerDay = previousTotal / MONTH_WINDOW_DAYS
            )
        }
    }

    private fun windowStartMillis(): Long =
        LocalDate.now()
            .minusDays(HISTORY_WINDOW_DAYS.toLong())
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    private fun dayString(offsetFromToday: Int): String =
        LocalDate.now().minusDays(offsetFromToday.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
}
