package com.flowerlauncher.ui.springboard

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.data.AppInfo
import com.flowerlauncher.data.AppLibraryCategory
import com.flowerlauncher.theme.IosIconSquircle
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosGlassSurface
import com.flowerlauncher.ui.components.AppIconTile

@Composable
fun AppLibraryPage(
    groups: Map<AppLibraryCategory, List<AppInfo>>,
    onAppClick: (AppInfo) -> Unit,
    onAddToHomeScreen: (AppInfo) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current
    val context = LocalContext.current
    var expandedCategory by remember { mutableStateOf<AppLibraryCategory?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        if (expandedCategory != null) {
            val category = expandedCategory!!
            val apps = groups[category].orEmpty()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedCategory = null }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = category.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Long-press any app to add to Home Screen",
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 11.5.sp
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(apps, key = { it.uniqueKey }) { app ->
                    AppIconTile(
                        app = app,
                        showLabel = true,
                        isJiggleMode = false,
                        onClick = { onAppClick(app) },
                        onLongClick = {
                            onAddToHomeScreen(app)
                            Toast.makeText(context, "Added ${app.label} to Home Screen", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .iosGlassSurface(
                        shape = RoundedCornerShape(16.dp),
                        tokens = tokens,
                        elevated = true
                    )
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "App Library Search",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "App Library",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val entries = groups.entries.toList()
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(entries, key = { it.key.name }) { (category, apps) ->
                    AppLibraryCategoryCard(
                        category = category,
                        apps = apps,
                        onAppClick = onAppClick,
                        onExpandCategory = { expandedCategory = category }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppLibraryCategoryCard(
    category: AppLibraryCategory,
    apps: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit,
    onExpandCategory: () -> Unit
) {
    val tokens = LocalIosTokens.current
    val topThree = apps.take(3)
    val overflow = apps.drop(3).take(4)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .iosGlassSurface(
                    shape = RoundedCornerShape(26.dp),
                    tokens = tokens,
                    elevated = true
                )
                .clickable(onClick = onExpandCategory)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LibrarySlotIcon(
                        app = topThree.getOrNull(0),
                        onAppClick = onAppClick,
                        modifier = Modifier.weight(1f)
                    )
                    LibrarySlotIcon(
                        app = topThree.getOrNull(1),
                        onAppClick = onAppClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LibrarySlotIcon(
                        app = topThree.getOrNull(2),
                        onAppClick = onAppClick,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(IosIconSquircle)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable(onClick = onExpandCategory)
                            .padding(5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (r in 0 until 2) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    for (c in 0 until 2) {
                                        val mini = overflow.getOrNull(r * 2 + c)
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(
                                                    if (mini != null) Color.White.copy(alpha = 0.14f)
                                                    else Color.Transparent
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (mini?.icon != null) {
                                                Image(
                                                    bitmap = mini.icon,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = category.title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LibrarySlotIcon(
    app: AppInfo?,
    onAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(IosIconSquircle)
            .background(
                if (app != null) Color.White.copy(alpha = 0.12f)
                else Color.Transparent
            )
            .then(
                if (app != null) Modifier.clickable { onAppClick(app) }
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (app?.icon != null) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (app != null) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = app.label,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}
