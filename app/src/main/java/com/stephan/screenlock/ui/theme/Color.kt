package com.stephan.screenlock.ui.theme

import androidx.compose.ui.graphics.Color

// Werte aus claude/design-system.md — ruhige, entsaettigte Palette, ein Akzent (Sage-Gruen).

val PetrolBlueLight = Color(0xFF3D5A73)
val PetrolBlueDeep = Color(0xFF24384A) // abgeleitet, dunklere Stufe (Icon-Verlaufsende, Container-Text)
val PetrolBlueDark = Color(0xFFA3C6DE)

val SageGreenLight = Color(0xFF5B7563)
val SageGreenDark = Color(0xFFAECAB1) // auch als heller Container-Ton in Light-Theme genutzt

val SandTertiaryLight = Color(0xFFC9B896)
val SandTertiaryDark = Color(0xFFD8C9A3)

val TerracottaErrorLight = Color(0xFF8C4A44)
val TerracottaErrorDark = Color(0xFFC48178) // waermer/heller fuer Kontrast auf dunklem Grund

val OffWhiteBackground = Color(0xFFFAF9F6)
val OffWhiteSurface = Color(0xFFFFFFFF) // bg-raised: Cards/erhabene Flaechen in Light
val AnthraciteBackground = Color(0xFF15171A)
val AnthraciteSurface = Color(0xFF1C1F23) // bg-raised: Cards/erhabene Flaechen in Dark

val TextLight = Color(0xFF23262A)
val TextDimLight = Color(0xFF5C6166)
val BorderLight = Color(0xFFE4E0D8)

val TextDark = Color(0xFFEDEBE6)
val TextDimDark = Color(0xFF9DA3A8)
val BorderDark = Color(0xFF2C3034)

// Container-Toene (im Design-System nicht explizit spezifiziert, hier als
// gedeckte Tints der jeweiligen Grundfarbe abgeleitet, konsistent mit dem
// "ruhig statt verspielt"-Prinzip).
val PetrolContainerLight = Color(0xFFDCE7EE)
val SageContainerDark = Color(0xFF2E3B31)
val SandContainerDark = Color(0xFF3A331F)
val TerracottaContainerLight = Color(0xFFF4E0DE)
val TerracottaContainerDark = Color(0xFF3A2422)
