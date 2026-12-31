package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GlowAccent
import com.example.model.NotchConfig
import com.example.model.NotchStyle
import com.example.model.PreviewWallpaper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "notch_simulator_preferences"
)

class NotchPreferencesRepository(private val context: Context) {

    private object Keys {
        val STYLE = stringPreferencesKey("notch_style")
        val WIDTH_DP = floatPreferencesKey("notch_width_dp")
        val HEIGHT_DP = floatPreferencesKey("notch_height_dp")
        val TOP_OFFSET_DP = floatPreferencesKey("notch_top_offset_dp")
        val CORNER_RADIUS_DP = floatPreferencesKey("notch_corner_radius_dp")
        val GLOW_ACCENT = stringPreferencesKey("notch_glow_accent")
        val GLOW_INTENSITY = floatPreferencesKey("notch_glow_intensity")
        val WALLPAPER = stringPreferencesKey("preview_wallpaper")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val SHOW_CAMERA = booleanPreferencesKey("show_camera_lens")
        val SHOW_STATUS_BAR = booleanPreferencesKey("show_status_bar")
        val SPLIT_MODE = booleanPreferencesKey("split_mode_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
    }

    val configFlow: Flow<NotchConfig> = context.notchDataStore.data.map { prefs ->
        NotchConfig(
            style = prefs[Keys.STYLE]?.let { name ->
                runCatching { NotchStyle.valueOf(name) }.getOrNull()
            } ?: NotchStyle.DYNAMIC_ISLAND,
            widthDp = prefs[Keys.WIDTH_DP] ?: 132f,
            heightDp = prefs[Keys.HEIGHT_DP] ?: 36f,
            topOffsetDp = prefs[Keys.TOP_OFFSET_DP] ?: 12f,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS_DP] ?: 24f,
            glowAccent = prefs[Keys.GLOW_ACCENT]?.let { name ->
                runCatching { GlowAccent.valueOf(name) }.getOrNull()
            } ?: GlowAccent.AURORA_VIOLET,
            glowIntensity = prefs[Keys.GLOW_INTENSITY] ?: 0.55f,
            wallpaper = prefs[Keys.WALLPAPER]?.let { name ->
                runCatching { PreviewWallpaper.valueOf(name) }.getOrNull()
            } ?: PreviewWallpaper.AURORA,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            showCameraLens = prefs[Keys.SHOW_CAMERA] ?: true,
            showStatusBar = prefs[Keys.SHOW_STATUS_BAR] ?: true,
            splitModeEnabled = prefs[Keys.SPLIT_MODE] ?: true,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
        )
    }

    suspend fun saveConfig(config: NotchConfig) {
        context.notchDataStore.edit { prefs ->
            prefs[Keys.STYLE] = config.style.name
            prefs[Keys.WIDTH_DP] = config.widthDp
            prefs[Keys.HEIGHT_DP] = config.heightDp
            prefs[Keys.TOP_OFFSET_DP] = config.topOffsetDp
            prefs[Keys.CORNER_RADIUS_DP] = config.cornerRadiusDp
            prefs[Keys.GLOW_ACCENT] = config.glowAccent.name
            prefs[Keys.GLOW_INTENSITY] = config.glowIntensity
            prefs[Keys.WALLPAPER] = config.wallpaper.name
            prefs[Keys.HAPTICS] = config.hapticsEnabled
            prefs[Keys.SHOW_CAMERA] = config.showCameraLens
            prefs[Keys.SHOW_STATUS_BAR] = config.showStatusBar
            prefs[Keys.SPLIT_MODE] = config.splitModeEnabled
            prefs[Keys.DARK_THEME] = config.darkTheme
        }
    }

    suspend fun resetConfig() {
        saveConfig(NotchConfig())
    }
}
