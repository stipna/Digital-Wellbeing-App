package com.stephan.screenlock.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.stephan.screenlock.ui.theme.Dimens
import com.stephan.screenlock.util.BatteryOptimizationUtils

/**
 * Blendet sich selbst aus sobald die Battery-Optimization-Ausnahme erteilt
 * ist. Prueft den Status bei jedem ON_RESUME erneut, da
 * ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS immer RESULT_CANCELED liefert
 * und das Ergebnis nur ueber einen erneuten Check auswertbar ist. Siehe
 * claude/project-setup.md.
 */
@Composable
fun BatteryOptimizationCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isExempted by remember {
        mutableStateOf(BatteryOptimizationUtils.isIgnoringBatteryOptimizations(context))
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentContext = rememberUpdatedState(context)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isExempted = BatteryOptimizationUtils.isIgnoringBatteryOptimizations(currentContext.value)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (isExempted) return

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { context.startActivity(BatteryOptimizationUtils.buildDisableOptimizationIntent(context)) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(Dimens.spacingMd)) {
            Text(
                text = "Akku-Optimierung deaktivieren",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Damit die App-Sperre zuverlässig läuft, sollte das System diese App nicht in den Ruhezustand versetzen. Antippen zum Aktivieren.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = Dimens.spacingXs)
            )
        }
    }
}
