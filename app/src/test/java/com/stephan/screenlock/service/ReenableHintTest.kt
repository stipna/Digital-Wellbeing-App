package com.stephan.screenlock.service

import android.app.Application
import android.app.NotificationManager
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ReenableHintTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val notifications get() = shadowOf(app.getSystemService(NotificationManager::class.java)).size()
    private val service = Robolectric.buildService(AppLockAccessibilityService::class.java).get()

    @Test
    fun `Abschalten in den Einstellungen meldet sich`() {
        service.onUnbind(null)
        assertEquals(1, notifications)
    }

    @Test
    fun `Loesen bei weiter aktivem Dienst bleibt still`() {
        Settings.Secure.putString(
            app.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            "${app.packageName}/${AppLockAccessibilityService::class.java.name}"
        )
        service.onUnbind(null)
        assertEquals(0, notifications)
    }
}
