package com.aleft.app.core.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "aleft_settings")

/**
 * 用户设置（DataStore）。当前：深色主题开关（PRD §3.20）。
 */
@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val darkTheme: Flow<Boolean> = context.settingsDataStore.data
        .map { prefs -> prefs[KEY_DARK_THEME] ?: true }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[KEY_DARK_THEME] = enabled }
    }

    private companion object {
        val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
    }
}
