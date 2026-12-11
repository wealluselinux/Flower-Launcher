package com.flowerlauncher.data

data class AppFolder(
    val id: String,
    val name: String,
    val appKeys: List<String>
)

sealed interface SpringBoardItem {
    val itemId: String

    data class AppSlot(val app: AppInfo) : SpringBoardItem {
        override val itemId: String get() = "app:${app.uniqueKey}"
    }

    data class FolderSlot(
        val folder: AppFolder,
        val apps: List<AppInfo>
    ) : SpringBoardItem {
        override val itemId: String get() = "folder:${folder.id}"
    }
}
