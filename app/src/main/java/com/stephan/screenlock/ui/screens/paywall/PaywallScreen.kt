package com.stephan.screenlock.ui.screens.paywall

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassBreathe

private data class Benefit(val title: String, val comparison: String)

private val BENEFITS = listOf(
    Benefit("Unbegrenzte App-Limits", "Kostenlos: nur 1 App"),
    Benefit("Alle Glas-Paletten", "Kostenlos: nur Nocturne"),
    Benefit("Voller Statistik-Verlauf", "Kostenlos: nur 7 Tage")
)

// TODO: "Kauf nicht erkannt?"-Link + echte launchPurchaseFlow/
// restoreExistingPurchases-Anbindung an BillingRepository, sobald
// Play-Console-Produkt-ID vorliegt (siehe claude/project-setup.md).
/**
 * 3k Paywall. onClose ist nur gesetzt, wenn der Screen ueber Preferences'
 * "Freischalten" freiwillig erreicht wurde ("Schliessen" oben rechts). Wird
 * PaywallScreen dagegen von PremiumGate erzwungen (Trial abgelaufen, kein
 * Lifetime-Kauf), bleibt onClose null — dann gibt es bewusst keine
 * Zurueck-Navigation (Hard-Paywall gemaess claude/project-setup.md).
 */
@Composable
fun PaywallScreen(onClose: (() -> Unit)? = null, viewModel: PaywallViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current

    Box(modifier = Modifier.fillMaxSize().background(colors.ground)) {
        GlassGlow(
            color = colors.accent,
            modifier = Modifier.align(Alignment.TopEnd),
            opacity = 0.20f,
            diameter = 380.dp,
            offsetX = 140.dp,
            offsetY = (-100).dp
        )
        GlassGlow(
            color = colors.warn,
            modifier = Modifier.align(Alignment.BottomStart),
            opacity = 0.14f,
            diameter = 320.dp,
            offsetX = (-120).dp,
            offsetY = 120.dp
        )

        Column(modifier = Modifier.fillMaxSize().padding(GlasDimens.space6)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (onClose != null) {
                    Text(
                        "Schließen",
                        style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                        modifier = Modifier.clickable(onClick = onClose)
                    )
                }
            }

            Spacer(Modifier.height(GlasDimens.space4))
            TrialPill(remainingDays = uiState.remainingTrialDays)

            Spacer(Modifier.height(GlasDimens.space6))
            Text(
                "Einmal zahlen,\nfür immer behalten",
                style = ScreenLockType.paywallHeadline.copy(color = colors.text)
            )
            Spacer(Modifier.height(GlasDimens.space3))
            Text(
                "Kein Abo, keine wiederkehrenden Kosten. Ein einziger Kauf schaltet ScreenLock dauerhaft frei.",
                style = ScreenLockType.body.copy(color = colors.neutral500)
            )

            Spacer(Modifier.height(GlasDimens.space8))
            Column(verticalArrangement = Arrangement.spacedBy(GlasDimens.space4)) {
                BENEFITS.forEach { benefit -> BenefitRow(benefit) }
            }

            Spacer(Modifier.weight(1f))

            GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.PrimaryCard) {
                Text(
                    "LIFETIME · EINMALIG, INKL. MWST.",
                    style = ScreenLockType.sectionLabel.copy(color = colors.neutral600)
                )
                Spacer(Modifier.height(GlasDimens.space2))
                Text(uiState.formattedPrice, style = ScreenLockType.priceNumber.copy(color = colors.text))
                Spacer(Modifier.height(GlasDimens.space4))
                GlassOutlinedButton(
                    text = "Jetzt freischalten",
                    onClick = { /* TODO: launchPurchaseFlow */ },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(GlasDimens.space3))
                Text(
                    "Käufe wiederherstellen",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.neutral600),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { /* TODO: restoreExistingPurchases */ },
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun TrialPill(remainingDays: Int) {
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(GlasDimens.radiusPill)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(shape)
            .background(colors.accent900, shape)
            .padding(horizontal = GlasDimens.space3, vertical = GlasDimens.space2)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .glassBreathe(3600)
                .clip(CircleShape)
                .background(colors.accent300)
        )
        Spacer(Modifier.width(GlasDimens.space2))
        Text(
            "Testphase — noch $remainingDays ${if (remainingDays == 1) "Tag" else "Tage"}",
            style = ScreenLockType.secondaryMeta.copy(color = colors.accent300)
        )
    }
}

@Composable
private fun BenefitRow(benefit: Benefit) {
    val colors = LocalScreenLockColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(colors.accent900)
        )
        Spacer(Modifier.width(GlasDimens.space3))
        Column {
            Text(benefit.title, style = ScreenLockType.rowLabel.copy(color = colors.text))
            Text(benefit.comparison, style = ScreenLockType.secondaryMeta.copy(color = colors.neutral600))
        }
    }
}
