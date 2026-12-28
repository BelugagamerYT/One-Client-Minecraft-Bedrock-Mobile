package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.view.Choreographer
import android.view.Display
import android.view.Surface
import kotlin.math.roundToInt

/**
 * Provides real device telemetry (Choreographer FPS, BatteryManager, ActivityManager RAM,
 * and rotation-vector compass heading) for both the launcher dashboard and the live R-SHIFT overlay.
 */
class DeviceTelemetryMonitor(
    private val context: Context,
    private val onUpdate: (TelemetrySnapshot) -> Unit,
) {
    private val choreographer = Choreographer.getInstance()
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val displayManager = context.getSystemService(DisplayManager::class.java)
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    private var running = false
    private var frameCount = 0
    private var windowStartNs = 0L
    private var currentFps = 0
    private var headingDeg = 0
    private var lastEmitMs = 0L

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            if (windowStartNs == 0L) {
                windowStartNs = frameTimeNanos
            }
            frameCount++
            val elapsedNs = frameTimeNanos - windowStartNs
            if (elapsedNs >= 1_000_000_000L) {
                currentFps = ((frameCount * 1_000_000_000.0) / elapsedNs).roundToInt().coerceAtLeast(1)
                frameCount = 0
                windowStartNs = frameTimeNanos
            }
            val nowMs = System.currentTimeMillis()
            if (nowMs - lastEmitMs >= 500L) {
                lastEmitMs = nowMs
                emitSnapshot()
            }
            choreographer.postFrameCallback(this)
        }
    }

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (event.sensor.type != Sensor.TYPE_ROTATION_VECTOR) return
            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientationAngles)
            val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
            headingDeg = ((azimuthDeg + 360f) % 360f).roundToInt()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun start() {
        if (running) return
        running = true
        frameCount = 0
        windowStartNs = 0L
        lastEmitMs = 0L
        rotationSensor?.let {
            sensorManager?.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
        }
        emitSnapshot()
        choreographer.postFrameCallback(frameCallback)
    }

    fun stop() {
        if (!running) return
        running = false
        choreographer.removeFrameCallback(frameCallback)
        sensorManager?.unregisterListener(sensorListener)
    }

    private fun emitSnapshot() {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt() else 0
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)

        onUpdate(
            TelemetrySnapshot(
                fps = currentFps,
                batteryPercent = pct,
                batteryTempC = tempTenths / 10f,
                isCharging = charging,
                usedRamMb = usedMb,
                totalRamMb = totalMb,
                headingDegrees = headingDeg,
                cardinal = degreesToCardinal(headingDeg),
                hasCompassSensor = rotationSensor != null,
            )
        )
    }

    companion object {
        fun degreesToCardinal(degrees: Int): String {
            val normalized = ((degrees % 360) + 360) % 360
            return when {
                normalized < 23 || normalized >= 338 -> "N"
                normalized < 68 -> "NE"
                normalized < 113 -> "E"
                normalized < 158 -> "SE"
                normalized < 203 -> "S"
                normalized < 248 -> "SW"
                normalized < 293 -> "W"
                else -> "NW"
            }
        }
    }
}
