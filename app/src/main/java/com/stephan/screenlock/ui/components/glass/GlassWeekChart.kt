package com.stephan.screenlock.ui.components.glass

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.util.formatMinutesLong
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/**
 * Sieben-Balken-Wochendiagramm (README 3c): vergangene Tage accent@45%,
 * heute solide accent + Glow, ueberschrittener Tag solide warn + Glow.
 * Antippen meldet den Index des Tages.
 * "Future days" aus dem Original-Spec (Kalenderwoche) treten in unserem
 * rollierenden 7-Tage-Fenster (endet immer heute) nie auf.
 */
@Composable
fun GlassWeekChart(
    dailyMinutes: List<Float>, // Laenge 7, 0=vor 6 Tagen...6=heute
    exceededDayIndices: Set<Int>,
    modifier: Modifier = Modifier,
    onDayClick: (Int) -> Unit = {}
) {
    val colors = LocalScreenLockColors.current
    val maxValue = (dailyMinutes.maxOrNull() ?: 0f).coerceAtLeast(1f)
    val dayLabels = remember {
        (6 downTo 0).map { offset ->
            LocalDate.now().minusDays(offset.toLong()).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.GERMAN).removeSuffix(".")
        }
    }

    Row(
        modifier = modifier.fillMaxWidth().height(120.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        dailyMinutes.forEachIndexed { index, minutes ->
            val isToday = index == 6
            val isExceeded = index in exceededDayIndices
            val fraction = (minutes / maxValue).coerceIn(0f, 1f).coerceAtLeast(0.03f)
            val barColor = when {
                isExceeded -> colors.warn
                isToday -> colors.accent
                else -> colors.accent.copy(alpha = 0.45f)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    // Ohne clip und Ripple, sonst wird der Schein an der Spalte abgeschnitten.
                    .clickable(interactionSource = null, indication = null, onClickLabel = "Tagesdetail") { onDayClick(index) }
                    .semantics(mergeDescendants = true) {
                        contentDescription = formatMinutesLong(minutes) + if (isExceeded) ", Limit erreicht" else ""
                    }
            ) {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .fillMaxHeight(fraction)
                            .drawBehind { if (isToday || isExceeded) drawGlow(barColor) }
                            .clip(RoundedCornerShape(GlasDimens.radiusChip))
                            .background(barColor)
                    )
                }
                Spacer(Modifier.height(GlasDimens.space1))
                Text(
                    text = dayLabels[index],
                    style = ScreenLockType.secondaryMeta.copy(
                        color = if (isToday) colors.text else colors.neutral600
                    )
                )
            }
        }
    }
}

/** 22dp-Schein um den Balken, ohne dessen Layout zu veraendern. */
private fun DrawScope.drawGlow(color: Color) {
    val radius = size.width / 2 + 22.dp.toPx()
    val center = Offset(size.width / 2, size.height / 2)
    drawCircle(
        brush = Brush.radialGradient(listOf(color.copy(alpha = 0.35f), color.copy(alpha = 0f)), center, radius),
        radius = radius,
        center = center
    )
}
