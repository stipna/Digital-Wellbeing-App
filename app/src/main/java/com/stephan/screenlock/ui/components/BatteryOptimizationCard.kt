package com.stephan.screenlock.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.util.BatteryOptimizationUtils

/**
 * Blendet sich selbst aus sobald die Battery-Optimization-Ausnahme erteilt
 * ist. Prueft den Status bei jedem ON_RESUME erneut, da
 * ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS immer RESULT_CANCELED liefert
 * und das Ergebnis nur ueber einen erneuten Check auswertbar ist. Siehe
 * docs/project-setup.md.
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

    val colors = LocalScreenLockColors.current
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) {
                context.startActivity(BatteryOptimizationUtils.buildDisableOptimizationIntent(context))
            },
        level = GlassLevel.SecondaryCard
    ) {
        Text("Akku-Optimierung deaktivieren", style = ScreenLockType.cardTitle.copy(color = colors.text))
        Spacer(Modifier.height(GlasDimens.space1))
        Text(
            "Damit die App-Sperre zuverlässig läuft, sollte das System diese App nicht in den Ruhezustand versetzen. Antippen zum Aktivieren.",
            style = ScreenLockType.body.copy(color = colors.neutral500)
        )
    }
}
