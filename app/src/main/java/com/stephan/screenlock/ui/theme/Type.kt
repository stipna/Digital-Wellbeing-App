package com.stephan.screenlock.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.stephan.screenlock.R

@OptIn(ExperimentalTextApi::class)
private fun inter(weight: FontWeight) = Font(
    resId = R.font.inter,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

private val Inter = FontFamily(
    inter(FontWeight.Light),
    inter(FontWeight.Normal),
    inter(FontWeight.Medium)
)

private fun style(
    size: TextUnit,
    weight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = 1.4.em,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    tabular: Boolean = false
) = TextStyle(
    fontFamily = Inter,
    fontSize = size,
    fontWeight = weight,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    fontFeatureSettings = if (tabular) TABULAR_FIGURES else null
)

/** Veraenderliche Zahlen brauchen Tabellenziffern, sonst springen Ringe und Listen. */
const val TABULAR_FIGURES = "tnum"

/** Textstile laut handoff/README.md. */
object ScreenLockType {
    val display = style(62.sp, FontWeight.Light, 1.em, (-0.03).em, tabular = true)
    val hero = style(34.sp, FontWeight.Light, 1.em, tabular = true)
    val headline = style(28.sp, lineHeight = 1.25.em)
    val screenTitle = style(22.sp)
    val cardTitle = style(14.sp, FontWeight.Medium)
    val body = style(13.sp, lineHeight = 1.6.em)
    val rowLabel = style(13.sp)
    val rowValue = style(13.sp, tabular = true)
    val secondary = style(12.sp, tabular = true)
    val sectionLabel = style(11.sp, letterSpacing = 0.10.em)
    val tabLabel = style(10.sp)
    val tabLabelActive = style(10.sp, FontWeight.Medium)
}

val ScreenLockTypography = with(ScreenLockType) {
    Typography(
        displayLarge = display,
        displayMedium = hero,
        displaySmall = hero,
        headlineLarge = headline,
        headlineMedium = headline,
        headlineSmall = screenTitle,
        titleLarge = screenTitle,
        titleMedium = cardTitle,
        titleSmall = cardTitle,
        bodyLarge = body,
        bodyMedium = body,
        bodySmall = secondary,
        labelLarge = cardTitle,
        labelMedium = sectionLabel,
        labelSmall = tabLabel
    )
}
