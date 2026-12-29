package com.stephan.screenlock.ui.screens.breathing

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.components.glass.PhosphorIcons
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassBreathe
import com.stephan.screenlock.ui.theme.glassDrift

/**
 * 3h Atem-Session. Wird von 3d (Fokus läuft) verlinkt ("Kurz durchatmen") —
 * das Referenzdesign spezifiziert keinen expliziten Einstiegspunkt-Button,
 * nur "pushed from Fokus" (README "Navigation"), daher diese pragmatische
 * Wahl.
 */
@Composable
fun BreathingScreen(onFinish: () -> Unit, viewModel: BreathSessionViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current

    LaunchedEffect(uiState.finished) {
        if (uiState.finished) onFinish()
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.ground)) {
        GlassGlow(
            color = colors.accent,
            modifier = Modifier.align(Alignment.Center),
            opacity = 0.20f,
            diameter = 460.dp
        )

        Column(modifier = Modifier.fillMaxSize().padding(GlasDimens.space6)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Zurück",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                    modifier = Modifier.align(Alignment.CenterStart).clickable(onClick = onFinish)
                )
                Text(
                    "Runterkommen",
                    style = ScreenLockType.sectionLabel.copy(color = colors.neutral500),
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(Modifier.weight(1f))

            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(270.dp)
                        .glassBreathe(8000)
                        .border(1.dp, colors.accent.copy(alpha = 0.25f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .border(1.dp, colors.accent.copy(alpha = 0.18f), CircleShape)
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .size(150.dp)
                        .glassDrift(8000)
                        .clip(RoundedCornerShape(28.dp))
                        .background(colors.surface.copy(alpha = 0.72f))
                        .border(1.dp, colors.accent.copy(alpha = 0.3f), RoundedCornerShape(28.dp))
                ) {
                    Text(uiState.phase.label, style = ScreenLockType.rowLabel.copy(color = colors.text))
                    Spacer(Modifier.height(GlasDimens.space2))
                    Text(
                        "${uiState.phaseSecond}",
                        style = ScreenLockType.heroNumber.copy(color = colors.accent300)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Text("Box Breathing", style = ScreenLockType.screenTitle.copy(color = colors.text), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(GlasDimens.space2))
            Text(
                "Vier Sekunden einatmen, vier halten, vier ausatmen, vier halten.",
                style = ScreenLockType.body.copy(color = colors.neutral500),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(GlasDimens.space6))
            LinearProgressIndicator(
                progress = { uiState.elapsedSeconds.toFloat() / uiState.totalSeconds },
                modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                color = colors.accent,
                trackColor = colors.track
            )
            Spacer(Modifier.height(GlasDimens.space2))
            Text(
                "${formatMinSec(uiState.elapsedSeconds)} / ${formatMinSec(uiState.totalSeconds)}",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
            )

            Spacer(Modifier.height(GlasDimens.space8))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (uiState.soundOn) "Ton an" else "Ton aus",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                    modifier = Modifier.clickable { viewModel.onToggleSound() }
                )
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .border(1.dp, colors.accent, CircleShape)
                        .clickable { viewModel.onTogglePause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(PhosphorIcons.Pause),
                        contentDescription = if (uiState.paused) "Fortsetzen" else "Pause",
                        tint = colors.accent300,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    "Beenden",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                    modifier = Modifier.clickable(onClick = onFinish)
                )
            }
        }
    }
}

private fun formatMinSec(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
