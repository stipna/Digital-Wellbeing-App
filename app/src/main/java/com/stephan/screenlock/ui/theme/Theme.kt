package com.stephan.screenlock.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Dynamic Color (Material You) bewusst nicht verwendet, siehe claude/design-system.md.
// Vollstaendiges ColorScheme (alle Rollen explizit gesetzt) — sonst fallen
// unspezifizierte Rollen (surfaceVariant, primaryContainer, ...) auf
// Material3s lila Baseline-Palette zurueck statt auf unsere Tokens.

private val LightColors = lightColorScheme(
    primary = PetrolBlueLight,
    onPrimary = OffWhiteBackground,
    primaryContainer = PetrolContainerLight,
    onPrimaryContainer = PetrolBlueDeep,

    secondary = SageGreenLight,
    onSecondary = OffWhiteBackground,
    secondaryContainer = SageGreenDark,
    onSecondaryContainer = TextLight,

    tertiary = SandTertiaryLight,
    onTertiary = TextLight,
    tertiaryContainer = SandTertiaryLight,
    onTertiaryContainer = TextLight,

    error = TerracottaErrorLight,
    onError = OffWhiteBackground,
    errorContainer = TerracottaContainerLight,
    onErrorContainer = TerracottaErrorLight,

    background = OffWhiteBackground,
    onBackground = TextLight,
    surface = OffWhiteSurface,
    onSurface = TextLight,
    surfaceVariant = BorderLight,
    onSurfaceVariant = TextDimLight,
    outline = BorderLight
)

private val DarkColors = darkColorScheme(
    primary = PetrolBlueDark,
    onPrimary = AnthraciteBackground,
    primaryContainer = PetrolBlueDeep,
    onPrimaryContainer = PetrolBlueDark,

    secondary = SageGreenDark,
    onSecondary = AnthraciteBackground,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = SageGreenDark,

    tertiary = SandTertiaryDark,
    onTertiary = AnthraciteBackground,
    tertiaryContainer = SandContainerDark,
    onTertiaryContainer = SandTertiaryDark,

    error = TerracottaErrorDark,
    onError = AnthraciteBackground,
    errorContainer = TerracottaContainerDark,
    onErrorContainer = TerracottaErrorDark,

    background = AnthraciteBackground,
    onBackground = TextDark,
    surface = AnthraciteSurface,
    onSurface = TextDark,
    surfaceVariant = BorderDark,
    onSurfaceVariant = TextDimDark,
    outline = BorderDark
)

@Composable
fun WellbeingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = WellbeingTypography,
        shapes = WellbeingShapes,
        content = content
    )
}
