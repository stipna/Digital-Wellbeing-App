package com.stephan.screenlock.ui.screens.lock

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.local.entity.BypassEventEntity
import com.stephan.screenlock.data.repository.SettingsRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LockScreenUiState(
    val countdownSeconds: Int = SettingsRepository.DEFAULT_COUNTDOWN_SECONDS,
    val bypassAllowed: Boolean = true,
    val bypassGraceMinutes: Int = SettingsRepository.DEFAULT_BYPASS_GRACE_MINUTES,
    val isReady: Boolean = false,
    val secondsRemaining: Int = countdownSeconds
) {
    val countdownFinished: Boolean get() = isReady && secondsRemaining == 0
}

/**
 * Liest Countdown-Dauer + Bypass-Einstellungen aus SettingsRepository.
 * Der frei rotierende Motivationstext (fruehere Version dieses Screens) ist
 * mit 3f durch die feste Kopie + auswaehlbare Gruende ersetzt worden — siehe
 * LockScreen.kt. SettingsRepository.DEFAULT_MOTIVATION_TEXTS bleibt fuer
 * eine moegliche spaetere Verwendung (z.B. 3h Atem-Session) unangetastet.
 */
class LockScreenViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val bypassEventDao = AppDatabase.getInstance(application).bypassEventDao()

    private val _uiState = MutableStateFlow(LockScreenUiState())
    val uiState: StateFlow<LockScreenUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val countdown = settingsRepository.countdownSeconds.first()
            val bypassAllowed = settingsRepository.bypassAllowed.first()
            val bypassGraceMinutes = settingsRepository.bypassGraceMinutes.first()
            _uiState.value = LockScreenUiState(
                countdownSeconds = countdown,
                bypassAllowed = bypassAllowed,
                bypassGraceMinutes = bypassGraceMinutes,
                isReady = true
            )
            countdown(countdown).collect { remaining ->
                _uiState.update { it.copy(secondsRemaining = remaining) }
            }
        }
    }

    /**
     * Zaehlt als "Entsperrt"-Event fuer 3i (Wochenbericht) — jedes Mal, wenn
     * der Reflexionsbildschirm verlassen und die App tatsaechlich geoeffnet
     * wird ("Trotzdem öffnen" ebenso wie "Weiter zur App"), siehe
     * LockScreen.continueAction.
     */
    fun onBypassed(packageName: String) {
        viewModelScope.launch {
            // Der Sperrbildschirm schliesst sofort danach und wuerde das Schreiben abbrechen.
            withContext(NonCancellable) {
                bypassEventDao.insert(BypassEventEntity(packageName = packageName, timestamp = System.currentTimeMillis()))
            }
        }
    }
}
