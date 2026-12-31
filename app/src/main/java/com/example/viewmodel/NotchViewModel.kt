package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceStatusMonitor
import com.example.data.NotchPreferencesRepository
import com.example.model.AppDestination
import com.example.model.GlowAccent
import com.example.model.IslandActivityType
import com.example.model.NotchConfig
import com.example.model.NotchStyle
import com.example.model.NotchUiState
import com.example.model.PreviewWallpaper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NotchPreferencesRepository(application.applicationContext)
    private val deviceMonitor = DeviceStatusMonitor(application.applicationContext)

    private val _uiState = MutableStateFlow(NotchUiState())
    val uiState: StateFlow<NotchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.configFlow.collect { savedConfig ->
                _uiState.update { it.copy(config = savedConfig) }
            }
        }

        viewModelScope.launch {
            deviceMonitor.observeTelemetry().collect { incoming ->
                _uiState.update { current ->
                    current.copy(
                        telemetry = incoming.copy(
                            flashlightOn = current.telemetry.flashlightOn
                        )
                    )
                }
            }
        }

        // Music progress ticker
        viewModelScope.launch {
            while (true) {
                delay(500L)
                _uiState.update { state ->
                    if (state.activeActivity == IslandActivityType.MUSIC && state.isMusicPlaying) {
                        val next = state.musicProgress + 0.006f
                        state.copy(musicProgress = if (next >= 1f) 0f else next)
                    } else {
                        state
                    }
                }
            }
        }

        // Real countdown timer ticker
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    when {
                        state.timerRunning && state.timerRemainingSeconds > 0 -> {
                            val remaining = state.timerRemainingSeconds - 1
                            state.copy(
                                timerRemainingSeconds = remaining,
                                timerRunning = remaining > 0,
                            )
                        }
                        state.activeActivity == IslandActivityType.CALL && state.callAccepted -> {
                            state.copy(callElapsedSeconds = state.callElapsedSeconds + 1)
                        }
                        else -> state
                    }
                }
            }
        }
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(destination = destination, isFullscreenPreview = false) }
    }

    fun setFullscreenPreview(enabled: Boolean) {
        _uiState.update { it.copy(isFullscreenPreview = enabled) }
    }

    fun toggleExpanded() {
        _uiState.update { it.copy(isExpanded = !it.isExpanded) }
    }

    fun setExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isExpanded = expanded) }
    }

    fun selectActivity(activity: IslandActivityType, autoExpand: Boolean = false) {
        _uiState.update { state ->
            state.copy(
                activeActivity = activity,
                isExpanded = if (activity == IslandActivityType.IDLE) false else autoExpand,
                callAccepted = if (activity == IslandActivityType.CALL) false else state.callAccepted,
                callElapsedSeconds = if (activity == IslandActivityType.CALL) 0 else state.callElapsedSeconds,
            )
        }
    }

    fun toggleMusicPlayback() {
        _uiState.update { it.copy(isMusicPlaying = !it.isMusicPlaying) }
    }

    fun skipMusicTrack(forward: Boolean) {
        _uiState.update { state ->
            state.copy(
                musicProgress = if (forward) 0.08f else 0f,
                isMusicPlaying = true,
            )
        }
    }

    fun seekMusic(progress: Float) {
        _uiState.update { it.copy(musicProgress = progress.coerceIn(0f, 1f)) }
    }

    fun acceptCall() {
        _uiState.update { it.copy(callAccepted = true, callElapsedSeconds = 0) }
    }

    fun declineOrEndCall() {
        _uiState.update {
            it.copy(
                callAccepted = false,
                callElapsedSeconds = 0,
                activeActivity = IslandActivityType.IDLE,
                isExpanded = false,
            )
        }
    }

    fun toggleTimer() {
        _uiState.update { state ->
            if (state.timerRemainingSeconds == 0) {
                state.copy(
                    timerRemainingSeconds = state.timerTotalSeconds,
                    timerRunning = true,
                )
            } else {
                state.copy(timerRunning = !state.timerRunning)
            }
        }
    }

    fun resetTimer() {
        _uiState.update { state ->
            state.copy(
                timerRunning = false,
                timerRemainingSeconds = state.timerTotalSeconds,
            )
        }
    }

    fun addMinuteToTimer() {
        _uiState.update { state ->
            val updatedTotal = (state.timerTotalSeconds + 60).coerceAtMost(3600)
            val updatedRemaining = (state.timerRemainingSeconds + 60).coerceAtMost(3600)
            state.copy(
                timerTotalSeconds = updatedTotal,
                timerRemainingSeconds = updatedRemaining,
            )
        }
    }

    fun cycleRingerMode() {
        val next = deviceMonitor.cycleRingerState(_uiState.value.telemetry.ringerState)
        _uiState.update { state ->
            state.copy(
                telemetry = state.telemetry.copy(ringerState = next),
                activeActivity = IslandActivityType.RINGER,
            )
        }
    }

    fun toggleFlashlight() {
        val current = _uiState.value.telemetry
        if (!current.flashlightAvailable) {
            _uiState.update {
                it.copy(
                    statusBannerMessage = "الفلاش غير متوفر في هذا الجهاز",
                    activeActivity = IslandActivityType.FLASHLIGHT,
                )
            }
            return
        }
        val desired = !current.flashlightOn
        val ok = deviceMonitor.setFlashlight(desired)
        _uiState.update { state ->
            state.copy(
                telemetry = state.telemetry.copy(
                    flashlightOn = if (ok) desired else state.telemetry.flashlightOn
                ),
                statusBannerMessage = if (ok) null else "تعذر تشغيل الفلاش حالياً",
            )
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun updateStyle(style: NotchStyle) = persistConfig { it.copy(style = style) }
    fun updateWidth(widthDp: Float) = persistConfig { it.copy(widthDp = widthDp.coerceIn(96f, 210f)) }
    fun updateHeight(heightDp: Float) = persistConfig { it.copy(heightDp = heightDp.coerceIn(26f, 48f)) }
    fun updateTopOffset(offsetDp: Float) = persistConfig { it.copy(topOffsetDp = offsetDp.coerceIn(0f, 34f)) }
    fun updateCornerRadius(radiusDp: Float) = persistConfig { it.copy(cornerRadiusDp = radiusDp.coerceIn(10f, 32f)) }
    fun updateGlowAccent(accent: GlowAccent) = persistConfig { it.copy(glowAccent = accent) }
    fun updateGlowIntensity(intensity: Float) = persistConfig { it.copy(glowIntensity = intensity.coerceIn(0f, 1f)) }
    fun updateWallpaper(wallpaper: PreviewWallpaper) = persistConfig { it.copy(wallpaper = wallpaper) }
    fun updateHaptics(enabled: Boolean) = persistConfig { it.copy(hapticsEnabled = enabled) }
    fun updateShowCamera(show: Boolean) = persistConfig { it.copy(showCameraLens = show) }
    fun updateShowStatusBar(show: Boolean) = persistConfig { it.copy(showStatusBar = show) }
    fun updateSplitMode(enabled: Boolean) = persistConfig { it.copy(splitModeEnabled = enabled) }
    fun updateDarkTheme(enabled: Boolean) = persistConfig { it.copy(darkTheme = enabled) }

    fun resetDefaults() {
        viewModelScope.launch {
            repository.resetConfig()
        }
    }

    private fun persistConfig(transform: (NotchConfig) -> NotchConfig) {
        val updated = transform(_uiState.value.config)
        _uiState.update { it.copy(config = updated) }
        viewModelScope.launch {
            repository.saveConfig(updated)
        }
    }

    override fun onCleared() {
        if (_uiState.value.telemetry.flashlightOn) {
            deviceMonitor.setFlashlight(false)
        }
        super.onCleared()
    }
}
