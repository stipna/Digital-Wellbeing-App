package com.stephan.screenlock.ui.screens.consent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType

private val SECTIONS = listOf(
    "Was die App erfährt" to
        "Welche App du gerade öffnest (Name des App-Pakets) und wann. Texte, Eingaben und Bildschirminhalte liest ScreenLock nicht.",
    "Wofür" to
        "Um beim Öffnen einer App, die du gesperrt oder begrenzt hast, den Reflexionsbildschirm zu zeigen. " +
        "Bei Apps mit Zeitlimit speichert ScreenLock außerdem Beginn und Ende der Nutzung für deine Statistik.",
    "Wo die Daten bleiben" to
        "Nur auf diesem Gerät. ScreenLock hat keinen Internetzugriff und gibt nichts weiter."
)

/**
 * Hervorgehobene Offenlegung nach der Google-Play-Richtlinie zur
 * AccessibilityService API. Sie steht vor jedem Weg in die
 * Bedienungshilfen-Einstellungen. Nur der Zustimmen-Button zaehlt als Ja,
 * Zurueck und "Nicht jetzt" zaehlen als Nein.
 */
@Composable
fun AccessibilityConsentScreen(onAgree: () -> Unit, onDecline: () -> Unit) {
    val colors = LocalScreenLockColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.ground)
            .padding(horizontal = GlasDimens.space8, vertical = GlasDimens.space6)
    ) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text("BEDIENUNGSHILFE", style = ScreenLockType.sectionLabel.copy(color = colors.accent300))
            Spacer(Modifier.height(GlasDimens.space2))
            Text(
                "ScreenLock braucht deine Zustimmung",
                style = ScreenLockType.onboardingHeadline.copy(color = colors.text)
            )
            Spacer(Modifier.height(GlasDimens.space3))
            Text(
                "Um Apps zu sperren, nutzt ScreenLock die Bedienungshilfen-Schnittstelle (AccessibilityService API) von Android.",
                style = ScreenLockType.body.copy(color = colors.neutral500)
            )
            Spacer(Modifier.height(GlasDimens.space6))
            SECTIONS.forEach { (title, text) ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(title, style = ScreenLockType.cardTitle.copy(color = colors.text))
                    Spacer(Modifier.height(GlasDimens.space1))
                    Text(text, style = ScreenLockType.body.copy(color = colors.neutral500))
                }
                Spacer(Modifier.height(GlasDimens.space3))
            }
            Text(
                "Ohne Zustimmung bleiben Sperren und Zeitlimits aus. Du kannst sie jederzeit in den Android-Einstellungen unter Bedienungshilfen widerrufen.",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
            )
            Spacer(Modifier.height(GlasDimens.space4))
        }
        GlassOutlinedButton(
            text = "Zustimmen und Einstellungen öffnen",
            onClick = onAgree,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(GlasDimens.space2))
        GlassOutlinedButton(
            text = "Nicht jetzt",
            onClick = onDecline,
            modifier = Modifier.fillMaxWidth(),
            borderColor = colors.neutral700,
            labelColor = colors.neutral500
        )
    }
}
