package com.stephan.screenlock.data.usage

/** Wechsel einer App in den Vorder- oder Hintergrund. */
data class ForegroundChange(val timestamp: Long, val toForeground: Boolean)

/**
 * Vordergrundzeit in [start, now].
 *
 * @param changes zeitlich sortierte Wechsel genau einer App seit [start]
 * @param openSince Beginn der laufenden Sitzung, falls die App nachweislich offen
 *   ist. Zaehlt nur ohne Ereignisse, etwa wenn die Sitzung vor [start] begann.
 */
fun foregroundMillis(changes: List<ForegroundChange>, start: Long, now: Long, openSince: Long?): Long {
    val first = changes.firstOrNull()
    var since: Long? = when {
        first == null -> openSince?.coerceAtLeast(start)
        // Erstes Ereignis ist ein Verlassen: Die App war ueber Mitternacht offen.
        !first.toForeground -> start
        else -> null
    }
    var total = 0L
    for (change in changes) {
        if (change.toForeground) {
            if (since == null) since = change.timestamp
        } else if (since != null) {
            total += change.timestamp - since
            since = null
        }
    }
    if (since != null) total += now - since
    return total.coerceAtLeast(0L)
}
