package com.flowerlauncher.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalIosTokens = staticCompositionLocalOf { tokensForEra(IosEra.IOS_26) }

@Composable
fun FlowerTheme(
    era: IosEra,
    content: @Composable () -> Unit
) {
    val tokens = tokensForEra(era)
    val colorScheme = darkColorScheme(
        primary = tokens.accentColor,
        onPrimary = Color.White,
        surface = Color(0xFF141824),
        onSurface = Color.White,
        background = Color.Transparent,
        onBackground = Color.White
    )

    CompositionLocalProvider(LocalIosTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
