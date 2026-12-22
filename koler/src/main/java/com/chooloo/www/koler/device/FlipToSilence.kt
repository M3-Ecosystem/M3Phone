package com.chooloo.www.koler.device

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.telecom.TelecomManager
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import com.chooloo.www.koler.domain.enum.CallState
import com.chooloo.www.koler.domain.repository.CallRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Silences the ringer when the phone is turned over while a call rings. */
class FlipToSilence @Inject constructor(
    @ApplicationContext private val context: Context,
    private val callRepository: CallRepository,
    private val preferenceRepository: PreferenceRepository,
) : SensorEventListener {
    private val sensorManager = context.getSystemService(SensorManager::class.java)
    private val detector = FlipDetector()
    private var scope: CoroutineScope? = null

    fun attach() {
        scope = MainScope().apply {
            launch {
                combine(
                    callRepository.calls.map { calls ->
                        calls.any { it.state == CallState.INCOMING }
                    },
                    preferenceRepository.settings.map { it.isFlipToSilenceEnabled },
                    Boolean::and,
                )
                    .distinctUntilChanged()
                    .collect { if (it) start() else stop() }
            }
        }
    }

    fun detach() {
        scope?.cancel()
        scope = null
        stop()
    }

    @SuppressLint("MissingPermission")
    override fun onSensorChanged(event: SensorEvent) {
        // Allowed without a permission to the default phone app.
        if (detector.onGravity(event.values[2])) {
            context.getSystemService(TelecomManager::class.java).silenceRinger()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun start() {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        detector.reset()
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
    }

    private fun stop() = sensorManager.unregisterListener(this)
}
