package com.flowerlauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolved = pm.queryIntentActivities(intent, 0)
        val selfPackage = context.packageName

        val builtInApps = listOf(
            AppInfo(
                packageName = selfPackage,
                activityName = "BuiltInPhone",
                label = "Phone",
                icon = null,
                category = AppLibraryCategory.SOCIAL,
                isSystemApp = true,
                builtInType = BuiltInAppType.PHONE
            ),
            AppInfo(
                packageName = selfPackage,
                activityName = "BuiltInMessages",
                label = "Messages",
                icon = null,
                category = AppLibraryCategory.SOCIAL,
                isSystemApp = true,
                builtInType = BuiltInAppType.MESSAGES
            ),
            AppInfo(
                packageName = selfPackage,
                activityName = "BuiltInCamera",
                label = "Camera",
                icon = null,
                category = AppLibraryCategory.PHOTO_VIDEO,
                isSystemApp = true,
                builtInType = BuiltInAppType.CAMERA
            ),
            AppInfo(
                packageName = selfPackage,
                activityName = "FlowerSettings",
                label = "Settings",
                icon = null,
                category = AppLibraryCategory.UTILITIES,
                isSystemApp = true,
                builtInType = BuiltInAppType.SETTINGS
            ),
            AppInfo(
                packageName = selfPackage,
                activityName = "BuiltInClock",
                label = "Clock",
                icon = null,
                category = AppLibraryCategory.UTILITIES,
                isSystemApp = true,
                builtInType = BuiltInAppType.CLOCK
            ),
            AppInfo(
                packageName = selfPackage,
                activityName = "BuiltInCalculator",
                label = "Calculator",
                icon = null,
                category = AppLibraryCategory.UTILITIES,
                isSystemApp = true,
                builtInType = BuiltInAppType.CALCULATOR
            ),
            AppInfo(
                packageName = selfPackage,
                activityName = "BuiltInNotes",
                label = "Notes",
                icon = null,
                category = AppLibraryCategory.PRODUCTIVITY,
                isSystemApp = true,
                builtInType = BuiltInAppType.NOTES
            )
        )

        val externalApps = resolved.mapNotNull { resolveInfo ->
            val activityInfo = resolveInfo.activityInfo ?: return@mapNotNull null
            val pkg = activityInfo.packageName ?: return@mapNotNull null
            if (pkg == selfPackage) return@mapNotNull null

            val label = resolveInfo.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
            // Downscaled to 96x96 for fast GPU texture upload and smooth 60/120fps scrolling
            val bitmap: ImageBitmap? = runCatching {
                resolveInfo.loadIcon(pm).toBitmap(width = 96, height = 96).asImageBitmap()
            }.getOrNull()

            val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull()
            val isSystem = appInfo != null &&
                ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0)
            val category = mapCategory(appInfo?.category ?: ApplicationInfo.CATEGORY_UNDEFINED, pkg, label)

            AppInfo(
                packageName = pkg,
                activityName = activityInfo.name,
                label = label,
                icon = bitmap,
                category = category,
                isSystemApp = isSystem
            )
        }
            .distinctBy { it.uniqueKey }
            .sortedBy { it.label.lowercase() }

        builtInApps + externalApps
    }

    fun launchApp(app: AppInfo): Boolean {
        if (app.isBuiltIn) return false
        return runCatching {
            val launchIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(launchIntent)
            true
        }.getOrElse {
            runCatching {
                val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
    }

    fun requestUninstall(app: AppInfo) {
        if (app.isBuiltIn) return
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:${app.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun mapCategory(androidCategory: Int, pkg: String, label: String): AppLibraryCategory {
        val lower = "$pkg $label".lowercase()
        return when (androidCategory) {
            ApplicationInfo.CATEGORY_GAME -> AppLibraryCategory.GAMES
            ApplicationInfo.CATEGORY_SOCIAL -> AppLibraryCategory.SOCIAL
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppLibraryCategory.PRODUCTIVITY
            ApplicationInfo.CATEGORY_IMAGE, ApplicationInfo.CATEGORY_VIDEO -> AppLibraryCategory.PHOTO_VIDEO
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_NEWS -> AppLibraryCategory.ENTERTAINMENT
            ApplicationInfo.CATEGORY_MAPS, ApplicationInfo.CATEGORY_ACCESSIBILITY -> AppLibraryCategory.UTILITIES
            else -> when {
                lower.contains("message") || lower.contains("chat") || lower.contains("phone") ||
                    lower.contains("dialer") || lower.contains("mail") || lower.contains("whatsapp") ||
                    lower.contains("discord") || lower.contains("telegram") -> AppLibraryCategory.SOCIAL
                lower.contains("camera") || lower.contains("photo") || lower.contains("gallery") -> AppLibraryCategory.PHOTO_VIDEO
                lower.contains("music") || lower.contains("youtube") || lower.contains("spotify") ||
                    lower.contains("video") -> AppLibraryCategory.ENTERTAINMENT
                lower.contains("calc") || lower.contains("clock") || lower.contains("setting") ||
                    lower.contains("file") || lower.contains("browser") || lower.contains("chrome") -> AppLibraryCategory.UTILITIES
                lower.contains("note") || lower.contains("calendar") || lower.contains("docs") ||
                    lower.contains("drive") -> AppLibraryCategory.PRODUCTIVITY
                else -> AppLibraryCategory.OTHER
            }
        }
    }
}
