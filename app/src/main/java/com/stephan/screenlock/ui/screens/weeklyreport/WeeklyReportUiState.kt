package com.stephan.screenlock.ui.screens.weeklyreport

data class Insight(val title: String, val body: String)

data class WeeklyReportUiState(
    val rangeLabel: String = "",
    val headline: String = "",
    val totalMinutes: Float = 0f,
    val deltaMinutes: Float = 0f,
    val unlocks: Int = 0,
    val deltaUnlocks: Int = 0,
    val daysWithinLimit: Int = 0,
    val dayMarks: List<Boolean> = List(7) { false },
    val exceededDayIndices: Set<Int> = emptySet(),
    val insights: List<Insight> = emptyList()
)
