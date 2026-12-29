package com.stephan.screenlock.ui.screens.habits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.repository.InstalledAppsRepository
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.data.repository.StatisticsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * 3g Gewohnheiten & Streak. Es gibt keine eigene Habit-Entitaet in diesem
 * Projekt — "Neue Gewohnheit" (README) entfaellt daher wie schon
 * "App hinzufuegen" in 3e (siehe SettingsScreen-Kommentar); die drei Zeilen
 * zeigen stattdessen die bestehenden App-Zeitlimits (StatisticsRepository.
 * habitRows). Die Wochen-Quadrate kommen aus derselben exceededDayIndices-
 * Logik wie 3c/3i (WeekAggregate).
 */
class HabitsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val statisticsRepository = StatisticsRepository(database.usageSessionDao(), database.appLimitDao(), database.bypassEventDao())
    private val settingsRepository = SettingsRepository(application)
    private val installedApps = InstalledAppsRepository(application).appsByPackage

    val uiState: StateFlow<HabitsUiState> = combine(
        statisticsRepository.currentStreakDays(),
        settingsRepository.bestStreakDays,
        statisticsRepository.weekAggregate(),
        statisticsRepository.habitRows(limit = 3)
    ) { streak, bestStreak, weekAggregate, habits ->
        HabitsUiState(
            currentStreakDays = streak,
            bestStreakDays = bestStreak,
            weekMarks = (0..6).map { it !in weekAggregate.exceededDayIndices },
            habits = habits
        )
    }.combine(installedApps) { state, apps ->
        state.copy(installedAppsByPackage = apps)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitsUiState())
}
