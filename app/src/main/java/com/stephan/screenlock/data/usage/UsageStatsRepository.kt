package com.stephan.screenlock.data.usage

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import java.time.LocalDate
import java.time.ZoneId

/**
 * Berechnet die kumulierte Vordergrund-Nutzungsdauer seit Mitternacht frisch
 * bei jedem Aufruf. Kein persistenter Zaehler noetig (naechster Tag = neues
 * Query-Fenster automatisch). Siehe docs/project-setup.md.
 */
class UsageStatsRepository(private val context: Context) {

    /** @param openSince siehe [foregroundMillis] */
    fun getTodayUsageMillis(packageName: String, openSince: Long?): Long {
        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val now = System.currentTimeMillis()

        val events = usageStatsManager.queryEvents(startOfDay, now)
        val changes = mutableListOf<ForegroundChange>()
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.packageName != packageName) continue
            // Werte identisch mit ACTIVITY_RESUMED und ACTIVITY_PAUSED (erst ab API 29 benannt).
            @Suppress("DEPRECATION")
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> changes += ForegroundChange(event.timeStamp, true)
                UsageEvents.Event.MOVE_TO_BACKGROUND -> changes += ForegroundChange(event.timeStamp, false)
            }
        }
        return foregroundMillis(changes, startOfDay, now, openSince)
    }

    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        // unsafeCheckOpNoThrow ist erst ab API 29 verfuegbar (minSdk hier ist 26);
        // checkOpNoThrow ist das seit API 19 verfuegbare, funktionsgleiche Aequivalent.
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun usageAccessSettingsIntent(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
}
