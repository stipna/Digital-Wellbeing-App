package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType

/**
 * Outlined-Button aus der Glas-Direction: 1dp Kante, 8dp Radius, 14dp
 * Innenabstand (README, z.B. 3a "Weiter"). borderColor/labelColor
 * default auf accent/accent-300, fuer neutrale Varianten (3d "Pause")
 * explizit ueberschreibbar.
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
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(GlasDimens.radiusButton),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = labelColor),
        contentPadding = PaddingValues(GlasDimens.space4)
    ) {
        Text(text, style = ScreenLockType.rowLabel.copy(color = labelColor))
    }
}
