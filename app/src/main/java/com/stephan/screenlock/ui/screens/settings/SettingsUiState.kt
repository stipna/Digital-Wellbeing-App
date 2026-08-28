package com.stephan.screenlock.ui.screens.settings

import com.stephan.screenlock.data.local.entity.AppLimit
import com.stephan.screenlock.domain.model.InstalledApp

enum class AppControlMode { NONE, BLOCKED, LIMITED }

data class SettingsUiState(
    val installedApps: List<InstalledApp> = emptyList(),
    val blockedPackages: Set<String> = emptySet(),
    val limits: List<AppLimit> = emptyList()
)

fun SettingsUiState.modeFor(packageName: String): AppControlMode = when {
    packageName in blockedPackages -> AppControlMode.BLOCKED
    limits.any { it.packageName == packageName } -> AppControlMode.LIMITED
    else -> AppControlMode.NONE
}
