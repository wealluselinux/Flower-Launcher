package com.flowerlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.theme.FlowerTheme
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosGlassSurface
import com.flowerlauncher.ui.components.FloatingDock
import com.flowerlauncher.ui.components.FolderOverlay
import com.flowerlauncher.ui.components.PageIndicatorPill
import com.flowerlauncher.ui.components.WallpaperBackdrop
import com.flowerlauncher.ui.settings.FlowerSettingsSheet
import com.flowerlauncher.ui.setup.SetupWizardScreen
import com.flowerlauncher.ui.springboard.SpringBoardPager
import com.flowerlauncher.ui.springboard.SpotlightSearchOverlay
import com.flowerlauncher.ui.springboard.chunkSpringBoardPages

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FlowerLauncherRoot(
    viewModel: LauncherViewModel
) {
    val state by viewModel.uiState.collectAsState()

    FlowerTheme(era = state.settings.era) {
        val tokens = LocalIosTokens.current
        val pages = remember(state.springBoardItems) {
            chunkSpringBoardPages(state.springBoardItems)
        }
        val totalPages = pages.size + 1
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
        val isOnAppLibrary = pagerState.currentPage == pages.size
        val showSetup = state.isPrefsLoaded && !state.settings.hasCompletedSetup
        val hasModalOverlay = state.openFolderId != null || state.isSpotlightOpen || state.isSettingsOpen

        BackHandler(enabled = !showSetup && (hasModalOverlay || state.isJiggleMode)) {
            when {
                state.isSettingsOpen -> viewModel.closeSettings()
                state.isSpotlightOpen -> viewModel.closeSpotlight()
                state.openFolderId != null -> viewModel.closeFolder()
                state.isJiggleMode -> viewModel.toggleJiggleMode(false)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackdrop(
                useSystemWallpaper = !showSetup && state.settings.useSystemWallpaper,
                dimmed = hasModalOverlay && !showSetup
            )

            when {
                !state.isPrefsLoaded || state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                showSetup -> {
                    SetupWizardScreen(
                        settings = state.settings,
                        onSelectLanguage = viewModel::setLanguage,
                        onSelectRegion = viewModel::setRegion,
                        onSelectEra = viewModel::setIosEra,
                        onFinishSetup = viewModel::completeSetup
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .iosGlassSurface(
                                        shape = RoundedCornerShape(50),
                                        tokens = tokens,
                                        elevated = false
                                    )
                                    .clickable { viewModel.openSettings() }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = state.settings.era.displayName,
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (state.isJiggleMode) {
                                Box(
                                    modifier = Modifier
                                        .iosGlassSurface(
                                            shape = RoundedCornerShape(50),
                                            tokens = tokens,
                                            elevated = true
                                        )
                                        .clickable { viewModel.toggleJiggleMode(false) }
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Done",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        SpringBoardPager(
                            pagerState = pagerState,
                            pages = pages,
                            appLibraryGroups = state.appLibraryGroups,
                            showLabels = state.settings.showAppLabels,
                            isJiggleMode = state.isJiggleMode,
                            onAppClick = viewModel::onAppClick,
                            onEnterJiggleMode = { viewModel.toggleJiggleMode(true) },
                            onUninstallApp = viewModel::onUninstallApp,
                            onMoveApp = viewModel::moveAppSlot,
                            onOpenFolder = viewModel::openFolder,
                            onOpenSpotlight = viewModel::openSpotlight,
                            modifier = Modifier.weight(1f)
                        )

                        AnimatedVisibility(
                            visible = !isOnAppLibrary,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                PageIndicatorPill(
                                    pageCount = totalPages,
                                    currentPage = pagerState.currentPage,
                                    onSearchClick = viewModel::openSpotlight
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                FloatingDock(
                                    dockApps = state.dockApps,
                                    isJiggleMode = state.isJiggleMode,
                                    onAppClick = viewModel::onAppClick,
                                    onLongClick = { viewModel.toggleJiggleMode(true) },
                                    onUnpinFromDock = viewModel::toggleDockPin
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = state.activeFolder != null,
                        enter = fadeIn() + scaleIn(initialScale = 0.92f),
                        exit = fadeOut() + scaleOut(targetScale = 0.92f)
                    ) {
                        state.activeFolder?.let { folderSlot ->
                            FolderOverlay(
                                folderSlot = folderSlot,
                                onDismiss = viewModel::closeFolder,
                                onRename = { newName -> viewModel.renameFolder(folderSlot.folder.id, newName) },
                                onAppClick = viewModel::onAppClick
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = state.isSpotlightOpen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        SpotlightSearchOverlay(
                            query = state.spotlightQuery,
                            results = state.spotlightResults,
                            onQueryChange = viewModel::updateSpotlightQuery,
                            onAppClick = viewModel::onAppClick,
                            onDismiss = viewModel::closeSpotlight
                        )
                    }

                    AnimatedVisibility(
                        visible = state.isSettingsOpen,
                        enter = fadeIn() + scaleIn(initialScale = 0.96f),
                        exit = fadeOut() + scaleOut(targetScale = 0.96f)
                    ) {
                        FlowerSettingsSheet(
                            settings = state.settings,
                            onSelectEra = viewModel::setIosEra,
                            onToggleSystemWallpaper = viewModel::setUseSystemWallpaper,
                            onToggleShowLabels = viewModel::setShowAppLabels,
                            onRunSetupAgain = viewModel::resetSetup,
                            onDismiss = viewModel::closeSettings
                        )
                    }
                }
            }
        }
    }
}
