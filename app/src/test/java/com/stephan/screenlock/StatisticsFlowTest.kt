package com.stephan.screenlock

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.stephan.screenlock.data.local.AppDatabase
import com.stephan.screenlock.data.local.entity.AppLimit
import com.stephan.screenlock.data.local.entity.UsageSessionEntity
import com.stephan.screenlock.data.repository.SettingsRepository
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Von der Room-Datenbank bis zur Anzeige. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h844dp-xhdpi")
class StatisticsFlowTest {

    @get:Rule(order = 0)
    val data = object : ExternalResource() {
        override fun before() = runBlocking {
            val app = ApplicationProvider.getApplicationContext<Application>()
            val db = AppDatabase.getInstance(app)
            db.appLimitDao().upsert(AppLimit("app.a", 60))
            db.appLimitDao().upsert(AppLimit("app.b", 30))
            val minutesA = listOf(20, 45, 35, 75, 30, 50, 25, 70, 40)
            db.usageSessionDao().insertAll(minutesA.mapIndexed { i, m -> session("app.a", daysAgo = 8L - i, minutes = m) })
            db.usageSessionDao().insertAll((0L..6L).map { session("app.b", it, 10 + it.toInt()) })
            SettingsRepository(app).setOnboardingCompleted(true)
        }
    }

    private fun session(app: String, daysAgo: Long, minutes: Int): UsageSessionEntity {
        val start = LocalDate.now().minusDays(daysAgo).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return UsageSessionEntity(packageName = app, startTimestamp = start, endTimestamp = start + minutes * 60_000L)
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun `Balken antippen zeigt die Nutzung des Tages je App`() {
        waitAndClick("Statistik")
        waitFor("app.a")
        snapshot("statistik")
        // Gestern: 70 min in app.a, 11 min in app.b
        compose.onNode(hasContentDescription("1 Stunde 21 Minuten, Limit erreicht")).performClick()
        waitFor("Limit von 60 min erreicht")
        waitFor("Unter dem Limit von 30 min")
        waitAndClick("Schließen")

        waitAndClick("Serie")
        waitFor("Gewohnheiten & Serie")
        waitFor("8 Tage in Folge", substring = true)
        snapshot("serie")

        waitAndClick("Statistik")
        waitAndClick("Wochenbericht")
        waitFor("Limits eingehalten: 5 von 7 Tagen")
        snapshot("wochenbericht")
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
