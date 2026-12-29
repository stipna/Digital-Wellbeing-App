package com.stephan.screenlock.ui.screens.habits

import com.stephan.screenlock.data.repository.DayMark
import com.stephan.screenlock.data.repository.HabitRow
import com.stephan.screenlock.domain.model.InstalledApp

data class HabitsUiState(
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val weekMarks: List<DayMark> = List(7) { DayMark.NOT_TRACKED }, // Laenge 7, 0=vor 6 Tagen...6=heute
    val habits: List<HabitRow> = emptyList(),
    val installedAppsByPackage: Map<String, InstalledApp> = emptyMap()
)
