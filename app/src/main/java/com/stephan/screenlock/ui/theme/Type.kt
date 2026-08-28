package com.stephan.screenlock.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.stephan.screenlock.R

// Ein Font-Weight-Paar (Normal/Medium), kein Bold in Fliesstext.
// Systemfont als Default, zentral austauschbar.
private val WellbeingFontFamily = FontFamily.Default

val WellbeingTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = WellbeingFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = WellbeingFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 30.sp
    ),
    labelLarge = TextStyle(
        fontFamily = WellbeingFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
)

// --- "Glas"-Direction: Inter-Variable-Font + Typo-Skala aus
// design_handoff_screenlock_glas/README.md ("Typography — Inter throughout").
// Eigenstaendig neben WellbeingTypography, bis Screens einzeln auf die neue
// Direction umgestellt werden (siehe design_handoff_screenlock_glas/PROMPT.md,
// Build-Reihenfolge).

@OptIn(ExperimentalTextApi::class)
private fun interFont(weight: Int) = Font(
    resId = R.font.inter_variable,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

val InterFontFamily = FontFamily(
    interFont(300),
    interFont(400),
    interFont(500)
)

// Jede Zahl, die sich aendern kann (Timer, Zaehler, Prozent), braucht
// Tabellen-Ziffern, sonst "jittern" Ring-Labels und Listen bei jedem Update.
// Laut README nicht optional — als eigene TextStyle zum Draufkopieren
// (style.merge(TabularFigures)) statt in jede Deklaration unten dupliziert.
val TabularFigures = TextStyle(fontFeatureSettings = "tnum")

/**
 * Eine TextStyle-Zeile pro Eintrag aus der README-Typotabelle. sectionLabel
 * ist bewusst OHNE Grossschreibung definiert — das ist ein reiner
 * Text-Transform am Aufrufer (text.uppercase()), keine TextStyle-Eigenschaft.
 */
object ScreenLockType {
    val displayNumber = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 62.sp,
        lineHeight = 62.sp,
        letterSpacing = (-0.03).em,
        fontFeatureSettings = "tnum"
    )
    val heroNumber = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 32.sp,
        lineHeight = 32.sp,
        fontFeatureSettings = "tnum"
    )
    val screenTitle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp
    )
    val lockHeadline = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 30.sp
    )
    val paywallHeadline = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 38.sp
    )
    val priceNumber = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 26.sp,
        fontFeatureSettings = "tnum"
    )
    val reportHeadline = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 33.sp
    )
    val streakNumber = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 56.sp,
        lineHeight = 56.sp,
        fontFeatureSettings = "tnum"
    )
    val insightTitle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp
    )
    val insightBody = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 19.2.sp
    )
    val onboardingHeadline = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 35.sp
    )
    val cardTitle = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp
    )
    val body = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 21.sp
    )
    val rowLabel = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    )
    val secondaryMeta = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp
    )
    val sectionLabel = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        letterSpacing = 0.10.em
    )
    val tabLabel = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp
    )
    val tabLabelActive = tabLabel.copy(fontWeight = FontWeight.Medium)
}
