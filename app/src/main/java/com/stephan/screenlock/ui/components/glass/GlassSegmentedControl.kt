package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassSurface

/** Woche/Monat-Umschalter (README 3c): 3dp Innenabstand, 10dp Radius, aktive Pille accent-900 + accent-300-Label. */
@Composable
fun <T> GlassSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelectedChange: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalScreenLockColors.current
    val outerShape = RoundedCornerShape(GlasDimens.radiusSegment)
    Row(
        modifier = modifier
            .glassSurface(GlassLevel.ListRow, colors, outerShape)
            .selectableGroup()
            .padding(3.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Text(
                text = label,
                style = ScreenLockType.rowLabel.copy(color = if (isSelected) colors.accent300 else colors.neutral600),
                modifier = Modifier
                    .clip(RoundedCornerShape(GlasDimens.radiusButton))
                    .selectable(
                        selected = isSelected,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        role = Role.Tab,
                        onClick = { onSelectedChange(value) }
                    )
                    .background(if (isSelected) colors.accent900 else Color.Transparent)
                    .padding(horizontal = GlasDimens.space4, vertical = GlasDimens.space2)
            )
        }
    }
}
