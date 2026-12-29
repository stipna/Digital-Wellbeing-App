package com.stephan.screenlock.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.lerp

/** Belegt alle sichtbaren Rollen, damit nirgends die violette Material-Grundpalette durchkommt. */
internal fun ScreenLockColors.toMaterial(): ColorScheme = darkColorScheme(
    primary = accent,
    onPrimary = ground,
    primaryContainer = accent900,
    onPrimaryContainer = accent300,
    inversePrimary = accent700,
    secondary = progress,
    onSecondary = ground,
    secondaryContainer = lerp(ground, progress, 0.16f),
    onSecondaryContainer = lerp(text, progress, 0.42f),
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
