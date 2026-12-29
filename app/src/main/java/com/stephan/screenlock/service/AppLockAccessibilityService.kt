package com.stephan.screenlock.service

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.local.entity.UsageSessionEntity
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.data.usage.UsageStatsRepository
import com.stephan.screenlock.data.usage.splitAtMidnight
import com.stephan.screenlock.ui.screens.lock.BlockedAppActivity
import com.stephan.screenlock.ui.screens.lock.LockReason
import com.stephan.screenlock.util.AccessibilityUtils
import com.stephan.screenlock.util.NotificationHelper
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Faengt TYPE_WINDOW_STATE_CHANGED ab und wertet Sperrliste und Zeitlimits aus
 * Room aus. Die Regeln stehen in [LockRules]. Siehe docs/project-setup.md.
 *
 * Der gesamte Zustand wird nur auf [serviceScope] gelesen und geschrieben. Der
 * Dispatcher arbeitet einen Auftrag nach dem anderen ab, daher ohne Locks.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppLockAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default.limitedParallelism(1))
    private val writeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val db by lazy { AppDatabase.getInstance(this) }
    private val usageStats by lazy { UsageStatsRepository(this) }

    private var blockedPackages: Set<String> = emptySet()
    private var limits: Map<String, Int> = emptyMap()
    /** Der Dienst laesst sich auch direkt im System einschalten, ohne die Erklaerung zu sehen. */
    private var hasConsent = false
    private var lastPackage: String? = null
    private var session: Session? = null

    private class Session(val packageName: String, val start: Long, val watch: Job)

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> serviceScope.launch { closeSession() }
                // Nach dem Entsperren liefert Android nicht immer ein Fenster-Ereignis.
                Intent.ACTION_USER_PRESENT -> serviceScope.launch { reevaluate() }
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceScope.launch {
            combine(
                SettingsRepository(this@AppLockAccessibilityService).accessibilityConsent,
                db.blockedAppDao().getAllPackageNames(),
                db.appLimitDao().getAll()
            ) { consent, blocked, limits ->
                Triple(consent, blocked.toSet(), limits.associate { it.packageName to it.dailyLimitMinutes })
            }.collect { (consent, blocked, limits) ->
                hasConsent = consent
                if (!consent) {
                    lastPackage = null
                    closeSession()
                }
                blockedPackages = blocked
                this@AppLockAccessibilityService.limits = limits
                reevaluate()
            }
        }
        ContextCompat.registerReceiver(
            this,
            screenReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
            },
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        NotificationHelper.clearReenableHint(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        // Benachrichtigungsleiste und Tastatur liegen ueber der App, sie verlassen sie nicht.
        if (packageName == SYSTEM_UI || packageName == keyboardPackage()) return
        // Der Sperrbildschirm liegt ebenfalls ueber der App, die er sperrt.
        if (event.className == BlockedAppActivity::class.java.name) return
        serviceScope.launch { onForeground(packageName) }
    }

    private fun reevaluate() {
        lastPackage?.let { onForeground(it) }
    }

    private fun onForeground(packageName: String) {
        if (!hasConsent) return
        lastPackage = packageName
        if (session?.packageName == packageName) return
        closeSession()

        val limited = packageName in limits
        if (!limited && packageName !in blockedPackages) return
        if (limited) checkUsageAccess()

        val reason = LockRules.onOpened(
            blocked = packageName in blockedPackages,
            limitMinutes = limits[packageName],
            usedMillis = usedMillis(packageName, openSince = null),
            bypassed = isBypassed(packageName)
        )
        if (reason != null) showLockScreen(packageName, reason) else startSession(packageName)
    }

    private fun startSession(packageName: String) {
        val start = System.currentTimeMillis()
        val watch = serviceScope.launch {
            while (true) {
                delay(nextCheckDelay(packageName))
                val reason = LockRules.whileOpen(
                    blocked = packageName in blockedPackages,
                    limitMinutes = limits[packageName],
                    usedMillis = usedMillis(packageName, openSince = start),
                    bypassed = isBypassed(packageName)
                ) ?: continue
                showLockScreen(packageName, reason)
                closeSession()
                break
            }
        }
        session = Session(packageName, start, watch)
    }

    /** Schreibt nur Sitzungen limitierter Apps, gesperrte Apps haben kein Limit zum Auswerten. */
    private fun closeSession() {
        val closed = session ?: return
        session = null
        closed.watch.cancel()
        val end = System.currentTimeMillis()
        if (closed.packageName !in limits || end <= closed.start) return
        val parts = splitAtMidnight(closed.start, end, ZoneId.systemDefault())
            .map { UsageSessionEntity(packageName = closed.packageName, startTimestamp = it.first, endTimestamp = it.last) }
        // Eigener Scope: Die letzte Sitzung soll auch das Ende des Dienstes ueberstehen.
        writeScope.launch { db.usageSessionDao().insertAll(parts) }
    }

    private fun usedMillis(packageName: String, openSince: Long?): Long =
        if (packageName in limits) usageStats.getTodayUsageMillis(packageName, openSince) else 0L

    /** Ohne Nutzungszugriff meldet Android null Minuten, das Limit wuerde stumm nie greifen. */
    private fun checkUsageAccess() {
        if (usageStats.hasUsageAccess()) {
            NotificationHelper.clearUsageAccessHint(this)
        } else {
            NotificationHelper.showUsageAccessHint(this)
        }
    }

    private fun keyboardPackage(): String? =
        Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)?.substringBefore('/')

    private fun showLockScreen(packageName: String, reason: LockReason) {
        startActivity(BlockedAppActivity.intent(this, packageName, reason))
    }

    override fun onInterrupt() = Unit

    /** Android loest den Dienst auch beim Benutzerwechsel, daher erst die Einstellung pruefen. */
    override fun onUnbind(intent: Intent?): Boolean {
        if (!AccessibilityUtils.isEnabledInSettings(this)) NotificationHelper.showReenableHint(this)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenReceiver) }
        serviceScope.launch { closeSession() }.invokeOnCompletion { serviceScope.cancel() }
        super.onDestroy()
    }

    companion object {
        private const val LIMIT_POLL_INTERVAL_MS = 30_000L
        private const val SYSTEM_UI = "com.android.systemui"

        // elapsedRealtime statt Uhrzeit: Umstellen der Uhr verlaengert keine Freigabe.
        private val bypassedUntil = ConcurrentHashMap<String, Long>()

        /**
         * Muss vor dem Start der App aufgerufen werden, sonst sperrt der Dienst
         * sie sofort wieder. Die Dauer stammt aus SettingsRepository.bypassGraceMinutes.
         */
        fun markBypassed(packageName: String, graceDurationMs: Long) {
            bypassedUntil[packageName] = SystemClock.elapsedRealtime() + graceDurationMs
        }

        private fun remainingBypass(packageName: String): Long =
            (bypassedUntil[packageName] ?: 0L) - SystemClock.elapsedRealtime()

        private fun isBypassed(packageName: String): Boolean = remainingBypass(packageName) > 0

        private fun nextCheckDelay(packageName: String): Long {
            val remaining = remainingBypass(packageName)
            return if (remaining in 1 until LIMIT_POLL_INTERVAL_MS) remaining else LIMIT_POLL_INTERVAL_MS
        }
    }
}
