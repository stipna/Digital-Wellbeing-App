package com.stephan.screenlock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.stephan.screenlock.data.repository.SettingsRepository
import com.stephan.screenlock.ui.PremiumGate
import com.stephan.screenlock.ui.navigation.NavGraph
import com.stephan.screenlock.ui.theme.ScreenLockPalette
import com.stephan.screenlock.ui.theme.ScreenLockTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsRepository = remember { SettingsRepository(context) }
            val palette by settingsRepository.palette.collectAsState(initial = ScreenLockPalette.Nocturne)

            ScreenLockTheme(palette = palette) {
                Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                    PremiumGate {
                        NavGraph()
                    }
                }
            }
        }
    }
}
