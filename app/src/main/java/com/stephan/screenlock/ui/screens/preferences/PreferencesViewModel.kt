package com.stephan.screenlock.ui.screens.preferences

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.ui.theme.ScreenLockPalette
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 3j Einstellungen: Reflexion, Darstellung (Palette), System & Berechtigungen. */
class PreferencesViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    val uiState: StateFlow<PreferencesUiState> = combine(
        settingsRepository.countdownSeconds,
        settingsRepository.bypassAllowed,
        settingsRepository.palette
    ) { countdown, bypassAllowed, palette ->
        PreferencesUiState(countdownSeconds = countdown, bypassAllowed = bypassAllowed, palette = palette)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PreferencesUiState())

    fun onCountdownSecondsChanged(seconds: Int) {
        viewModelScope.launch { settingsRepository.setCountdownSeconds(seconds) }
    }

    fun onBypassAllowedChanged(allowed: Boolean) {
        viewModelScope.launch { settingsRepository.setBypassAllowed(allowed) }
    }

    fun onPaletteSelected(palette: ScreenLockPalette) {
        viewModelScope.launch { settingsRepository.setPalette(palette) }
    }
}
