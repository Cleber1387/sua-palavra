package com.cleber.palavradodia.lembrete

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.cleber.palavradodia.MainActivity
import com.cleber.palavradodia.R
import com.cleber.palavradodia.domain.Lembrete
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Agenda o lembrete diario com o AlarmManager (alarme inexato com janela de 10 minutos:
 * nao precisa da permissao de alarme exato e economiza bateria).
 */
object AgendadorLembrete {

    private const val CANAL = "lembrete_diario"
    private const val ID_NOTIFICACAO = 1001
    private const val JANELA_MS = 10 * 60 * 1000L
    const val ACAO_LEMBRETE = "com.cleber.palavradodia.LEMBRETE"

    fun aplicar(context: Context, lembrete: Lembrete) {
        if (lembrete.ativo) agendar(context, lembrete) else cancelar(context)
    }

    fun agendar(context: Context, lembrete: Lembrete, agora: LocalDateTime = LocalDateTime.now()) {
        val alarme = context.getSystemService(AlarmManager::class.java) ?: return
        val quando = lembrete.proximoDisparo(agora).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarme.setWindow(AlarmManager.RTC_WAKEUP, quando, JANELA_MS, intentAlarme(context))
    }

    fun cancelar(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(intentAlarme(context))
    }

    private fun intentAlarme(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, LembreteReceiver::class.java).setAction(ACAO_LEMBRETE),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun podeNotificar(context: Context): Boolean =
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun mostrarNotificacao(context: Context, nome: String?) {
        if (!podeNotificar(context)) return
        val gerenciador = context.getSystemService(NotificationManager::class.java) ?: return
        gerenciador.createNotificationChannel(
            NotificationChannel(CANAL, "Lembrete diário", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Um aviso por dia, no horário que você escolheu, para receber a sua palavra."
            }
        )
        val abrir = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val texto = Lembrete.texto(LocalDate.now().dayOfYear)
        val notificacao = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacao)
            .setColor(0xFFD4A84B.toInt())
            .setContentTitle(Lembrete.titulo(nome))
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(ID_NOTIFICACAO, notificacao)
        } catch (_: SecurityException) {
            // permissao retirada entre a checagem e o aviso: nada a fazer
        }
    }
}
