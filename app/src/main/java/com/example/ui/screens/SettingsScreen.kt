package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeviceRingerState
import com.example.model.NotchUiState
import com.example.ui.theme.AmberTimer
import com.example.ui.theme.CoralCall
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCharge

@Composable
fun SettingsScreen(
    uiState: NotchUiState,
    onUpdateHaptics: (Boolean) -> Unit,
    onUpdateShowCamera: (Boolean) -> Unit,
    onUpdateShowStatusBar: (Boolean) -> Unit,
    onUpdateSplitMode: (Boolean) -> Unit,
    onUpdateDarkTheme: (Boolean) -> Unit,
    onCycleRinger: () -> Unit,
    onToggleFlashlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val config = uiState.config
    val telemetry = uiState.telemetry

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Real Device Telemetry Status Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(22.dp),
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_device_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )

                        TelemetryRow(
                            icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            iconTint = if (telemetry.batteryLevel <= 20) CoralCall else EmeraldCharge,
                            title = stringResource(R.string.settings_battery_label),
                            subtitle = stringResource(
                                if (telemetry.isCharging) R.string.settings_charging_yes
                                else R.string.settings_charging_no
                            ),
                            trailing = {
                                Text(
                                    text = "${telemetry.batteryLevel}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (telemetry.batteryLevel <= 20) CoralCall else EmeraldCharge,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        val (ringerIcon, ringerColor, ringerText) = when (telemetry.ringerState) {
                            DeviceRingerState.NORMAL -> Triple(Icons.AutoMirrored.Rounded.VolumeUp, ElectricBlue, R.string.action_normal)
                            DeviceRingerState.VIBRATE -> Triple(Icons.Rounded.Vibration, AmberTimer, R.string.action_vibrate)
                            DeviceRingerState.SILENT -> Triple(Icons.AutoMirrored.Rounded.VolumeOff, CoralCall, R.string.action_silent)
                        }
                        TelemetryRow(
                            icon = ringerIcon,
                            iconTint = ringerColor,
                            title = stringResource(R.string.settings_ringer_label),
                            subtitle = stringResource(ringerText),
                            trailing = {
                                TextButton(
                                    onClick = onCycleRinger,
                                    modifier = Modifier.testTag("settings_ringer_button"),
                                ) {
                                    Text(text = "تبديل", fontWeight = FontWeight.Bold)
                                }
                            },
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        TelemetryRow(
                            icon = if (telemetry.flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            iconTint = if (telemetry.flashlightOn) AmberTimer else MaterialTheme.colorScheme.onSurfaceVariant,
                            title = stringResource(R.string.settings_flash_label),
                            subtitle = when {
                                !telemetry.flashlightAvailable -> stringResource(R.string.settings_flash_unavailable)
                                telemetry.flashlightOn -> stringResource(R.string.settings_flash_on)
                                else -> stringResource(R.string.settings_flash_off)
                            },
                            trailing = {
                                TextButton(
                                    onClick = onToggleFlashlight,
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = if (telemetry.flashlightOn) AmberTimer else MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("settings_flash_button"),
                                ) {
                                    Text(
                                        text = if (telemetry.flashlightOn) "إطفاء" else "تشغيل",
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            },
                        )
                    }
                }
            }

            // Behavior Switches
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(22.dp),
                        ),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        SettingSwitchRow(
                            icon = Icons.Rounded.Vibration,
                            title = stringResource(R.string.settings_haptics),
                            desc = stringResource(R.string.settings_haptics_desc),
                            checked = config.hapticsEnabled,
                            onCheckedChange = onUpdateHaptics,
                            testTag = "switch_haptics",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SettingSwitchRow(
                            icon = Icons.Rounded.CameraAlt,
                            title = stringResource(R.string.settings_show_camera),
                            desc = stringResource(R.string.settings_show_camera_desc),
                            checked = config.showCameraLens,
                            onCheckedChange = onUpdateShowCamera,
                            testTag = "switch_camera",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SettingSwitchRow(
                            icon = Icons.Rounded.Smartphone,
                            title = stringResource(R.string.settings_show_status_bar),
                            desc = stringResource(R.string.settings_show_status_bar_desc),
                            checked = config.showStatusBar,
                            onCheckedChange = onUpdateShowStatusBar,
                            testTag = "switch_status_bar",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SettingSwitchRow(
                            icon = Icons.Rounded.DynamicFeed,
                            title = stringResource(R.string.settings_split_mode),
                            desc = stringResource(R.string.settings_split_mode_desc),
                            checked = config.splitModeEnabled,
                            onCheckedChange = onUpdateSplitMode,
                            testTag = "switch_split_mode",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SettingSwitchRow(
                            icon = Icons.Rounded.DarkMode,
                            title = stringResource(R.string.settings_dark_theme),
                            desc = stringResource(R.string.settings_dark_theme_desc),
                            checked = config.darkTheme,
                            onCheckedChange = onUpdateDarkTheme,
                            testTag = "switch_dark_theme",
                        )
                    }
                }
            }

            // About / Privacy Note
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.settings_about_section),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = stringResource(R.string.settings_about_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TelemetryRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailing()
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
