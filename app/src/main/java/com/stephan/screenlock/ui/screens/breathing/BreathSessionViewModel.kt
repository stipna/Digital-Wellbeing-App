package com.stephan.screenlock.ui.screens.breathing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class BreathPhase(val label: String) {
    INHALE("Einatmen"),
    HOLD_FULL("Halten"),
    EXHALE("Ausatmen"),
    HOLD_EMPTY("Halten")
}

private const val PHASE_SECONDS = 4
private const val TOTAL_SECONDS = 5 * 60

data class BreathSessionUiState(
    val phase: BreathPhase = BreathPhase.INHALE,
    val phaseSecond: Int = PHASE_SECONDS,
    val elapsedSeconds: Int = 0,
    val totalSeconds: Int = TOTAL_SECONDS,
    val soundOn: Boolean = false,
    val paused: Boolean = false,
    val finished: Boolean = false
)

/**
 * 3h Atem-Session — neuer Screen, keine Repo-Entsprechung (README). 4-4-4-4
 * Box-Breathing, rein clientseitig getaktet (kein persistierter State, keine
 * Historie), 5 Minuten Gesamtdauer. soundOn ist ein reiner UI-Schalter ohne
 * tatsaechliche Audioausgabe — es gibt in diesem Projekt keine Sound-Assets/
 * -Infrastruktur; TODO fuer eine spaetere Stufe.
 */
class BreathSessionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BreathSessionUiState())
    val uiState: StateFlow<BreathSessionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val phases = listOf(BreathPhase.INHALE, BreathPhase.HOLD_FULL, BreathPhase.EXHALE, BreathPhase.HOLD_EMPTY)
            var phaseIndex = 0
            var phaseSecond = PHASE_SECONDS
            var elapsed = 0
            while (isActive && elapsed < TOTAL_SECONDS) {
                delay(1000)
                if (_uiState.value.paused) continue
                elapsed++
                phaseSecond--
                if (phaseSecond <= 0) {
                    phaseIndex = (phaseIndex + 1) % phases.size
                    phaseSecond = PHASE_SECONDS
                }
                _uiState.value = _uiState.value.copy(
                    phase = phases[phaseIndex],
                    phaseSecond = phaseSecond,
                    elapsedSeconds = elapsed
                )
            }
            _uiState.value = _uiState.value.copy(finished = true)
        }
    }

    fun onTogglePause() {
        _uiState.value = _uiState.value.copy(paused = !_uiState.value.paused)
    }

    fun onToggleSound() {
        _uiState.value = _uiState.value.copy(soundOn = !_uiState.value.soundOn)
    }
}
