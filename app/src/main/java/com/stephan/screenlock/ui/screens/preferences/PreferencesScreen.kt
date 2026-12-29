package com.stephan.screenlock.ui.screens.preferences

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.data.usage.UsageStatsRepository
import com.stephan.screenlock.ui.components.BatteryOptimizationCard
import com.stephan.screenlock.ui.components.glass.GlassCard
import com.stephan.screenlock.ui.components.glass.GlassPillToggle
import com.stephan.screenlock.ui.components.glass.GlassSlider
import com.stephan.screenlock.ui.navigation.Routes
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.GlassLevel
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockPalette
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.util.AccessibilityUtils

/**
 * 3j Einstellungen. "Über anderen Apps anzeigen" aus dem Design entfaellt —
 * die App hat keine Overlay-Funktion, die diese Berechtigung braeuchte.
 */
@Composable
fun PreferencesScreen(navController: NavHostController, viewModel: PreferencesViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current
    val context = LocalContext.current
    val usageStatsRepository = remember { UsageStatsRepository(context) }
    var hasUsageAccess by remember { mutableStateOf(usageStatsRepository.hasUsageAccess()) }
    var isServiceEnabled by remember { mutableStateOf(AccessibilityUtils.isAppLockServiceEnabled(context)) }
    var hasNotificationAccess by remember { mutableStateOf(hasNotificationPermission(context)) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isServiceEnabled = AccessibilityUtils.isAppLockServiceEnabled(context)
                hasUsageAccess = usageStatsRepository.hasUsageAccess()
                hasNotificationAccess = hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.ground)
            .padding(horizontal = GlasDimens.space6),
        contentPadding = PaddingValues(vertical = GlasDimens.space6)
    ) {
        item {
            Text(
                "Zurück",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500),
                modifier = Modifier.clickable { navController.popBackStack() }
            )
            Spacer(Modifier.height(GlasDimens.space4))
            Text("Einstellungen", style = ScreenLockType.screenTitle.copy(color = colors.text))
            Spacer(Modifier.height(GlasDimens.space6))

            SectionLabel("Reflexion")
            Spacer(Modifier.height(GlasDimens.space2))
            ReflectionCard(uiState, viewModel)

            Spacer(Modifier.height(GlasDimens.space6))
            SectionLabel("Darstellung")
            Spacer(Modifier.height(GlasDimens.space2))
            AppearanceCard(selected = uiState.palette, onSelected = viewModel::onPaletteSelected)

            Spacer(Modifier.height(GlasDimens.space6))
            SectionLabel("System & Berechtigungen")
            Spacer(Modifier.height(GlasDimens.space2))
            GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.SecondaryCard) {
                PermissionRow(
                    label = "Bedienungshilfe",
                    granted = isServiceEnabled && uiState.accessibilityConsent,
                    onClick = { navController.navigate(Routes.ACCESSIBILITY_CONSENT) }
                )
                RowDivider()
                PermissionRow(
                    label = "Nutzungszugriff",
                    granted = hasUsageAccess,
                    onClick = { context.startActivity(usageStatsRepository.usageAccessSettingsIntent()) }
                )
                RowDivider()
                PermissionRow(
                    label = "Benachrichtigungen",
                    granted = hasNotificationAccess,
                    onClick = {
                        context.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                .setData(android.net.Uri.fromParts("package", context.packageName, null))
                        )
                    }
                )
            }
            Spacer(Modifier.height(GlasDimens.space2))
            BatteryOptimizationCard(modifier = Modifier.fillMaxWidth())

        }
    }
}

@Composable
private fun SectionLabel(title: String) {
    val colors = LocalScreenLockColors.current
    Text(title.uppercase(), style = ScreenLockType.sectionLabel.copy(color = colors.neutral600))
}

