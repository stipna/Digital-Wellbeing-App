package com.stephan.screenlock.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.stephan.screenlock.data.repository.AppWeeklyUsage
import com.stephan.screenlock.data.repository.WeekTrend
import com.stephan.screenlock.data.repository.trend
import com.stephan.screenlock.data.repository.trendPercent
import com.stephan.screenlock.ui.theme.Dimens
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Farblogik bewusst gegenlaeufig zur reinen Zahl: steigende Nutzung =
 * Terrakotta (ungnstig), sinkende Nutzung = Sage-Gruen (positiv). Siehe
 * claude/project-setup.md.
 */
@Composable
fun WeekTrendArrow(usage: AppWeeklyUsage, modifier: Modifier = Modifier) {
    val trend = usage.trend()
    val percent = usage.trendPercent()
    val (symbol, color) = when (trend) {
        WeekTrend.UP -> "▲" to MaterialTheme.colorScheme.error
        WeekTrend.DOWN -> "▼" to MaterialTheme.colorScheme.secondary
        WeekTrend.FLAT -> "→" to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Text(text = symbol, color = color, style = MaterialTheme.typography.labelLarge)
        if (trend != WeekTrend.FLAT) {
            Spacer(modifier = Modifier.width(Dimens.spacingXs))
            Text(text = "${abs(percent).roundToInt()}%", color = color, style = MaterialTheme.typography.labelLarge)
        }
    }
}
