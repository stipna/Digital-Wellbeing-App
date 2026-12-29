package com.stephan.screenlock.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalScreenLockColors = staticCompositionLocalOf<ScreenLockColors> {
    error("ScreenLockTheme fehlt")
}
private val LocalScreenLockElevation = staticCompositionLocalOf<ScreenLockElevation> {
    error("ScreenLockTheme fehlt")
}

object ScreenLockTheme {
    val colors: ScreenLockColors
        @Composable @ReadOnlyComposable get() = LocalScreenLockColors.current
    val elevation: ScreenLockElevation
        @Composable @ReadOnlyComposable get() = LocalScreenLockElevation.current
}

/** Dynamic Color ist absichtlich nicht vorgesehen, auch nicht als Option. */
@Composable
fun ScreenLockTheme(
    palette: ScreenLockPalette = ScreenLockPalette.RepoTokens,
    content: @Composable () -> Unit
) {
    val colors = remember(palette) { ScreenLockColors(palette) }
    val elevation = remember(colors) { ScreenLockElevation(colors) }
    CompositionLocalProvider(
        LocalScreenLockColors provides colors,
        LocalScreenLockElevation provides elevation
    ) {
        MaterialTheme(
            colorScheme = remember(colors) { colors.toMaterial() },
            typography = ScreenLockTypography,
            shapes = ScreenLockShapes,
            content = content
        )
    }
}

/** Belegt alle sichtbaren Rollen, damit nirgends die violette Material-Grundpalette durchkommt. */
internal fun ScreenLockColors.toMaterial(): ColorScheme = darkColorScheme(
    primary = accent,
    onPrimary = ground,
    primaryContainer = accent900,
    onPrimaryContainer = accent300,
    inversePrimary = accent700,
    secondary = progress,
    onSecondary = ground,
    secondaryContainer = mix(progress, 16, ground),
    onSecondaryContainer = mix(progress, 42, text),
    tertiary = accent400,
    onTertiary = ground,
    tertiaryContainer = accent800,
    onTertiaryContainer = accent300,
    error = warn,
    onError = ground,
    errorContainer = warn900,
    onErrorContainer = warn300,
    background = ground,
    onBackground = text,
    surface = ground,
    onSurface = text,
    surfaceVariant = track,
    onSurfaceVariant = neutral500,
    surfaceTint = accent,
    inverseSurface = text,
    inverseOnSurface = ground,
    outline = neutral700,
    outlineVariant = neutral800,
    scrim = ground,
    surfaceBright = neutral900,
    surfaceDim = ground,
    surfaceContainerLowest = ground,
    surfaceContainerLow = surface,
    surfaceContainer = surface,
    surfaceContainerHigh = track,
    surfaceContainerHighest = neutral900
)
