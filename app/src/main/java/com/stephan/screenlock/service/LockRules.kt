package com.stephan.screenlock.service

import com.stephan.screenlock.ui.screens.lock.LockReason

/** Entscheidet ohne Android-Abhaengigkeit, ob und warum eine App gesperrt wird. */
object LockRules {

    private const val MINUTE_MS = 60_000L

    /**
     * @param limitMinutes null = kein Zeitlimit
     * @param bypassed Freigabe aus dem Reflexionsbildschirm gilt noch
     * @return null, wenn die App offen bleiben darf
     */
    fun onOpened(blocked: Boolean, limitMinutes: Int?, usedMillis: Long, bypassed: Boolean): LockReason? = when {
        blocked -> if (bypassed) null else LockReason.BLOCKED
        limitMinutes == null -> null
        // Vor der Freigabe pruefen: Ein erreichtes Tageslimit laesst sich nicht umgehen.
        isLimitReached(limitMinutes, usedMillis) -> LockReason.LIMIT_EXCEEDED
        bypassed -> null
        else -> LockReason.LIMIT_REMINDER
    }

    /**
     * Pruefung waehrend einer laufenden Sitzung. Die Freigabe einer gesperrten
     * App endet nach der angezeigten Zeit. Eine App mit Zeitlimit fragt in einer
     * laufenden Sitzung nicht erneut nach, sondern sperrt erst beim Limit.
     */
    fun whileOpen(blocked: Boolean, limitMinutes: Int?, usedMillis: Long, bypassed: Boolean): LockReason? = when {
        blocked -> if (bypassed) null else LockReason.BLOCKED
        limitMinutes != null && isLimitReached(limitMinutes, usedMillis) -> LockReason.LIMIT_EXCEEDED
        else -> null
    }

    private fun isLimitReached(limitMinutes: Int, usedMillis: Long) = usedMillis >= limitMinutes * MINUTE_MS
}
