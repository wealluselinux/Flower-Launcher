package com.flowerlauncher.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.data.LauncherSettings
import com.flowerlauncher.theme.IosContinuousRoundedShape
import com.flowerlauncher.theme.IosEra
import com.flowerlauncher.theme.IosToggleSwitch
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosGlassSurface
import com.flowerlauncher.theme.iosPressable

@Composable
fun FlowerSettingsSheet(
    settings: LauncherSettings,
    onSelectEra: (IosEra) -> Unit,
    onToggleSystemWallpaper: (Boolean) -> Unit,
    onPickCustomWallpaper: (String?) -> Unit,
    onToggleShowLabels: (Boolean) -> Unit,
    onRunSetupAgain: () -> Unit,
    onPreviewLockScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIosTokens.current
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onPickCustomWallpaper(uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(tokens.accentColor.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Settings",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Flower Launcher · iOS 10 – iOS 26",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.5.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .iosGlassSurface(shape = CircleShape, tokens = tokens, elevated = true)
                    .iosPressable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close Settings",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "iOS Visual Era",
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .iosGlassSurface(
                    shape = IosContinuousRoundedShape(24.dp),
                    tokens = tokens,
                    elevated = true
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IosEra.entries.forEach { era ->
                val isSelected = settings.era == era
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) tokens.accentColor.copy(alpha = 0.26f)
                            else Color.White.copy(alpha = 0.06f)
                        )
                        .border(
                            width = if (isSelected) 1.25.dp else 0.5.dp,
                            color = if (isSelected) tokens.accentColor else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .iosPressable(pressedScale = 0.97f) { onSelectEra(era) }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) tokens.accentColor else Color.White.copy(alpha = 0.14f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = era.badgeText,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${era.displayName}  ·  ${era.releaseYear}",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = era.subtitle,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Wallpaper & Home Screen",
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )

        SettingsActionCard(
            icon = Icons.Rounded.Image,
            title = if (settings.customWallpaperUri != null) "Change Wallpaper Image" else "Choose Official iOS Wallpaper from Photos",
            subtitle = if (settings.customWallpaperUri != null) "Custom wallpaper active · Tap to change" else "Pick any saved iOS wallpaper image from your phone",
            onClick = { imagePicker.launch(arrayOf("image/*")) }
        )

        if (settings.customWallpaperUri != null) {
            Spacer(modifier = Modifier.height(10.dp))
            SettingsActionCard(
                icon = Icons.Rounded.RestartAlt,
                title = "Reset to Built-in Era Wallpaper",
                subtitle = "Use the built-in curved artwork for ${settings.era.displayName}",
                onClick = { onPickCustomWallpaper(null) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .iosGlassSurface(
                    shape = IosContinuousRoundedShape(24.dp),
                    tokens = tokens,
                    elevated = true
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            SettingsToggleRow(
                title = "Android System Wallpaper",
                subtitle = "Show your device's system wallpaper behind icons",
                checked = settings.useSystemWallpaper,
                onCheckedChange = onToggleSystemWallpaper
            )
            SettingsToggleRow(
                title = "Show App Labels",
                subtitle = "Display app names beneath SpringBoard icons",
                checked = settings.showAppLabels,
                onCheckedChange = onToggleShowLabels
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsActionCard(
            icon = Icons.Rounded.Lock,
            title = "Preview iOS Lock Screen",
            subtitle = "Open the frosted Lock Screen with live clock & hardware flashlight",
            onClick = onPreviewLockScreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsActionCard(
            icon = Icons.Rounded.RestartAlt,
            title = "Run Setup Assistant Again",
            subtitle = "Replay Hello, Language, Region & Choose Your Look",
            onClick = onRunSetupAgain
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsActionCard(
            icon = Icons.Rounded.Home,
            title = "Set as Default Home App",
            subtitle = "Open Android Home app settings to make Flower Launcher default",
            onClick = {
                runCatching {
                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingsActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val tokens = LocalIosTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosGlassSurface(
                shape = IosContinuousRoundedShape(20.dp),
                tokens = tokens,
                elevated = true
            )
            .iosPressable(pressedScale = 0.97f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tokens.accentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        IosToggleSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
