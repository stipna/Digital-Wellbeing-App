package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors

/** 3dp-Fortschrittslinie (README 3b, 3h). Sage, solange das Ziel nicht ueberschritten ist. */
@Composable
fun GlassProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val colors = LocalScreenLockColors.current
    val shown = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(GlasDimens.radiusPill)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(shape)
            .background(colors.track)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(shown, 0f..1f) }
    ) {
        Box(Modifier.fillMaxWidth(shown).fillMaxHeight().background(colors.progress, shape))
    }
}
