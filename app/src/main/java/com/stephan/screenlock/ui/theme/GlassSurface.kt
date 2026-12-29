package com.stephan.screenlock.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape

/**
 * Glas-Flaechen-Level aus design_handoff_screenlock_glas/README.md
 * ("Glass surfaces") — surface bei reduzierter Alpha, mit Blur-Wert fuer
 * eine spaetere Stufe (siehe Kommentar unten).
 */
enum class GlassLevel(val alpha: Float) {
    PrimaryCard(0.72f), // die eine Hero-Card pro Screen
    SecondaryCard(0.61f), // Action-Cards, gruppierte Settings
    ListRow(0.55f), // wiederkehrende Zeilen, kein Blur
    TabBar(0.82f) // die schwebende Tab-Leiste
}

/**
 * Flache Glas-Flaeche: surface bei reduzierter Alpha + 1dp Haarlinien-Kante.
 * Bewusst OHNE Blur — Compose hat kein backdrop-filter, ein echter
 * Hintergrund-Blur braucht eine separate Snapshot-Ebene dessen, was HINTER
 * der Card liegt (API 31+ RenderEffect auf einer Kopie, nicht auf der Card
 * selbst — sonst verschwimmt der Karteninhalt mit, nicht der Hintergrund).
 * Laut README bewusst als erster Schritt ausreichend ("Ship the flat version
 * first... the blur is a refinement, not the point") — echter Blur ist ein
 * spaeterer, expliziter Zusatzschritt, kein Ersatz-Effekt an dessen Stelle.
 */
fun Modifier.glassSurface(level: GlassLevel, colors: ScreenLockColors, shape: Shape): Modifier =
    this
        .clip(shape)
        .background(colors.surface.copy(alpha = level.alpha), shape)
        .border(GlasDimens.edgeWidth, if (level == GlassLevel.TabBar) colors.neutral700 else colors.neutral800, shape)
