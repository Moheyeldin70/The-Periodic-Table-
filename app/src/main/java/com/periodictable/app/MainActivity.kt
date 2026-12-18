package com.periodictable.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.periodictable.app.data.ElementRepository
import com.periodictable.app.firebase.configureAppCheck
import com.periodictable.app.ui.PeriodicTableApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        var keepSplash by mutableStateOf(true)
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { keepSplash }

        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val initialDark = ElementRepository.getInitialDarkMode(this)
        updateSystemBars(initialDark)

        setContent {
            PeriodicTableApp(
                onDarkThemeChanged = { isDark ->
                    updateSystemBars(isDark)
                },
                onBundleReady = {
                    keepSplash = false
                },
            )
        }
    }

    private fun updateSystemBars(isDark: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }
}
