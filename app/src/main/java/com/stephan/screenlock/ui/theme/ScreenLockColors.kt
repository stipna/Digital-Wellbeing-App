package com.stephan.screenlock.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Alle Farbrollen der "Glas"-Direction — die fuenf Basiswerte aus
 * ScreenLockPalette plus die daraus abgeleitete Rampe. Siehe
 * design_handoff_screenlock_glas/README.md, Abschnitt "Design tokens".
 */
data class ScreenLockColors(
    val ground: Color,
    val surface: Color,
    val text: Color,
    val accent: Color,
    val warn: Color,
    val progress: Color,
    val progress300: Color,
    val track: Color,
    val accent300: Color,
    val accent400: Color,
    val accent600: Color,
    val accent700: Color,
    val accent800: Color,
    val accent900: Color,
    val neutral500: Color,
    val neutral600: Color,
    val neutral700: Color,
    val neutral800: Color,
    val neutral900: Color,
    val warn300: Color,
    val warn700: Color,
    val warn900: Color
)

/** Sage steht in jeder Palette nur fuer Fortschritt und Erfolg. */
private val SageProgress = Color(0xFFAECAB1)

// mix(a, p%, b) laut README = "p% von a in b gemischt" = lerp(b, a, p/100).
fun ScreenLockPalette.deriveColors(): ScreenLockColors = ScreenLockColors(
    ground = ground,
    surface = surface,
    text = text,
    accent = accent,
    warn = warn,
    progress = SageProgress,
    progress300 = lerp(text, SageProgress, 0.42f),
    track = lerp(ground, text, 0.10f),
    accent300 = lerp(text, accent, 0.42f),
    accent400 = lerp(text, accent, 0.68f),
    accent600 = lerp(ground, accent, 0.72f),
    accent700 = lerp(ground, accent, 0.50f),
    accent800 = lerp(ground, accent, 0.30f),
    accent900 = lerp(ground, accent, 0.16f),
    neutral500 = lerp(ground, text, 0.56f),
    neutral600 = lerp(ground, text, 0.42f),
    neutral700 = lerp(ground, text, 0.30f),
    neutral800 = lerp(ground, text, 0.20f),
    neutral900 = lerp(ground, text, 0.12f),
    warn300 = lerp(text, warn, 0.42f),
    warn700 = lerp(ground, warn, 0.50f),
    warn900 = lerp(ground, warn, 0.16f)
)

val LocalScreenLockColors = staticCompositionLocalOf<ScreenLockColors> {
    error("LocalScreenLockColors nicht gesetzt — muss innerhalb von ScreenLockTheme gelesen werden.")
}
