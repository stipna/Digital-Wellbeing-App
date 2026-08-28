package com.stephan.screenlock.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.ui.screens.paywall.PaywallScreen
import com.stephan.screenlock.util.TrialStatus

/**
 * Reaktiver Wrapper um den NavHost. Setzt firstInstallTimestamp beim ersten
 * Rendern und ersetzt content() durch PaywallScreen(), sobald der Trial
 * abgelaufen ist und kein Lifetime-Kauf vorliegt. Siehe claude/project-setup.md.
 */
@Composable
fun PremiumGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val settingsRepository = remember { SettingsRepository(context) }

    LaunchedEffect(Unit) {
        settingsRepository.setFirstInstallTimestampIfUnset(System.currentTimeMillis())
    }

    val firstInstallTimestamp by settingsRepository.firstInstallTimestamp.collectAsState(initial = 0L)
    val lifetimeUnlocked by settingsRepository.isLifetimeUnlocked.collectAsState(initial = false)
    val trialExpired = TrialStatus.isTrialExpired(firstInstallTimestamp)

    if (trialExpired && !lifetimeUnlocked) {
        PaywallScreen()
    } else {
        content()
    }
}
