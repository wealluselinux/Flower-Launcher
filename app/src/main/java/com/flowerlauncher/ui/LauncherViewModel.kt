package com.flowerlauncher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flowerlauncher.data.AppFolder
import com.flowerlauncher.data.AppInfo
import com.flowerlauncher.data.AppLibraryCategory
import com.flowerlauncher.data.AppRepository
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
    val folders: List<AppFolder> = emptyList(),
    val openFolderId: String? = null,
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

    private var customOrderKeys: MutableList<String> = mutableListOf()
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
                        springBoardItems = rebuilt.second
                    )
                }
            }
        }
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = repository.loadInstalledApps()
            if (foldersState.isEmpty()) {
                val utilityCandidates = apps.filter {
                    !it.isFlowerSettings && it.category == AppLibraryCategory.UTILITIES
                }.take(6)
                if (utilityCandidates.size >= 2) {
                    foldersState.add(
                        AppFolder(
                            id = "utilities_default",
                            name = "Utilities",
                            appKeys = utilityCandidates.map { it.uniqueKey }
                        )
                    )
                }
            }
            _uiState.update { current ->
                val rebuilt = buildLayout(apps, current.settings)
                current.copy(
                    allApps = apps,
                    folders = foldersState.toList(),
                    dockApps = rebuilt.first,
                    springBoardItems = rebuilt.second,
                    isLoading = false
                )
            }
        }
    }

    private fun buildLayout(
        apps: List<AppInfo>,
        settings: LauncherSettings
    ): Pair<List<AppInfo>, List<SpringBoardItem>> {
        if (apps.isEmpty()) return emptyList<AppInfo>() to emptyList()

        val appByKey = apps.associateBy { it.uniqueKey }

        val savedDock = settings.dockAppKeys.mapNotNull { appByKey[it] }
        val dockApps = if (savedDock.isNotEmpty()) {
            savedDock.take(4)
        } else {
            pickDefaultDockApps(apps)
        }
        val dockKeySet = dockApps.map { it.uniqueKey }.toSet()

        val validFolders = foldersState.mapNotNull { folder ->
            val folderApps = folder.appKeys
                .filter { it !in dockKeySet }
                .mapNotNull { appByKey[it] }
            if (folderApps.isNotEmpty()) {
                SpringBoardItem.FolderSlot(folder, folderApps)
            } else {
                null
            }
        }
        val folderedKeys = validFolders.flatMap { slot -> slot.apps.map { it.uniqueKey } }.toSet()

        val standaloneApps = apps.filter { it.uniqueKey !in dockKeySet && it.uniqueKey !in folderedKeys }
        val orderedStandalone = if (customOrderKeys.isEmpty()) {
            customOrderKeys = standaloneApps.map { it.uniqueKey }.toMutableList()
            standaloneApps
        } else {
            val existing = customOrderKeys.mapNotNull { key -> standaloneApps.firstOrNull { it.uniqueKey == key } }
            val existingKeys = existing.map { it.uniqueKey }.toSet()
            val newlyInstalled = standaloneApps.filter { it.uniqueKey !in existingKeys }
            val merged = existing + newlyInstalled
            customOrderKeys = merged.map { it.uniqueKey }.toMutableList()
            merged
        }

        val items = mutableListOf<SpringBoardItem>()
        val settingsApp = orderedStandalone.firstOrNull { it.isFlowerSettings }
        if (settingsApp != null) {
            items.add(SpringBoardItem.AppSlot(settingsApp))
        }
        items.addAll(validFolders)
        orderedStandalone
            .filterNot { it.isFlowerSettings }
            .forEach { items.add(SpringBoardItem.AppSlot(it)) }

        return dockApps to items
    }

    private fun pickDefaultDockApps(apps: List<AppInfo>): List<AppInfo> {
        val candidates = apps.filterNot { it.isFlowerSettings }
        val preferredKeywords = listOf("phone", "dialer", "message", "sms", "chrome", "browser", "camera")
        val picked = mutableListOf<AppInfo>()

        for (keyword in preferredKeywords) {
            if (picked.size >= 4) break
            val match = candidates.firstOrNull { app ->
                app !in picked && (
                    app.label.lowercase().contains(keyword) ||
                        app.packageName.lowercase().contains(keyword)
                    )
            }
            if (match != null) picked.add(match)
        }
        for (app in candidates) {
            if (picked.size >= 4) break
            if (app !in picked) picked.add(app)
        }
        return picked
    }

    fun onAppClick(app: AppInfo) {
        if (_uiState.value.isJiggleMode) return
        if (app.isFlowerSettings) {
            openSettings()
            return
        }
        repository.launchApp(app)
    }

    fun onUninstallApp(app: AppInfo) {
        repository.requestUninstall(app)
    }

    fun toggleJiggleMode(enabled: Boolean) {
        _uiState.update { it.copy(isJiggleMode = enabled) }
    }

    fun moveAppSlot(app: AppInfo, delta: Int) {
        val idx = customOrderKeys.indexOf(app.uniqueKey)
        if (idx == -1) return
        val target = (idx + delta).coerceIn(0, customOrderKeys.lastIndex)
        if (target == idx) return
        customOrderKeys.removeAt(idx)
        customOrderKeys.add(target, app.uniqueKey)
        _uiState.update { current ->
            val rebuilt = buildLayout(current.allApps, current.settings)
            current.copy(dockApps = rebuilt.first, springBoardItems = rebuilt.second)
        }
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
                    springBoardItems = rebuilt.second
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
