package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.taskoraPrefs: DataStore<Preferences> by preferencesDataStore(name = "taskora_settings")

class ThemePreferencesRepository(private val context: Context) {
    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val compactDensityKey = booleanPreferencesKey("compact_density")
    private val gridVisibleKey = booleanPreferencesKey("grid_background_visible")

    val darkModeFlow: Flow<Boolean> = context.taskoraPrefs.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val compactDensityFlow: Flow<Boolean> = context.taskoraPrefs.data.map { prefs ->
        prefs[compactDensityKey] ?: false
    }

    val gridVisibleFlow: Flow<Boolean> = context.taskoraPrefs.data.map { prefs ->
        prefs[gridVisibleKey] ?: true
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.taskoraPrefs.edit { it[darkModeKey] = enabled }
    }

    suspend fun setCompactDensity(enabled: Boolean) {
        context.taskoraPrefs.edit { it[compactDensityKey] = enabled }
    }

    suspend fun setGridVisible(enabled: Boolean) {
        context.taskoraPrefs.edit { it[gridVisibleKey] = enabled }
    }
}
