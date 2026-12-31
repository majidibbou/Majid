package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppDestination
import com.example.ui.screens.ActivitiesScreen
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.screens.SettingsScreen
import com.example.viewmodel.NotchViewModel

@Composable
fun NotchSimulatorApp(viewModel: NotchViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (uiState.destination != AppDestination.PREVIEW && !uiState.isFullscreenPreview) {
        BackHandler { viewModel.selectDestination(AppDestination.PREVIEW) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp && !uiState.isFullscreenPreview
        val showBottomBar = !useRail && !uiState.isFullscreenPreview

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = uiState.destination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(text = stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("nav_tab_${dest.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = uiState.destination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(text = stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_tab_${dest.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.destination) {
                        AppDestination.PREVIEW -> PreviewScreen(
                            uiState = uiState,
                            onToggleExpanded = viewModel::toggleExpanded,
                            onForceExpand = { viewModel.setExpanded(true) },
                            onSelectActivity = { activity -> viewModel.selectActivity(activity, autoExpand = false) },
                            onSetFullscreen = viewModel::setFullscreenPreview,
                            onToggleMusic = viewModel::toggleMusicPlayback,
                            onSkipMusic = viewModel::skipMusicTrack,
                            onSeekMusic = viewModel::seekMusic,
                            onAcceptCall = viewModel::acceptCall,
                            onEndCall = viewModel::declineOrEndCall,
                            onToggleTimer = viewModel::toggleTimer,
                            onResetTimer = viewModel::resetTimer,
                            onAddMinute = viewModel::addMinuteToTimer,
                            onCycleRinger = viewModel::cycleRingerMode,
                            onToggleFlashlight = viewModel::toggleFlashlight,
                        )
                        AppDestination.ACTIVITIES -> ActivitiesScreen(
                            uiState = uiState,
                            onSelectAndPreview = { activity, expand ->
                                viewModel.selectActivity(activity, autoExpand = expand)
                            },
                            onToggleExpanded = viewModel::toggleExpanded,
                            onForceExpand = { viewModel.setExpanded(true) },
                            onToggleMusic = viewModel::toggleMusicPlayback,
                            onSkipMusic = viewModel::skipMusicTrack,
                            onSeekMusic = viewModel::seekMusic,
                            onAcceptCall = viewModel::acceptCall,
                            onEndCall = viewModel::declineOrEndCall,
                            onToggleTimer = viewModel::toggleTimer,
                            onResetTimer = viewModel::resetTimer,
                            onAddMinute = viewModel::addMinuteToTimer,
                            onCycleRinger = viewModel::cycleRingerMode,
                            onToggleFlashlight = viewModel::toggleFlashlight,
                        )
                        AppDestination.CUSTOMIZE -> CustomizeScreen(
                            uiState = uiState,
                            onUpdateStyle = viewModel::updateStyle,
                            onUpdateWidth = viewModel::updateWidth,
                            onUpdateHeight = viewModel::updateHeight,
                            onUpdateTopOffset = viewModel::updateTopOffset,
                            onUpdateCornerRadius = viewModel::updateCornerRadius,
                            onUpdateGlowAccent = viewModel::updateGlowAccent,
                            onUpdateGlowIntensity = viewModel::updateGlowIntensity,
                            onUpdateWallpaper = viewModel::updateWallpaper,
                            onResetDefaults = viewModel::resetDefaults,
                            onToggleExpanded = viewModel::toggleExpanded,
                            onForceExpand = { viewModel.setExpanded(true) },
                            onToggleMusic = viewModel::toggleMusicPlayback,
                            onSkipMusic = viewModel::skipMusicTrack,
                            onSeekMusic = viewModel::seekMusic,
                            onAcceptCall = viewModel::acceptCall,
                            onEndCall = viewModel::declineOrEndCall,
                            onToggleTimer = viewModel::toggleTimer,
                            onResetTimer = viewModel::resetTimer,
                            onAddMinute = viewModel::addMinuteToTimer,
                            onCycleRinger = viewModel::cycleRingerMode,
                            onToggleFlashlight = viewModel::toggleFlashlight,
                        )
                        AppDestination.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onUpdateHaptics = viewModel::updateHaptics,
                            onUpdateShowCamera = viewModel::updateShowCamera,
                            onUpdateShowStatusBar = viewModel::updateShowStatusBar,
                            onUpdateSplitMode = viewModel::updateSplitMode,
                            onUpdateDarkTheme = viewModel::updateDarkTheme,
                            onCycleRinger = viewModel::cycleRingerMode,
                            onToggleFlashlight = viewModel::toggleFlashlight,
                        )
                    }
                }
            }
        }
    }
}

private fun destinationIcon(destination: AppDestination, selected: Boolean): ImageVector {
    return when (destination) {
        AppDestination.PREVIEW -> if (selected) Icons.Rounded.Smartphone else Icons.Outlined.Smartphone
        AppDestination.ACTIVITIES -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
        AppDestination.CUSTOMIZE -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
        AppDestination.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
    }
}
