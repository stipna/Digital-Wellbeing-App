package com.stephan.screenlock.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Basiswerte des Designs. Alle weiteren Farben werden in [ScreenLockColors]
 * daraus berechnet.
 *
 * [progress] ergaenzt die fuenf Werte aus handoff/README.md: Fortschritt und
 * Erfolg sind Sage-Gruen, [warn] ist Terrakotta fuer Fehler und
 * Limit-Ueberschreitung. Der Handoff sieht dafuer das Preset "Repo-Tokens" vor.
 */
@Immutable
data class ScreenLockPalette(
    val ground: Color,
    val surface: Color,
    val text: Color,
    val accent: Color,
    val warn: Color,
    val progress: Color
) {
    companion object {
        val RepoTokens = ScreenLockPalette(
            ground = Color(0xFF15171A),
            surface = Color(0xFF1C1F23),
            text = Color(0xFFEDEBE6),
            accent = Color(0xFFA3C6DE),
            warn = Color(0xFFC48178),
            progress = Color(0xFFAECAB1)
        )
    }
}
