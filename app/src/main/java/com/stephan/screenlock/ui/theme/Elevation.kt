package com.stephan.screenlock.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Elevation ist laut Handoff eine 1-dp-Kante plus weiche Umgebungsdunkelheit. */
@Immutable
data class Elevation(
    val edge: Color,
    val shadowOffsetY: Dp = 0.dp,
    val shadowBlur: Dp = 0.dp,
    val shadowAlpha: Float = 0f
) {
    companion object {
        val edgeWidth = 1.dp
    }
}

@Immutable
class ScreenLockElevation(colors: ScreenLockColors) {
    val sm = Elevation(edge = mix(colors.text, 20, colors.ground))
    val md = Elevation(mix(colors.text, 30, colors.ground), 6.dp, 18.dp, 0.55f)
    val lg = Elevation(mix(colors.text, 40, colors.ground), 16.dp, 40.dp, 0.65f)
}
