package com.stephan.screenlock.ui.screens.statistics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.repository.InstalledAppsRepository
import com.stephan.screenlock.data.repository.StatisticsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * 3c Statistik: Wochen-Aggregat (Hero + Balkendiagramm, summiert ueber alle
 * Apps mit aufgezeichneter Nutzung) + Monats-Uebersicht pro App fuer den Woche/Monat-Umschalter.
 * Siehe docs/project-setup.md und design_handoff_screenlock_glas/README.md.
 */
class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val statisticsRepository = StatisticsRepository(database.usageSessionDao(), database.appLimitDao(), database.bypassEventDao())
    private val installedApps = InstalledAppsRepository(application).appsByPackage

    val uiState: StateFlow<StatisticsUiState> = combine(
        statisticsRepository.weekAggregate(),
        statisticsRepository.weeklyUsage(),
        statisticsRepository.monthAggregate(),
        statisticsRepository.monthlyUsage()
    ) { weekAggregate, weeklyUsage, monthAggregate, monthlyUsage ->
        StatisticsUiState(
            weekAggregate = weekAggregate,
            monthAggregate = monthAggregate,
            weeklyUsage = weeklyUsage,
            monthlyUsage = monthlyUsage
        )
    }.combine(installedApps) { state, apps ->
        state.copy(installedAppsByPackage = apps)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatisticsUiState())
}
