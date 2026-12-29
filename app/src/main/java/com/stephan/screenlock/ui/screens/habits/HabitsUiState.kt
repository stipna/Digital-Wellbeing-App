package com.stephan.screenlock.ui.screens.habits

import com.stephan.screenlock.data.repository.HabitRow
import com.stephan.screenlock.domain.model.InstalledApp

data class HabitsUiState(
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val weekMarks: List<Boolean> = List(7) { false }, // Laenge 7, 0=vor 6 Tagen...6=heute
    val habits: List<HabitRow> = emptyList(),
    val installedAppsByPackage: Map<String, InstalledApp> = emptyMap()
)
