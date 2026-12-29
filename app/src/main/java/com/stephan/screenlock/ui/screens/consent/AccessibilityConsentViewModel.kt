package com.stephan.screenlock.ui.screens.consent

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.repository.SettingsRepository
import kotlinx.coroutines.launch

class AccessibilityConsentViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepository = SettingsRepository(application)

    /** [onSaved] laeuft erst nach dem Speichern, die Einstellungen oeffnen sich nie ohne Zustimmung. */
    fun onAgree(onSaved: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.setAccessibilityConsent(true)
            onSaved()
        }
    }
}
