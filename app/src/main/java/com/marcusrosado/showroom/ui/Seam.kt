package com.marcusrosado.showroom.ui

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntRect
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker

/** The crease of a phone that is partly folded, in window pixels. */
data class Seam(val bounds: IntRect, val vertical: Boolean)

/**
 * The crease while the phone is bent, null while it is flat or has none. The system only calls
 * a deep bend half open, so the hinge's own angle decides: about 10 degrees off flat counts.
 */
@Composable
fun rememberSeam(): Seam? {
    val activity = LocalActivity.current ?: return null
    val fold by produceState<FoldingFeature?>(null, activity) {
        WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).collect { info ->
            value = info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
        }
    }
    val bent = rememberBent(fold != null)
    val f = fold ?: return null
    if (!bent && f.state != FoldingFeature.State.HALF_OPENED) return null
    return remember(f) {
        val b = f.bounds
        Seam(IntRect(b.left, b.top, b.right, b.bottom), f.orientation == FoldingFeature.Orientation.VERTICAL)
    }
}

@Composable
private fun rememberBent(hasFold: Boolean): Boolean {
    val context = LocalContext.current
    var bent by remember { mutableStateOf(false) }
    DisposableEffect(hasFold, context) {
        val manager = context.getSystemService(SensorManager::class.java)
        val hinge = if (hasFold) manager?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE) else null
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val angle = event.values[0]
                // Two limits, so a hand that trembles at the edge does not flip the layout.
                bent = angle > 20f && angle < if (bent) 173f else 169f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (hinge != null) manager.registerListener(listener, hinge, SensorManager.SENSOR_DELAY_UI)
        onDispose { if (hinge != null) manager.unregisterListener(listener) else bent = false }
    }
    return bent && hasFold
}
