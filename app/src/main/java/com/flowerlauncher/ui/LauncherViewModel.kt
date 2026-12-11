package com.flowerlauncher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flowerlauncher.data.AppFolder
import com.flowerlauncher.data.AppInfo
import com.flowerlauncher.data.AppLibraryCategory
import com.flowerlauncher.data.AppRepository
import com.flowerlauncher.data.BuiltInAppType
import com.flowerlauncher.data.LauncherPreferences
import com.flowerlauncher.data.LauncherSettings
import com.flowerlauncher.data.SpringBoardItem
import com.flowerlauncher.theme.IosEra
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val isPrefsLoaded: Boolean = false,
    val allApps: List<AppInfo> = emptyList(),
    val springBoardItems: List<SpringBoardItem> = emptyList(),
    val dockApps: List<AppInfo> = emptyList(),
    val homeAppKeySet: Set<String> = emptySet(),
    val folders: List<AppFolder> = emptyList(),
    val openFolderId: String? = null,
    val openBuiltInApp: BuiltInAppType = BuiltInAppType.NONE,
    val isJiggleMode: Boolean = false,
    val isSpotlightOpen: Boolean = false,
    val spotlightQuery: String = "",
    val isSettingsOpen: Boolean = false,
    val isLoading: Boolean = true
) {
    val activeFolder: SpringBoardItem.FolderSlot?
        get() = springBoardItems.filterIsInstance<SpringBoardItem.FolderSlot>()
            .firstOrNull { it.folder.id == openFolderId }

    val spotlightResults: List<AppInfo>
        get() {
            val q = spotlightQuery.trim().lowercase()
            return if (q.isEmpty()) {
                allApps.take(8)
            } else {
                allApps.filter {
                    it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
                }
            }
        }

    val appLibraryGroups: Map<AppLibraryCategory, List<AppInfo>>
        get() = allApps
            .groupBy { it.category }
            .filterValues { it.isNotEmpty() }
            .toSortedMap(compareBy { it.ordinal })
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    private val preferences = LauncherPreferences(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var foldersState: MutableList<AppFolder> = mutableListOf()

    init {
        viewModelScope.launch {
            preferences.settingsFlow.collect { settings ->
                _uiState.update { current ->
                    val rebuilt = buildLayout(current.allApps, settings)
                    current.copy(
                        settings = settings,
                        isPrefsLoaded = true,
                        dockApps = rebuilt.first,
                        springBoardItems = rebuilt.second,
                        homeAppKeySet = rebuilt.third
                    )
                }
            }
        }
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = repository.loadInstalledApps()
            _uiState.update { current ->
                val rebuilt = buildLayout(apps, current.settings)
                current.copy(
                    allApps = apps,
                    folders = foldersState.toList(),
                    dockApps = rebuilt.first,
                    springBoardItems = rebuilt.second,
                    homeAppKeySet = rebuilt.third,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Clean iOS Home Screen by default:
     * - Dock holds built-in Phone, Messages, Camera, Settings.
     * - Home Screen initially shows ONLY built-in iOS apps (Clock, Calculator, Notes, Settings)
     *   so installed Android apps stay neatly organized in App Library until added by the user.
     */
    private fun buildLayout(
        apps: List<AppInfo>,
        settings: LauncherSettings
    ): Triple<List<AppInfo>, List<SpringBoardItem>, Set<String>> {
        if (apps.isEmpty()) return Triple(emptyList(), emptyList(), emptySet())

        val appByKey = apps.associateBy { it.uniqueKey }

        val savedDock = settings.dockAppKeys.mapNotNull { appByKey[it] }
        val dockApps = if (savedDock.isNotEmpty()) {
            savedDock.take(4)
        } else {
            listOf(
                BuiltInAppType.PHONE,
                BuiltInAppType.MESSAGES,
                BuiltInAppType.CAMERA,
                BuiltInAppType.SETTINGS
            ).mapNotNull { type -> apps.firstOrNull { it.builtInType == type } }
        }
        val dockKeySet = dockApps.map { it.uniqueKey }.toSet()

        val homeKeys: List<String> = settings.homeAppKeys ?: apps
            .filter { it.isBuiltIn && it.uniqueKey !in dockKeySet }
            .map { it.uniqueKey }

        val homeApps = homeKeys
            .filter { it !in dockKeySet }
            .mapNotNull { appByKey[it] }

        val items = homeApps.map { SpringBoardItem.AppSlot(it) }
        return Triple(dockApps, items, homeApps.map { it.uniqueKey }.toSet())
    }

    fun onAppClick(app: AppInfo) {
        if (_uiState.value.isJiggleMode) return
        when (app.builtInType) {
            BuiltInAppType.SETTINGS -> openSettings()
            BuiltInAppType.PHONE,
            BuiltInAppType.MESSAGES,
            BuiltInAppType.CAMERA,
            BuiltInAppType.CALCULATOR,
            BuiltInAppType.CLOCK,
            BuiltInAppType.NOTES -> {
                _uiState.update { it.copy(openBuiltInApp = app.builtInType, isSpotlightOpen = false) }
            }
            BuiltInAppType.NONE -> repository.launchApp(app)
        }
    }

    fun closeBuiltInApp() {
        _uiState.update { it.copy(openBuiltInApp = BuiltInAppType.NONE) }
    }

    fun removeFromHomeScreen(app: AppInfo) {
        viewModelScope.launch {
            val currentKeys = _uiState.value.springBoardItems
                .filterIsInstance<SpringBoardItem.AppSlot>()
                .map { it.app.uniqueKey }
                .filter { it != app.uniqueKey }
            preferences.setHomeAppKeys(currentKeys)
        }
    }

    fun addToHomeScreen(app: AppInfo) {
        viewModelScope.launch {
            val currentKeys = _uiState.value.springBoardItems
                .filterIsInstance<SpringBoardItem.AppSlot>()
                .map { it.app.uniqueKey }
                .toMutableList()
            if (app.uniqueKey !in currentKeys) {
                currentKeys.add(app.uniqueKey)
                preferences.setHomeAppKeys(currentKeys)
            }
        }
    }

    fun onUninstallApp(app: AppInfo) {
        repository.requestUninstall(app)
    }

    fun toggleJiggleMode(enabled: Boolean) {
        _uiState.update { it.copy(isJiggleMode = enabled) }
    }

    fun moveAppSlot(app: AppInfo, delta: Int) {
        val currentKeys = _uiState.value.springBoardItems
            .filterIsInstance<SpringBoardItem.AppSlot>()
            .map { it.app.uniqueKey }
            .toMutableList()
        val idx = currentKeys.indexOf(app.uniqueKey)
        if (idx == -1) return
        val target = (idx + delta).coerceIn(0, currentKeys.lastIndex)
        if (target == idx) return
        currentKeys.removeAt(idx)
        currentKeys.add(target, app.uniqueKey)
        viewModelScope.launch { preferences.setHomeAppKeys(currentKeys) }
    }

    fun toggleDockPin(app: AppInfo) {
        if (app.isFlowerSettings) return
        viewModelScope.launch {
            val currentDockKeys = _uiState.value.dockApps.map { it.uniqueKey }.toMutableList()
            if (app.uniqueKey in currentDockKeys) {
                currentDockKeys.remove(app.uniqueKey)
            } else {
                if (currentDockKeys.size >= 4) {
                    currentDockKeys.removeAt(currentDockKeys.lastIndex)
                }
                currentDockKeys.add(app.uniqueKey)
            }
            preferences.setDockAppKeys(currentDockKeys)
        }
    }

    fun openFolder(folderId: String) {
        _uiState.update { it.copy(openFolderId = folderId) }
    }

    fun closeFolder() {
        _uiState.update { it.copy(openFolderId = null) }
    }

    fun renameFolder(folderId: String, newName: String) {
        val trimmed = newName.trim().ifEmpty { "Folder" }
        val index = foldersState.indexOfFirst { it.id == folderId }
        if (index != -1) {
            foldersState[index] = foldersState[index].copy(name = trimmed)
            _uiState.update { current ->
                val rebuilt = buildLayout(current.allApps, current.settings)
                current.copy(
                    folders = foldersState.toList(),
                    dockApps = rebuilt.first,
                    springBoardItems = rebuilt.second,
                    homeAppKeySet = rebuilt.third
                )
            }
        }
    }

    fun openSpotlight() {
        _uiState.update { it.copy(isSpotlightOpen = true, isJiggleMode = false) }
    }

    fun closeSpotlight() {
        _uiState.update { it.copy(isSpotlightOpen = false, spotlightQuery = "") }
    }

    fun updateSpotlightQuery(query: String) {
        _uiState.update { it.copy(spotlightQuery = query) }
    }

    fun openSettings() {
        _uiState.update { it.copy(isSettingsOpen = true, isJiggleMode = false) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(isSettingsOpen = false) }
    }

    fun setIosEra(era: IosEra) {
        viewModelScope.launch { preferences.setIosEra(era) }
    }

    fun setUseSystemWallpaper(enabled: Boolean) {
        viewModelScope.launch { preferences.setUseSystemWallpaper(enabled) }
    }

    fun setCustomWallpaperUri(uri: String?) {
        viewModelScope.launch { preferences.setCustomWallpaperUri(uri) }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch { preferences.setShowAppLabels(show) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { preferences.setSelectedLanguage(language) }
    }

    fun setRegion(region: String) {
        viewModelScope.launch { preferences.setSelectedRegion(region) }
    }

    fun completeSetup() {
        viewModelScope.launch { preferences.setHasCompletedSetup(true) }
    }

    fun resetSetup() {
        _uiState.update { it.copy(isSettingsOpen = false) }
        viewModelScope.launch { preferences.setHasCompletedSetup(false) }
    }
}
