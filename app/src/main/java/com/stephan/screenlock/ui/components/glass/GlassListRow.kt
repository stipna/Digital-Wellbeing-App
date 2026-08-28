package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.glassSurface

/** Wiederkehrende Zeile (App-Limits, Habits, ...) — 55% Alpha, kein Blur. */
@Composable
fun GlassListRow(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(GlasDimens.radiusCard),
    contentPadding: Dp = GlasDimens.space4,
    content: @Composable RowScope.() -> Unit
) {
    val colors = LocalScreenLockColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glassSurface(GlassLevel.ListRow, colors, shape)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
