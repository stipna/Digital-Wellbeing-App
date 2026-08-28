package com.stephan.screenlock.ui.screens.weeklyreport

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.repository.StatisticsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** 3i Wochenbericht — Datengrundlage aus StatisticsRepository.weeklyReport(), Kopie aus WeeklyReportCopy. */
class WeeklyReportViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val statisticsRepository = StatisticsRepository(database.usageSessionDao(), database.appLimitDao(), database.bypassEventDao())

    val uiState: StateFlow<WeeklyReportUiState> = statisticsRepository.weeklyReport().map { report ->
        WeeklyReportUiState(
            rangeLabel = WeeklyReportCopy.rangeLabel(),
            headline = WeeklyReportCopy.headline(report),
            totalMinutes = report.totalMinutes,
            deltaMinutes = report.deltaMinutes,
            unlocks = report.unlocks,
            deltaUnlocks = report.deltaUnlocks,
            daysWithinLimit = report.daysWithinLimit,
            dayMarks = report.dayMarks,
            exceededDayIndices = report.exceededDayIndices,
            insights = WeeklyReportCopy.insights(report)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WeeklyReportUiState())
}
