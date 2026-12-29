package com.stephan.screenlock.ui.screens.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.stephan.screenlock.data.repository.TopAppUsage
import com.stephan.screenlock.data.usage.UsageStatsRepository
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassGlow
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.components.glass.GlassProgressBar
import com.stephan.screenlock.ui.components.glass.GlassProgressRing
import com.stephan.screenlock.ui.navigation.Routes
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassDrift
import com.stephan.screenlock.ui.theme.glassSurface
import com.stephan.screenlock.ui.util.formatHoursAndMinutes
import com.stephan.screenlock.util.AccessibilityUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 3b Home/Heute. Der Ring hat kein Vorbild in Form eines globalen
 * Tagesbudgets in diesem Projekt (nur Limits pro App) — er zeigt daher die
 * heutige Summe ueber alle limitierten Apps gegen die Summe ihrer
 * Einzellimits (siehe HomeViewModel-Kommentar).
 */
@Composable
fun HomeScreen(navController: NavHostController, viewModel: HomeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current
    val context = LocalContext.current
    var isServiceEnabled by remember { mutableStateOf(AccessibilityUtils.isAppLockServiceEnabled(context)) }
    val usageStatsRepository = remember { UsageStatsRepository(context) }
    var hasUsageAccess by remember { mutableStateOf(usageStatsRepository.hasUsageAccess()) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isServiceEnabled = AccessibilityUtils.isAppLockServiceEnabled(context)
                hasUsageAccess = usageStatsRepository.hasUsageAccess()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.ground)) {
        GlassGlow(
            color = colors.accent,
            modifier = Modifier.align(Alignment.TopEnd),
            opacity = 0.18f,
            diameter = 380.dp,
            offsetX = 140.dp,
            offsetY = (-100).dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(GlasDimens.space6)
        ) {
            Text(
                text = todayKicker(),
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
            )
            Spacer(Modifier.height(GlasDimens.space4))

            if (!isServiceEnabled) {
                PermissionHintCard(
                    title = "App-Sperre aktivieren",
                    text = "Bedienungshilfe noch nicht aktiv — antippen zum Aktivieren.",
                    onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                )
                Spacer(Modifier.height(GlasDimens.space3))
            }
            if (!hasUsageAccess && uiState.limitMinutesSum > 0) {
                PermissionHintCard(
                    title = "Nutzungszugriff fehlt",
                    text = "Ohne ihn greifen deine Zeitlimits nicht — antippen zum Erteilen.",
                    onClick = { context.startActivity(usageStatsRepository.usageAccessSettingsIntent()) }
                )
                Spacer(Modifier.height(GlasDimens.space3))
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth().glassDrift(9000),
                level = GlassLevel.PrimaryCard
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val ratio = if (uiState.limitMinutesSum > 0) {
                        (uiState.todayMinutes / uiState.limitMinutesSum).coerceIn(0f, 1f)
                    } else 0f
                    GlassProgressRing(
                        progress = ratio,
                        color = colors.progress,
                        trackColor = colors.track,
                        size = 96.dp,
                        strokeWidth = 6.dp
                    )
                    Spacer(Modifier.width(GlasDimens.space4))
                    Column {
                        Text(formatHoursAndMinutes(uiState.todayMinutes), style = ScreenLockType.heroNumber.copy(color = colors.text))
                        val remaining = (uiState.limitMinutesSum - uiState.todayMinutes).roundToInt().coerceAtLeast(0)
                        Text(
                            "von ${formatHoursAndMinutes(uiState.limitMinutesSum.toFloat())} · $remaining min übrig",
                            style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
                        )
                        Spacer(Modifier.height(GlasDimens.space2))
                        Text(
                            "${uiState.currentStreakDays} Tage ohne Überschreitung",
                            style = ScreenLockType.secondaryMeta.copy(color = colors.progress300)
                        )
                    }
                }
            }
            Spacer(Modifier.height(GlasDimens.space3))

            GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.SecondaryCard) {
                Text("Fokus starten", style = ScreenLockType.cardTitle.copy(color = colors.text))
                Text(
                    "25 min, gesperrte Apps bleiben zu",
                    style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
                )
                Spacer(Modifier.height(GlasDimens.space3))
                GlassOutlinedButton(text = "Start", onClick = { navController.navigate(Routes.FOCUS_SESSION) })
            }
            Spacer(Modifier.height(GlasDimens.space6))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("DEINE LIMITS", style = ScreenLockType.sectionLabel.copy(color = colors.neutral600))
                Text(
                    "Bearbeiten",
                    style = ScreenLockType.sectionLabel.copy(color = colors.accent300),
                    modifier = Modifier.clickable { navController.navigate(Routes.SETTINGS) }
                )
            }
            Spacer(Modifier.height(GlasDimens.space3))

            uiState.topApps.forEach { topApp ->
                LimitRow(topApp, uiState.installedAppsByPackage[topApp.packageName]?.icon, uiState.installedAppsByPackage[topApp.packageName]?.label)
                Spacer(Modifier.height(GlasDimens.space2))
            }

            // Platz fuer die schwebende Tab-Leiste (GlassTabBar), die jetzt
            // in NavGraph.kt ueber allen fuenf Hauptzielen liegt.
            Spacer(Modifier.height(GlasDimens.tabBarClearance))
        }
    }
}

@Composable
private fun LimitRow(usage: TopAppUsage, icon: android.graphics.Bitmap?, label: String?) {
    val colors = LocalScreenLockColors.current
    val isOverLimit = usage.todayMinutes >= usage.limitMinutes
    val shape = RoundedCornerShape(GlasDimens.radiusCard)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(GlassLevel.ListRow, colors, shape)
            .let {
                if (isOverLimit) it.background(colors.warn900, shape).border(GlasDimens.edgeWidth, colors.warn700, shape) else it
            }
            .padding(GlasDimens.space4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(GlasDimens.radiusButton))
                .background(if (isOverLimit) colors.warn700 else colors.track)
        ) {
            icon?.let {
                Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.width(GlasDimens.space3))
        Text(
            label ?: usage.packageName,
            style = ScreenLockType.rowLabel.copy(color = colors.text),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isOverLimit) {
            Text("Tageslimit erreicht", style = ScreenLockType.secondaryMeta.copy(color = colors.warn300))
        } else {
            GlassProgressBar(progress = usage.todayMinutes / usage.limitMinutes, modifier = Modifier.weight(0.6f))
            Spacer(Modifier.width(GlasDimens.space3))
            Text(
                "${usage.todayMinutes.roundToInt()} / ${usage.limitMinutes} min",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500)
            )
        }
    }
}

private fun todayKicker(): String {
    val today = LocalDate.now()
    val weekday = today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.GERMAN).removeSuffix(".")
    val date = today.format(DateTimeFormatter.ofPattern("d. MMMM", Locale.GERMAN))
    return "$weekday, $date"
}

@Composable
private fun PermissionHintCard(title: String, text: String, onClick: () -> Unit) {
    val colors = LocalScreenLockColors.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        level = GlassLevel.SecondaryCard
    ) {
        Text(title, style = ScreenLockType.cardTitle.copy(color = colors.warn300))
        Text(text, style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
    }
}
