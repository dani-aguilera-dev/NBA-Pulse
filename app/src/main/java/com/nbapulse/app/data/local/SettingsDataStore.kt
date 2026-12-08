package com.nbapulse.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nbapulse.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

// Un solo DataStore para toda la app. El nombre es el del archivo en disco.
private val Context.settingsDataStore by preferencesDataStore(name = "nba_pulse_settings")

// La clave con la que guardo el tema.
private val THEME_KEY = stringPreferencesKey("theme_mode")

class SettingsDataStore(private val context: Context) {

    // Leo el tema. Si el archivo estuviera roto, empiezo de cero
    // y sale el tema por defecto en vez de cerrarse la app.
    val themeMode: Flow<ThemeMode> = context.settingsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences -> ThemeMode.fromName(preferences[THEME_KEY]) }

    // Guardo el tema. DataStore lo escribe en disco y el Flow de arriba
    // emite el valor nuevo solo, sin que yo tenga que avisar a nadie.
    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { preferences ->
            preferences[THEME_KEY] = mode.name
        }
    }
}
