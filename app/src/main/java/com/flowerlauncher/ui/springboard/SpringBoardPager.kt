package com.flowerlauncher.ui.springboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.flowerlauncher.data.AppInfo
import com.flowerlauncher.data.AppLibraryCategory
import com.flowerlauncher.data.SpringBoardItem
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.ui.components.AppIconTile
import com.flowerlauncher.ui.components.FolderTile
import com.flowerlauncher.ui.components.IosHomeWidgetRow

private const val PAGE_ZERO_APPS = 12
private const val APPS_PER_PAGE = 20

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SpringBoardPager(
    pagerState: PagerState,
    pages: List<List<SpringBoardItem>>,
    appLibraryGroups: Map<AppLibraryCategory, List<AppInfo>>,
    showLabels: Boolean,
    isJiggleMode: Boolean,
    onAppClick: (AppInfo) -> Unit,
    onEnterJiggleMode: () -> Unit,
    onRemoveFromHome: (AppInfo) -> Unit,
    onAddToHomeScreen: (AppInfo) -> Unit,
    onMoveApp: (AppInfo, Int) -> Unit,
    onOpenFolder: (String) -> Unit,
    onOpenSpotlight: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalIosTokens.current

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize()
    ) { pageIndex ->
        if (pageIndex < pages.size) {
            val pageItems = pages[pageIndex]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        var totalDrag = 0f
                        var startX = 0f
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                totalDrag = 0f
                                startX = offset.x
                            },
                            onVerticalDrag = { _, dragAmount ->
                                totalDrag += dragAmount
                                if (totalDrag > 90f) {
                                    totalDrag = 0f
                                    if (startX > size.width * 0.62f) {
                                        onOpenControlCenter()
                                    } else {
                                        onOpenSpotlight()
                                    }
                                }
                            }
                        )
                    }
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (pageIndex == 0) {
                        IosHomeWidgetRow(
                            onWidgetClick = onOpenSpotlight,
                            modifier = Modifier.padding(
                                start = tokens.gridHorizontalPadding,
                                end = tokens.gridHorizontalPadding,
                                top = 8.dp
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(
                            horizontal = tokens.gridHorizontalPadding,
                            vertical = 8.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(tokens.gridVerticalSpacing),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        userScrollEnabled = false,
                        modifier = Modifier.weight(1f)
                    ) {
                        items(pageItems, key = { it.itemId }) { item ->
                            when (item) {
                                is SpringBoardItem.AppSlot -> {
                                    AppIconTile(
                                        app = item.app,
                                        showLabel = showLabels,
                                        isJiggleMode = isJiggleMode,
                                        onClick = { onAppClick(item.app) },
                                        onLongClick = onEnterJiggleMode,
                                        onRemoveClick = { onRemoveFromHome(item.app) },
                                        onMoveLeft = { onMoveApp(item.app, -1) },
                                        onMoveRight = { onMoveApp(item.app, 1) }
                                    )
                                }
                                is SpringBoardItem.FolderSlot -> {
                                    FolderTile(
                                        folderSlot = item,
                                        showLabel = showLabels,
                                        onClick = { onOpenFolder(item.folder.id) },
                                        onLongClick = onEnterJiggleMode
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            AppLibraryPage(
                groups = appLibraryGroups,
                onAppClick = onAppClick,
                onAddToHomeScreen = onAddToHomeScreen,
                onSearchClick = onOpenSpotlight
            )
        }
    }
}

fun chunkSpringBoardPages(items: List<SpringBoardItem>): List<List<SpringBoardItem>> {
    if (items.isEmpty()) return listOf(emptyList())
    val firstPage = items.take(PAGE_ZERO_APPS)
    val rest = items.drop(PAGE_ZERO_APPS).chunked(APPS_PER_PAGE)
    return listOf(firstPage) + rest
}
