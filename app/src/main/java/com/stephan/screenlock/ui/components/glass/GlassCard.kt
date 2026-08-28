package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.glassSurface

/**
 * Die eine Hero-Card oder eine Action-/Settings-Card pro Screen (README
 * "Glass surfaces"). level waehlt die Alpha-Stufe — PrimaryCard fuer die
 * eine Hero-Card, SecondaryCard fuer alles andere.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    level: GlassLevel = GlassLevel.SecondaryCard,
    shape: Shape = RoundedCornerShape(GlasDimens.radiusCard),
    contentPadding: Dp = GlasDimens.space4,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalScreenLockColors.current
    Column(
        modifier = modifier
            .glassSurface(level, colors, shape)
            .padding(contentPadding),
        content = content
    )
}
