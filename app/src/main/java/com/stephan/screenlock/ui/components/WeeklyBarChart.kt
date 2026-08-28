package com.stephan.screenlock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.Dimens
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private const val CHART_HEIGHT_DP = 120

/**
 * 7-Balken-Wochendiagramm, dayIndex 0 = vor 6 Tagen ... 6 = heute.
 * Antippbare Balken -> onBarClick(dayIndex). Siehe claude/project-setup.md.
 */
@Composable
fun WeeklyBarChart(
    dailyMinutes: List<Float>,
    dailyLimitMinutes: Int?,
    selectedDayIndex: Int?,
    onBarClick: (dayIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxValue = (dailyMinutes.maxOrNull() ?: 0f)
        .coerceAtLeast(dailyLimitMinutes?.toFloat() ?: 0f)
        .coerceAtLeast(1f)
    val dayLabels = remember {
        (6 downTo 0).map { offset ->
            LocalDate.now().minusDays(offset.toLong()).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(CHART_HEIGHT_DP.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        dailyMinutes.forEachIndexed { index, minutes ->
            val fraction = (minutes / maxValue).coerceIn(0f, 1f).coerceAtLeast(0.02f)
            val isSelected = index == selectedDayIndex
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onBarClick(index) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .fillMaxHeight(fraction)
                        .clip(RoundedCornerShape(topStart = Dimens.radiusSmall, topEnd = Dimens.radiusSmall))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                        )
                )
                Spacer(modifier = Modifier.height(Dimens.spacingXs))
                Text(text = dayLabels[index], style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
