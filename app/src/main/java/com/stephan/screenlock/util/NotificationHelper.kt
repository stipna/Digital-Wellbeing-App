package com.stephan.screenlock.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.stephan.screenlock.MainActivity
import com.stephan.screenlock.R

object NotificationHelper {
    private const val CHANNEL_ALERTS = "wellbeing_alerts"
    private const val REENABLE_HINT_ID = 1001
    private const val USAGE_ACCESS_HINT_ID = 1002

    fun showReenableHint(context: Context) = showHint(
        context,
        id = REENABLE_HINT_ID,
        title = "Bedienungshilfe deaktiviert",
        text = "Antippen, um die App-Sperre wieder zu aktivieren.",
        // Ueber die App, damit die Erklaerung vor den Einstellungen steht.
        target = Intent(context, MainActivity::class.java)
    )

    fun clearReenableHint(context: Context) = clear(context, REENABLE_HINT_ID)

    fun showUsageAccessHint(context: Context) = showHint(
        context,
        id = USAGE_ACCESS_HINT_ID,
        title = "Nutzungszugriff fehlt",
        text = "Ohne ihn greifen deine Zeitlimits nicht. Antippen zum Erteilen.",
        target = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
    )

    fun clearUsageAccessHint(context: Context) = clear(context, USAGE_ACCESS_HINT_ID)

    private fun showHint(context: Context, id: Int, title: String, text: String, target: Intent) {
        manager(context).createNotificationChannel(
            NotificationChannel(CHANNEL_ALERTS, "Hinweise zur App-Sperre", NotificationManager.IMPORTANCE_HIGH)
        )
        val contentIntent = PendingIntent.getActivity(
            context,
            id,
            target,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(context, CHANNEL_ALERTS)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification_shield)
            .setContentIntent(contentIntent)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .build()
        manager(context).notify(id, notification)
    }

    private fun clear(context: Context, id: Int) = manager(context).cancel(id)

    private fun manager(context: Context) =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
}
