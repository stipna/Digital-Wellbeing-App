package com.stephan.screenlock.ui.screens.home

import com.stephan.screenlock.data.repository.TopAppUsage
import com.stephan.screenlock.domain.model.InstalledApp

data class HomeUiState(
    val accessibilityConsent: Boolean = true,
    val todayMinutes: Float = 0f,
    val limitMinutesSum: Int = 0,
    val currentStreakDays: Int = 0,
    val topApps: List<TopAppUsage> = emptyList(),
    val installedAppsByPackage: Map<String, InstalledApp> = emptyMap()
)
