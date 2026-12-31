package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AmberTimer
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.CoralCall
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldCharge
import com.example.ui.theme.TitaniumSilver

enum class AppDestination(@StringRes val labelRes: Int) {
    PREVIEW(R.string.nav_preview),
    ACTIVITIES(R.string.nav_activities),
    CUSTOMIZE(R.string.nav_customize),
    SETTINGS(R.string.nav_settings),
}

enum class NotchStyle(
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
) {
    DYNAMIC_ISLAND(R.string.style_dynamic_island, R.string.style_dynamic_island_desc),
    CLASSIC_NOTCH(R.string.style_classic_notch, R.string.style_classic_notch_desc),
    SPLIT_BUBBLE(R.string.style_split_bubble, R.string.style_split_bubble_desc),
    MINI_PILL(R.string.style_mini_pill, R.string.style_mini_pill_desc),
}

enum class IslandActivityType(
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val accentColor: Color,
) {
    IDLE(R.string.activity_idle, R.string.activity_idle_desc, TitaniumSilver),
    MUSIC(R.string.activity_music, R.string.activity_music_desc, AuroraViolet),
    CALL(R.string.activity_call, R.string.activity_call_desc, EmeraldCharge),
    TIMER(R.string.activity_timer, R.string.activity_timer_desc, AmberTimer),
    BATTERY(R.string.activity_battery, R.string.activity_battery_desc, EmeraldCharge),
    RINGER(R.string.activity_ringer, R.string.activity_ringer_desc, CoralCall),
    NAVIGATION(R.string.activity_navigation, R.string.activity_navigation_desc, ElectricBlue),
    AIRPODS(R.string.activity_airpods, R.string.activity_airpods_desc, ElectricBlue),
    FLASHLIGHT(R.string.activity_flashlight, R.string.activity_flashlight_desc, AmberTimer),
}

enum class GlowAccent(
    @StringRes val labelRes: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
) {
    OBSIDIAN(R.string.glow_obsidian, Color(0xFF2B2F3C), Color(0xFF14161E)),
    ELECTRIC_BLUE(R.string.glow_electric_blue, ElectricBlue, Color(0xFF38BDF8)),
    AURORA_VIOLET(R.string.glow_aurora_violet, AuroraViolet, ElectricBlue),
    EMERALD(R.string.glow_emerald, EmeraldCharge, Color(0xFF34D399)),
    AMBER(R.string.glow_amber, AmberTimer, Color(0xFFF59E0B)),
    CORAL(R.string.glow_coral, CoralCall, Color(0xFFFF375F)),
}

enum class PreviewWallpaper(@StringRes val labelRes: Int) {
    AURORA(R.string.custom_wallpaper_aurora),
    TITANIUM(R.string.custom_wallpaper_titanium),
    OBSIDIAN(R.string.custom_wallpaper_obsidian),
}

enum class DeviceRingerState {
    NORMAL,
    VIBRATE,
    SILENT,
}

data class NotchConfig(
    val style: NotchStyle = NotchStyle.DYNAMIC_ISLAND,
    val widthDp: Float = 132f,
    val heightDp: Float = 36f,
    val topOffsetDp: Float = 12f,
    val cornerRadiusDp: Float = 24f,
    val glowAccent: GlowAccent = GlowAccent.AURORA_VIOLET,
    val glowIntensity: Float = 0.55f,
    val wallpaper: PreviewWallpaper = PreviewWallpaper.AURORA,
    val hapticsEnabled: Boolean = true,
    val showCameraLens: Boolean = true,
    val showStatusBar: Boolean = true,
    val splitModeEnabled: Boolean = true,
    val darkTheme: Boolean = true,
)

data class DeviceTelemetry(
    val batteryLevel: Int = 82,
    val isCharging: Boolean = false,
    val ringerState: DeviceRingerState = DeviceRingerState.NORMAL,
    val flashlightOn: Boolean = false,
    val flashlightAvailable: Boolean = true,
    val timeLabel: String = "09:41",
)

data class NotchUiState(
    val destination: AppDestination = AppDestination.PREVIEW,
    val config: NotchConfig = NotchConfig(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val activeActivity: IslandActivityType = IslandActivityType.MUSIC,
    val isExpanded: Boolean = false,
    val isFullscreenPreview: Boolean = false,
    val isMusicPlaying: Boolean = true,
    val musicProgress: Float = 0.36f,
    val callAccepted: Boolean = false,
    val callElapsedSeconds: Int = 0,
    val timerTotalSeconds: Int = 180,
    val timerRemainingSeconds: Int = 180,
    val timerRunning: Boolean = false,
    val statusBannerMessage: String? = null,
)
