package com.stephan.screenlock.ui.components.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.DISABLED_ALPHA
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors

private val PILL_WIDTH = 38.dp
private val PILL_HEIGHT = 22.dp
private val KNOB_SIZE = 16.dp
private val KNOB_INSET = 3.dp

/**
 * 38x22dp Pill-Toggle (README 3e): an = accent-700-Track mit text-farbigem
 * Knopf rechts, aus = track-farbener Grund mit neutral-700-Knopf links.
 */
@Composable
fun GlassPillToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = LocalScreenLockColors.current
    val trackColor by animateColorAsState(if (checked) colors.accent700 else colors.track, label = "pillTrack")
    val knobColor by animateColorAsState(if (checked) colors.text else colors.neutral700, label = "pillKnob")
    val knobOffset by animateDpAsState(
        targetValue = if (checked) PILL_WIDTH - KNOB_SIZE - KNOB_INSET else KNOB_INSET,
        label = "pillOffset"
    )

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .size(PILL_WIDTH, PILL_HEIGHT)
            .clip(RoundedCornerShape(GlasDimens.radiusPill))
            .background(trackColor)
            .toggleable(
                value = checked,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
    ) {
        Box(
            modifier = Modifier
                .padding(start = knobOffset, top = KNOB_INSET)
                .size(KNOB_SIZE)
                .clip(CircleShape)
                .background(knobColor)
        )
    }
}
