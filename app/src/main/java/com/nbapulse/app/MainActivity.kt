package com.nbapulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nbapulse.app.core.di.AppContainer
import com.nbapulse.app.domain.model.ThemeMode
import com.nbapulse.app.ui.navigation.NbaPulseApp
import com.nbapulse.app.ui.settings.SettingsViewModel
import com.nbapulse.app.ui.theme.NbaPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Solo necesito las preferencias para saber si toca tema claro u oscuro.
            val settingsViewModel: SettingsViewModel = viewModel {
                SettingsViewModel(AppContainer.settings, AppContainer.repository)
            }
            val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()

            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            NbaPulseTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NbaPulseApp()
                }
            }
        }
    }
}
