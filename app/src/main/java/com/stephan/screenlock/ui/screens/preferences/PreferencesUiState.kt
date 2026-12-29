package com.stephan.screenlock.ui.screens.preferences

import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.ui.theme.ScreenLockPalette

data class PreferencesUiState(
    val countdownSeconds: Int = SettingsRepository.DEFAULT_COUNTDOWN_SECONDS,
    val bypassAllowed: Boolean = true,
    val palette: ScreenLockPalette = ScreenLockPalette.Default
)
