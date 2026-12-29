package com.stephan.screenlock.ui.components.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import com.stephan.screenlock.ui.theme.DISABLED_ALPHA
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType

private const val PRESS_TINT_MS = 120

/**
 * Outlined-Button aus der Glas-Direction: 1dp Kante, 8dp Radius, 14dp
 * Innenabstand. Gedrueckt faerbt er sich in accent-900, deaktiviert sinkt die
 * Deckkraft auf 45 %. borderColor/labelColor sind fuer neutrale Varianten
 * (3d "Pause") ueberschreibbar.
 */
@Composable
fun GlassOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = LocalScreenLockColors.current.accent,
    labelColor: Color = LocalScreenLockColors.current.accent300
) {
    val pressedColor = LocalScreenLockColors.current.accent900
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val background by animateColorAsState(
        targetValue = if (pressed) pressedColor else pressedColor.copy(alpha = 0f),
        animationSpec = tween(PRESS_TINT_MS),
        label = "buttonPress"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.alpha(if (enabled) 1f else DISABLED_ALPHA),
        shape = RoundedCornerShape(GlasDimens.radiusButton),
        border = BorderStroke(GlasDimens.edgeWidth, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = background,
            contentColor = labelColor,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = labelColor
        ),
        contentPadding = PaddingValues(GlasDimens.space4),
        interactionSource = interactionSource
    ) {
        Text(text, style = ScreenLockType.rowLabel.copy(color = labelColor))
    }
}
