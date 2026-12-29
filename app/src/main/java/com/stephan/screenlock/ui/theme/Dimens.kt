package com.stephan.screenlock.ui.theme

import androidx.compose.ui.unit.dp

/** Abstaende und Radien aus design_handoff_screenlock_glas/README.md (0,7-fache Dichte). */
object GlasDimens {
    val space1 = 4.dp
    val space2 = 8.dp
    val space3 = 12.dp
    val space4 = 14.dp
    val space6 = 20.dp
    val space8 = 28.dp

    val radiusChip = 5.dp
    val radiusButton = 8.dp
    val radiusCard = 14.dp
    val radiusSegment = 10.dp
    val radiusTabBar = 18.dp
    val radiusPill = 999.dp

    /** Platz am Ende scrollbarer Inhalte, damit die schwebende Tab-Leiste nichts verdeckt. */
    val tabBarClearance = 96.dp

    val edgeWidth = 1.dp
}

/** Deckkraft deaktivierter Bedienelemente. */
const val DISABLED_ALPHA = 0.45f
