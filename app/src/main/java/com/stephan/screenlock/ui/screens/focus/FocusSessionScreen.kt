package com.stephan.screenlock.ui.screens.focus

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.components.glass.GlassProgressRing
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassBreathe
import com.stephan.screenlock.ui.theme.glassSpin

private const val MAX_APP_TILES = 4

/**
 * 3d Fokus läuft. onFinish traegt sowohl "Beenden" als auch das automatische
 * Ende bei Ablauf des Timers (siehe LaunchedEffect(uiState.finished)).
 * onOpenBreathing verlinkt zu 3h — das README nennt dafuer keinen konkreten
 * Button, nur "pushed from Fokus" (Abschnitt "Navigation"); "Kurz
 * durchatmen" ist die pragmatische Umsetzung dieser Verbindung.
 */
@Composable
fun FocusSessionScreen(onFinish: () -> Unit, onOpenBreathing: () -> Unit = {}, viewModel: FocusSessionViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current

    LaunchedEffect(uiState.finished) {
        if (uiState.finished) onFinish()
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.ground)) {
        GlassGlow(
            color = colors.accent,
            modifier = Modifier.align(Alignment.Center).glassBreathe(6000),
            opacity = 0.22f,
            diameter = 420.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = GlasDimens.space6, vertical = GlasDimens.space6)
                .padding(bottom = GlasDimens.tabBarClearance)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Schließen",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                    modifier = Modifier.clickable(onClick = onFinish)
                )
                if (uiState.started) LivePill()
            }

            Spacer(Modifier.weight(1f))

            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                Canvas(modifier = Modifier.size(300.dp).glassSpin(120_000)) {
                    drawCircle(
                        color = colors.accent.copy(alpha = 0.4f),
                        radius = size.minDimension / 2,
                        style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f)))
                    )
                }
                GlassProgressRing(
                    progress = uiState.elapsedMs.toFloat() / uiState.totalMs,
                    color = colors.progress,
                    trackColor = colors.track,
                    size = 256.dp,
                    strokeWidth = 8.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(formatRemaining(uiState.totalMs - uiState.elapsedMs), style = ScreenLockType.displayNumber.copy(color = colors.text))
                        Text("von ${uiState.totalMs / 60_000} min", style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
                        Spacer(Modifier.height(GlasDimens.space3))
                        Box(modifier = Modifier.width(40.dp).height(1.dp).background(colors.neutral800))
                        Spacer(Modifier.height(GlasDimens.space3))
                        Text("Runde ${uiState.round} von ${uiState.totalRounds}", style = ScreenLockType.secondaryMeta.copy(color = colors.accent300))
                    }
                }
            }
            if (uiState.started) {
                Spacer(Modifier.height(GlasDimens.space4))
                Text(
                    "Kurz durchatmen",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenBreathing),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.weight(1f))

            if (uiState.blockedApps.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.SecondaryCard) {
                    Text("Gesperrte Apps bleiben zu", style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
                    Spacer(Modifier.height(GlasDimens.space3))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        uiState.blockedApps.take(MAX_APP_TILES).forEach { app ->
                            Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(GlasDimens.radiusButton)).background(colors.track)) {
                                app.icon?.let { Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(34.dp)) }
                            }
                            Spacer(Modifier.width(GlasDimens.space2))
                        }
                        val extra = uiState.blockedApps.size - MAX_APP_TILES
                        if (extra > 0) {
                            Text("+$extra", style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
                        }
                    }
                }
                Spacer(Modifier.height(GlasDimens.space6))
            }

            if (uiState.started) {
                Row(horizontalArrangement = Arrangement.spacedBy(GlasDimens.space3)) {
                    GlassOutlinedButton(
                        text = if (uiState.paused) "Fortsetzen" else "Pause",
                        onClick = { viewModel.onTogglePause() },
                        modifier = Modifier.weight(1f),
                        borderColor = colors.neutral700,
                        labelColor = colors.neutral500
                    )
                    GlassOutlinedButton(
                        text = "Beenden",
                        onClick = { viewModel.onEndSession() },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                GlassOutlinedButton(
                    text = "Start",
                    onClick = { viewModel.onStart() },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun LivePill() {
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(GlasDimens.radiusPill)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clip(shape).background(colors.accent900, shape).padding(horizontal = GlasDimens.space3, vertical = GlasDimens.space2)
    ) {
        Box(contentAlignment = Alignment.Center) {
            GlassGlow(color = colors.accent, opacity = 0.5f, diameter = 8.dp)
            Box(modifier = Modifier.size(6.dp).glassBreathe(3600).clip(CircleShape).background(colors.accent300))
        }
        Spacer(Modifier.width(GlasDimens.space2))
        Text("Fokus aktiv", style = ScreenLockType.secondaryMeta.copy(color = colors.accent300))
    }
}

private fun formatRemaining(remainingMs: Long): String {
    val totalSeconds = (remainingMs / 1000).coerceAtLeast(0)
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
