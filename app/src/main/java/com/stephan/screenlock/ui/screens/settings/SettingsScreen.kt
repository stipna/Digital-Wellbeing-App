package com.stephan.screenlock.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.stephan.screenlock.domain.model.InstalledApp
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.navigation.Routes
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import kotlin.math.roundToInt

private const val DEFAULT_LIMIT_MINUTES = 60
private const val MIN_LIMIT_MINUTES = 5f
private const val MAX_LIMIT_MINUTES = 180f
private const val LIMIT_STEP_MINUTES = 5

/**
 * 3e Limits & Sperren. Die Hero-Card im Original-Design haelt ein GLOBALES
 * Tageslimit mit Slider — das gibt es in diesem Projekt nicht (nur Limits
 * pro App), daher stattdessen eine echte Zusammenfassungs-Card (abgestimmt
 * mit dem Nutzer). "App hinzufuegen" aus dem Design entfaellt: unser Modell
 * zeigt immer alle installierten Apps mit einem Aus/Sperren/Zeitlimit-Modus
 * statt einer separaten Hinzufuegen-Liste. Reflexion/Darstellung/System
 * sind mit 3j (PreferencesScreen) auf einen eigenen Screen umgezogen —
 * "Einstellungen"-Link oben, da die Tab-Leiste noch nicht final verdrahtet
 * ist.
 */
@Composable
fun SettingsScreen(navController: NavHostController, viewModel: SettingsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.ground)
            .padding(horizontal = GlasDimens.space6),
        contentPadding = PaddingValues(vertical = GlasDimens.space6)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Limits & Sperren", style = ScreenLockType.screenTitle.copy(color = colors.text))
                Text(
                    "Einstellungen",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.accent300),
                    modifier = Modifier.clickable { navController.navigate(Routes.PREFERENCES) }
                )
            }
            Spacer(Modifier.height(GlasDimens.space4))
            SummaryCard(
                totalManaged = uiState.blockedPackages.size + uiState.limits.size,
                blockedCount = uiState.blockedPackages.size,
                limitedCount = uiState.limits.size
            )
            Spacer(Modifier.height(GlasDimens.space6))
            SectionLabel("Pro App")
            Spacer(Modifier.height(GlasDimens.space2))
        }

        items(uiState.installedApps, key = { it.packageName }) { app ->
            val limitMinutes = uiState.limits.firstOrNull { it.packageName == app.packageName }?.dailyLimitMinutes
            AppControlCard(
                app = app,
                mode = uiState.modeFor(app.packageName),
                limitMinutes = limitMinutes,
                onModeChanged = { mode -> viewModel.onModeChanged(app.packageName, mode) },
                onLimitMinutesChanged = { minutes -> viewModel.onLimitMinutesChanged(app.packageName, minutes) }
            )
            Spacer(Modifier.height(GlasDimens.space2))
        }

        // Platz fuer die schwebende Tab-Leiste (GlassTabBar, siehe NavGraph.kt).
        item { Spacer(Modifier.height(GlasDimens.tabBarClearance)) }
    }
}

@Composable
private fun SectionLabel(title: String) {
    val colors = LocalScreenLockColors.current
    Text(title.uppercase(), style = ScreenLockType.sectionLabel.copy(color = colors.neutral600))
}

@Composable
private fun SummaryCard(totalManaged: Int, blockedCount: Int, limitedCount: Int) {
    val colors = LocalScreenLockColors.current
    GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.PrimaryCard) {
        Text("$totalManaged Apps verwaltet", style = ScreenLockType.heroNumber.copy(color = colors.text))
        Spacer(Modifier.height(GlasDimens.space2))
        Text(
            "$blockedCount gesperrt · $limitedCount mit Zeitlimit",
            style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
        )
    }
}

@Composable
private fun glassSliderColors(colors: ScreenLockColors) = SliderDefaults.colors(
    thumbColor = colors.surface,
    activeTrackColor = colors.accent,
    inactiveTrackColor = colors.track
)

@Composable
private fun AppControlCard(
    app: InstalledApp,
    mode: AppControlMode,
    limitMinutes: Int?,
    onModeChanged: (AppControlMode) -> Unit,
    onLimitMinutesChanged: (Int) -> Unit
) {
    val colors = LocalScreenLockColors.current
    var sliderValue by remember(limitMinutes) {
        mutableFloatStateOf((limitMinutes ?: DEFAULT_LIMIT_MINUTES).toFloat())
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.ListRow) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            app.icon?.let {
                Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(GlasDimens.space3))
            }
            Text(app.label, style = ScreenLockType.rowLabel.copy(color = colors.text), modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(GlasDimens.space3))

        Row(horizontalArrangement = Arrangement.spacedBy(GlasDimens.space2)) {
            ModeChip("Aus", mode == AppControlMode.NONE) { onModeChanged(AppControlMode.NONE) }
            ModeChip("Sperren", mode == AppControlMode.BLOCKED) { onModeChanged(AppControlMode.BLOCKED) }
            ModeChip("Zeitlimit", mode == AppControlMode.LIMITED) { onModeChanged(AppControlMode.LIMITED) }
        }

        if (mode == AppControlMode.LIMITED) {
            Slider(
                value = sliderValue,
                onValueChange = { sliderValue = it },
                onValueChangeFinished = { onLimitMinutesChanged(sliderValue.roundToInt()) },
                valueRange = MIN_LIMIT_MINUTES..MAX_LIMIT_MINUTES,
                steps = ((MAX_LIMIT_MINUTES - MIN_LIMIT_MINUTES) / LIMIT_STEP_MINUTES).toInt() - 1,
                colors = glassSliderColors(colors)
            )
            Text("${sliderValue.roundToInt()} Minuten pro Tag", style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
        } else if (mode == AppControlMode.BLOCKED) {
            Text(
                "Bei jedem Öffnen kommt zuerst der Reflexionsbildschirm.",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                modifier = Modifier.padding(top = GlasDimens.space2)
            )
        }
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalScreenLockColors.current
    val shape = RoundedCornerShape(GlasDimens.radiusChip)
    Text(
        text = label,
        style = ScreenLockType.secondaryMeta.copy(color = if (selected) colors.accent300 else colors.neutral500),
        modifier = Modifier
            .clip(shape)
            .background(if (selected) colors.accent900 else colors.track, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = GlasDimens.space3, vertical = GlasDimens.space2)
    )
}
