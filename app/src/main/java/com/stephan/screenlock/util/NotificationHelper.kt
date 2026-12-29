package com.stephan.screenlock.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.stephan.screenlock.R

object NotificationHelper {
    const val CHANNEL_FOREGROUND = "wellbeing_foreground"
    const val CHANNEL_ALERTS = "wellbeing_alerts"
    private const val REENABLE_HINT_ID = 1001

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_FOREGROUND, "Wellbeing aktiv", NotificationManager.IMPORTANCE_LOW)
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ALERTS, "Wellbeing Hinweise", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    // Ohne Small Icon lehnt Android die Foreground-Notification ab und der Dienst stuerzt ab.
    fun buildForegroundNotification(context: Context): Notification =
        Notification.Builder(context, CHANNEL_FOREGROUND)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("Digital Wellbeing aktiv")
            .setOngoing(true)
            .build()

    fun showReenableHint(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = Notification.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("Bedienungshilfe deaktiviert")
            .setContentText("Bitte die App-Sperre in den Einstellungen wieder aktivieren.")
            .build()
        manager.notify(REENABLE_HINT_ID, notification)
    }

    fun clearReenableHint(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(REENABLE_HINT_ID)
    }
}
