package com.flowerlauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.flowerlauncher.theme.LocalIosTokens

@Composable
fun WallpaperBackdrop(
    useSystemWallpaper: Boolean,
    dimmed: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current

    Box(modifier = modifier.fillMaxSize()) {
        if (!useSystemWallpaper) {
            val stop0 by animateColorAsState(tokens.wallpaperStops[0], tween(500), label = "w0")
            val stop1 by animateColorAsState(tokens.wallpaperStops[1], tween(500), label = "w1")
            val stop2 by animateColorAsState(tokens.wallpaperStops[2], tween(500), label = "w2")
            val stop3 by animateColorAsState(tokens.wallpaperStops[3], tween(500), label = "w3")
            val orb1 by animateColorAsState(tokens.wallpaperOrbPrimary, tween(500), label = "orb1")
            val orb2 by animateColorAsState(tokens.wallpaperOrbSecondary, tween(500), label = "orb2")

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(stop0, stop1, stop2, stop3)
                    )
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orb1.copy(alpha = if (tokens.isLiquidGlass) 0.45f else 0.32f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.22f, size.height * 0.26f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.22f, size.height * 0.26f),
                    radius = size.width * 0.72f
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orb2.copy(alpha = if (tokens.isLiquidGlass) 0.42f else 0.34f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.82f, size.height * 0.68f),
                        radius = size.width * 0.68f
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.68f),
                    radius = size.width * 0.68f
                )
            }
        }

        if (dimmed) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = tokens.overlayScrimColor)
            }
        }
    }
}
