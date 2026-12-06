package com.cleber.palavradodia.lembrete

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.cleber.palavradodia.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Recebe o alarme do lembrete (mostra o aviso e agenda o do dia seguinte) e reagenda
 * depois de reiniciar o celular ou atualizar o app, porque o Android apaga os alarmes nesses casos.
 */
class LembreteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val pendente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(app).preferences.first()
                val lembrete = prefs.lembrete
                if (!lembrete.ativo) {
                    AgendadorLembrete.cancelar(app)
                    return@launch
                }
                if (intent.action == AgendadorLembrete.ACAO_LEMBRETE) {
                    AgendadorLembrete.mostrarNotificacao(app, prefs.userName)
                }
                AgendadorLembrete.agendar(app, lembrete)
            } finally {
                pendente.finish()
            }
        }
    }
}
