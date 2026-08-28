package com.stephan.screenlock.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Fuenf Basiswerte, aus denen die gesamte "Glas"-Palette abgeleitet wird
 * (siehe design_handoff_screenlock_glas/README.md, Abschnitt "Design tokens").
 * Alle anderen Farben (track, accent-300..900, neutral-500..900, warn-300/700/900)
 * werden in ScreenLockColors.kt daraus per Color.lerp berechnet — nichts davon
 * wird hier oder anderswo hart codiert.
 */
data class ScreenLockPalette(
    val ground: Color,
    val surface: Color,
    val text: Color,
    val accent: Color,
    val warn: Color
) {
    companion object {
        // Werte 1:1 aus dem eingebetteten PRESETS-Objekt in
        // "ScreenLock App.dc.html" (Zeilen 1133-1136). Die drei OKLCH-Werte
        // (Mint/Amber-Akzent, Mint/Amber-Warnfarbe, Nocturne-Warnfarbe) haben
        // keinen direkten Compose-Konstruktor und wurden einmalig ueber die
        // Standard-OKLCH->sRGB-Matrix in Hex umgerechnet (statische Presets,
        // keine Laufzeit-Konvertierung noetig).
        val Nocturne = ScreenLockPalette(
            ground = Color(0xFF161826),
            surface = Color(0xFF232532),
            text = Color(0xFFE9E9ED),
            accent = Color(0xFF9184D9),
            warn = Color(0xFFD19A4E) // oklch(0.734 0.125 68), Wert laut README
        )

        // Bewusst nicht als Default gewaehlt (siehe design_handoff_screenlock_glas/README.md,
        // Abschnitt Theming) — reine Uebernahme der bestehenden Farben aus
        // claude/design-system.md fuer den Fall, dass die Glas-Struktur ohne
        // Farbwechsel gewuenscht ist.
        val RepoTokens = ScreenLockPalette(
            ground = Color(0xFF15171A),
            surface = Color(0xFF1C1F23),
            text = Color(0xFFEDEBE6),
            accent = Color(0xFFA3C6DE),
            warn = Color(0xFFC48178)
        )

        val Mint = ScreenLockPalette(
            ground = Color(0xFF131A19),
            surface = Color(0xFF1E2726),
            text = Color(0xFFE6ECEA),
            accent = Color(0xFF4CC295), // oklch(0.734 0.125 165)
            warn = Color(0xFFEB8C6B) // oklch(0.734 0.125 40)
        )

        val Amber = ScreenLockPalette(
            ground = Color(0xFF191712),
            surface = Color(0xFF26231C),
            text = Color(0xFFEFEAE1),
            accent = Color(0xFFDBB155), // oklch(0.780 0.120 85)
            warn = Color(0xFFED756E) // oklch(0.700 0.150 25)
        )

        val presets = listOf(Nocturne, RepoTokens, Mint, Amber)
    }
}
