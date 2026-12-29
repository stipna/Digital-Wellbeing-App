package com.stephan.screenlock.ui.screens.habits

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stephan.screenlock.data.repository.DayMark
import com.stephan.screenlock.data.repository.HabitRow
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.components.glass.GlassListRow
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassDrift
import com.stephan.screenlock.ui.util.formatHoursAndMinutes

/**
 * 3g Gewohnheiten & Streak. "Neue Gewohnheit" (README) entfaellt bewusst —
 * siehe HabitsViewModel-Kommentar. Die sieben Wochen-Quadrate zeigen nur
 * vergangene Tage + heute (rollierendes Fenster endet immer heute, siehe
 * GlassWeekChart-Kommentar) — kein "Morgen"-Quadrat wie im Referenzdesign.
 */
@Composable
fun HabitsScreen(viewModel: HabitsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current

    Box(modifier = Modifier.fillMaxSize().background(colors.ground)) {
        GlassGlow(
            color = colors.accent,
            modifier = Modifier.align(Alignment.TopStart),
            opacity = 0.18f,
            diameter = 360.dp,
            offsetX = (-120).dp,
            offsetY = (-80).dp
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = GlasDimens.space6),
            contentPadding = PaddingValues(vertical = GlasDimens.space6)
        ) {
            item {
                Text("Gewohnheiten & Serie", style = ScreenLockType.screenTitle.copy(color = colors.text))
                Spacer(Modifier.height(GlasDimens.space4))
                StreakHeroCard(currentStreakDays = uiState.currentStreakDays, bestStreakDays = uiState.bestStreakDays, weekMarks = uiState.weekMarks)
                Spacer(Modifier.height(GlasDimens.space6))
                Text("HEUTE", style = ScreenLockType.sectionLabel.copy(color = colors.neutral600))
                Spacer(Modifier.height(GlasDimens.space2))
                if (uiState.habits.isEmpty()) {
                    Text(
                        "Noch keine Zeitlimits. Unter „Limits“ legst du sie pro App fest.",
                        style = ScreenLockType.body.copy(color = colors.neutral500)
                    )
                }
            }
            items(uiState.habits, key = { it.packageName }) { habit ->
                HabitRowCard(habit = habit, appLabel = uiState.installedAppsByPackage[habit.packageName]?.label ?: habit.packageName, appIcon = uiState.installedAppsByPackage[habit.packageName]?.icon)
                Spacer(Modifier.height(GlasDimens.space2))
            }

            // Platz fuer die schwebende Tab-Leiste (GlassTabBar, siehe NavGraph.kt).
            item { Spacer(Modifier.height(GlasDimens.tabBarClearance)) }
        }
    }
}

@Composable
private fun StreakHeroCard(currentStreakDays: Int, bestStreakDays: Int, weekMarks: List<DayMark>) {
    val colors = LocalScreenLockColors.current
    GlassCard(
        modifier = Modifier.fillMaxWidth().glassDrift(11_000),
        level = GlassLevel.PrimaryCard
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                "$currentStreakDays",
                style = ScreenLockType.streakNumber.copy(color = colors.progress300)
            )
            Spacer(Modifier.height(GlasDimens.space2))
            Text("Tage in Folge unter Limit", style = ScreenLockType.body.copy(color = colors.neutral500))
            Spacer(Modifier.height(GlasDimens.space6))
            Row(horizontalArrangement = Arrangement.spacedBy(GlasDimens.space2)) {
                weekMarks.forEachIndexed { index, mark ->
                    val isToday = index == weekMarks.lastIndex
                    WeekSquare(mark = mark, isToday = isToday)
                }
            }
            Spacer(Modifier.height(GlasDimens.space4))
            Text("Bester Lauf: $bestStreakDays Tage", style = ScreenLockType.secondaryMeta.copy(color = colors.neutral600))
        }
    }
}

@Composable
private fun WeekSquare(mark: DayMark, isToday: Boolean) {
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(8.dp)
    Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
        if (isToday && mark == DayMark.KEPT) {
            GlassGlow(color = colors.progress, opacity = 0.4f, diameter = 40.dp)
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(shape)
                .background(when {
                        mark == DayMark.KEPT && isToday -> colors.progress
                        mark == DayMark.KEPT -> colors.progress.copy(alpha = 0.85f)
                        mark == DayMark.LIMIT_REACHED -> colors.warn
                        else -> colors.track
                    }
                )
        )
    }
}

@Composable
private fun HabitRowCard(habit: HabitRow, appLabel: String, appIcon: Bitmap?) {
    val colors = LocalScreenLockColors.current
    GlassListRow(modifier = Modifier.fillMaxWidth()) {
        CheckCircle(done = habit.doneToday)
        Spacer(Modifier.width(GlasDimens.space3))
        appIcon?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)))
            Spacer(Modifier.width(GlasDimens.space3))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(appLabel, style = ScreenLockType.rowLabel.copy(color = colors.text))
            val subLine = if (habit.doneToday) {
                "${habit.streakDays} ${if (habit.streakDays == 1) "Tag" else "Tage"} in Folge · unter ${formatHoursAndMinutes(habit.limitMinutes.toFloat())}"
            } else {
                "Limit von ${formatHoursAndMinutes(habit.limitMinutes.toFloat())} heute erreicht"
            }
            Text(
                subLine,
                style = ScreenLockType.secondaryMeta.copy(color = if (habit.doneToday) colors.progress300 else colors.warn300)
            )
        }
    }
}

@Composable
private fun CheckCircle(done: Boolean) {
    val colors = LocalScreenLockColors.current
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .let {
                if (done) it.border(1.5.dp, colors.progress, CircleShape) else it.border(1.dp, colors.neutral700, CircleShape)
            },
        contentAlignment = Alignment.Center
    ) {
        if (done) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(colors.progress))
        }
    }
}
