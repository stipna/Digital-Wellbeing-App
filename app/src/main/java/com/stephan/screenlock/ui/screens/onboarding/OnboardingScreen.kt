package com.stephan.screenlock.ui.screens.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.stephan.screenlock.domain.model.InstalledApp
import com.stephan.screenlock.ui.components.glass.GlassOutlinedButton
import com.stephan.screenlock.ui.components.glass.GlassPillToggle
import com.stephan.screenlock.ui.components.glass.PhosphorIcons
import com.stephan.screenlock.ui.navigation.Routes
import com.stephan.screenlock.ui.theme.GlasDimens
import com.stephan.screenlock.ui.theme.LocalScreenLockColors
import com.stephan.screenlock.ui.theme.ScreenLockType
import com.stephan.screenlock.ui.theme.glassDrift
import com.stephan.screenlock.ui.theme.glassSpin
import kotlin.math.absoluteValue
import kotlinx.coroutines.launch

/**
 * 3a Onboarding. Das Ring/Kreis-Motiv aus dem Brief ist nur fuer Seite 1
 * exakt spezifiziert; Seiten 2/3 uebernehmen Kicker/Headline-Sprache und
 * Typografie, behalten aber ihre bestehenden Inhalte (Funktionsprinzip,
 * App-Auswahl) — Logik unveraendert, nur die Oberflaeche restyled.
 */
@Composable
fun OnboardingScreen(
    navController: NavHostController,
    viewModel: OnboardingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = LocalScreenLockColors.current
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    val leave = {
        viewModel.onOnboardingCompleted {
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.ONBOARDING) { inclusive = true }
            }
            // Eigener Screen, getrennt von allen anderen Hinweisen (Play-Richtlinie).
            navController.navigate(Routes.ACCESSIBILITY_CONSENT)
        }
    }
    val notificationRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { leave() }
    val finish: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            leave()
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        viewModel.onPageChanged(pagerState.currentPage)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.ground)
            .padding(GlasDimens.space6)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .height(3.dp)
                            .width(if (index <= pagerState.currentPage) 22.dp else 10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index <= pagerState.currentPage) colors.accent else colors.neutral800)
                    )
                }
            }
            Text(
                "Überspringen",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral600),
                modifier = Modifier.clickable(onClick = finish)
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pageOffset =
                            ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                        val fade = lerp(0.4f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                        alpha = fade
                        scaleX = lerp(0.92f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                        scaleY = lerp(0.92f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                    }
            ) {
                when (page) {
                    0 -> ProblemFramingPage()
                    1 -> HowItWorksPage()
                    else -> AppSelectionPage(
                        installedApps = uiState.installedApps,
                        selectedPackages = uiState.selectedPackages,
                        onAppToggled = viewModel::onAppToggled
                    )
                }
            }
        }

        if (pagerState.currentPage < 2) {
            GlassOutlinedButton(
                text = "Weiter",
                onClick = { coroutineScope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            GlassOutlinedButton(
                text = "Los geht's",
                onClick = finish,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (pagerState.currentPage == 0) {
            Spacer(Modifier.height(GlasDimens.space3))
            Text(
                "Keine Anmeldung nötig",
                style = ScreenLockType.secondaryMeta.copy(color = colors.neutral600),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ProblemFramingPage() {
    val colors = LocalScreenLockColors.current
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OnboardingRing()
        Spacer(Modifier.height(GlasDimens.space6))
        Text("SCHRITT 1 VON 3", style = ScreenLockType.sectionLabel.copy(color = colors.accent300))
        Spacer(Modifier.height(GlasDimens.space2))
        Text(
            "Weniger Bildschirm,\nohne Verbote",
            style = ScreenLockType.onboardingHeadline.copy(color = colors.text),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(GlasDimens.space3))
        Text(
            "ScreenLock hilft dir, wieder selbst zu entscheiden, wann und wie lange du bestimmte Apps nutzt — ohne Druck, ohne Schuldgefühl.",
            style = ScreenLockType.body.copy(color = colors.neutral500),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OnboardingRing() {
    val colors = LocalScreenLockColors.current
    Box(
        modifier = Modifier.size(200.dp).glassDrift(10_000),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .border(1.dp, colors.accent.copy(alpha = 0.3f), CircleShape)
        )
        Canvas(
            modifier = Modifier
                .size(170.dp)
                .glassSpin(60_000)
        ) {
            drawCircle(
                color = colors.accent.copy(alpha = 0.5f),
                radius = size.minDimension / 2,
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                )
            )
        }
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(colors.surface.copy(alpha = 0.72f))
                .border(1.dp, colors.neutral800, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(PhosphorIcons.LockSimple),
                contentDescription = null,
                tint = colors.text,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
private fun HowItWorksPage() {
    val colors = LocalScreenLockColors.current
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        Text("SCHRITT 2 VON 3", style = ScreenLockType.sectionLabel.copy(color = colors.accent300))
        Spacer(Modifier.height(GlasDimens.space2))
        Text("So funktioniert's", style = ScreenLockType.onboardingHeadline.copy(color = colors.text))
        Spacer(Modifier.height(GlasDimens.space6))
        NumberedStep(1, "Wähle Apps, die du sperren oder zeitlich begrenzen willst.")
        NumberedStep(2, "Beim Erreichen eines Limits oder Öffnen einer gesperrten App siehst du einen ruhigen Reflexionsbildschirm statt eines Verbots.")
        NumberedStep(3, "In der Statistik siehst du deine Nutzungstrends und deine Streak ohne Überschreitung.")
    }
}

@Composable
private fun NumberedStep(number: Int, text: String) {
    val colors = LocalScreenLockColors.current
    Row(modifier = Modifier.padding(bottom = GlasDimens.space4)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(colors.accent900),
            contentAlignment = Alignment.Center
        ) {
            Text(number.toString(), style = ScreenLockType.rowLabel.copy(color = colors.accent300))
        }
        Spacer(Modifier.width(GlasDimens.space3))
        Text(text, style = ScreenLockType.body.copy(color = colors.text), modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AppSelectionPage(
    installedApps: List<InstalledApp>,
    selectedPackages: Set<String>,
    onAppToggled: (String, Boolean) -> Unit
) {
    val colors = LocalScreenLockColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        Text("SCHRITT 3 VON 3", style = ScreenLockType.sectionLabel.copy(color = colors.accent300))
        Spacer(Modifier.height(GlasDimens.space2))
        Text(
            "Welche Apps möchtest du im Blick behalten?",
            style = ScreenLockType.onboardingHeadline.copy(color = colors.text)
        )
        Spacer(Modifier.height(GlasDimens.space4))
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(installedApps, key = { it.packageName }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = GlasDimens.space2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    app.icon?.let {
                        Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(GlasDimens.space3))
                    }
                    Text(app.label, style = ScreenLockType.rowLabel.copy(color = colors.text), modifier = Modifier.weight(1f))
                    GlassPillToggle(
                        checked = app.packageName in selectedPackages,
                        onCheckedChange = { checked -> onAppToggled(app.packageName, checked) }
                    )
                }
            }
        }
    }
}
