package com.flowerlauncher.data

import androidx.compose.ui.graphics.ImageBitmap

enum class AppLibraryCategory(val title: String) {
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity & Finance"),
    UTILITIES("Utilities"),
    ENTERTAINMENT("Entertainment"),
    PHOTO_VIDEO("Photo & Video"),
    GAMES("Games"),
    OTHER("Other")
}

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppLibraryCategory,
    val isSystemApp: Boolean,
    val isFlowerSettings: Boolean = false
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}
