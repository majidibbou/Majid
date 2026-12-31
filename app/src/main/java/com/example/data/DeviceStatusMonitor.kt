package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.BatteryManager
import com.example.model.DeviceRingerState
import com.example.model.DeviceTelemetry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeviceStatusMonitor(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val rearFlashCameraId: String? by lazy {
        runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) ==
                    CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun isFlashlightAvailable(): Boolean = rearFlashCameraId != null

    fun setFlashlight(enabled: Boolean): Boolean {
        val camId = rearFlashCameraId ?: return false
        return runCatching {
            cameraManager?.setTorchMode(camId, enabled)
            true
        }.getOrDefault(false)
    }

    fun readCurrentRingerState(): DeviceRingerState {
        return when (audioManager?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> DeviceRingerState.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> DeviceRingerState.VIBRATE
            else -> DeviceRingerState.NORMAL
        }
    }

    fun cycleRingerState(current: DeviceRingerState): DeviceRingerState {
        val next = when (current) {
            DeviceRingerState.NORMAL -> DeviceRingerState.VIBRATE
            DeviceRingerState.VIBRATE -> DeviceRingerState.SILENT
            DeviceRingerState.SILENT -> DeviceRingerState.NORMAL
        }
        // Best-effort update; devices with DND restrictions may ignore silent mode changes
        runCatching {
            audioManager?.ringerMode = when (next) {
                DeviceRingerState.NORMAL -> AudioManager.RINGER_MODE_NORMAL
                DeviceRingerState.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
                DeviceRingerState.SILENT -> AudioManager.RINGER_MODE_SILENT
            }
        }
        return next
    }

    fun formatCurrentTime(): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.US)
        return formatter.format(Date())
    }

    fun observeTelemetry(): Flow<DeviceTelemetry> = callbackFlow {
        var latestBattery = 80
        var latestCharging = false
        var latestRinger = readCurrentRingerState()
        val flashAvailable = isFlashlightAvailable()

        fun emitNow() {
            trySend(
                DeviceTelemetry(
                    batteryLevel = latestBattery,
                    isCharging = latestCharging,
                    ringerState = latestRinger,
                    flashlightOn = false,
                    flashlightAvailable = flashAvailable,
                    timeLabel = formatCurrentTime(),
                )
            )
        }

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        batteryIntent?.let { intent ->
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            if (level >= 0 && scale > 0) {
                latestBattery = (level * 100) / scale
            }
            latestCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }
        emitNow()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_BATTERY_CHANGED -> {
                        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                        if (level >= 0 && scale > 0) {
                            latestBattery = (level * 100) / scale
                        }
                        latestCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                            status == BatteryManager.BATTERY_STATUS_FULL
                        emitNow()
                    }
                    AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                        latestRinger = readCurrentRingerState()
                        emitNow()
                    }
                    Intent.ACTION_TIME_TICK -> {
                        emitNow()
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(Intent.ACTION_TIME_TICK)
        }
        context.registerReceiver(receiver, filter)

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
