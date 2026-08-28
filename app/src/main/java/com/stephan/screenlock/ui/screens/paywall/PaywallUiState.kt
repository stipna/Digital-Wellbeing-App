package com.stephan.screenlock.ui.screens.paywall

data class PaywallUiState(
    val formattedPrice: String = "4,99 €",
    val remainingTrialDays: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
