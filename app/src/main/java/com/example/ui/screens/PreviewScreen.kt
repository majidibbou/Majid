package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.IslandActivityType
import com.example.model.NotchUiState
import com.example.model.PreviewWallpaper
import com.example.ui.components.DynamicIslandHeader
import com.example.ui.components.LocalArtworkImage
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCharge
import com.example.ui.theme.IslandPureBlack

@Composable
fun PreviewScreen(
    uiState: NotchUiState,
    onToggleExpanded: () -> Unit,
    onForceExpand: () -> Unit,
    onSelectActivity: (IslandActivityType) -> Unit,
    onSetFullscreen: (Boolean) -> Unit,
    onToggleMusic: () -> Unit,
    onSkipMusic: (Boolean) -> Unit,
    onSeekMusic: (Float) -> Unit,
    onAcceptCall: () -> Unit,
    onEndCall: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAddMinute: () -> Unit,
    onCycleRinger: () -> Unit,
    onToggleFlashlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFullscreen = uiState.isFullscreenPreview
    if (isFullscreen) {
        BackHandler { onSetFullscreen(false) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(IslandPureBlack),
    ) {
        // Wallpaper Background
        WallpaperStageBackground(wallpaper = uiState.config.wallpaper)

        // Atmospheric readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.65f),
                        )
                    )
                )
        )

        // Top Live Dynamic Island overlay stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 4.dp)
                .align(Alignment.TopCenter),
        ) {
            DynamicIslandHeader(
                uiState = uiState,
                onToggleExpanded = onToggleExpanded,
                onForceExpand = onForceExpand,
                onToggleMusic = onToggleMusic,
                onSkipMusic = onSkipMusic,
                onSeekMusic = onSeekMusic,
                onAcceptCall = onAcceptCall,
                onEndCall = onEndCall,
                onToggleTimer = onToggleTimer,
                onResetTimer = onResetTimer,
                onAddMinute = onAddMinute,
                onCycleRinger = onCycleRinger,
                onToggleFlashlight = onToggleFlashlight,
            )
        }

        // Centered iPhone-style Lock Screen clock & subtitle
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.12f),
                modifier = Modifier.border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(50),
                ),
            ) {
                Text(
                    text = stringResource(R.string.demo_lock_day),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.telemetry.timeLabel,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 84.sp,
                    lineHeight = 88.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White.copy(alpha = 0.95f),
                letterSpacing = (-2).sp,
            )
            Text(
                text = stringResource(R.string.preview_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
            )
        }

        // Bottom Controls (hidden smoothly in fullscreen mode except exit button)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .then(if (isFullscreen) Modifier.navigationBarsPadding() else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AnimatedVisibility(
                visible = !isFullscreen,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Quick live activity switcher strip
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0E1017).copy(alpha = 0.78f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(24.dp),
                            ),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.activities_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldCharge)
                                    )
                                    Text(
                                        text = "${uiState.telemetry.batteryLevel}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldCharge,
                                    )
                                }
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(IslandActivityType.entries) { activity ->
                                    val selected = uiState.activeActivity == activity
                                    QuickActivityChip(
                                        activity = activity,
                                        selected = selected,
                                        onClick = { onSelectActivity(activity) },
                                    )
                                }
                            }
                        }
                    }

                    // Primary interactive actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onToggleExpanded,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("preview_expand_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.isExpanded) {
                                    Icons.Rounded.UnfoldLess
                                } else {
                                    Icons.Rounded.UnfoldMore
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (uiState.isExpanded) R.string.action_collapse
                                    else R.string.action_expand
                                ),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        OutlinedButton(
                            onClick = { onSetFullscreen(true) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Black.copy(alpha = 0.45f),
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("preview_fullscreen_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInFull,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_fullscreen_enter),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isFullscreen,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    onClick = { onSetFullscreen(false) },
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                        .testTag("preview_exit_fullscreen_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloseFullscreen,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.action_fullscreen_exit),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WallpaperStageBackground(wallpaper: PreviewWallpaper) {
    when (wallpaper) {
        PreviewWallpaper.AURORA -> {
            LocalArtworkImage(
                resId = R.drawable.img_wallpaper_aurora,
                contentDescription = stringResource(R.string.cd_wallpaper_preview),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        PreviewWallpaper.TITANIUM -> {
            LocalArtworkImage(
                resId = R.drawable.img_wallpaper_titanium,
                contentDescription = stringResource(R.string.cd_wallpaper_preview),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        PreviewWallpaper.OBSIDIAN -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF131929), Color(0xFF050608), Color.Black)
                        )
                    )
            )
        }
    }
}

@Composable
private fun QuickActivityChip(
    activity: IslandActivityType,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val icon = activityIcon(activity)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            activity.accentColor.copy(alpha = 0.24f)
        } else {
            Color.White.copy(alpha = 0.08f)
        },
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) activity.accentColor else Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .testTag("quick_chip_${activity.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activity.accentColor else Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(activity.titleRes),
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.82f),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

fun activityIcon(type: IslandActivityType): ImageVector = when (type) {
    IslandActivityType.IDLE -> Icons.Rounded.RadioButtonUnchecked
    IslandActivityType.MUSIC -> Icons.Rounded.MusicNote
    IslandActivityType.CALL -> Icons.Rounded.Call
    IslandActivityType.TIMER -> Icons.Rounded.Timer
    IslandActivityType.BATTERY -> Icons.Rounded.BatteryChargingFull
    IslandActivityType.RINGER -> Icons.AutoMirrored.Rounded.VolumeOff
    IslandActivityType.NAVIGATION -> Icons.Rounded.Navigation
    IslandActivityType.AIRPODS -> Icons.Rounded.Headphones
    IslandActivityType.FLASHLIGHT -> Icons.Rounded.FlashlightOn
}
