package com.stephan.screenlock.ui.screens.lock

import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stephan.screenlock.service.AppLockAccessibilityService
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import kotlinx.coroutines.delay

private val REFLECTION_REASONS = listOf(
    "Ich langweile mich",
    "Ich brauche eine Pause",
    "Ich suche etwas Bestimmtes"
)

/**
 * 3f Sperre & Reflexion. Warn-Farbe gilt laut Design-System-Regel NUR fuer
 * Limit-Ueberschreitung (README: "warn appears only on over-limit states"),
 * daher warn-Ringe/Glow/Kicker nur bei LIMIT_EXCEEDED — BLOCKED und
 * LIMIT_REMINDER bleiben im normalen accent-Ton. Bei LIMIT_EXCEEDED gibt es
 * bewusst KEINEN Bypass-Link (anders als im Design-Vorbild vorgesehen) — das
 * war ein expliziter, mit dem Nutzer abgestimmter Fix in dieser Session:
 * sonst liesse sich das Tageslimit durch wiederholtes Bypassen aushebeln.
 * "Zurueck" ist immer sofort verfuegbar; der zweite Button/Link haengt vom
 * Grund ab und ist an den Countdown gebunden.
 */
@Composable
fun LockScreen(
    blockedPackageName: String,
    reason: LockReason = LockReason.BLOCKED,
    onFinish: () -> Unit,
    viewModel: LockScreenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val colors = LocalScreenLockColors.current
    val isExceeded = reason == LockReason.LIMIT_EXCEEDED
    val ringColor = if (isExceeded) colors.warn else colors.accent

    val blockedAppLabel = remember(blockedPackageName) {
        runCatching {
            val info = context.packageManager.getApplicationInfo(blockedPackageName, 0)
            context.packageManager.getApplicationLabel(info).toString()
        }.getOrNull()
    }
    val blockedAppIcon = remember(blockedPackageName) {
        runCatching {
            val drawable = context.packageManager.getApplicationIcon(blockedPackageName)
            (drawable as? BitmapDrawable)?.bitmap ?: drawable.toBitmap(96, 96)
        }.getOrNull()
    }

    val fadeAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(1f) }
    var secondsRemaining by remember { mutableIntStateOf(uiState.countdownSeconds) }
    var countdownFinished by remember { mutableStateOf(false) }
    var selectedReasonIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(uiState.isReady) {
        if (!uiState.isReady) return@LaunchedEffect
        fadeAnim.animateTo(1f, animationSpec = tween(400))
    }
    LaunchedEffect(uiState.isReady) {
        if (!uiState.isReady) return@LaunchedEffect
        progressAnim.snapTo(1f)
        progressAnim.animateTo(
            0f,
            animationSpec = tween(durationMillis = uiState.countdownSeconds * 1000, easing = LinearEasing)
        )
    }
    LaunchedEffect(uiState.isReady) {
        if (!uiState.isReady) return@LaunchedEffect
        var remaining = uiState.countdownSeconds
        secondsRemaining = remaining
        while (remaining > 0) {
            delay(1000)
            remaining -= 1
            secondsRemaining = remaining
        }
        countdownFinished = true
    }

    val continueAction: () -> Unit = {
        // Muss VOR dem Start der App passieren, sonst blockt der
        // AccessibilityService sie sofort wieder (Loop-Bug).
        AppLockAccessibilityService.markBypassed(blockedPackageName, uiState.bypassGraceMinutes * 60_000L)
        viewModel.onBypassed(blockedPackageName)
        context.packageManager.getLaunchIntentForPackage(blockedPackageName)?.let {
            context.startActivity(it)
        }
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fadeAnim.value }
            .background(colors.ground)
    ) {
        GlassGlow(
            color = ringColor,
            modifier = Modifier.align(Alignment.TopCenter),
            opacity = if (isExceeded) 0.16f else 0.20f,
            diameter = 400.dp,
            offsetY = (-140).dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = GlasDimens.space6, vertical = GlasDimens.space8),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            blockedAppIcon?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(GlasDimens.radiusButton))
                )
                Spacer(Modifier.height(GlasDimens.space4))
            }

            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progressAnim.value },
                    color = ringColor,
                    trackColor = ringColor.copy(alpha = 0.15f),
                    strokeWidth = 5.dp,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.size(132.dp)
                )
                Text(
                    text = if (countdownFinished) "✓" else "0:${secondsRemaining.toString().padStart(2, '0')}",
                    style = ScreenLockType.heroNumber.copy(color = colors.text, fontSize = 28.sp)
                )
            }
            Spacer(Modifier.height(GlasDimens.space6))

            if (isExceeded) {
                Text(
                    "TAGESLIMIT ERREICHT",
                    style = ScreenLockType.sectionLabel.copy(color = colors.warn300)
                )
                Spacer(Modifier.height(GlasDimens.space2))
            }

            Text(
                "Warum willst du ${blockedAppLabel ?: "diese App"} jetzt öffnen?",
                style = ScreenLockType.lockHeadline.copy(color = colors.text),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(GlasDimens.space2))
            Text(
                "Wähle einen Grund. Die Antwort bleibt auf deinem Gerät.",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(GlasDimens.space6))

            REFLECTION_REASONS.forEachIndexed { index, text ->
                ReasonOption(
                    text = text,
                    selected = selectedReasonIndex == index,
                    accentColor = ringColor,
                    onClick = { selectedReasonIndex = index }
                )
                if (index != REFLECTION_REASONS.lastIndex) {
                    Spacer(Modifier.height(GlasDimens.space2))
                }
            }

            Spacer(Modifier.weight(1f))

            GlassOutlinedButton(
                text = "Zurück zum Startbildschirm",
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth(),
                borderColor = colors.accent,
                labelColor = colors.accent300
            )

            when (reason) {
                LockReason.LIMIT_REMINDER -> {
                    AnimatedVisibility(visible = countdownFinished, modifier = Modifier.fillMaxWidth()) {
                        GlassOutlinedButton(
                            text = "Weiter zur App",
                            onClick = continueAction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = GlasDimens.space2),
                            borderColor = colors.accent,
                            labelColor = colors.accent300
                        )
                    }
                }
                LockReason.BLOCKED -> {
                    AnimatedVisibility(
                        visible = countdownFinished && uiState.bypassAllowed,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = continueAction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = GlasDimens.space2)
                        ) {
                            Text(
                                "Trotzdem öffnen — ${uiState.bypassGraceMinutes} min",
                                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral600)
                            )
                        }
                    }
                }
                LockReason.LIMIT_EXCEEDED -> Unit // bewusst kein zweiter Button — siehe Klassenkommentar.
            }
        }
    }
}

@Composable
private fun ReasonOption(text: String, selected: Boolean, accentColor: Color, onClick: () -> Unit) {
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(GlasDimens.radiusCard)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) accentColor.copy(alpha = 0.16f) else colors.surface.copy(alpha = GlassLevel.SecondaryCard.alpha),
                shape
            )
            .border(1.dp, if (selected) accentColor else colors.neutral800, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(GlasDimens.space4)
    ) {
        Text(text, style = ScreenLockType.rowLabel.copy(color = colors.text))
    }
}
