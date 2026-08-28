package com.stephan.screenlock.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.local.dao.AppLimitDao
import com.stephan.screenlock.data.local.dao.BlockedAppDao
import com.stephan.screenlock.data.local.dao.UsageSessionDao
import com.stephan.screenlock.data.local.entity.UsageSessionEntity
import com.stephan.screenlock.data.usage.UsageStatsRepository
import com.stephan.screenlock.ui.screens.lock.BlockedAppActivity
import com.stephan.screenlock.ui.screens.lock.LockReason
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Faengt TYPE_WINDOW_STATE_CHANGED ab und wertet zwei unabhaengige Regeln
 * aus: binaere Sperr-Liste (sofortige Sperre) und Zeitlimit (Sperre erst bei
 * Erreichen des Limits, 30s-Polling waehrend die App im Vordergrund bleibt).
 * Siehe claude/project-setup.md.
 */
class AppLockAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var limitWatchJob: Job? = null
    private var foregroundLimitedPackage: String? = null

    @Volatile private var blockedPackages: Set<String> = emptySet()
    @Volatile private var limitedPackages: Map<String, Int> = emptyMap()

    private lateinit var blockedAppDao: BlockedAppDao
    private lateinit var appLimitDao: AppLimitDao
    private lateinit var usageSessionDao: UsageSessionDao
    private lateinit var usageStatsRepository: UsageStatsRepository

    // Nur fuer limitierte Packages (Blocked-Packages werden sofort gebounced,
    // haben also keine sinnvolle "Session"). Siehe project-setup.md.
    private var currentForegroundPackage: String? = null
    private var currentForegroundStart: Long = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        val db = AppDatabase.getInstance(this)
        blockedAppDao = db.blockedAppDao()
        appLimitDao = db.appLimitDao()
        usageSessionDao = db.usageSessionDao()
        usageStatsRepository = UsageStatsRepository(this)

        serviceScope.launch {
            blockedAppDao.getAllPackageNames().collect { blockedPackages = it.toSet() }
        }
        serviceScope.launch {
            appLimitDao.getAll().collect { limits ->
                limitedPackages = limits.associate { it.packageName to it.dailyLimitMinutes }
            }
        }

        WellbeingForegroundService.start(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        if (packageName == currentForegroundPackage) return

        closeCurrentSessionIfLimited()

        val limitMinutes = limitedPackages[packageName]

        // Zeitfenster (bypassGraceMinutes) fuer GENAU dieses Package: schliesst/
        // oeffnet man es innerhalb dieses Fensters erneut, wird nicht nochmal
        // per Reflexionsbildschirm nachgefragt. Bei limitierten Apps laeuft die
        // 30s-Ueberwachung trotzdem weiter, damit ein Ueberschreiten MITTEN in
        // dieser fortlaufenden Session weiterhin erkannt wird.
        if (isBypassed(packageName)) {
            currentForegroundPackage = packageName
            currentForegroundStart = System.currentTimeMillis()
            if (limitMinutes != null) {
                startLimitWatch(packageName, limitMinutes)
            } else {
                foregroundLimitedPackage = null
                limitWatchJob?.cancel()
                limitWatchJob = null
            }
            return
        }

        if (packageName in blockedPackages) {
            foregroundLimitedPackage = null
            limitWatchJob?.cancel()
            limitWatchJob = null
            launchBlockScreen(packageName, LockReason.BLOCKED)
            return
        }

        if (limitMinutes != null) {
            foregroundLimitedPackage = null
            limitWatchJob?.cancel()
            limitWatchJob = null
            // Jedes Oeffnen einer limitierten App soll bewusst gemacht werden
            // — auch wenn das Tageslimit noch nicht erreicht ist. Erst nach
            // Bestaetigung ("Weiter zur App", markBypassed) startet die
            // fortlaufende Ueberwachung oben im isBypassed-Zweig.
            val reason = if (usageStatsRepository.getTodayUsageMinutes(packageName) >= limitMinutes) {
                LockReason.LIMIT_EXCEEDED
            } else {
                LockReason.LIMIT_REMINDER
            }
            launchBlockScreen(packageName, reason)
        } else {
            currentForegroundPackage = null
            foregroundLimitedPackage = null
            limitWatchJob?.cancel()
            limitWatchJob = null
        }
    }

    private fun closeCurrentSessionIfLimited() {
        val packageName = currentForegroundPackage ?: return
        val start = currentForegroundStart
        val end = System.currentTimeMillis()
        currentForegroundPackage = null
        if (end <= start) return
        serviceScope.launch {
            usageSessionDao.insert(UsageSessionEntity(packageName = packageName, startTimestamp = start, endTimestamp = end))
        }
    }

    // Laeuft waehrend einer bereits bestaetigten (isBypassed) Session eines
    // limitierten Packages, um ein Ueberschreiten MITTEN in dieser Session zu
    // erkennen — der "schon über dem Limit"-Fall wird bereits vor dem Aufruf
    // in onAccessibilityEvent behandelt (LIMIT_EXCEEDED-Reflexionsbildschirm).
    private fun startLimitWatch(packageName: String, limitMinutes: Int) {
        foregroundLimitedPackage = packageName
        limitWatchJob?.cancel()
        limitWatchJob = serviceScope.launch {
            while (foregroundLimitedPackage == packageName) {
                delay(LIMIT_POLL_INTERVAL_MS)
                if (foregroundLimitedPackage != packageName) break
                if (usageStatsRepository.getTodayUsageMinutes(packageName) >= limitMinutes) {
                    foregroundLimitedPackage = null
                    launchBlockScreen(packageName, LockReason.LIMIT_EXCEEDED)
                    break
                }
            }
        }
    }

    private fun launchBlockScreen(packageName: String, reason: LockReason) {
        val intent = Intent(this, BlockedAppActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(BlockedAppActivity.EXTRA_PACKAGE_NAME, packageName)
            putExtra(BlockedAppActivity.EXTRA_REASON, reason.name)
        }
        startActivity(intent)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        serviceScope.cancel()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val LIMIT_POLL_INTERVAL_MS = 30_000L

        private val bypassedUntil = java.util.concurrent.ConcurrentHashMap<String, Long>()

        /**
         * Wird von "Trotzdem öffnen" (LockScreen) aufgerufen, BEVOR die App
         * gestartet wird — muss dem TYPE_WINDOW_STATE_CHANGED-Event fuer diese
         * App zuvorkommen, sonst blockt der Service sie sofort wieder.
         * graceDurationMs kommt aus SettingsRepository.bypassGraceMinutes
         * (Einstellungen -> Reflexion), ist also nutzerkonfigurierbar.
         */
        fun markBypassed(packageName: String, graceDurationMs: Long) {
            bypassedUntil[packageName] = System.currentTimeMillis() + graceDurationMs
        }

        private fun isBypassed(packageName: String): Boolean {
            val expiry = bypassedUntil[packageName] ?: return false
            if (System.currentTimeMillis() >= expiry) {
                bypassedUntil.remove(packageName)
                return false
            }
            return true
        }
    }
}
