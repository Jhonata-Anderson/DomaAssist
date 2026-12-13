package com.example.domaassist.alertas

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.domaassist.MainActivity
import com.example.domaassist.R
import com.example.domaassist.dados.Mensagem

/**
 * Alertas de segurança: notificação de alta prioridade + vibração.
 * A leitura em voz alta é feita pela MainActivity através do [com.example.domaassist.audio.Falador].
 */
class NotificadorDeAlertas(private val context: Context) {

    init {
        criarCanais()
    }

    private fun criarCanais() {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CANAL_ALERTAS, "Alertas de segurança", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Emergências, tempestades e informações críticas" }
        )
        nm.createNotificationChannel(
            NotificationChannel(CANAL_MENSAGENS, "Mensagens internas", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Mensagens, lembretes e comunicados da Doma" }
        )
    }

    fun podeNotificar(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun emitir(alerta: Mensagem, id: Int) {
        vibrar()
        if (!podeNotificar()) return

        val abrirApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacao = NotificationCompat.Builder(context, CANAL_ALERTAS)
            .setSmallIcon(R.drawable.ic_alerta)
            .setContentTitle(alerta.titulo)
            .setContentText(alerta.texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alerta.texto))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notificacao)
        } catch (_: SecurityException) {
            // Permissão revogada enquanto o app estava aberto: segue só com vibração e voz
        }
    }

    private fun vibrar() {
        val vm = context.getSystemService(VibratorManager::class.java) ?: return
        val padrao = longArrayOf(0, 400, 200, 400, 200, 800)
        vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(padrao, -1))
    }

    companion object {
        const val CANAL_ALERTAS = "alertas_seguranca"
        const val CANAL_MENSAGENS = "mensagens_internas"
    }
}
