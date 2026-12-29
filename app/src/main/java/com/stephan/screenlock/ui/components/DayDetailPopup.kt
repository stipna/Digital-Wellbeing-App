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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.stephan.screenlock.data.repository.UsageHistory
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.util.formatHoursAndMinutes
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class DayDetailEntry(val label: String, val icon: Bitmap?, val minutes: Float, val limitMinutes: Int?)

/** Tagesdetail zu einem Balken im GlassWeekChart: Summe und Nutzung je App. */
@Composable
fun DayDetailPopup(date: LocalDate, entries: List<DayDetailEntry>, onDismiss: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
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
            Text(
                date.format(DateTimeFormatter.ofPattern("EEEE, d. MMMM", locale)).replaceFirstChar { it.titlecase(locale) },
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
            )
            Spacer(Modifier.height(GlasDimens.space1))
            Text(
                formatHoursAndMinutes(entries.map { it.minutes }.sum()),
                style = ScreenLockType.heroNumber.copy(color = colors.text)
            )
            Spacer(Modifier.height(GlasDimens.space4))
            Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                if (entries.isEmpty()) {
                    Text("Keine Nutzung aufgezeichnet.", style = ScreenLockType.body.copy(color = colors.neutral500))
                }
                entries.forEach { DayDetailRow(it) }
            }
            Spacer(Modifier.height(GlasDimens.space4))
            GlassOutlinedButton(text = "Schließen", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun DayDetailRow(entry: DayDetailEntry) {
    val colors = LocalScreenLockColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = GlasDimens.space2)
    ) {
        entry.icon?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(GlasDimens.space3))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.label, style = ScreenLockType.rowLabel.copy(color = colors.text))
            if (entry.limitMinutes != null) {
                val reached = UsageHistory.isLimitReached(entry.minutes, entry.limitMinutes)
                Text(
                    if (reached) "Limit von ${entry.limitMinutes} min erreicht" else "Unter dem Limit von ${entry.limitMinutes} min",
                    style = ScreenLockType.secondaryMeta.copy(color = if (reached) colors.warn300 else colors.progress300)
                )
            }
        }
        Text(formatHoursAndMinutes(entry.minutes), style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
    }
}
