package com.vitorfreitas.getyourhelp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitorfreitas.getyourhelp.data.ThemePreference
import com.vitorfreitas.getyourhelp.ui.GetYourHelpApp
import com.vitorfreitas.getyourhelp.ui.theme.GetYourHelpTheme

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid


/** The app's single activity. Every screen is a composable under [GetYourHelpApp] (see the `ui` package). */
class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels { AppViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as GetYourHelpApplication).container
        setContent {
            // Light, dark or the phone's setting, as chosen in Profile > Appearance. Nothing is drawn
            // until it has been read from DataStore (a few ms), so the app never flashes the wrong theme.
            val themePreference by container.settings.theme.collectAsStateWithLifecycle()
            val darkTheme = when (themePreference ?: return@setContent) {
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }
            // The status bar icons must follow the app's theme, not the phone's, to stay readable
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme }
                )
                onDispose {}
            }
            GetYourHelpTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    GetYourHelpApp(viewModel, container.googleSignIn)
                }
            }
        }
    }

    private companion object {
        // The same translucent navigation bar colours enableEdgeToEdge() uses by default
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
