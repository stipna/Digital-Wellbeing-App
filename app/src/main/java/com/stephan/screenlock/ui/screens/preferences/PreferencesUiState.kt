package com.stephan.screenlock.ui.screens.preferences

import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.ui.theme.ScreenLockPalette
import com.stephan.screenlock.util.TrialStatus

data class PreferencesUiState(
    val countdownSeconds: Int = SettingsRepository.DEFAULT_COUNTDOWN_SECONDS,
    val bypassAllowed: Boolean = true,
    val palette: ScreenLockPalette = ScreenLockPalette.Nocturne,
    val remainingTrialDays: Int = TrialStatus.TRIAL_DURATION_DAYS,
    val isLifetimeUnlocked: Boolean = false
)
