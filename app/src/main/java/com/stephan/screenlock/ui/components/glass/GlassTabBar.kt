package com.stephan.screenlock.ui.components.glass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassSurface

data class GlassTabItem(val label: String, val iconRes: Int, val route: String)

/**
 * Schwebende Glas-Tab-Leiste, fuenf Ziele (README "Navigation") — 18dp
 * Radius, 82% Alpha. 19sp Icon ueber 10sp Label; aktiv = accent-Icon +
 * accent-300-Label (500), inaktiv = neutral-600 fuer beides.
 */
@Composable
fun GlassTabBar(
    items: List<GlassTabItem>,
    currentRoute: String?,
    onItemClick: (GlassTabItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(GlasDimens.radiusTabBar)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glassSurface(GlassLevel.TabBar, colors, shape)
            .padding(horizontal = GlasDimens.space3, vertical = GlasDimens.space2),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEach { item ->
            val active = item.route == currentRoute
            val tint = if (active) colors.accent else colors.neutral600
            val labelStyle = if (active) ScreenLockType.tabLabelActive else ScreenLockType.tabLabel
            val labelColor = if (active) colors.accent300 else colors.neutral600
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = false),
                    onClick = { onItemClick(item) }
                )
            ) {
                Icon(
                    painter = painterResource(item.iconRes),
                    contentDescription = item.label,
                    tint = tint,
                    modifier = Modifier.padding(bottom = 2.dp).size(19.dp)
                )
                Text(item.label, style = labelStyle.copy(color = labelColor))
            }
        }
    }
}
