package com.stephan.screenlock.ui.screens.lock

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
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

    private data class Request(val packageName: String, val reason: LockReason)

    private var request by mutableStateOf(Request("", LockReason.BLOCKED))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        request = intent.toRequest()
        setContent {
            val settingsRepository = remember { SettingsRepository(applicationContext) }
            val palette by settingsRepository.palette.collectAsState(initial = ScreenLockPalette.Default)
            BackHandler(onBack = ::goHome)

            ScreenLockTheme(palette = palette) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.safeDrawingPadding()) {
                        key(request) {
                            LockScreen(
                                blockedPackageName = request.packageName,
                                reason = request.reason,
                                onLeave = ::goHome,
                                onContinue = { openApp(request.packageName) },
                                viewModel = viewModel(key = request.toString())
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        request = intent.toRequest()
    }

    // Jede Sperre beginnt neu. Sonst liefe der Countdown im Hintergrund ab.
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) finish()
    }

    /** Ein blosses finish() wuerde die gesperrte App darunter wieder zeigen. */
    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }

    private fun openApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let(::startActivity)
        finish()
    }

    private fun Intent.toRequest() = Request(
        packageName = getStringExtra(EXTRA_PACKAGE_NAME).orEmpty(),
        reason = LockReason.entries.firstOrNull { it.name == getStringExtra(EXTRA_REASON) } ?: LockReason.BLOCKED
    )

    companion object {
        private const val EXTRA_PACKAGE_NAME = "extra_package_name"
        private const val EXTRA_REASON = "extra_reason"

        fun intent(context: Context, packageName: String, reason: LockReason): Intent =
            Intent(context, BlockedAppActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(EXTRA_PACKAGE_NAME, packageName)
                .putExtra(EXTRA_REASON, reason.name)
    }
}
