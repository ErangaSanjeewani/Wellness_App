package com.wellness.tracker.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

/**
 * Sensor manager that detects device shake gestures for quick mood logging.
 * This advanced feature demonstrates sensor integration capabilities.
 */
class ShakeDetector(
    private val context: Context,
    private val onShakeDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager: SensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    
    // Shake detection parameters
    private var lastUpdate: Long = 0
    private var lastX: Float = 0f
    private var lastY: Float = 0f
    private var lastZ: Float = 0f
    
    companion object {
        private const val SHAKE_THRESHOLD = 15.0f // Adjust sensitivity
        private const val UPDATE_INTERVAL = 100L // Update every 100ms
    }

    /**
     * Starts listening for accelerometer events
     */
    fun startListening() {
        accelerometer?.let { sensor ->
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    /**
     * Stops listening for accelerometer events
     */
    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    /**
     * Handles sensor value changes and detects shake gestures
     */
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val currentTime = System.currentTimeMillis()
            
            if (currentTime - lastUpdate > UPDATE_INTERVAL) {
                val timeDiff = currentTime - lastUpdate
                lastUpdate = currentTime
                
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                
                val speed = sqrt((x - lastX) * (x - lastX) + 
                               (y - lastY) * (y - lastY) + 
                               (z - lastZ) * (z - lastZ)) / timeDiff * 10000
                
                if (speed > SHAKE_THRESHOLD) {
                    onShakeDetected()
                }
                
                lastX = x
                lastY = y
                lastZ = z
            }
        }
    }

    /**
     * Required override for SensorEventListener
     */
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used in this implementation
    }
}
