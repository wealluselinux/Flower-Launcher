package com.flowerlauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosSquircleShape

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: AppInfo,
    showLabel: Boolean,
    isJiggleMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onUninstallClick: (() -> Unit)? = null,
    onMoveLeft: (() -> Unit)? = null,
    onMoveRight: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    val squircle = iosSquircleShape(tokens.iconCornerRadius)

    val jiggleRotation = if (isJiggleMode) {
        val transition = rememberInfiniteTransition(label = "jiggle")
        val phaseOffset = (app.uniqueKey.hashCode() and 1) * 2 - 1
        val angle by transition.animateFloat(
            initialValue = -2.2f * phaseOffset,
            targetValue = 2.2f * phaseOffset,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 135, easing = LinearEasing),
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
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(tokens.iconSize)
                    .shadow(
                        elevation = if (tokens.isLiquidGlass) 10.dp else 6.dp,
                        shape = squircle,
                        ambientColor = Color.Black.copy(alpha = 0.35f),
                        spotColor = Color.Black.copy(alpha = 0.45f)
                    )
                    .clip(squircle)
                    .background(
                        if (app.isFlowerSettings) {
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF8E9AAF), Color(0xFF4B5563))
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF2B3245), Color(0xFF1A1F2E))
                            )
                        }
                    )
                    .border(
                        width = if (tokens.isLiquidGlass) 1.dp else 0.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (tokens.isLiquidGlass) 0.72f else 0.25f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        ),
                        shape = squircle
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    app.isFlowerSettings -> {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Flower Settings",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    app.icon != null -> {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = app.label,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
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

            if (isJiggleMode && !app.isFlowerSettings && onUninstallClick != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6E5E7EB))
                        .clickable(onClick = onUninstallClick),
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
                            .clickable(onClick = onMoveLeft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Move left",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (onMoveRight != null) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable(onClick = onMoveRight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Move right",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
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
                    letterSpacing = 0.1.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.55f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 4f
                    )
                )
            )
        }
    }
}
