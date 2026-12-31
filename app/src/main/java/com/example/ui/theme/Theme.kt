package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NotchDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0B2545),
    onPrimaryContainer = Color(0xFFD6E9FF),
    secondary = AuroraViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2D163B),
    onSecondaryContainer = Color(0xFFF2D9FF),
    tertiary = EmeraldCharge,
    onTertiary = Color(0xFF00210B),
    background = ObsidianBg,
    onBackground = TitaniumSilver,
    surface = ObsidianSurface,
    onSurface = TitaniumSilver,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TitaniumMuted,
    surfaceContainerLowest = IslandPureBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF272C3D),
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1E2230),
    error = CoralCall,
    onError = Color.White,
)

private val NotchLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8EBFF),
    onPrimaryContainer = Color(0xFF001E3C),
    secondary = Color(0xFF8B36C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1DCFF),
    onSecondaryContainer = Color(0xFF2C004B),
    tertiary = Color(0xFF169E40),
    onTertiary = Color.White,
    background = TitaniumLightBg,
    onBackground = SlateInk,
    surface = TitaniumLightSurface,
    onSurface = SlateInk,
    surfaceVariant = TitaniumLightSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8F9FC),
    surfaceContainer = TitaniumLightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFDFE3EE),
    surfaceContainerHighest = Color(0xFFD5DAE8),
    outline = TitaniumLightBorder,
    outlineVariant = Color(0xFFE3E7F0),
    error = Color(0xFFD93025),
    onError = Color.White,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NotchIslandTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) NotchDarkColorScheme else NotchLightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
