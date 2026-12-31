package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlowAccent
import com.example.model.NotchStyle
import com.example.model.NotchUiState
import com.example.model.PreviewWallpaper
import com.example.ui.components.DynamicIslandHeader
import com.example.ui.components.LocalArtworkImage
import kotlin.math.roundToInt

@Composable
fun CustomizeScreen(
    uiState: NotchUiState,
    onUpdateStyle: (NotchStyle) -> Unit,
    onUpdateWidth: (Float) -> Unit,
    onUpdateHeight: (Float) -> Unit,
    onUpdateTopOffset: (Float) -> Unit,
    onUpdateCornerRadius: (Float) -> Unit,
    onUpdateGlowAccent: (GlowAccent) -> Unit,
    onUpdateGlowIntensity: (Float) -> Unit,
    onUpdateWallpaper: (PreviewWallpaper) -> Unit,
    onResetDefaults: () -> Unit,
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
    val config = uiState.config

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Live mini preview bar at top reacting instantly to sliders
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A0D16), MaterialTheme.colorScheme.background)
                    )
                ),
            contentAlignment = Alignment.TopCenter,
        ) {
            DynamicIslandHeader(
                uiState = uiState.copy(isExpanded = false),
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

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.customize_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.customize_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = onResetDefaults,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("customize_reset_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = stringResource(R.string.action_reset))
                    }
                }
            }

            // Style Picker
            item {
                SectionCard(title = stringResource(R.string.custom_section_style)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NotchStyle.entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { style ->
                                    StylePresetTile(
                                        style = style,
                                        selected = config.style == style,
                                        accent = config.glowAccent.primaryColor,
                                        onClick = { onUpdateStyle(style) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dimensions Sliders
            item {
                SectionCard(title = stringResource(R.string.custom_section_dimensions)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LabeledSlider(
                            label = stringResource(R.string.custom_width),
                            valueText = "${config.widthDp.roundToInt()} dp",
                            value = config.widthDp,
                            valueRange = 96f..210f,
                            onValueChange = onUpdateWidth,
                            testTag = "slider_width",
                        )
                        LabeledSlider(
                            label = stringResource(R.string.custom_height),
                            valueText = "${config.heightDp.roundToInt()} dp",
                            value = config.heightDp,
                            valueRange = 26f..48f,
                            onValueChange = onUpdateHeight,
                            testTag = "slider_height",
                        )
                        LabeledSlider(
                            label = stringResource(R.string.custom_top_offset),
                            valueText = "${config.topOffsetDp.roundToInt()} dp",
                            value = config.topOffsetDp,
                            valueRange = 0f..34f,
                            onValueChange = onUpdateTopOffset,
                            testTag = "slider_top_offset",
                        )
                        LabeledSlider(
                            label = stringResource(R.string.custom_corner_radius),
                            valueText = "${config.cornerRadiusDp.roundToInt()} dp",
                            value = config.cornerRadiusDp,
                            valueRange = 10f..32f,
                            onValueChange = onUpdateCornerRadius,
                            testTag = "slider_corner_radius",
                        )
                        LabeledSlider(
                            label = stringResource(R.string.custom_glow_intensity),
                            valueText = "${(config.glowIntensity * 100).roundToInt()}%",
                            value = config.glowIntensity,
                            valueRange = 0f..1f,
                            onValueChange = onUpdateGlowIntensity,
                            testTag = "slider_glow_intensity",
                        )
                    }
                }
            }

            // Glow Accent Swatches
            item {
                SectionCard(title = stringResource(R.string.custom_section_glow)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(GlowAccent.entries) { accent ->
                            val selected = config.glowAccent == accent
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onUpdateGlowAccent(accent) }
                                    .padding(4.dp)
                                    .testTag("glow_swatch_${accent.name.lowercase()}"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(accent.primaryColor, accent.secondaryColor)
                                            )
                                        )
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.18f),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(accent.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // Preview Wallpaper Picker
            item {
                SectionCard(title = stringResource(R.string.custom_section_wallpaper)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PreviewWallpaper.entries.forEach { wallpaper ->
                            val selected = config.wallpaper == wallpaper
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onUpdateWallpaper(wallpaper) }
                                    .testTag("wallpaper_option_${wallpaper.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.65f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(16.dp),
                                        ),
                                ) {
                                    when (wallpaper) {
                                        PreviewWallpaper.AURORA -> LocalArtworkImage(
                                            resId = R.drawable.img_wallpaper_aurora,
                                            contentDescription = stringResource(wallpaper.labelRes),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        PreviewWallpaper.TITANIUM -> LocalArtworkImage(
                                            resId = R.drawable.img_wallpaper_titanium,
                                            contentDescription = stringResource(wallpaper.labelRes),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        PreviewWallpaper.OBSIDIAN -> Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Color(0xFF171E30), Color.Black)
                                                    )
                                                )
                                        )
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = stringResource(wallpaper.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(22.dp),
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            content()
        }
    }
}

@Composable
private fun StylePresetTile(
    style: NotchStyle,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .testTag("style_tile_${style.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Miniature hardware preview graphic
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0A0D14)),
                contentAlignment = if (style == NotchStyle.CLASSIC_NOTCH) Alignment.TopCenter else Alignment.Center,
            ) {
                when (style) {
                    NotchStyle.DYNAMIC_ISLAND -> Box(
                        modifier = Modifier
                            .width(58.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black)
                            .border(1.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(50))
                    )
                    NotchStyle.CLASSIC_NOTCH -> Box(
                        modifier = Modifier
                            .width(70.dp)
                            .height(15.dp)
                            .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                            .background(Color.Black)
                            .border(
                                1.dp,
                                accent.copy(alpha = 0.6f),
                                RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp),
                            )
                    )
                    NotchStyle.SPLIT_BUBBLE -> Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(46.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black)
                                .border(1.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(50))
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.dp, accent.copy(alpha = 0.8f), CircleShape)
                        )
                    }
                    NotchStyle.MINI_PILL -> Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(11.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black)
                            .border(1.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(50))
                    )
                }
            }
            Text(
                text = stringResource(style.titleRes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
