package com.aleft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.aleft.app.core.common.settings.AppSettings
import com.aleft.app.core.common.settings.resolveDarkTheme
import com.aleft.app.core.data.datastore.SettingsDataStore
import com.aleft.app.core.data.ingest.AirportDataInitializer
import com.aleft.app.core.designsystem.theme.ALeftTheme
import com.aleft.app.navigation.ALeftNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    @Inject
    lateinit var focusAssistCoordinator: FocusAssistCoordinator

    @Inject
    lateinit var airportDataInitializer: AirportDataInitializer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch { airportDataInitializer.ensureImported() }
        setContent {
            val settings by settingsDataStore.settings.collectAsStateWithLifecycle(AppSettings())
            val darkTheme = resolveDarkTheme(settings.themeMode, isSystemInDarkTheme())
            ALeftTheme(darkTheme = darkTheme) {
                ALeftNavHost()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        focusAssistCoordinator.onAppForeground()
    }

    override fun onStop() {
        super.onStop()
        focusAssistCoordinator.onAppBackground()
    }
}
