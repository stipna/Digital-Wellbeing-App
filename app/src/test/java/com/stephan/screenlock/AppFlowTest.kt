package com.stephan.screenlock

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.provider.Settings
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.stephan.screenlock.data.repository.SettingsRepository
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Faehrt die echte Activity. API 32, weil ab 33 der Systemdialog fuer Benachrichtigungen dazwischen liegt. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [32], qualifiers = "w390dp-h844dp-xhdpi")
class AppFlowTest {
    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    /** Vor der Activity installiert, damit die App-Liste sie findet. */
    @get:Rule(order = 0)
    val fakeApps = object : ExternalResource() {
        override fun before() {
            val pm = shadowOf(ApplicationProvider.getApplicationContext<Application>().packageManager)
            listOf("Beispiel A", "Beispiel B").forEachIndexed { i, name ->
                val component = ComponentName("test.app$i", "test.app$i.Main")
                pm.addActivityIfNotPresent(component).nonLocalizedLabel = name
                pm.addIntentFilterForActivity(component, IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) })
            }
        }
    }

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val consent get() = runBlocking { SettingsRepository(app).accessibilityConsent.first() }

    @Test
    fun `Erklaerung steht vor den Einstellungen und nur Zustimmen oeffnet sie`() {
        waitAndClick("Überspringen")
        waitFor("Zustimmen und Einstellungen öffnen")
        snapshot("zustimmung")

        compose.onNodeWithText("Nicht jetzt").performClick()
        waitFor("App-Sperre aktivieren")
        snapshot("heute")
        assertFalse(consent)
        assertNull(shadowOf(app).nextStartedActivity)

        compose.onNodeWithText("App-Sperre aktivieren").performClick()
        waitAndClick("Zustimmen und Einstellungen öffnen")
        waitFor("App-Sperre aktivieren")
        compose.waitForIdle()
        assertEquals(Settings.ACTION_ACCESSIBILITY_SETTINGS, shadowOf(app).nextStartedActivity.action)
        assertTrue(consent)

        waitAndClick("Limits")
        waitFor("Beispiel A")
        compose.onAllNodes(hasContentDescription("Zeitlimit, Beispiel A") and isToggleable()).onFirst().performClick()
        waitFor("60 min pro Tag", substring = true)
        compose.onAllNodes(hasContentDescription("Sperren, Beispiel B") and isToggleable()).onFirst().performClick()
        waitFor("1 gesperrt · 1 mit Zeitlimit")
        waitFor("2 Apps verwaltet")
        snapshot("limits")
        waitAndClick("Einstellungen")
        waitFor("Trotzdem", substring = true)
        snapshot("einstellungen")
    }

    private fun waitFor(text: String, substring: Boolean = false) =
        compose.waitUntilAtLeastOneExists(hasText(text, substring = substring), 5_000)

    private fun waitAndClick(text: String) {
        waitFor(text)
        compose.onAllNodes(hasText(text)).onFirst().performClick()
    }

    private fun snapshot(name: String) {
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        File("build/reports/screens/$name.png").apply { parentFile?.mkdirs() }
            .outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
