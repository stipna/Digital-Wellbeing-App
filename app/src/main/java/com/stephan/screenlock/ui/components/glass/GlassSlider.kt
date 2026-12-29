package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import kotlin.math.roundToInt

private val TRACK_HEIGHT = 3.dp
private val KNOB_SIZE = 18.dp
private val KNOB_RING = 1.5.dp

/**
 * Slider aus README 3e: 3dp-Linie, 18dp-Knopf in surface mit Akzentring,
 * darunter die Enden des Bereichs. [onValueChange] meldet den gezogenen Wert,
 * [onValueChangeFinished] den losgelassenen (erst dann speichern).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassSlider(
    value: Int,
    range: IntRange,
    step: Int,
    label: String,
    valueText: (Int) -> String,
    onValueChange: (Int) -> Unit,
    onValueChangeFinished: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalScreenLockColors.current
    var position by remember(value) { mutableFloatStateOf(value.toFloat()) }
    val fraction = (position - range.first) / (range.last - range.first)

    Column(modifier = modifier) {
        Slider(
            value = position,
            onValueChange = {
                position = it
                onValueChange(it.roundToInt())
            },
            onValueChangeFinished = { onValueChangeFinished(position.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = (range.last - range.first) / step - 1,
            modifier = Modifier.semantics {
                contentDescription = label
                stateDescription = valueText(position.roundToInt())
            },
            thumb = {
                Box(
                    Modifier
                        .size(KNOB_SIZE)
                        .shadow(2.dp, CircleShape)
                        .background(colors.surface, CircleShape)
                        .border(KNOB_RING, colors.accent, CircleShape)
                )
            },
            track = {
                Box(
                    Modifier.fillMaxWidth().height(TRACK_HEIGHT).background(colors.track, CircleShape),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(TRACK_HEIGHT).background(colors.accent, CircleShape))
                }
            }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
            Text(valueText(range.first), style = style)
            Text(valueText(range.last), style = style)
        }
    }
}
