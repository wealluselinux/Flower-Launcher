package com.flowerlauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.data.AppInfo
import com.flowerlauncher.data.BuiltInAppType
import com.flowerlauncher.theme.IosIconSquircle
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosCombinedPressable
import com.flowerlauncher.theme.iosPressable

@Composable
fun AppIconTile(
    app: AppInfo,
    showLabel: Boolean,
    isJiggleMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: (() -> Unit)? = null,
    onMoveLeft: (() -> Unit)? = null,
    onMoveRight: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current

    val jiggleRotation = if (isJiggleMode) {
        val transition = rememberInfiniteTransition(label = "jiggle")
        val phaseOffset = (app.uniqueKey.hashCode() and 1) * 2 - 1
        val angle by transition.animateFloat(
            initialValue = -2.0f * phaseOffset,
            targetValue = 2.0f * phaseOffset,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 140, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "jiggleAngle"
        )
        angle
    } else {
        0f
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer { rotationZ = jiggleRotation }
            .iosCombinedPressable(
                pressedScale = 0.92f,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(tokens.iconSize)
                    .clip(IosIconSquircle)
                    .background(Color(0xFF1E222E))
                    .border(
                        width = if (tokens.isLiquidGlass) 1.dp else 0.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (tokens.isLiquidGlass) 0.72f else 0.22f),
                                Color.White.copy(alpha = 0.06f)
                            )
                        ),
                        shape = IosIconSquircle
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (app.builtInType) {
                    BuiltInAppType.PHONE -> BuiltInIconSurface(
                        top = Color(0xFF66EA73),
                        bottom = Color(0xFF22C543)
                    ) {
                        Icon(Icons.Rounded.Phone, "Phone", tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                    BuiltInAppType.MESSAGES -> BuiltInIconSurface(
                        top = Color(0xFF6AEF79),
                        bottom = Color(0xFF20C441)
                    ) {
                        Icon(Icons.Rounded.ChatBubble, "Messages", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    BuiltInAppType.CAMERA -> BuiltInIconSurface(
                        top = Color(0xFFDDE1E7),
                        bottom = Color(0xFF8C939E)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, "Camera", tint = Color(0xFF1F2329), modifier = Modifier.size(34.dp))
                    }
                    BuiltInAppType.SETTINGS -> BuiltInIconSurface(
                        top = Color(0xFFB5BCC7),
                        bottom = Color(0xFF636B77)
                    ) {
                        Icon(Icons.Rounded.Settings, "Settings", tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                    BuiltInAppType.CALCULATOR -> BuiltInIconSurface(
                        top = Color(0xFF3A3A3C),
                        bottom = Color(0xFF1C1C1E)
                    ) {
                        Icon(Icons.Rounded.Calculate, "Calculator", tint = Color(0xFFFF9F0A), modifier = Modifier.size(34.dp))
                    }
                    BuiltInAppType.CLOCK -> BuiltInIconSurface(
                        top = Color(0xFF1C1C1E),
                        bottom = Color(0xFF0A0A0C)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Schedule, "Clock", tint = Color(0xFF1C1C1E), modifier = Modifier.size(34.dp))
                        }
                    }
                    BuiltInAppType.NOTES -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFFAFAFA))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(17.dp)
                                    .background(Color(0xFFFFCC00))
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.5.dp)
                                            .background(Color(0xFFD1D5DB))
                                    )
                                }
                            }
                        }
                    }
                    BuiltInAppType.NONE -> {
                        if (app.icon != null) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = app.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = app.label,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                if (tokens.iconSheenAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = tokens.iconSheenAlpha),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
            }

            if (isJiggleMode && !app.isFlowerSettings && onRemoveClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6E5E7EB))
                        .iosPressable(onClick = onRemoveClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove ${app.label}",
                        tint = Color(0xFF1F2937),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (isJiggleMode && (onMoveLeft != null || onMoveRight != null) && !app.isFlowerSettings) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (onMoveLeft != null) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .iosPressable(onClick = onMoveLeft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, "Move left", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
                if (onMoveRight != null) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .iosPressable(onClick = onMoveRight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ChevronRight, "Move right", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        } else if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    color = Color.White,
                    fontSize = tokens.iconLabelSize,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.45f),
                        offset = Offset(0f, 1f),
                        blurRadius = 3f
                    )
                )
            )
        }
    }
}

@Composable
private fun BuiltInIconSurface(
    top: Color,
    bottom: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(top, bottom))),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
