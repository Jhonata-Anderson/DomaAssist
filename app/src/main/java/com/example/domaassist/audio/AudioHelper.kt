package com.example.domaassist.audio

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings

/**
 * Detecta as saídas de áudio do relógio (itens 2, 3 e 4 do roteiro do Trabalho Prático).
 *
 * - TYPE_BUILTIN_SPEAKER: alto-falante integrado do relógio;
 * - TYPE_BLUETOOTH_A2DP: fone de ouvido Bluetooth pareado e conectado.
 */
class AudioHelper(private val context: Context) {

    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var callback: AudioDeviceCallback? = null

    /** Retorna true se existir uma saída de áudio do tipo informado. */
    fun audioOutputAvailable(type: Int): Boolean {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_AUDIO_OUTPUT)) {
            return false
        }
        return audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { it.type == type }
    }

    fun temAltoFalante(): Boolean =
        audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)

    fun temFoneBluetooth(): Boolean =
        audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)

    /** Há pelo menos uma forma de o usuário ouvir o app? */
    fun temSaidaDeAudio(): Boolean = temAltoFalante() || temFoneBluetooth()

    /** Lista legível de todas as saídas encontradas (usada no status e na documentação). */
    fun descreverSaidas(): List<String> =
        audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).map { nomeDoTipo(it.type) }.distinct()

    /**
     * Detecção dinâmica (item 3 do roteiro): avisa quando um fone Bluetooth
     * é conectado ou desconectado enquanto o app está aberto.
     */
    fun registrarMonitoramento(aoMudar: (foneConectado: Boolean) -> Unit) {
        if (callback != null) return
        val cb = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesAdded(addedDevices)
                if (addedDevices?.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP } == true) {
                    // Um fone de ouvido Bluetooth acabou de ser conectado
                    aoMudar(true)
                }
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesRemoved(removedDevices)
                if (removedDevices?.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP } == true &&
                    !temFoneBluetooth()
                ) {
                    // Um fone de ouvido Bluetooth não está mais conectado
                    aoMudar(false)
                }
            }
        }
        audioManager.registerAudioDeviceCallback(cb, Handler(Looper.getMainLooper()))
        callback = cb
    }

    fun cancelarMonitoramento() {
        callback?.let { audioManager.unregisterAudioDeviceCallback(it) }
        callback = null
    }

    /**
     * Facilita a conexão Bluetooth (item 4 do roteiro): em vez de mostrar um erro,
     * leva o usuário direto às configurações de Bluetooth.
     */
    fun abrirConfiguracoesBluetooth() {
        val intent = with(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra("EXTRA_CONNECTION_ONLY", true)
            putExtra("EXTRA_CLOSE_ON_CONNECT", true)
            putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1)
        }
        context.startActivity(intent)
    }

    private fun nomeDoTipo(tipo: Int): String = when (tipo) {
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Alto-falante"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Fone Bluetooth"
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth (chamada)"
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Fone com fio"
        AudioDeviceInfo.TYPE_USB_HEADSET -> "Fone USB"
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Auricular"
        AudioDeviceInfo.TYPE_TELEPHONY -> "Telefonia"
        else -> "Outro ($tipo)"
    }
}
