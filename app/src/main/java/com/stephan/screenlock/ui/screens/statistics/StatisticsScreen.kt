package com.stephan.screenlock.ui.screens.statistics

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassSegmentedControl
import com.stephan.screenlock.ui.components.glass.GlassWeekChart
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.util.formatHoursAndMinutes
import com.stephan.screenlock.ui.util.formatMinutesShort
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 3c Statistik. "Monat" nutzt echte 30-Tage-Aggregate
 * (StatisticsRepository.monthlyUsage()), zeigt aber bewusst weiterhin das
 * 7-Tage-Balkendiagramm darunter — ein eigenes Monats-Diagramm ist im Brief
 * nicht spezifiziert und war nicht Teil dieser Stufe. onOpenWeeklyReport
 * verlinkt zu 3i — das README sieht dafuer ein Overflow-Menue vor, das es
 * hier (noch) nicht gibt; ein einfacher Text-Link ist die pragmatische
 * Alternative.
 */
@Composable
fun StatisticsScreen(onOpenWeeklyReport: () -> Unit = {}, viewModel: StatisticsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current
    var period by remember { mutableStateOf(StatsPeriod.WEEK) }

    val weekAvgPerDay = uiState.weekAggregate.totalMinutes / 7f
    val weekTrendPercent = trendPercent(uiState.weekAggregate.totalMinutes, uiState.weekAggregate.previousWeekTotalMinutes)
    val monthAvgPerDay = uiState.monthlyUsage.sumOf { it.avgMinutesPerDay.toDouble() }.toFloat()
    val monthPreviousAvg = uiState.monthlyUsage.sumOf { it.previousAvgMinutesPerDay.toDouble() }.toFloat()
    val monthTrendPercent = trendPercent(monthAvgPerDay, monthPreviousAvg)

    val (avgPerDay, trendPct) = if (period == StatsPeriod.WEEK) weekAvgPerDay to weekTrendPercent else monthAvgPerDay to monthTrendPercent

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.ground)
            .padding(horizontal = GlasDimens.space6),
        contentPadding = PaddingValues(vertical = GlasDimens.space6)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Statistik", style = ScreenLockType.screenTitle.copy(color = colors.text))
                Text(
                    "Wochenbericht",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.accent300),
                    modifier = Modifier.clickable(onClick = onOpenWeeklyReport)
                )
            }
            Spacer(Modifier.height(GlasDimens.space4))
            GlassSegmentedControl(
                options = listOf(StatsPeriod.WEEK to "Woche", StatsPeriod.MONTH to "Monat"),
                selected = period,
                onSelectedChange = { period = it }
            )
            Spacer(Modifier.height(GlasDimens.space4))
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.PrimaryCard) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(formatHoursAndMinutes(avgPerDay), style = ScreenLockType.heroNumber.copy(color = colors.text))
                        Text("Ø pro Tag", style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
                    }
                    Text(
                        "${if (trendPct >= 0) "+" else "−"}${abs(trendPct).roundToInt()}% vs. Vorwoche",
                        style = ScreenLockType.secondaryMeta.copy(color = colors.accent300)
                    )
                }
                Spacer(Modifier.height(GlasDimens.space4))
                GlassWeekChart(
                    dailyMinutes = uiState.weekAggregate.dailyTotals,
                    exceededDayIndices = uiState.weekAggregate.exceededDayIndices
                )
            }
            Spacer(Modifier.height(GlasDimens.space6))
            Text("MEISTE ZEIT", style = ScreenLockType.sectionLabel.copy(color = colors.neutral600))
            Spacer(Modifier.height(GlasDimens.space3))
        }

        if (period == StatsPeriod.WEEK) {
            items(uiState.topWeeklyApps.take(3), key = { it.packageName }) { usage ->
                val app = uiState.installedAppsByPackage[usage.packageName]
                AppTotalRow(
                    label = app?.label ?: usage.packageName,
                    icon = app?.icon,
                    totalLabel = formatMinutesShort(usage.totalMinutes)
                )
                Spacer(Modifier.height(GlasDimens.space2))
            }
        } else {
            items(uiState.monthlyUsage.take(3), key = { it.packageName }) { usage ->
                val app = uiState.installedAppsByPackage[usage.packageName]
                AppTotalRow(
                    label = app?.label ?: usage.packageName,
                    icon = app?.icon,
                    totalLabel = "${formatMinutesShort(usage.avgMinutesPerDay)} Ø/Tag"
                )
                Spacer(Modifier.height(GlasDimens.space2))
            }
        }

        // Platz fuer die schwebende Tab-Leiste (GlassTabBar, siehe NavGraph.kt).
        item { Spacer(Modifier.height(GlasDimens.tabBarClearance)) }
    }
}

@Composable
private fun AppTotalRow(label: String, icon: android.graphics.Bitmap?, totalLabel: String) {
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(GlasDimens.radiusCard)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface.copy(alpha = GlassLevel.ListRow.alpha), shape)
            .padding(GlasDimens.space4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(GlasDimens.radiusButton))
                .background(colors.track)
        ) {
            icon?.let {
                Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.width(GlasDimens.space3))
        Text(label, style = ScreenLockType.rowLabel.copy(color = colors.text), modifier = Modifier.weight(1f))
        Text(totalLabel, style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
    }
}

private fun trendPercent(current: Float, previous: Float): Float =
    if (previous <= 0f) 0f else ((current - previous) / previous) * 100f
