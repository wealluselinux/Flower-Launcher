package com.flowerlauncher.data

import androidx.compose.ui.graphics.ImageBitmap

enum class BuiltInAppType {
    NONE,
    PHONE,
    MESSAGES,
    CAMERA,
    SETTINGS,
    CALCULATOR,
    CLOCK,
    NOTES
}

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
    val builtInType: BuiltInAppType = BuiltInAppType.NONE
) {
    val uniqueKey: String get() = "$packageName/$activityName"
    val isBuiltIn: Boolean get() = builtInType != BuiltInAppType.NONE
    val isFlowerSettings: Boolean get() = builtInType == BuiltInAppType.SETTINGS
}
