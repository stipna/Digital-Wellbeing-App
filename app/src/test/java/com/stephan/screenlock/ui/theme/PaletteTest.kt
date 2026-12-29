package com.stephan.screenlock.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteTest {
    private val palette = ScreenLockPalette.RepoTokens
    private val colors = ScreenLockColors(palette)

    @Test
    fun `mix liefert an den Enden die Ausgangsfarben`() {
        assertEquals(palette.accent.toArgb(), mix(palette.accent, 100, palette.ground).toArgb())
        assertEquals(palette.ground.toArgb(), mix(palette.accent, 0, palette.ground).toArgb())
    }

    @Test
    fun `abgeleitete Farben folgen der Palette`() {
        val changed = ScreenLockColors(palette.copy(accent = Color(0xFF9184D9)))
        assertNotEquals(colors.accent700, changed.accent700)
        assertEquals(colors.track, changed.track)
    }

    @Test
    fun `Fortschritt ist Sage, Fehler ist Terrakotta`() {
        val scheme = colors.toMaterial()
        assertEquals(Color(0xFFAECAB1), colors.progress)
        assertEquals(Color(0xFFC48178), colors.warn)
        assertEquals(colors.progress, scheme.secondary)
        assertEquals(colors.warn, scheme.error)
        assertNotEquals(colors.progress, scheme.primary)
    }

    @Test
    fun `kein reines Schwarz und kein reines Weiss`() {
        with(palette) { listOf(ground, surface, text, accent, warn, progress) }.forEach {
            assertNotEquals(Color.Black, it)
            assertNotEquals(Color.White, it)
        }
    }

    @Test
    fun `Fensterfarbe im XML entspricht dem Grundton`() {
        val xml = File("src/main/res/values/colors_launcher.xml").readText()
        val hex = "%06X".format(palette.ground.toArgb() and 0xFFFFFF)
        assertTrue(xml.contains("<color name=\"app_ground\">#$hex</color>"))
    }
}
