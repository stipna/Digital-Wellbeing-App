package com.stephan.screenlock.ui.screens.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.local.entity.AppLimit
import com.stephan.screenlock.data.local.entity.BlockedAppEntity
import com.stephan.screenlock.data.repository.InstalledAppsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val DEFAULT_LIMIT_MINUTES = 60

/** 3e Limits & Sperren — Reflexion/Darstellung/System sind mit 3j umgezogen (PreferencesViewModel). */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val blockedAppDao = AppDatabase.getInstance(application).blockedAppDao()
    private val appLimitDao = AppDatabase.getInstance(application).appLimitDao()
    private val installedAppsRepository = InstalledAppsRepository(application)

    private val installedApps = MutableStateFlow(installedAppsRepository.getInstalledApps())

    val uiState: StateFlow<SettingsUiState> = combine(
        installedApps,
        blockedAppDao.getAllPackageNames(),
        appLimitDao.getAll()
    ) { apps, blocked, limits ->
        SettingsUiState(installedApps = apps, blockedPackages = blocked.toSet(), limits = limits)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    /**
     * Aus/Sperren/Zeitlimit sind exklusiv: beim Wechsel wird die jeweils
     * andere Tabelle bereinigt, damit nie beides gleichzeitig fuer dieselbe
     * App existiert (Sperr-Liste gewinnt im AccessibilityService ohnehin
     * zuerst, aber inkonsistente Daten waeren verwirrend).
     */
    fun onModeChanged(packageName: String, mode: AppControlMode, limitMinutes: Int = DEFAULT_LIMIT_MINUTES) {
        viewModelScope.launch {
            when (mode) {
                AppControlMode.NONE -> {
                    blockedAppDao.delete(BlockedAppEntity(packageName, 0L))
                    appLimitDao.delete(packageName)
                }
                AppControlMode.BLOCKED -> {
                    appLimitDao.delete(packageName)
                    blockedAppDao.insert(BlockedAppEntity(packageName, System.currentTimeMillis()))
                }
                AppControlMode.LIMITED -> {
                    blockedAppDao.delete(BlockedAppEntity(packageName, 0L))
                    appLimitDao.upsert(AppLimit(packageName, limitMinutes))
                }
            }
        }
    }

    fun onLimitMinutesChanged(packageName: String, minutes: Int) {
        viewModelScope.launch { appLimitDao.upsert(AppLimit(packageName, minutes)) }
    }
}
