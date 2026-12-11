package com.flowerlauncher.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

fun Modifier.iosGlassSurface(
    shape: Shape,
    tokens: IosThemeTokens,
    elevated: Boolean = false
): Modifier = composed {
    val baseFill = if (elevated) tokens.glassSurfaceColor else tokens.glassSecondarySurfaceColor
    val backgroundBrush = if (tokens.isLiquidGlass) {
        Brush.linearGradient(
            colors = listOf(
                tokens.glassHighlightColor.copy(alpha = if (elevated) 0.34f else 0.24f),
                baseFill,
                tokens.glassBorderEndColor.copy(alpha = 0.16f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                tokens.glassHighlightColor.copy(alpha = if (elevated) 0.28f else 0.18f),
                baseFill
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            tokens.glassBorderStartColor,
            Color.White.copy(alpha = if (tokens.isLiquidGlass) 0.22f else 0.10f),
            tokens.glassBorderEndColor
        )
    )

    this
        .clip(shape)
        .background(backgroundBrush)
        .border(width = tokens.glassBorderWidth, brush = borderBrush, shape = shape)
        .drawWithContent {
            drawContent()
            if (tokens.isLiquidGlass) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.38f
                    )
                )
            }
        }
}

fun iosSquircleShape(radius: Dp): RoundedCornerShape = RoundedCornerShape(radius)
