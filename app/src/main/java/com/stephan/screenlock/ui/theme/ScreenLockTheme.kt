package com.stephan.screenlock.ui.theme

import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/**
 * Wurzel-Theme fuer die "Glas"-Direction (siehe
 * design_handoff_screenlock_glas/README.md). Stellt LocalScreenLockColors
 * fuer alle Kind-Composables bereit. Wraps bewusst WellbeingTheme (statt
 * MaterialTheme direkt) — solange nicht jeder Screen umgestellt ist, lesen
 * bestehende Screens weiter MaterialTheme.colorScheme; ohne WellbeingTheme
 * wuerde das auf Material3s lila Default-Palette zurueckfallen (siehe der
 * Bugfix dazu weiter oben in diesem Projekt). Neu gebaute UI liest ab hier
 * aus LocalScreenLockColors, nicht aus MaterialTheme.colorScheme. Dynamic
 * Color bleibt deaktiviert (unveraendert, WellbeingTheme setzt das nicht).
 */
@Composable
fun ScreenLockTheme(
    palette: ScreenLockPalette = ScreenLockPalette.Nocturne,
    content: @Composable () -> Unit
) {
    val colors = remember(palette) { palette.deriveColors() }
    CompositionLocalProvider(LocalScreenLockColors provides colors) {
        WellbeingTheme(content = content)
    }
}

/**
 * Elevation nach README ("Elevation"): eine Kante plus umgebende Dunkelheit,
 * kein schwerer Drop-Shadow — die Kante traegt den Grossteil des Effekts.
 * Als Modifier-Erweiterungen, weil sie ScreenLockColors zur Aufrufzeit
 * brauchen (Kantenfarbe haengt vom aktiven Theme ab). shadow-lg nutzt 40%
 * Text-in-Ground, einen Wert, der in der Neutral-Rampe nicht als eigener
 * Token existiert (naechste Nachbarn: neutral700=30%, neutral600=42%) —
 * daher direkt per lerp statt ueber einen der benannten Tokens.
 */
fun Modifier.glasShadowSm(colors: ScreenLockColors, shape: Shape): Modifier =
    border(1.dp, colors.neutral800, shape)

fun Modifier.glasShadowMd(colors: ScreenLockColors, shape: Shape): Modifier =
    shadow(
        elevation = 6.dp,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.55f),
        spotColor = Color.Black.copy(alpha = 0.55f)
    ).border(1.dp, colors.neutral700, shape)

fun Modifier.glasShadowLg(colors: ScreenLockColors, shape: Shape): Modifier =
    shadow(
        elevation = 16.dp,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = 0.65f),
        spotColor = Color.Black.copy(alpha = 0.65f)
    ).border(1.dp, lerp(colors.ground, colors.text, 0.40f), shape)
