package com.flowerlauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.flowerlauncher.theme.IosEra
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flower_launcher_prefs"
)

data class LauncherSettings(
    val era: IosEra = IosEra.IOS_26,
    val useSystemWallpaper: Boolean = false,
    val showAppLabels: Boolean = true,
    val dockAppKeys: List<String> = emptyList(),
    val hasCompletedSetup: Boolean = false,
    val selectedLanguage: String = "English (United States)",
    val selectedRegion: String = "United States"
)

class LauncherPreferences(private val context: Context) {

    private object Keys {
        val IOS_ERA = stringPreferencesKey("ios_era")
        val USE_SYSTEM_WALLPAPER = booleanPreferencesKey("use_system_wallpaper")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val DOCK_APP_KEYS = stringPreferencesKey("dock_app_keys")
        val HAS_COMPLETED_SETUP = booleanPreferencesKey("has_completed_setup")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val SELECTED_REGION = stringPreferencesKey("selected_region")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
        val rawDock = prefs[Keys.DOCK_APP_KEYS].orEmpty()
        LauncherSettings(
            era = IosEra.fromId(prefs[Keys.IOS_ERA]),
            useSystemWallpaper = prefs[Keys.USE_SYSTEM_WALLPAPER] ?: false,
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: true,
            dockAppKeys = rawDock.split("|").filter { it.isNotBlank() },
            hasCompletedSetup = prefs[Keys.HAS_COMPLETED_SETUP] ?: false,
            selectedLanguage = prefs[Keys.SELECTED_LANGUAGE] ?: "English (United States)",
            selectedRegion = prefs[Keys.SELECTED_REGION] ?: "United States"
        )
    }

    suspend fun setIosEra(era: IosEra) {
        context.launcherDataStore.edit { it[Keys.IOS_ERA] = era.id }
    }

    suspend fun setUseSystemWallpaper(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_SYSTEM_WALLPAPER] = enabled }
    }

    suspend fun setShowAppLabels(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_APP_LABELS] = show }
    }

    suspend fun setDockAppKeys(keys: List<String>) {
        context.launcherDataStore.edit { it[Keys.DOCK_APP_KEYS] = keys.take(4).joinToString("|") }
    }

    suspend fun setHasCompletedSetup(completed: Boolean) {
        context.launcherDataStore.edit { it[Keys.HAS_COMPLETED_SETUP] = completed }
    }

    suspend fun setSelectedLanguage(language: String) {
        context.launcherDataStore.edit { it[Keys.SELECTED_LANGUAGE] = language }
    }

    suspend fun setSelectedRegion(region: String) {
        context.launcherDataStore.edit { it[Keys.SELECTED_REGION] = region }
    }
}
