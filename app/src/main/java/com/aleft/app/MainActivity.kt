package com.aleft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleft.app.core.data.datastore.SettingsDataStore
import com.aleft.app.core.designsystem.theme.ALeftTheme
import com.aleft.app.navigation.ALeftNavHost
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkTheme by settingsDataStore.darkTheme
                .collectAsStateWithLifecycle(initialValue = true)
            ALeftTheme(darkTheme = darkTheme) {
                ALeftNavHost()
            }
        }
    }
}
