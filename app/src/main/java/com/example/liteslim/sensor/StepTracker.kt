package com.example.liteslim.sensor

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlin.math.sqrt

/**
 * 计步器：优先使用系统计步传感器（硬件计数，准确且几乎不耗电）；
 * 若权限未授予或机型无该传感器，则降级为加速度传感器峰值检测。
 *
 * 只在 App 前台活跃时监听，不申请后台常驻权限，避免耗电与隐私争议。
 */
class StepTracker(
    context: Context,
    private val onSteps: (Int) -> Unit
) : SensorEventListener {

    private val app = context.applicationContext
    private val manager = app.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val store = StepStore(app)

    /** 当前是否使用硬件计步传感器（用于 UI 标注数据来源）。 */
    var usingHardwareCounter: Boolean = false
        private set

    private var registered = false

    /** 由 MainActivity 在权限结果回调后调用，重新选择传感器。 */
    fun start() {
        if (registered) manager.unregisterListener(this)
        registered = false

        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(app, Manifest.permission.ACTIVITY_RECOGNITION) ==
            PackageManager.PERMISSION_GRANTED

        val counter = if (hasPermission) manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) else null

        if (counter != null) {
            usingHardwareCounter = true
            manager.registerListener(this, counter, SensorManager.SENSOR_DELAY_NORMAL)
            registered = true
        } else {
            // 降级：加速度传感器 + 简单波峰检测
            usingHardwareCounter = false
            val accel = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (accel != null) {
                manager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI)
                registered = true
            }
        }
        // 先回传一次已存步数，页面立即显示
        onSteps(store.current())
    }

    fun stop() {
        if (registered) {
            manager.unregisterListener(this)
            registered = false
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val raw = event.values[0].toInt()
                onSteps(store.onCounterRaw(raw))
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val magnitude = sqrt(x * x + y * y + z * z)
                gravity = gravity * 0.9f + magnitude * 0.1f
                val linear = magnitude - gravity
                val now = System.currentTimeMillis()
                if (linear > 2.2f && !aboveThreshold && now - lastStepAt > 220) {
                    aboveThreshold = true
                    lastStepAt = now
                    onSteps(store.addFallbackStep())
                } else if (linear < 0.8f) {
                    aboveThreshold = false
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private var gravity = 9.81f
    private var aboveThreshold = false
    private var lastStepAt = 0L
}
