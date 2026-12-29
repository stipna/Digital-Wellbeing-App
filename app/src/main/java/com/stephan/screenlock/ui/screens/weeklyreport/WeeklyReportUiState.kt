package com.stephan.screenlock.ui.screens.weeklyreport

import com.stephan.screenlock.data.repository.DayMark
import com.stephan.screenlock.data.repository.WeeklyReport

data class Insight(val title: String, val body: String)

data class WeeklyReportUiState(
    val rangeLabel: String = "",
    val headline: String = "",
    val report: WeeklyReport = WeeklyReport(0f, null, 0, null, List(7) { DayMark.NOT_TRACKED }),
    val insights: List<Insight> = emptyList()
)
