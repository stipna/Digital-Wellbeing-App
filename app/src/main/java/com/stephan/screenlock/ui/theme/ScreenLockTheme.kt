package com.stephan.screenlock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

/**
 * Wurzel-Theme fuer die "Glas"-Direction (design_handoff_screenlock_glas/README.md).
 * Die App ist immer dunkel. Dynamic Color ist absichtlich nicht vorgesehen,
 * auch nicht als Option.
 */
@Composable
fun ScreenLockTheme(
    palette: ScreenLockPalette = ScreenLockPalette.Default,
    content: @Composable () -> Unit
) {
    val colors = remember(palette) { palette.deriveColors() }
    CompositionLocalProvider(LocalScreenLockColors provides colors) {
        MaterialTheme(
            colorScheme = remember(colors) { colors.toMaterial() },
            typography = ScreenLockTypography,
            shapes = ScreenLockShapes,
            content = content
        )
    }
}
