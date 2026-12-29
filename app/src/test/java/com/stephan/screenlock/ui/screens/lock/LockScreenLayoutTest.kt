package com.stephan.screenlock.ui.screens.lock

import android.app.Application
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w390dp-h844dp-xhdpi")
class LockScreenLayoutTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun `Zurueck bleibt beim Ende des Countdowns an seiner Stelle, gesperrt`() =
        assertBackStaysInPlace(LockReason.BLOCKED, "Trotzdem öffnen")

    @Test
    fun `Zurueck bleibt beim Ende des Countdowns an seiner Stelle, Zeitlimit`() =
        assertBackStaysInPlace(LockReason.LIMIT_REMINDER, "Weiter zur App")

    private fun assertBackStaysInPlace(reason: LockReason, continueText: String) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        ActivityScenario.launch<BlockedAppActivity>(BlockedAppActivity.intent(app, "app.a", reason)).use {
            compose.waitUntilExactlyOneExists(hasText("0:0", substring = true), 5_000)
            compose.onNodeWithText(continueText, substring = true).assertDoesNotExist()
            val before = backBounds()

            compose.waitUntilExactlyOneExists(hasText(continueText, substring = true), 15_000)
            compose.waitForIdle()
            compose.onNodeWithText(continueText, substring = true).assertIsEnabled()
            assertEquals(before, backBounds())
        }
    }

    private fun backBounds() = compose.onNodeWithText("Zurück zum Startbildschirm").getBoundsInRoot()
}
