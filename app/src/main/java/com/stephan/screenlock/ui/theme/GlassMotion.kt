package com.stephan.screenlock.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Die vier Bewegungs-Muster aus design_handoff_screenlock_glas/README.md
 * ("Interactions & motion") — bewusst nur diese vier, nichts zusaetzliches
 * ("Motion is limited to the four patterns... Do not add more").
 */

/** Drift: translateY 0 -> -6dp -> 0, 8-11s ease-in-out, endlos. Hero-Cards, Onboarding-Marke, Atem-Scheibe. */
fun Modifier.glassDrift(durationMs: Int = 9000): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "drift")
    val offsetY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = durationMs
                0f at 0
                -6f at durationMs / 2
                0f at durationMs
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "driftY"
    )
    this.graphicsLayer { translationY = offsetY.dp.toPx() }
}

/** Breathe: opacity 0.5 -> 0.9 -> 0.5, 3.6s (Punkte) / 6-8s (Glows), endlos. */
fun Modifier.glassBreathe(durationMs: Int = 6000): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "breathe")
    val alpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = durationMs
                0.5f at 0
                0.9f at durationMs / 2
                0.5f at durationMs
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "breatheAlpha"
    )
    this.graphicsLayer { this.alpha = alpha }
}

/** Spin: 360 Grad ueber 60-120s, linear, endlos. Gestrichelte Orbit-Ringe (3a, 3d). */
fun Modifier.glassSpin(durationMs: Int = 90_000): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "spin")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(durationMs, easing = LinearEasing)),
        label = "spinAngle"
    )
    this.graphicsLayer { rotationZ = rotation }
}

/**
 * Ring fill: animiert den Sweep bei Ersteinblendung ab 0, 400ms ease-out
 * (README: "animate the sweep on entry"). Spaetere Aenderungen von target
 * (z.B. fortlaufender Timer) werden weiterhin sanft nachgezogen, nur eben
 * nicht nochmal von 0 aus.
 */
@Composable
fun rememberRingFillProgress(target: Float): State<Float> {
    val animatable = remember { Animatable(0f) }
    var isFirstComposition by remember { mutableStateOf(true) }
    LaunchedEffect(target) {
        val durationMs = if (isFirstComposition) 400 else 300
        isFirstComposition = false
        animatable.animateTo(target, animationSpec = tween(durationMs, easing = FastOutSlowInEasing))
    }
    return animatable.asState()
}
