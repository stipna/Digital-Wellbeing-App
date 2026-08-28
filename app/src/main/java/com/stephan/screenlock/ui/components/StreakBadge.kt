package com.stephan.screenlock.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import com.stephan.screenlock.ui.theme.Dimens

/**
 * Globale Streak-Anzeige (nicht pro App). Bei neuem Rekord spielt sie einmalig
 * einen Scale-Puls + Farbwechsel ab und meldet ueber onRecordAnimationShown,
 * dass die Animation gelaufen ist. Siehe claude/project-setup.md.
 */
@Composable
fun StreakBadge(
    streakDays: Int,
    isNewRecord: Boolean,
    onRecordAnimationShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(1f) }
    val containerColor = MaterialTheme.colorScheme.secondaryContainer
    val fullColor = MaterialTheme.colorScheme.secondary
    var currentColor by remember { mutableStateOf<Color>(containerColor) }

    LaunchedEffect(isNewRecord) {
        if (isNewRecord) {
            currentColor = fullColor
            scale.animateTo(1.15f, animationSpec = tween(200))
            scale.animateTo(1f, animationSpec = tween(200))
            currentColor = containerColor
            onRecordAnimationShown()
        }
    }

    Surface(
        modifier = modifier.scale(scale.value),
        shape = RoundedCornerShape(Dimens.radiusLarge),
        color = currentColor
    ) {
        Text(
            text = "$streakDays ${if (streakDays == 1) "Tag" else "Tage"} ohne Limit-Überschreitung",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = Dimens.spacingMd, vertical = Dimens.spacingSm)
        )
    }
}
