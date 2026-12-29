package com.stephan.screenlock.ui.screens.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.repository.InstalledAppsRepository
import com.stephan.screenlock.domain.model.InstalledApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TOTAL_MS = 25 * 60 * 1000L
private const val TOTAL_ROUNDS = 4

data class FocusSessionUiState(
    val totalMs: Long = TOTAL_MS,
    val elapsedMs: Long = 0L,
    val round: Int = 1,
    val totalRounds: Int = TOTAL_ROUNDS,
    val started: Boolean = false,
    val paused: Boolean = false,
    val finished: Boolean = false,
    val blockedApps: List<InstalledApp> = emptyList()
)

/**
 * 3d Fokus läuft. "Gesperrte Apps bleiben zu" (Home-Karte) heisst: die
 * Fokus-Session sperrt selbst nichts zusaetzlich — sie zeigt nur die schon
 * ueber 3e konfigurierten gesperrten Apps als Erinnerung, waehrend
 * AppLockAccessibilityService wie immer weiterlaeuft. round/totalRounds
 * sind ein statischer Pomodoro-Hinweis (README "Runde 2 von 4") — es gibt
 * keine Mehrrunden-Planung/-Persistenz in diesem Projekt, daher zaehlt eine
 * Session als eine Runde von vier, ohne automatischen Rundenwechsel.
 *
 * started ist bewusst false beim ersten Composen — sowohl die Home-Karte
 * als auch der "Fokus"-Tab fuehren auf denselben Screen, und ein Timer, der
 * beim blossen Oeffnen des Tabs sofort lostickt, ist ueberraschendes
 * Verhalten (Nutzer-Feedback). Der Countdown startet erst nach onStart().
 */
class FocusSessionViewModel(application: Application) : AndroidViewModel(application) {

    private val blockedAppDao = AppDatabase.getInstance(application).blockedAppDao()
    private val blockedApps = combine(
        blockedAppDao.getAllPackageNames(),
        InstalledAppsRepository(application).appsByPackage
    ) { packages, apps -> packages.mapNotNull { apps[it] } }

    private val _elapsedMs = MutableStateFlow(0L)
    private val _started = MutableStateFlow(false)
    private val _paused = MutableStateFlow(false)
    private val _finished = MutableStateFlow(false)

    val uiState: StateFlow<FocusSessionUiState> = combine(
        _elapsedMs, _started, _paused, _finished, blockedApps
    ) { elapsedMs, started, paused, finished, blockedApps ->
        FocusSessionUiState(
            elapsedMs = elapsedMs,
            started = started,
            paused = paused,
            finished = finished,
            blockedApps = blockedApps
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FocusSessionUiState())

    init {
        viewModelScope.launch {
            while (isActive && _elapsedMs.value < TOTAL_MS) {
                delay(1000)
                if (!_started.value || _paused.value) continue
                _elapsedMs.value = (_elapsedMs.value + 1000).coerceAtMost(TOTAL_MS)
            }
            _finished.value = true
        }
    }

    fun onStart() {
        _started.value = true
    }

    fun onTogglePause() {
        _paused.value = !_paused.value
    }

    fun onEndSession() {
        _finished.value = true
    }
}
