package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.rememberRingFillProgress

/**
 * Der wiederkehrende Progress-Ring (3b Home, 3d Fokus, 3f Reflexion, ...).
 * Runde Enden, Sweep animiert bei Ersteinblendung (README "Ring fill").
 * content sitzt zentriert im Ring (z.B. Timer-Text) — bewusst als Slot statt
 * fester Parameter, da jeder Screen einen anderen Inhalt zeigt.
 */
@Composable
fun GlassProgressRing(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    strokeWidth: Dp = 6.dp,
    animateOnEntry: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val animated by rememberRingFillProgress(progress)
    val displayedProgress = if (animateOnEntry) animated else progress
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { displayedProgress },
            modifier = Modifier.fillMaxSize(),
            color = color,
            trackColor = trackColor,
            strokeWidth = strokeWidth,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp
        )
        content()
    }
}
