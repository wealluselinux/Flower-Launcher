package com.flowerlauncher.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Strict iOS Frosted / Liquid Glass surface:
 * - Translucent tint layered over blurred backdrop (zero flat opaque fills, zero Material elevation).
 * - Razor-thin 0.75dp–1dp specular white border (18%–30% alpha, brighter refraction rim on iOS 26).
 */
fun Modifier.iosGlassSurface(
    shape: Shape,
    tokens: IosThemeTokens,
    elevated: Boolean = false
): Modifier = composed {
    val baseFill = if (elevated) {
        tokens.glassSurfaceColor.copy(alpha = if (tokens.isLiquidGlass) 0.18f else 0.24f)
    } else {
        tokens.glassSecondarySurfaceColor.copy(alpha = if (tokens.isLiquidGlass) 0.14f else 0.20f)
    }

    val backgroundBrush = if (tokens.isLiquidGlass) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.28f else 0.20f),
                baseFill,
                tokens.glassBorderEndColor.copy(alpha = 0.14f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (elevated) 0.22f else 0.15f),
                baseFill
            )
        )
    }

    val borderWidth = if (tokens.isLiquidGlass) 1.dp else 0.75.dp
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (tokens.isLiquidGlass) 0.58f else 0.28f),
            Color.White.copy(alpha = if (tokens.isLiquidGlass) 0.18f else 0.10f),
            if (tokens.isLiquidGlass) tokens.glassBorderEndColor.copy(alpha = 0.42f)
            else Color.White.copy(alpha = 0.18f)
        )
    )

    this
        .clip(shape)
        .background(backgroundBrush)
        .border(width = borderWidth, brush = borderBrush, shape = shape)
        .drawWithContent {
            drawContent()
            if (tokens.isLiquidGlass) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.36f
                    )
                )
            }
        }
}

/**
 * Dark translucent iOS Control Center / Lock Screen material (dark gray 38%–48% alpha + 0.75dp specular rim).
 */
fun Modifier.iosDarkGlassSurface(
    shape: Shape,
    tokens: IosThemeTokens,
    active: Boolean = false
): Modifier = composed {
    val fill = if (active) {
        Color.White.copy(alpha = 0.88f)
    } else if (tokens.isLiquidGlass) {
        Color(0x52161E2E)
    } else {
        Color(0x661C1C1E)
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (tokens.isLiquidGlass) 0.48f else 0.22f),
            Color.White.copy(alpha = 0.08f)
        )
    )

    this
        .clip(shape)
        .background(fill)
        .border(width = 0.75.dp, brush = borderBrush, shape = shape)
}

fun iosSquircleShape(radius: Dp): Shape = IosContinuousRoundedShape(radius)
