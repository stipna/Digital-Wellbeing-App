package com.stephan.screenlock.ui.theme

import androidx.compose.ui.unit.dp

// 4dp-Grundraster gemaess claude/design-system.md.
object Dimens {
    val spacingXs = 4.dp
    val spacingSm = 8.dp
    val spacingMd = 16.dp
    val spacingLg = 24.dp
    val spacingXl = 32.dp
    val spacingXxl = 48.dp
    val spacingXxxl = 64.dp

    val radiusSmall = 8.dp   // Chips / kleine Buttons
    val radiusStandard = 16.dp // Cards / Dialoge
    val radiusLarge = 24.dp  // BottomSheets / grosse Cards
}

/**
 * "Glas"-Direction: eigene 0.7x-Dichte-Skala + Radien aus
 * design_handoff_screenlock_glas/README.md ("Spacing", "Radii"). Bewusst
 * getrennt von Dimens, da bestehende (noch nicht umgestellte) Screens weiter
 * das 4dp-Grundraster aus Dimens verwenden.
 */
object GlasDimens {
    val space2 = 8.dp
    val space3 = 12.dp
    val space4 = 14.dp
    val space6 = 20.dp
    val space8 = 28.dp

    val radiusChip = 5.dp
    val radiusButton = 8.dp
    val radiusCard = 14.dp
    val radiusTabBar = 18.dp
    val radiusPill = 999.dp
}
