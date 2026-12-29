package com.stephan.screenlock.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.util.formatMinutesLong
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Detail-Dialog fuer einen einzelnen Balken im GlassWeekChart. Siehe
 * docs/project-setup.md.
 */
@Composable
fun DayDetailPopup(
    appLabel: String,
    appIcon: Bitmap?,
    date: LocalDate,
    minutes: Float,
    dailyLimitMinutes: Int?,
    onDismiss: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val isOverLimit = dailyLimitMinutes != null && minutes > dailyLimitMinutes
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(GlasDimens.radiusCard)

    Dialog(onDismissRequest = onDismiss) {
        // Deckend, weil ein Dialog ueber dem Inhalt liegt und nicht auf dem Grund.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(GlasDimens.edgeWidth, colors.neutral700, shape)
                .padding(GlasDimens.space6)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                appIcon?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(GlasDimens.space3))
                }
                Text(appLabel, style = ScreenLockType.screenTitle.copy(color = colors.text))
            }
            Spacer(Modifier.height(GlasDimens.space3))
            Text(
                date.format(DateTimeFormatter.ofPattern("EEEE, d. MMMM", locale)).replaceFirstChar { it.titlecase(locale) },
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
            )
            Spacer(Modifier.height(GlasDimens.space1))
            Text(formatMinutesLong(minutes), style = ScreenLockType.body.copy(color = colors.text))
            if (dailyLimitMinutes != null) {
                Spacer(Modifier.height(GlasDimens.space2))
                Text(
                    if (isOverLimit) "Limit von $dailyLimitMinutes Minuten überschritten"
                    else "Innerhalb des Limits von $dailyLimitMinutes Minuten",
                    style = ScreenLockType.secondaryMeta.copy(color = if (isOverLimit) colors.warn300 else colors.progress300)
                )
            }
        }
    }
}
