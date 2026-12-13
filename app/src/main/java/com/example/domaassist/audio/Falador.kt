package com.example.domaassist.audio

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

/**
 * Reprodução de áudio (item 5 do roteiro): lê textos em voz alta com o
 * Text-to-Speech do Android. O processo é o mesmo usado em celulares.
 */
class Falador(context: Context, private val aoFicarPronto: (Boolean) -> Unit = {}) :
    TextToSpeech.OnInitListener {

    private val tts = TextToSpeech(context.applicationContext, this)
    private var pronto = false
    private var contador = 0
    var ultimaFala: String? = null
        private set

    override fun onInit(status: Int) {
        pronto = status == TextToSpeech.SUCCESS
        if (pronto) {
            val ptBr = Locale("pt", "BR")
            val r = tts.setLanguage(ptBr)
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Português não disponível no motor de voz; usando idioma padrão")
                tts.language = Locale.getDefault()
            }
            tts.setSpeechRate(0.95f)
        } else {
            Log.e(TAG, "Falha ao iniciar o Text-to-Speech (status=$status)")
        }
        aoFicarPronto(pronto)
    }

    fun estaPronto() = pronto

    /**
     * @param urgente se true, interrompe o que estiver falando (usado em alertas de segurança).
     */
    fun falar(texto: String, urgente: Boolean = false): Boolean {
        ultimaFala = texto
        if (!pronto) return false
        val modo = if (urgente) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(if (urgente) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_ASSISTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        val params = Bundle()
        return tts.speak(texto, modo, params, "fala_${contador++}") == TextToSpeech.SUCCESS
    }

    fun repetir(): Boolean = ultimaFala?.let { falar(it) } ?: false

    fun parar() {
        if (pronto) tts.stop()
    }

    fun encerrar() {
        tts.stop()
        tts.shutdown()
    }

    companion object {
        private const val TAG = "Falador"
    }
}
