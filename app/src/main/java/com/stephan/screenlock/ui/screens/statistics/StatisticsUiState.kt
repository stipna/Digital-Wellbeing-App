package com.stephan.screenlock.ui.screens.statistics

import com.stephan.screenlock.data.repository.AppMonthlyUsage
import com.stephan.screenlock.data.repository.AppWeeklyUsage
import com.stephan.screenlock.data.repository.WeekAggregate
import com.stephan.screenlock.domain.model.InstalledApp

enum class StatsPeriod { WEEK, MONTH }

data class StatisticsUiState(
    val weekAggregate: WeekAggregate = WeekAggregate(List(7) { 0f }, 0f, 0f, emptySet()),
    val topWeeklyApps: List<AppWeeklyUsage> = emptyList(),
    val monthlyUsage: List<AppMonthlyUsage> = emptyList(),
    val installedAppsByPackage: Map<String, InstalledApp> = emptyMap()
)
