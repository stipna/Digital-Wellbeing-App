package com.stephan.screenlock.ui.util

import kotlin.math.roundToInt

fun formatMinutesShort(minutes: Float): String {
    val total = minutes.roundToInt()
    val h = total / 60
    val m = total % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

/** "Glas"-Direction Format, z.B. "2 h 14" (README, 3b/3c Hero-Zahlen). */
fun formatHoursAndMinutes(totalMinutes: Float): String {
    val total = totalMinutes.roundToInt().coerceAtLeast(0)
    val h = total / 60
    val m = total % 60
    return "$h h ${m.toString().padStart(2, '0')}"
}

fun formatMinutesLong(minutes: Float): String {
    val total = minutes.roundToInt()
    val h = total / 60
    val m = total % 60
    val hours = if (h == 1) "1 Stunde" else "$h Stunden"
    val minutesText = if (m == 1) "1 Minute" else "$m Minuten"
    return when {
        h > 0 && m > 0 -> "$hours $minutesText"
        h > 0 -> hours
        else -> minutesText
    }
}
