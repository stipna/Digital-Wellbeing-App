package com.stephan.screenlock.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.stephan.screenlock.ui.theme.Dimens
import com.stephan.screenlock.ui.util.formatMinutesLong
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Detail-Dialog fuer einen einzelnen Balken im WeeklyBarChart. Siehe
 * claude/project-setup.md.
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
    val isOverLimit = dailyLimitMinutes != null && minutes > dailyLimitMinutes
    val statusColor = if (isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(Dimens.radiusStandard),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(Dimens.spacingLg)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    appIcon?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(Dimens.spacingSm))
                    }
                    Text(text = appLabel, style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.padding(top = Dimens.spacingSm))
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("EEEE, d. MMMM"))
                        .replaceFirstChar { it.titlecase(Locale.getDefault()) },
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(text = formatMinutesLong(minutes), style = MaterialTheme.typography.bodyLarge)
                if (dailyLimitMinutes != null) {
                    Text(
                        text = if (isOverLimit) {
                            "Limit von $dailyLimitMinutes Minuten überschritten"
                        } else {
                            "Innerhalb des Limits von $dailyLimitMinutes Minuten"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor
                    )
                }
            }
        }
    }
}
