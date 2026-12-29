package com.stephan.screenlock.ui.screens.lock

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.ui.theme.ScreenLockPalette
import com.stephan.screenlock.ui.theme.ScreenLockTheme

/**
 * Grund, aus dem der LockScreen gezeigt wird — steuert Text/Button-Logik:
 * - BLOCKED: Sperrliste, Bypass ("Trotzdem öffnen") folgt der globalen
 *   Einstellung.
 * - LIMIT_REMINDER: Zeitlimit noch nicht erreicht, aber jedes Oeffnen soll
 *   trotzdem bewusst gemacht werden — "Weiter zur App" ist hier kein
 *   Bypass, sondern der normale Weg, und unabhaengig von der globalen
 *   Bypass-Einstellung immer verfuegbar.
 * - LIMIT_EXCEEDED: Tageslimit erreicht, kein Weiterkommen mehr moeglich.
 */
enum class LockReason { BLOCKED, LIMIT_REMINDER, LIMIT_EXCEEDED }

class BlockedAppActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_REASON = "extra_reason"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME).orEmpty()
        val reason = intent.getStringExtra(EXTRA_REASON)
            ?.let { runCatching { LockReason.valueOf(it) }.getOrNull() }
            ?: LockReason.BLOCKED
        setContent {
            val settingsRepository = remember { SettingsRepository(applicationContext) }
            val palette by settingsRepository.palette.collectAsState(initial = ScreenLockPalette.Default)

            ScreenLockTheme(palette = palette) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.safeDrawingPadding()) {
                        LockScreen(
                            blockedPackageName = packageName,
                            reason = reason,
                            onFinish = { finish() }
                        )
                    }
                }
            }
        }
    }
}
