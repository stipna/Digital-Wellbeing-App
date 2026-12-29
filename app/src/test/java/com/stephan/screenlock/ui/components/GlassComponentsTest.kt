package com.stephan.screenlock.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.components.glass.GlassListRow
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.components.glass.GlassPillToggle
import com.stephan.screenlock.ui.components.glass.GlassProgressBar
import com.stephan.screenlock.ui.components.glass.GlassProgressRing
import com.stephan.screenlock.ui.components.glass.GlassSegmentedControl
import com.stephan.screenlock.ui.components.glass.GlassTabBar
import com.stephan.screenlock.ui.components.glass.GlassTabItem
import com.stephan.screenlock.ui.components.glass.GlassWeekChart
import com.stephan.screenlock.ui.components.glass.PhosphorIcons
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockTheme
import com.stephan.screenlock.ui.theme.ScreenLockType
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h844dp-xhdpi")
class GlassComponentsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val tabs = listOf(
        GlassTabItem("Heute", PhosphorIcons.House, "home"),
        GlassTabItem("Limits", PhosphorIcons.SlidersHorizontal, "settings"),
        GlassTabItem("Fokus", PhosphorIcons.Target, "focus"),
        GlassTabItem("Serie", PhosphorIcons.Repeat, "habits"),
        GlassTabItem("Statistik", PhosphorIcons.ChartBar, "statistics")
    )

    @Test
    fun `Schalter meldet Zustand und Wechsel`() {
        compose.setContent {
            ScreenLockTheme {
                var on by remember { mutableStateOf(false) }
                GlassPillToggle(checked = on, onCheckedChange = { on = it })
            }
        }
        compose.onNode(isToggleable()).assertIsOff().performClick().assertIsOn()
    }

    @Test
    fun `deaktivierter Button reagiert nicht`() {
        var clicks = 0
        compose.setContent {
            ScreenLockTheme {
                Column {
                    GlassOutlinedButton(text = "Weiter", onClick = { clicks++ })
                    GlassOutlinedButton(text = "Gesperrt", onClick = { clicks++ }, enabled = false)
                }
            }
        }
        compose.onNodeWithText("Weiter").assertIsEnabled().performClick()
        compose.onNodeWithText("Gesperrt").assertIsNotEnabled().performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun `Tab-Leiste meldet das gewaehlte Ziel`() {
        var clicked: String? = null
        compose.setContent {
            ScreenLockTheme { GlassTabBar(tabs, currentRoute = "home", onItemClick = { clicked = it.route }) }
        }
        compose.onNodeWithText("Heute").assertIsSelected()
        compose.onNodeWithText("Fokus").performClick()
        assertEquals("focus", clicked)
    }

    /** Legt eine Uebersicht aller Bausteine unter app/build/reports/components ab. */
    @Test
    fun `Uebersicht laesst sich zeichnen`() {
        compose.setContent {
            ScreenLockTheme {
                val colors = LocalScreenLockColors.current
                Box(Modifier.fillMaxSize().background(colors.ground)) {
                    GlassGlow(colors.accent, Modifier.align(Alignment.TopEnd))
                    Column(
                        Modifier.padding(GlasDimens.space6),
                        verticalArrangement = Arrangement.spacedBy(GlasDimens.space3)
                    ) {
                        GlassCard(Modifier.fillMaxWidth()) {
                            GlassProgressRing(0.74f, colors.progress, colors.track, animateOnEntry = false) {
                                Text("2h 14", style = ScreenLockType.rowLabel.copy(color = colors.text))
                            }
                        }
                        GlassCard(Modifier.fillMaxWidth()) {
                            GlassWeekChart(listOf(90f, 120f, 60f, 200f, 5f, 80f, 100f), exceededDayIndices = setOf(3))
                        }
                        GlassListRow {
                            Text("App", Modifier.weight(1f), style = ScreenLockType.rowLabel.copy(color = colors.text))
                            GlassPillToggle(checked = true, onCheckedChange = {})
                            GlassPillToggle(checked = false, onCheckedChange = {}, Modifier.padding(start = GlasDimens.space3))
                        }
                        GlassProgressBar(0.4f)
                        GlassSegmentedControl(listOf(0 to "Woche", 1 to "Monat"), selected = 0, onSelectedChange = {})
                        GlassOutlinedButton("Weiter", {}, Modifier.fillMaxWidth())
                        GlassOutlinedButton("Deaktiviert", {}, Modifier.fillMaxWidth(), enabled = false)
                    }
                    GlassTabBar(tabs, "home", {}, Modifier.align(Alignment.BottomCenter).padding(GlasDimens.space6))
                }
            }
        }
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val file = File("build/reports/components/overview.png").apply { parentFile?.mkdirs() }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertEquals(780, bitmap.width)
    }
}
