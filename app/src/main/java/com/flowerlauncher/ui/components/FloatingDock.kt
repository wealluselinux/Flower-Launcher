package com.flowerlauncher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.flowerlauncher.data.AppInfo
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosGlassSurface

@Composable
fun FloatingDock(
    dockApps: List<AppInfo>,
    isJiggleMode: Boolean,
    onAppClick: (AppInfo) -> Unit,
    onLongClick: () -> Unit,
    onUnpinFromDock: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    val dockShape = RoundedCornerShape(tokens.dockCornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = tokens.dockHorizontalPadding,
                end = tokens.dockHorizontalPadding,
                bottom = tokens.dockBottomPadding
            )
            .iosGlassSurface(
                shape = dockShape,
                tokens = tokens,
                elevated = true
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.forEach { app ->
                AppIconTile(
                    app = app,
                    showLabel = false,
                    isJiggleMode = isJiggleMode,
                    onClick = { onAppClick(app) },
                    onLongClick = onLongClick,
                    onUninstallClick = { onUnpinFromDock(app) }
                )
            }
        }
    }
}
