package com.stephan.screenlock.ui.screens.weeklyreport

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.stephan.screenlock.data.repository.DayMark
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.util.formatHoursAndMinutes
import kotlin.math.abs

/**
 * 3i Wochenbericht. Von Statistik gepusht (README "Navigation"). Der Knopf
 * "Ziel für nächste Woche setzen" fehlt: Es gibt keine Wochenziele, nur App-Zeitlimits.
 */
@Composable
fun WeeklyReportScreen(navController: NavHostController? = null, viewModel: WeeklyReportViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current
    val report = uiState.report

    Box(modifier = Modifier.fillMaxSize().background(colors.ground)) {
        GlassGlow(
            color = colors.accent,
            modifier = Modifier.align(Alignment.TopEnd),
            opacity = 0.18f,
            diameter = 360.dp,
            offsetX = 130.dp,
            offsetY = (-90).dp
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = GlasDimens.space6),
            contentPadding = PaddingValues(vertical = GlasDimens.space6)
        ) {
            item {
                if (navController != null) {
                    Text(
                        "Zurück",
                        style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                        modifier = Modifier.clickable { navController.popBackStack() }
                    )
                    Spacer(Modifier.height(GlasDimens.space4))
                }
                Text(uiState.rangeLabel, style = ScreenLockType.sectionLabel.copy(color = colors.accent300))
                Spacer(Modifier.height(GlasDimens.space2))
                Text(uiState.headline, style = ScreenLockType.reportHeadline.copy(color = colors.text))

                Spacer(Modifier.height(GlasDimens.space6))
                Row(horizontalArrangement = Arrangement.spacedBy(GlasDimens.space3)) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Gesamt",
                        value = formatHoursAndMinutes(report.totalMinutes),
                        delta = report.deltaMinutes?.let(::signedHoursMinutes)
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Entsperrt",
                        value = "${report.unlocks}×",
                        delta = report.deltaUnlocks?.let(::signedCount)
                    )
                }

                Spacer(Modifier.height(GlasDimens.space3))
                GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.SecondaryCard) {
                    Text(
                        "Limits eingehalten: ${report.dayMarks.count { it == DayMark.KEPT }} von ${report.dayMarks.count { it != DayMark.NOT_TRACKED }} Tagen",
                        style = ScreenLockType.rowLabel.copy(color = colors.text)
                    )
                    Spacer(Modifier.height(GlasDimens.space3))
                    Row(horizontalArrangement = Arrangement.spacedBy(GlasDimens.space2)) {
                        report.dayMarks.forEach { mark ->
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        when (mark) {
                                            DayMark.KEPT -> colors.progress
                                            DayMark.LIMIT_REACHED -> colors.warn
                                            DayMark.NOT_TRACKED -> colors.track
                                        }
                                    )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(GlasDimens.space6))
                Text("WAS AUFGEFALLEN IST", style = ScreenLockType.sectionLabel.copy(color = colors.neutral600))
                Spacer(Modifier.height(GlasDimens.space2))
            }
            items(uiState.insights) { insight ->
                InsightCard(insight)
                Spacer(Modifier.height(GlasDimens.space2))
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier = Modifier, label: String, value: String, delta: String?) {
    val colors = LocalScreenLockColors.current
    GlassCard(modifier = modifier, level = GlassLevel.SecondaryCard) {
        Text(label.uppercase(), style = ScreenLockType.sectionLabel.copy(color = colors.neutral600))
        Spacer(Modifier.height(GlasDimens.space2))
        Text(value, style = ScreenLockType.heroNumber.copy(color = colors.text))
        Spacer(Modifier.height(GlasDimens.space2))
        Text(delta ?: "Noch keine Vorwoche", style = ScreenLockType.secondaryMeta.copy(color = colors.accent300))
    }
}

@Composable
private fun InsightCard(insight: Insight) {
    val colors = LocalScreenLockColors.current
    GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.ListRow) {
        Text(insight.title, style = ScreenLockType.insightTitle.copy(color = colors.text))
        Spacer(Modifier.height(GlasDimens.space2))
        Text(insight.body, style = ScreenLockType.insightBody.copy(color = colors.neutral500))
    }
}

private fun signedHoursMinutes(deltaMinutes: Float): String {
    val sign = if (deltaMinutes >= 0) "+" else "−"
    return "$sign${formatHoursAndMinutes(abs(deltaMinutes))}"
}

private fun signedCount(delta: Int): String {
    val sign = if (delta >= 0) "+" else "−"
    return "$sign${abs(delta)}×"
}
