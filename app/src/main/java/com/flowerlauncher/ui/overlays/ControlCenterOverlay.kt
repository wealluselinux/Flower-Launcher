package com.flowerlauncher.ui.overlays

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.theme.IosContinuousRoundedShape
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosDarkGlassSurface
import com.flowerlauncher.theme.iosPressable

@Composable
fun ControlCenterOverlay(
    isFlashlightOn: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalIosTokens.current
    val context = LocalContext.current
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var wifiActive by remember { mutableStateOf(true) }
    var bluetoothActive by remember { mutableStateOf(true) }
    var airplaneActive by remember { mutableStateOf(false) }
    var cellularActive by remember { mutableStateOf(true) }
    var focusActive by remember { mutableStateOf(false) }
    var rotationLocked by remember { mutableStateOf(true) }

    val maxVol = remember { (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1) }
    var volumeLevel by remember {
        val current = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: (maxVol / 2)
        mutableFloatStateOf(current.toFloat() / maxVol.toFloat())
    }
    var brightnessLevel by remember {
        val current = (context as? Activity)?.window?.attributes?.screenBrightness
            ?.takeIf { it in 0.05f..1f } ?: 0.65f
        mutableFloatStateOf(current)
    }

    val moduleShape = remember { IosContinuousRoundedShape(26.dp) }
    val pillSliderShape = remember { IosContinuousRoundedShape(24.dp) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var dragY = 0f
                detectVerticalDragGestures(
                    onDragStart = { dragY = 0f },
                    onVerticalDrag = { _, delta ->
                        dragY += delta
                        if (dragY < -95f) {
                            dragY = 0f
                            onDismiss()
                        }
                    }
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Top bar: Power / Lock Screen quick button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .iosDarkGlassSurface(shape = CircleShape, tokens = tokens)
                        .iosPressable {
                            onDismiss()
                            onOpenLockScreen()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Lock Screen",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // Row 1: 2x2 Connectivity Cluster + 2x2 Media Player
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 2x2 Connectivity Cluster
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .iosDarkGlassSurface(shape = moduleShape, tokens = tokens)
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ConnectivityCircle(
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = airplaneActive,
                                activeColor = Color(0xFFFF9500),
                                onClick = {
                                    airplaneActive = !airplaneActive
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
                                    }
                                }
                            )
                            ConnectivityCircle(
                                icon = Icons.Rounded.CellTower,
                                active = cellularActive,
                                activeColor = Color(0xFF34C759),
                                onClick = {
                                    cellularActive = !cellularActive
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))
                                    }
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ConnectivityCircle(
                                icon = Icons.Rounded.Wifi,
                                active = wifiActive,
                                activeColor = Color(0xFF0A84FF),
                                onClick = {
                                    wifiActive = !wifiActive
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                                    }
                                }
                            )
                            ConnectivityCircle(
                                icon = Icons.Rounded.Bluetooth,
                                active = bluetoothActive,
                                activeColor = Color(0xFF0A84FF),
                                onClick = {
                                    bluetoothActive = !bluetoothActive
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                                    }
                                }
                            )
                        }
                    }
                }

                // 2x2 Media Controls
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .iosDarkGlassSurface(shape = moduleShape, tokens = tokens)
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Now Playing",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Media Controls",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 12.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(28.dp)
                                    .iosPressable { dispatchMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
                            )
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(34.dp)
                                    .iosPressable { dispatchMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }
                            )
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(28.dp)
                                    .iosPressable { dispatchMediaKey(audioManager, KeyEvent.KEYCODE_MEDIA_NEXT) }
                            )
                        }
                    }
                }
            }

            // Row 2: Left toggles (Rotation/Timer + Focus pill) + Right Vertical Brightness & Volume Sliders
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularControlTile(
                            icon = Icons.Rounded.ScreenLockRotation,
                            active = rotationLocked,
                            activeTint = Color(0xFFFF3B30),
                            onClick = { rotationLocked = !rotationLocked },
                            modifier = Modifier.weight(1f)
                        )
                        CircularControlTile(
                            icon = Icons.Rounded.Timer,
                            active = false,
                            activeTint = Color(0xFFFF9500),
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(android.provider.AlarmClock.ACTION_SHOW_TIMERS))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Focus pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .iosDarkGlassSurface(
                                shape = RoundedCornerShape(50),
                                tokens = tokens,
                                active = focusActive
                            )
                            .iosPressable { focusActive = !focusActive }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (focusActive) Color(0xFF5E5CE6)
                                    else Color.White.copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = "Focus",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (focusActive) "Do Not Disturb" else "Focus",
                            color = if (focusActive) Color(0xFF1C1C1E) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Vertical Brightness & Volume Pill Sliders
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VerticalGlassSlider(
                        value = brightnessLevel,
                        icon = Icons.Rounded.BrightnessHigh,
                        shape = pillSliderShape,
                        onValueChange = { next ->
                            brightnessLevel = next
                            val activity = context as? Activity
                            if (activity != null) {
                                val lp = activity.window.attributes
                                lp.screenBrightness = next.coerceIn(0.05f, 1f)
                                activity.window.attributes = lp
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    VerticalGlassSlider(
                        value = volumeLevel,
                        icon = Icons.Rounded.VolumeUp,
                        shape = pillSliderShape,
                        onValueChange = { next ->
                            volumeLevel = next
                            runCatching {
                                val target = (next * maxVol).toInt().coerceIn(0, maxVol)
                                audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Row 3: Quick circular utility buttons (Flashlight, Calculator, Camera, Settings)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularControlTile(
                    icon = Icons.Rounded.FlashlightOn,
                    active = isFlashlightOn,
                    activeTint = Color(0xFF0A84FF),
                    onClick = onToggleFlashlight,
                    modifier = Modifier.weight(1f)
                )
                CircularControlTile(
                    icon = Icons.Rounded.Calculate,
                    active = false,
                    activeTint = Color.White,
                    onClick = {
                        runCatching {
                            val intent = Intent.makeMainSelectorActivity(
                                Intent.ACTION_MAIN,
                                Intent.CATEGORY_APP_CALCULATOR
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                CircularControlTile(
                    icon = Icons.Rounded.CameraAlt,
                    active = false,
                    activeTint = Color.White,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                CircularControlTile(
                    icon = Icons.Rounded.Lock,
                    active = false,
                    activeTint = Color.White,
                    onClick = {
                        onDismiss()
                        onOpenLockScreen()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bottom Home Indicator bar (tap or swipe up to close)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
                .iosPressable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(134.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.78f))
            )
        }
    }
}

@Composable
private fun ConnectivityCircle(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .iosPressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun CircularControlTile(
    icon: ImageVector,
    active: Boolean,
    activeTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .iosDarkGlassSurface(shape = CircleShape, tokens = tokens, active = active)
            .iosPressable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) activeTint else Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    icon: ImageVector,
    shape: androidx.compose.ui.graphics.Shape,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    Box(
        modifier = modifier
            .fillMaxHeight()
            .iosDarkGlassSurface(shape = shape, tokens = tokens)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / size.height.toFloat()
                    onValueChange((value + delta).coerceIn(0f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.08f, 1f))
                .background(Color.White.copy(alpha = 0.92f))
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (value > 0.25f) Color(0xFF1C1C1E) else Color.White,
            modifier = Modifier
                .padding(bottom = 18.dp)
                .size(24.dp)
        )
    }
}

private fun dispatchMediaKey(audioManager: AudioManager?, keyCode: Int) {
    runCatching {
        audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }
}

fun toggleDeviceFlashlight(context: Context, enable: Boolean): Boolean {
    return runCatching {
        val camManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val backCameraId = camManager.cameraIdList.firstOrNull { id ->
            val chars = camManager.getCameraCharacteristics(id)
            val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
            hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK
        } ?: return false
        camManager.setTorchMode(backCameraId, enable)
        enable
    }.getOrDefault(false)
}
