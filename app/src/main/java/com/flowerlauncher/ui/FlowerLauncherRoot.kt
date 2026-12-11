package com.flowerlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flowerlauncher.data.BuiltInAppType
import com.flowerlauncher.theme.FlowerTheme
import com.flowerlauncher.theme.LocalIosTokens
import com.flowerlauncher.theme.iosGlassSurface
import com.flowerlauncher.theme.iosPressable
import com.flowerlauncher.ui.apps.IosCalculatorApp
import com.flowerlauncher.ui.apps.IosCameraApp
import com.flowerlauncher.ui.apps.IosClockApp
import com.flowerlauncher.ui.apps.IosMessagesApp
import com.flowerlauncher.ui.apps.IosNotesApp
import com.flowerlauncher.ui.apps.IosPhoneApp
import com.flowerlauncher.ui.components.FloatingDock
import com.flowerlauncher.ui.components.FolderOverlay
import com.flowerlauncher.ui.components.PageIndicatorPill
import com.flowerlauncher.ui.components.WallpaperBackdrop
import com.flowerlauncher.ui.overlays.ControlCenterOverlay
import com.flowerlauncher.ui.overlays.LockScreenOverlay
import com.flowerlauncher.ui.overlays.toggleDeviceFlashlight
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
    val context = LocalContext.current

    var isControlCenterOpen by remember { mutableStateOf(false) }
    var isLockScreenOpen by remember { mutableStateOf(false) }
    var isFlashlightOn by remember { mutableStateOf(false) }

    FlowerTheme(era = state.settings.era) {
        val tokens = LocalIosTokens.current
        val pages = remember(state.springBoardItems) {
            chunkSpringBoardPages(state.springBoardItems)
        }
        val totalPages = pages.size + 1
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
        val isOnAppLibrary = pagerState.currentPage == pages.size
        val showSetup = state.isPrefsLoaded && !state.settings.hasCompletedSetup
        val hasBuiltInAppOpen = state.openBuiltInApp != BuiltInAppType.NONE
        val hasBlurredOverlay = state.openFolderId != null ||
            state.isSpotlightOpen ||
            state.isSettingsOpen ||
            isControlCenterOpen

        BackHandler(
            enabled = !showSetup && (hasBuiltInAppOpen || hasBlurredOverlay || isLockScreenOpen || state.isJiggleMode)
        ) {
            when {
                hasBuiltInAppOpen -> viewModel.closeBuiltInApp()
                isLockScreenOpen -> isLockScreenOpen = false
                isControlCenterOpen -> isControlCenterOpen = false
                state.isSettingsOpen -> viewModel.closeSettings()
                state.isSpotlightOpen -> viewModel.closeSpotlight()
                state.openFolderId != null -> viewModel.closeFolder()
                state.isJiggleMode -> viewModel.toggleJiggleMode(false)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackdrop(
                useSystemWallpaper = !showSetup && state.settings.useSystemWallpaper,
                customWallpaperUri = state.settings.customWallpaperUri,
                blurred = hasBlurredOverlay && !showSetup && !hasBuiltInAppOpen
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
                                .padding(horizontal = 20.dp, vertical = 4.dp),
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
                                    .iosPressable { viewModel.openSettings() }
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
                                        .iosPressable { viewModel.toggleJiggleMode(false) }
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Done",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .iosGlassSurface(
                                            shape = RoundedCornerShape(50),
                                            tokens = tokens,
                                            elevated = false
                                        )
                                        .iosPressable { isControlCenterOpen = true }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Control Center",
                                        tint = Color.White.copy(alpha = 0.92f),
                                        modifier = Modifier.size(14.dp)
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
                            onRemoveFromHome = viewModel::removeFromHomeScreen,
                            onAddToHomeScreen = viewModel::addToHomeScreen,
                            onMoveApp = viewModel::moveAppSlot,
                            onOpenFolder = viewModel::openFolder,
                            onOpenSpotlight = viewModel::openSpotlight,
                            onOpenControlCenter = { isControlCenterOpen = true },
                            modifier = Modifier.weight(1f)
                        )

                        AnimatedVisibility(
                            visible = !isOnAppLibrary,
                            enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
                            exit = fadeOut(spring(stiffness = Spring.StiffnessMedium))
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

                    // Folder Overlay
                    AnimatedVisibility(
                        visible = state.activeFolder != null,
                        enter = fadeIn() + scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.82f)),
                        exit = fadeOut() + scaleOut(targetScale = 0.88f)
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

                    // Spotlight Search Overlay
                    AnimatedVisibility(
                        visible = state.isSpotlightOpen,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 12 }),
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

                    // Flower Settings Sheet
                    AnimatedVisibility(
                        visible = state.isSettingsOpen,
                        enter = fadeIn() + scaleIn(initialScale = 0.95f),
                        exit = fadeOut() + scaleOut(targetScale = 0.95f)
                    ) {
                        FlowerSettingsSheet(
                            settings = state.settings,
                            onSelectEra = viewModel::setIosEra,
                            onToggleSystemWallpaper = viewModel::setUseSystemWallpaper,
                            onPickCustomWallpaper = viewModel::setCustomWallpaperUri,
                            onToggleShowLabels = viewModel::setShowAppLabels,
                            onRunSetupAgain = viewModel::resetSetup,
                            onPreviewLockScreen = {
                                viewModel.closeSettings()
                                isLockScreenOpen = true
                            },
                            onDismiss = viewModel::closeSettings
                        )
                    }

                    // Control Center Overlay
                    AnimatedVisibility(
                        visible = isControlCenterOpen,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 4 }),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 4 })
                    ) {
                        ControlCenterOverlay(
                            isFlashlightOn = isFlashlightOn,
                            onToggleFlashlight = {
                                isFlashlightOn = toggleDeviceFlashlight(context, !isFlashlightOn)
                            },
                            onOpenLockScreen = { isLockScreenOpen = true },
                            onDismiss = { isControlCenterOpen = false }
                        )
                    }

                    // Lock Screen Overlay
                    AnimatedVisibility(
                        visible = isLockScreenOpen,
                        enter = fadeIn(),
                        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
                    ) {
                        LockScreenOverlay(
                            isFlashlightOn = isFlashlightOn,
                            onToggleFlashlight = {
                                isFlashlightOn = toggleDeviceFlashlight(context, !isFlashlightOn)
                            },
                            onUnlock = { isLockScreenOpen = false }
                        )
                    }

                    // Phase 3: Built-In Native iOS Apps
                    AnimatedVisibility(
                        visible = hasBuiltInAppOpen,
                        enter = fadeIn() + scaleIn(initialScale = 0.92f, animationSpec = spring(dampingRatio = 0.82f)),
                        exit = fadeOut() + scaleOut(targetScale = 0.92f)
                    ) {
                        when (state.openBuiltInApp) {
                            BuiltInAppType.PHONE -> IosPhoneApp(onClose = viewModel::closeBuiltInApp)
                            BuiltInAppType.MESSAGES -> IosMessagesApp(onClose = viewModel::closeBuiltInApp)
                            BuiltInAppType.CAMERA -> IosCameraApp(onClose = viewModel::closeBuiltInApp)
                            BuiltInAppType.CALCULATOR -> IosCalculatorApp(onClose = viewModel::closeBuiltInApp)
                            BuiltInAppType.CLOCK -> IosClockApp(onClose = viewModel::closeBuiltInApp)
                            BuiltInAppType.NOTES -> IosNotesApp(onClose = viewModel::closeBuiltInApp)
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}
