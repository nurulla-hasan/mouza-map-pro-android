package com.mouzamappro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mouzamappro.app.navigation.MmpAppShell
import com.mouzamappro.core.designsystem.theme.MmpTheme
import com.mouzamappro.core.designsystem.theme.MmpThemeMode
import dagger.hilt.android.AndroidEntryPoint

/** Main entry activity hosting the Navigation 3 Compose shell for Mouza Map Pro. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (uiState.themeMode) {
                MmpThemeMode.Light -> false
                MmpThemeMode.Dark -> true
                MmpThemeMode.System -> isSystemInDarkTheme()
            }

            MmpTheme(darkTheme = darkTheme) {
                MmpAppShell(
                    uiState = uiState,
                    effects = mainViewModel.effects,
                    onThemeModeSelected = mainViewModel::onThemeModeSelected,
                    onDismissOptionalUpdate = mainViewModel::onDismissOptionalUpdate,
                    onTriggerSync = mainViewModel::onTriggerSync,
                )
            }
        }
    }
}
