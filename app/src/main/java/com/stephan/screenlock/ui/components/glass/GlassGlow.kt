package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Radialer Glow hinter dem Inhalt eines Screens (README "Glows") — reine
 * Dekoration, faengt keine Beruehrungen ab (Canvas ohne pointerInput). Der
 * weiche Rand des radialen Gradienten uebernimmt bereits die Wirkung eines
 * Blurs, daher kein zusaetzlicher RenderEffect noetig — anders als bei den
 * Glass-Cards ist hier "Blur" strukturell schon Teil des Gradienten selbst.
 */
@Composable
fun GlassGlow(
    color: Color,
    modifier: Modifier = Modifier,
    opacity: Float = 0.20f,
    diameter: Dp = 360.dp,
    offsetX: Dp = 0.dp,
    offsetY: Dp = 0.dp
) {
    Canvas(
        modifier = modifier
            .size(diameter)
            .offset(x = offsetX, y = offsetY)
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = opacity),
                    color.copy(alpha = opacity * 0.4f),
                    color.copy(alpha = 0f)
                ),
                radius = size.minDimension / 2
            ),
            radius = size.minDimension / 2
        )
    }
}
