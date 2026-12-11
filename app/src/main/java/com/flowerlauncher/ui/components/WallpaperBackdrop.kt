package com.flowerlauncher.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.flowerlauncher.theme.LocalIosTokens

@Composable
fun WallpaperBackdrop(
    useSystemWallpaper: Boolean,
    blurred: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    val blurRadius by animateDpAsState(
        targetValue = if (blurred) 28.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wallpaperBlur"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.dp) {
        Modifier.blur(blurRadius)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (!useSystemWallpaper) {
            val stop0 by animateColorAsState(tokens.wallpaperStops[0], spring(stiffness = Spring.StiffnessLow), label = "w0")
            val stop1 by animateColorAsState(tokens.wallpaperStops[1], spring(stiffness = Spring.StiffnessLow), label = "w1")
            val stop2 by animateColorAsState(tokens.wallpaperStops[2], spring(stiffness = Spring.StiffnessLow), label = "w2")
            val stop3 by animateColorAsState(tokens.wallpaperStops[3], spring(stiffness = Spring.StiffnessLow), label = "w3")
            val orb1 by animateColorAsState(tokens.wallpaperOrbPrimary, spring(stiffness = Spring.StiffnessLow), label = "orb1")
            val orb2 by animateColorAsState(tokens.wallpaperOrbSecondary, spring(stiffness = Spring.StiffnessLow), label = "orb2")

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
            ) {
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

        if (blurred) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scrimAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.32f else 0.56f
                drawRect(color = Color(0xFF0A0D16).copy(alpha = scrimAlpha))
            }
        }
    }
}
