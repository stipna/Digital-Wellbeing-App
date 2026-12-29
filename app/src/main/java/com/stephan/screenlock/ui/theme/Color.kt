package com.stephan.screenlock.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** mix(a, p, b) aus handoff/README.md: p Prozent von [a] in [b]. */
internal fun mix(a: Color, percent: Int, b: Color): Color = lerp(b, a, percent / 100f)

/** Farbrampe laut Token-Tabelle in handoff/README.md, vollstaendig aus der Palette berechnet. */
@Immutable
class ScreenLockColors(palette: ScreenLockPalette) {
    val ground = palette.ground
    val surface = palette.surface
    val text = palette.text
    val accent = palette.accent
    val warn = palette.warn
    val progress = palette.progress

    val track = mix(text, 10, ground)

    val accent300 = mix(accent, 42, text)
    val accent400 = mix(accent, 68, text)
    val accent600 = mix(accent, 72, ground)
    val accent700 = mix(accent, 50, ground)
    val accent800 = mix(accent, 30, ground)
    val accent900 = mix(accent, 16, ground)

    val neutral500 = mix(text, 56, ground)
    val neutral600 = mix(text, 42, ground)
    val neutral700 = mix(text, 30, ground)
    val neutral800 = mix(text, 20, ground)
    val neutral900 = mix(text, 12, ground)

    val warn300 = mix(warn, 42, text)
    val warn700 = mix(warn, 50, ground)
    val warn900 = mix(warn, 16, ground)
}
