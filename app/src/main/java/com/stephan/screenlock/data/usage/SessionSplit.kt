package com.stephan.screenlock.data.usage

import java.time.Instant
import java.time.ZoneId

/** Teilt [start, end) an jeder lokalen Mitternacht, damit jeder Tag nur seine eigene Zeit zaehlt. */
fun splitAtMidnight(start: Long, end: Long, zone: ZoneId): List<LongRange> {
    val parts = mutableListOf<LongRange>()
    var from = start
    while (from < end) {
        val midnight = Instant.ofEpochMilli(from).atZone(zone).toLocalDate().plusDays(1)
            .atStartOfDay(zone).toInstant().toEpochMilli()
        val to = minOf(midnight, end)
        parts += from..to
        from = to
    }
    return parts
}
