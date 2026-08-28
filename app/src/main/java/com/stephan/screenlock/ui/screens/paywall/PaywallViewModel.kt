package com.stephan.screenlock.ui.screens.paywall

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.util.TrialStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Schreibt isLifetimeUnlocked = true erst NACH Verifikation + Acknowledgement,
 * nie direkt aus der UI. Siehe claude/project-setup.md.
 *
 * BillingRepository-Anbindung (launchPurchaseFlow, restoreExistingPurchases)
 * bewusst noch nicht verdrahtet — zurueckgestellt, bis Play-Console-Produkt-ID
 * + RSA-Lizenzschluessel vorliegen (siehe fruehere Absprache). Preis
 * "4,99 €" ist der abgestimmte Platzhalter, kommt nicht live von Play.
 */
class PaywallViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)

    val uiState: StateFlow<PaywallUiState> = settingsRepository.firstInstallTimestamp
        .map { firstInstall -> PaywallUiState(remainingTrialDays = TrialStatus.remainingTrialDays(firstInstall)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PaywallUiState())
}