@Composable
private fun ReflectionCard(uiState: PreferencesUiState, viewModel: PreferencesViewModel) {
    val colors = LocalScreenLockColors.current
    GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.SecondaryCard) {
        ExpandableSlider(
            label = "Wartezeit vor dem Öffnen",
            unit = "s",
            value = uiState.countdownSeconds,
            range = SettingsRepository.MIN_COUNTDOWN_SECONDS..SettingsRepository.MAX_COUNTDOWN_SECONDS,
            onChanged = viewModel::onCountdownSecondsChanged
        )
        Spacer(Modifier.height(GlasDimens.space3))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "„Trotzdem öffnen“ bei gesperrten Apps",
                style = ScreenLockType.body.copy(color = colors.text),
                modifier = Modifier.weight(1f)
            )
            GlassPillToggle(
                checked = uiState.bypassAllowed,
                onCheckedChange = viewModel::onBypassAllowedChanged,
                modifier = Modifier.semantics { contentDescription = "Trotzdem öffnen erlauben" }
            )
        }
        Spacer(Modifier.height(GlasDimens.space3))
        ExpandableSlider(
            label = "Freigabe nach dem Öffnen",
            unit = "min",
            value = uiState.bypassGraceMinutes,
            range = SettingsRepository.MIN_BYPASS_GRACE_MINUTES..SettingsRepository.MAX_BYPASS_GRACE_MINUTES,
            onChanged = viewModel::onBypassGraceMinutesChanged
        )
    }
}

@Composable
private fun ExpandableSlider(label: String, unit: String, value: Int, range: IntRange, onChanged: (Int) -> Unit) {
    val colors = LocalScreenLockColors.current
    var expanded by remember { mutableStateOf(false) }
    var draft by remember(value) { mutableIntStateOf(value) }
    val text = "$label: $draft $unit"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = ScreenLockType.body.copy(color = colors.text), modifier = Modifier.weight(1f))
        Text(
            if (expanded) "Fertig" else "Ändern",
            style = ScreenLockType.secondaryMeta.copy(color = colors.accent300)
        )
    }
    if (expanded) {
        GlassSlider(
            value = value,
            range = range,
            step = 1,
            label = text,
            valueText = { "$it $unit" },
            onValueChange = { draft = it },
            onValueChangeFinished = onChanged
        )
    }
}

private val PALETTE_OPTIONS = listOf(
    ScreenLockPalette.Nocturne to "Nocturne",
    ScreenLockPalette.RepoTokens to "Repo-Tokens",
    ScreenLockPalette.Mint to "Mint",
    ScreenLockPalette.Amber to "Amber"
)

@Composable
private fun AppearanceCard(selected: ScreenLockPalette, onSelected: (ScreenLockPalette) -> Unit) {
    val colors = LocalScreenLockColors.current
    GlassCard(modifier = Modifier.fillMaxWidth(), level = GlassLevel.SecondaryCard) {
        Text("Farbthema", style = ScreenLockType.body.copy(color = colors.text))
        Spacer(Modifier.height(GlasDimens.space3))
        Row(horizontalArrangement = Arrangement.spacedBy(GlasDimens.space3)) {
            PALETTE_OPTIONS.forEach { (palette, label) ->
                val isSelected = palette == selected
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .let {
                                if (isSelected) it.border(1.5.dp, colors.accent, CircleShape).padding(3.5.dp) else it
                            }
                            .clip(CircleShape)
                            .background(palette.accent)
                            .selectable(selected = isSelected, role = Role.RadioButton) { onSelected(palette) }
                            .semantics { contentDescription = label }
                    ) {}
                    Spacer(Modifier.height(GlasDimens.space2))
                    Text(label, style = ScreenLockType.secondaryMeta.copy(color = colors.neutral500))
                }
            }
        }
        Spacer(Modifier.height(GlasDimens.space3))
        Text(
            "Systemfarben werden nicht übernommen.",
            style = ScreenLockType.secondaryMeta.copy(color = colors.neutral600)
        )
    }
}

@Composable
private fun RowDivider() {
    Spacer(Modifier.fillMaxWidth().height(GlasDimens.edgeWidth).background(LocalScreenLockColors.current.neutral900))
}

@Composable
private fun PermissionRow(label: String, granted: Boolean, onClick: () -> Unit) {
    val colors = LocalScreenLockColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = GlasDimens.space3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = ScreenLockType.body.copy(color = colors.text), modifier = Modifier.weight(1f))
        Text(
            if (granted) "Erteilt" else "Fehlt",
            style = ScreenLockType.secondaryMeta.copy(color = if (granted) colors.accent300 else colors.warn300)
        )
    }
}

private fun hasNotificationPermission(context: android.content.Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
