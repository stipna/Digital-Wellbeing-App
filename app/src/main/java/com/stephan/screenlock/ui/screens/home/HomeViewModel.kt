package com.stephan.screenlock.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.repository.InstalledAppsRepository
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.data.repository.StatisticsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

/**
 * Fuer den Home-Ring (3b): da es kein globales Tagesbudget gibt, ist die
 * Summe der heutigen Nutzung ueber alle limitierten Apps gegen die Summe
 * ihrer Einzellimits das "Budget" — keine neue Einstellung, nur bestehende
 * Daten anders aggregiert (siehe StatisticsRepository.todaySummary()).
 *
 * Die Streak-Rekord-Speicherung (SettingsRepository.bestStreakDays) lag
 * bisher in StatisticsViewModel — da die Streak-Zahl auch auf Home
 * angezeigt wird, aktualisiert sie hier ebenfalls (zusaetzlich zu 3g
 * "Gewohnheiten & Streak", das denselben Wert anzeigt).
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val statisticsRepository = StatisticsRepository(database.usageSessionDao(), database.appLimitDao(), database.bypassEventDao())
    private val settingsRepository = SettingsRepository(application)
    private val installedApps = InstalledAppsRepository(application).appsByPackage

    val uiState: StateFlow<HomeUiState> = combine(
        statisticsRepository.todaySummary(),
        statisticsRepository.currentStreakDays(),
        statisticsRepository.topLimitedAppsToday(limit = 3)
    ) { summary, streak, topApps ->
        HomeUiState(
            todayMinutes = summary.todayMinutes,
            limitMinutesSum = summary.limitMinutesSum,
            currentStreakDays = streak,
            topApps = topApps
        )
    }.combine(installedApps) { state, apps ->
        state.copy(installedAppsByPackage = apps)
    }.combine(settingsRepository.accessibilityConsent) { state, consent ->
        state.copy(accessibilityConsent = consent)
    }.onEach { state ->
        settingsRepository.setBestStreakDaysIfHigher(state.currentStreakDays)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
