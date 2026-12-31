package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.IslandActivityType
import com.example.model.NotchStyle
import com.example.model.NotchUiState
import com.example.ui.theme.AmberTimer
import com.example.ui.theme.EmeraldCharge
import com.example.ui.theme.IslandPureBlack

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DynamicIslandHeader(
    uiState: NotchUiState,
    onToggleExpanded: () -> Unit,
    onForceExpand: () -> Unit,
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
    val haptics = LocalHapticFeedback.current
    val config = uiState.config
    val isExpanded = uiState.isExpanded
    val isClassicNotch = config.style == NotchStyle.CLASSIC_NOTCH
    val showSplitBubble = !isExpanded &&
        !isClassicNotch &&
        config.splitModeEnabled &&
        (config.style == NotchStyle.SPLIT_BUBBLE || uiState.timerRunning) &&
        uiState.activeActivity != IslandActivityType.IDLE

    val compactBaseWidth = when (config.style) {
        NotchStyle.MINI_PILL -> (config.widthDp * 0.84f).coerceAtLeast(94f)
        NotchStyle.CLASSIC_NOTCH -> (config.widthDp * 1.18f).coerceAtLeast(156f)
        else -> config.widthDp
    }
    val expandedHeight = when (uiState.activeActivity) {
        IslandActivityType.MUSIC, IslandActivityType.IDLE -> 182.dp
        IslandActivityType.TIMER -> 114.dp
        IslandActivityType.BATTERY -> 108.dp
        else -> 98.dp
    }
    val targetWidth by animateDpAsState(
        targetValue = when {
            isExpanded -> 336.dp
            uiState.activeActivity != IslandActivityType.IDLE ->
                (compactBaseWidth + 46f).coerceAtMost(236f).dp
            else -> compactBaseWidth.dp
        },
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "island_width",
    )
    val targetHeight by animateDpAsState(
        targetValue = if (isExpanded) {
            expandedHeight
        } else {
            val base = if (config.style == NotchStyle.MINI_PILL) config.heightDp * 0.82f else config.heightDp
            base.coerceAtLeast(24f).dp
        },
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "island_height",
    )
    val targetTopPadding by animateDpAsState(
        targetValue = if (isClassicNotch && !isExpanded) 0.dp else config.topOffsetDp.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "island_top_offset",
    )
    val targetRadius by animateDpAsState(
        targetValue = if (isExpanded) 34.dp else config.cornerRadiusDp.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "island_radius",
    )

    val islandShape = if (isClassicNotch && !isExpanded) {
        RoundedCornerShape(
            topStart = 0.dp,
            topEnd = 0.dp,
            bottomStart = targetRadius,
            bottomEnd = targetRadius,
        )
    } else {
        RoundedCornerShape(targetRadius)
    }

    val glowAlpha = (config.glowIntensity * 0.62f).coerceIn(0f, 0.7f)
    val glowPrimary = config.glowAccent.primaryColor
    val glowSecondary = config.glowAccent.secondaryColor
    val cdText = stringResource(R.string.cd_dynamic_island)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = targetTopPadding),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Optional simulated iOS status bar flanking the notch when collapsed
        AnimatedVisibility(
            visible = config.showStatusBar && !isExpanded,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(targetHeight)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = uiState.telemetry.timeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellularAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Icon(
                        imageVector = if (uiState.telemetry.isCharging) {
                            Icons.Rounded.BatteryChargingFull
                        } else {
                            Icons.Rounded.BatteryStd
                        },
                        contentDescription = null,
                        tint = if (uiState.telemetry.isCharging) EmeraldCharge else Color.White,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }

        // Centered Island + optional Split Bubble
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .drawBehind {
                        if (glowAlpha > 0.03f) {
                            val pad = if (isExpanded) 10.dp.toPx() else 6.dp.toPx()
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        glowPrimary.copy(alpha = glowAlpha),
                                        glowSecondary.copy(alpha = glowAlpha * 0.9f),
                                    )
                                ),
                                topLeft = androidx.compose.ui.geometry.Offset(-pad * 0.45f, -pad * 0.25f),
                                size = androidx.compose.ui.geometry.Size(
                                    width = size.width + pad * 0.9f,
                                    height = size.height + pad * 0.7f,
                                ),
                                cornerRadius = CornerRadius(
                                    x = (targetRadius + 8.dp).toPx(),
                                    y = (targetRadius + 8.dp).toPx(),
                                ),
                            )
                        }
                    }
                    .width(targetWidth)
                    .height(targetHeight)
                    .clip(islandShape)
                    .background(IslandPureBlack)
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                glowPrimary.copy(alpha = (0.28f + config.glowIntensity * 0.55f).coerceAtMost(0.95f)),
                                glowSecondary.copy(alpha = (0.28f + config.glowIntensity * 0.55f).coerceAtMost(0.95f)),
                            )
                        ),
                        shape = islandShape,
                    )
                    .semantics { contentDescription = cdText }
                    .testTag("dynamic_island_capsule")
                    .combinedClickable(
                        onClick = {
                            if (config.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onToggleExpanded()
                        },
                        onLongClick = {
                            if (config.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onForceExpand()
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = isExpanded,
                    transitionSpec = {
                        (fadeIn(spring(stiffness = 420f)) + scaleIn(initialScale = 0.94f)) togetherWith
                            (fadeOut(spring(stiffness = 420f)) + scaleOut(targetScale = 0.96f))
                    },
                    label = "island_body_switch",
                ) { expanded ->
                    if (expanded) {
                        ExpandedIslandContent(
                            uiState = uiState,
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
                    } else {
                        CompactIslandContent(
                            uiState = uiState,
                            showCameraLens = config.showCameraLens,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showSplitBubble,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(targetHeight)
                            .clip(CircleShape)
                            .background(IslandPureBlack)
                            .border(
                                width = 1.dp,
                                color = (if (uiState.timerRunning) AmberTimer else glowPrimary).copy(alpha = 0.7f),
                                shape = CircleShape,
                            )
                            .testTag("dynamic_island_split_bubble"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (uiState.timerRunning) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = AmberTimer,
                                modifier = Modifier.size(16.dp),
                            )
                        } else if (config.showCameraLens) {
                            CameraLensCutout(lensSize = 11.dp, showPrivacyDot = uiState.isMusicPlaying)
                        }
                    }
                }
            }
        }
    }
}
