package com.stephan.screenlock.ui.navigation

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.ui.components.glass.GlassTabBar
import com.stephan.screenlock.ui.components.glass.GlassTabItem
import com.stephan.screenlock.ui.components.glass.PhosphorIcons
import com.stephan.screenlock.ui.screens.breathing.BreathingScreen
import com.stephan.screenlock.ui.screens.consent.AccessibilityConsentScreen
import com.stephan.screenlock.ui.screens.consent.AccessibilityConsentViewModel
import com.stephan.screenlock.ui.screens.focus.FocusSessionScreen
import com.stephan.screenlock.ui.screens.habits.HabitsScreen
import com.stephan.screenlock.ui.screens.home.HomeScreen
import com.stephan.screenlock.ui.screens.onboarding.OnboardingScreen
import com.stephan.screenlock.ui.screens.preferences.PreferencesScreen
import com.stephan.screenlock.ui.screens.settings.SettingsScreen
import com.stephan.screenlock.ui.screens.statistics.StatisticsScreen
import com.stephan.screenlock.ui.screens.weeklyreport.WeeklyReportScreen
import com.stephan.screenlock.ui.theme.GlasDimens

object Routes {
    const val ROOT = "root"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val STATISTICS = "statistics"
    const val PREFERENCES = "preferences"
    const val ACCESSIBILITY_CONSENT = "accessibility_consent"
    const val FOCUS_SESSION = "focus_session"
    const val HABITS = "habits"
    const val BREATHING = "breathing"
    const val WEEKLY_REPORT = "weekly_report"
}

/** Die fuenf Ziele der schwebenden Tab-Leiste (README "Navigation"). */
private val TAB_ITEMS = listOf(
    GlassTabItem("Heute", PhosphorIcons.House, Routes.HOME),
    GlassTabItem("Limits", PhosphorIcons.SlidersHorizontal, Routes.SETTINGS),
    GlassTabItem("Fokus", PhosphorIcons.Target, Routes.FOCUS_SESSION),
    GlassTabItem("Serie", PhosphorIcons.Repeat, Routes.HABITS),
    GlassTabItem("Statistik", PhosphorIcons.ChartBar, Routes.STATISTICS)
)
private val TAB_ROUTES = TAB_ITEMS.map { it.route }.toSet()

/**
 * Schwebende Tab-Leiste ueber allen fuenf Hauptzielen (README "Navigation").
 * Onboarding, 3f (Systemueberlagerung, eigene Activity), 3h, 3j, 3k und 3i
 * bleiben bewusst ausserhalb — siehe README: "Off the tab bar".
 */
@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = Routes.ROOT) {
            composable(Routes.ROOT) {
                val context = LocalContext.current
                val settingsRepository = remember { SettingsRepository(context) }
                // Erst als State lesen, dann navigieren: der NavController verlangt den Main-Thread.
                val completed by settingsRepository.onboardingCompleted.collectAsState(initial = null)
                LaunchedEffect(completed) {
                    val destination = when (completed) {
                        null -> return@LaunchedEffect
                        true -> Routes.HOME
                        false -> Routes.ONBOARDING
                    }
                    navController.navigate(destination) {
                        popUpTo(Routes.ROOT) { inclusive = true }
                    }
                }
                Box(modifier = Modifier.fillMaxSize())
            }
            composable(Routes.ONBOARDING) { OnboardingScreen(navController) }
            composable(Routes.ACCESSIBILITY_CONSENT) {
                val context = LocalContext.current
                val viewModel: AccessibilityConsentViewModel = viewModel()
                AccessibilityConsentScreen(
                    onAgree = {
                        viewModel.onAgree {
                            navController.popBackStack()
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        }
                    },
                    onDecline = { navController.popBackStack() }
                )
            }
            composable(Routes.HOME) { HomeScreen(navController) }
            composable(Routes.SETTINGS) { SettingsScreen(navController) }
            composable(Routes.STATISTICS) { StatisticsScreen(onOpenWeeklyReport = { navController.navigate(Routes.WEEKLY_REPORT) }) }
            composable(Routes.PREFERENCES) { PreferencesScreen(navController) }
            composable(Routes.FOCUS_SESSION) {
                FocusSessionScreen(
                    onFinish = { navController.popBackStack(Routes.HOME, inclusive = false) },
                    onOpenBreathing = { navController.navigate(Routes.BREATHING) }
                )
            }
            composable(Routes.HABITS) { HabitsScreen() }
            composable(Routes.BREATHING) { BreathingScreen(onFinish = { navController.popBackStack() }) }
            composable(Routes.WEEKLY_REPORT) { WeeklyReportScreen(navController) }
        }

        if (currentRoute in TAB_ROUTES) {
            GlassTabBar(
                items = TAB_ITEMS,
                currentRoute = currentRoute,
                onItemClick = { item ->
                    if (item.route != currentRoute) {
                        navController.navigate(item.route) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = GlasDimens.space6, vertical = GlasDimens.space8)
            )
        }
    }
}
