package com.example.domaassist.sensores

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper

/**
 * Lê uma única medida do sensor de frequência cardíaca do relógio
 * (usa a permissão BODY_SENSORS pedida no roteiro).
 */
class LeitorDeBatimentos(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)
    private val handler = Handler(Looper.getMainLooper())
    private var resposta: ((Int?) -> Unit)? = null

    fun disponivel() = sensor != null

    /** Chama [aoLer] com o valor em bpm, ou null se não houver leitura em 15 segundos. */
    fun lerUmaVez(aoLer: (Int?) -> Unit) {
        val s = sensor ?: return aoLer(null)
        resposta = aoLer
        sensorManager.registerListener(this, s, SensorManager.SENSOR_DELAY_NORMAL)
        handler.postDelayed({ finalizar(null) }, 15_000)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val bpm = event.values.firstOrNull()?.toInt() ?: return
        if (bpm > 0) finalizar(bpm)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun finalizar(valor: Int?) {
        val cb = resposta ?: return
        resposta = null
        handler.removeCallbacksAndMessages(null)
        sensorManager.unregisterListener(this)
        cb(valor)
    }

    fun cancelar() = finalizar(null)
}
