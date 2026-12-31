package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DeviceRingerState
import com.example.model.IslandActivityType
import com.example.model.NotchUiState
import com.example.ui.theme.AmberTimer
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.CoralCall
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCharge
import com.example.ui.theme.TitaniumMuted

@Composable
fun CompactIslandContent(
    uiState: NotchUiState,
    showCameraLens: Boolean,
) {
    val activity = uiState.activeActivity
    val telemetry = uiState.telemetry

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        when (activity) {
            IslandActivityType.IDLE -> {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF151822))
                )
                if (showCameraLens) {
                    CameraLensCutout(lensSize = 11.dp)
                }
            }
            IslandActivityType.MUSIC -> {
                LocalArtworkImage(
                    resId = R.drawable.img_album_art,
                    contentDescription = stringResource(R.string.cd_album_art),
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp)),
                )
                AudioWaveformBars(
                    isPlaying = uiState.isMusicPlaying,
                    accentColor = AuroraViolet,
                    barCount = 4,
                    barWidth = 2.5.dp,
                    maxHeight = 14.dp,
                )
            }
            IslandActivityType.CALL -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = EmeraldCharge,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (uiState.callAccepted) {
                            formatDuration(uiState.callElapsedSeconds)
                        } else {
                            stringResource(R.string.action_answer)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldCharge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                AudioWaveformBars(
                    isPlaying = true,
                    accentColor = EmeraldCharge,
                    barCount = 4,
                    barWidth = 2.dp,
                    maxHeight = 13.dp,
                )
            }
            IslandActivityType.TIMER -> {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = AmberTimer,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = formatDuration(uiState.timerRemainingSeconds),
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberTimer,
                    fontWeight = FontWeight.Bold,
                )
            }
            IslandActivityType.BATTERY -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (telemetry.isCharging) {
                            Icons.Rounded.BatteryChargingFull
                        } else {
                            Icons.Rounded.BatteryStd
                        },
                        contentDescription = null,
                        tint = if (telemetry.batteryLevel <= 20) CoralCall else EmeraldCharge,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = "${telemetry.batteryLevel}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (telemetry.batteryLevel <= 20) CoralCall else EmeraldCharge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (showCameraLens) CameraLensCutout(lensSize = 10.dp)
            }
            IslandActivityType.RINGER -> {
                val (icon, tint) = when (telemetry.ringerState) {
                    DeviceRingerState.NORMAL -> Icons.AutoMirrored.Rounded.VolumeUp to ElectricBlue
                    DeviceRingerState.VIBRATE -> Icons.Rounded.Vibration to AmberTimer
                    DeviceRingerState.SILENT -> Icons.AutoMirrored.Rounded.VolumeOff to CoralCall
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp),
                )
                Text(
                    text = when (telemetry.ringerState) {
                        DeviceRingerState.NORMAL -> stringResource(R.string.action_normal)
                        DeviceRingerState.VIBRATE -> stringResource(R.string.action_vibrate)
                        DeviceRingerState.SILENT -> stringResource(R.string.action_silent)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = FontWeight.Bold,
                )
            }
            IslandActivityType.NAVIGATION -> {
                Icon(
                    imageVector = Icons.Rounded.Navigation,
                    contentDescription = null,
                    tint = AuroraCyan,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "350 م",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            IslandActivityType.AIRPODS -> {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "94%",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldCharge,
                    fontWeight = FontWeight.Bold,
                )
            }
            IslandActivityType.FLASHLIGHT -> {
                Icon(
                    imageVector = if (telemetry.flashlightOn) {
                        Icons.Rounded.FlashlightOn
                    } else {
                        Icons.Rounded.FlashlightOff
                    },
                    contentDescription = null,
                    tint = if (telemetry.flashlightOn) AmberTimer else TitaniumMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (telemetry.flashlightOn) {
                        stringResource(R.string.settings_flash_on)
                    } else {
                        stringResource(R.string.settings_flash_off)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (telemetry.flashlightOn) AmberTimer else TitaniumMuted,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun ExpandedIslandContent(
    uiState: NotchUiState,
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
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        when (uiState.activeActivity) {
            IslandActivityType.MUSIC, IslandActivityType.IDLE -> {
                MusicExpandedBody(
                    uiState = uiState,
                    onToggleMusic = onToggleMusic,
                    onSkipMusic = onSkipMusic,
                    onSeekMusic = onSeekMusic,
                )
            }
            IslandActivityType.CALL -> {
                CallExpandedBody(
                    uiState = uiState,
                    onAcceptCall = onAcceptCall,
                    onEndCall = onEndCall,
                )
            }
            IslandActivityType.TIMER -> {
                TimerExpandedBody(
                    uiState = uiState,
                    onToggleTimer = onToggleTimer,
                    onResetTimer = onResetTimer,
                    onAddMinute = onAddMinute,
                )
            }
            IslandActivityType.BATTERY -> {
                BatteryExpandedBody(uiState = uiState)
            }
            IslandActivityType.RINGER -> {
                RingerExpandedBody(uiState = uiState, onCycleRinger = onCycleRinger)
            }
            IslandActivityType.NAVIGATION -> {
                NavigationExpandedBody()
            }
            IslandActivityType.AIRPODS -> {
                AirPodsExpandedBody()
            }
            IslandActivityType.FLASHLIGHT -> {
                FlashlightExpandedBody(
                    uiState = uiState,
                    onToggleFlashlight = onToggleFlashlight,
                )
            }
        }
    }
}

@Composable
private fun MusicExpandedBody(
    uiState: NotchUiState,
    onToggleMusic: () -> Unit,
    onSkipMusic: (Boolean) -> Unit,
    onSeekMusic: (Float) -> Unit,
) {
    val totalSeconds = 218
    val elapsedSeconds = (totalSeconds * uiState.musicProgress).toInt()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LocalArtworkImage(
                resId = R.drawable.img_album_art,
                contentDescription = stringResource(R.string.cd_album_art),
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.demo_song_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.demo_song_artist),
                    style = MaterialTheme.typography.bodySmall,
                    color = TitaniumMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AudioWaveformBars(
                isPlaying = uiState.isMusicPlaying,
                accentColor = AuroraViolet,
                barCount = 5,
                barWidth = 3.dp,
                maxHeight = 20.dp,
            )
        }

        Column {
            Slider(
                value = uiState.musicProgress,
                onValueChange = onSeekMusic,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .testTag("island_music_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = AuroraViolet,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatDuration(elapsedSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumMuted,
                )
                Text(
                    text = formatDuration(totalSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumMuted,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { onSkipMusic(false) },
                modifier = Modifier.testTag("island_music_prev"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.action_previous),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledIconButton(
                onClick = onToggleMusic,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                ),
                modifier = Modifier.testTag("island_music_play_pause"),
            ) {
                Icon(
                    imageVector = if (uiState.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(
                        if (uiState.isMusicPlaying) R.string.action_pause else R.string.action_play
                    ),
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { onSkipMusic(true) },
                modifier = Modifier.testTag("island_music_next"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.action_next),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
private fun CallExpandedBody(
    uiState: NotchUiState,
    onAcceptCall: () -> Unit,
    onEndCall: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LocalArtworkImage(
            resId = R.drawable.img_caller_avatar,
            contentDescription = stringResource(R.string.cd_caller_avatar),
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (uiState.callAccepted) {
                    "${stringResource(R.string.demo_caller_active)} • ${formatDuration(uiState.callElapsedSeconds)}"
                } else {
                    stringResource(R.string.demo_caller_label)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (uiState.callAccepted) EmeraldCharge else TitaniumMuted,
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.demo_caller_name),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FilledIconButton(
            onClick = onEndCall,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = CoralCall,
                contentColor = Color.White,
            ),
            modifier = Modifier.testTag("island_call_decline"),
        ) {
            Icon(
                imageVector = Icons.Rounded.CallEnd,
                contentDescription = stringResource(
                    if (uiState.callAccepted) R.string.action_end_call else R.string.action_decline
                ),
                modifier = Modifier.size(24.dp),
            )
        }
        if (!uiState.callAccepted) {
            FilledIconButton(
                onClick = onAcceptCall,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = EmeraldCharge,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("island_call_accept"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = stringResource(R.string.action_answer),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun TimerExpandedBody(
    uiState: NotchUiState,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onAddMinute: () -> Unit,
) {
    val progress = if (uiState.timerTotalSeconds > 0) {
        uiState.timerRemainingSeconds.toFloat() / uiState.timerTotalSeconds.toFloat()
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = 260f),
        label = "timer_progress",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilledIconButton(
                    onClick = onToggleTimer,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = AmberTimer.copy(alpha = 0.22f),
                        contentColor = AmberTimer,
                    ),
                    modifier = Modifier.testTag("island_timer_toggle"),
                ) {
                    Icon(
                        imageVector = if (uiState.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (uiState.timerRunning) R.string.action_pause else R.string.action_start_timer
                        ),
                    )
                }
                IconButton(
                    onClick = onResetTimer,
                    modifier = Modifier.testTag("island_timer_reset"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.action_reset_timer),
                        tint = TitaniumMuted,
                    )
                }
                IconButton(
                    onClick = onAddMinute,
                    modifier = Modifier.testTag("island_timer_add_min"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "+1m",
                        tint = Color.White,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.demo_timer_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumMuted,
                )
                Text(
                    text = formatDuration(uiState.timerRemainingSeconds),
                    style = MaterialTheme.typography.headlineMedium,
                    color = AmberTimer,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
        }
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = AmberTimer,
            trackColor = Color.White.copy(alpha = 0.14f),
        )
    }
}

@Composable
private fun BatteryExpandedBody(uiState: NotchUiState) {
    val telemetry = uiState.telemetry
    val tint = if (telemetry.batteryLevel <= 20) CoralCall else EmeraldCharge
    val fraction by animateFloatAsState(
        targetValue = telemetry.batteryLevel / 100f,
        animationSpec = spring(stiffness = 220f),
        label = "battery_fill",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (telemetry.isCharging) {
                            Icons.Rounded.BatteryChargingFull
                        } else {
                            Icons.Rounded.BatteryStd
                        },
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.settings_battery_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(
                            if (telemetry.isCharging) R.string.settings_charging_yes
                            else R.string.settings_charging_no
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = tint,
                    )
                }
            }
            Text(
                text = "${telemetry.batteryLevel}%",
                style = MaterialTheme.typography.headlineMedium,
                color = tint,
                fontWeight = FontWeight.Bold,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.14f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(tint, AuroraCyan)
                        )
                    )
            )
        }
    }
}

@Composable
private fun RingerExpandedBody(
    uiState: NotchUiState,
    onCycleRinger: () -> Unit,
) {
    val state = uiState.telemetry.ringerState
    val (icon, titleRes, accent) = when (state) {
        DeviceRingerState.NORMAL -> Triple(Icons.AutoMirrored.Rounded.VolumeUp, R.string.action_normal, ElectricBlue)
        DeviceRingerState.VIBRATE -> Triple(Icons.Rounded.Vibration, R.string.action_vibrate, AmberTimer)
        DeviceRingerState.SILENT -> Triple(Icons.AutoMirrored.Rounded.VolumeOff, R.string.action_silent, CoralCall)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.settings_ringer_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = TitaniumMuted,
                )
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                )
            }
        }
        Surface(
            onClick = onCycleRinger,
            shape = RoundedCornerShape(50),
            color = accent,
            modifier = Modifier.testTag("island_ringer_cycle_btn"),
        ) {
            Text(
                text = "تبديل",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun NavigationExpandedBody() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ElectricBlue.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Navigation,
                contentDescription = null,
                tint = AuroraCyan,
                modifier = Modifier.size(28.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.demo_nav_direction),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
            Text(
                text = stringResource(R.string.demo_nav_street),
                style = MaterialTheme.typography.bodySmall,
                color = TitaniumMuted,
            )
        }
    }
}

@Composable
private fun AirPodsExpandedBody() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.demo_airpods_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                Text(
                    text = stringResource(R.string.demo_airpods_status),
                    style = MaterialTheme.typography.bodySmall,
                    color = TitaniumMuted,
                )
            }
        }
        Text(
            text = "94%",
            style = MaterialTheme.typography.headlineSmall,
            color = EmeraldCharge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun FlashlightExpandedBody(
    uiState: NotchUiState,
    onToggleFlashlight: () -> Unit,
) {
    val isOn = uiState.telemetry.flashlightOn
    val available = uiState.telemetry.flashlightAvailable
    val accent = if (isOn) AmberTimer else TitaniumMuted

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.action_flashlight),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                Text(
                    text = when {
                        !available -> stringResource(R.string.settings_flash_unavailable)
                        isOn -> stringResource(R.string.settings_flash_on)
                        else -> stringResource(R.string.settings_flash_off)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                )
            }
        }
        Surface(
            onClick = onToggleFlashlight,
            shape = RoundedCornerShape(50),
            color = if (isOn) AmberTimer else Color.White.copy(alpha = 0.16f),
            modifier = Modifier.testTag("island_flashlight_toggle"),
        ) {
            Text(
                text = if (isOn) "إطفاء" else "تشغيل",
                style = MaterialTheme.typography.labelLarge,
                color = if (isOn) Color.Black else Color.White,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}
