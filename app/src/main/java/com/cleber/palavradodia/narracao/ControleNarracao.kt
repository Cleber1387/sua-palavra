package com.cleber.palavradodia.narracao

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import com.cleber.palavradodia.domain.ParteNarracao
import com.cleber.palavradodia.domain.SegmentoFala
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Estado do botao "Ouvir". */
sealed interface EstadoNarracao {
    data object Parado : EstadoNarracao
    data object Preparando : EstadoNarracao
    data class Falando(val parte: ParteNarracao) : EstadoNarracao
    data class Erro(val mensagem: String) : EstadoNarracao
}

/**
 * Decide qual voz usar (neural; se falhar, a do Android), controla tocar/parar
 * e o foco de audio (pausa se entrar uma ligacao ou outro app tocar algo).
 * Os motores sao do app inteiro: carregar a voz neural leva um tempo, entao fica pronta para a proxima vez.
 */
object ControleNarracao {

    private val _estado = MutableStateFlow<EstadoNarracao>(EstadoNarracao.Parado)
    val estado: StateFlow<EstadoNarracao> = _estado.asStateFlow()

    private val trava = Mutex()
    private var neural: NarradorNeural? = null
    private var android: NarradorAndroid? = null
    private var neuralFalhou = false
    private var atual: Narrador? = null
    private var tarefa: Job? = null
    private var pedidoFoco: AudioFocusRequest? = null

    /** Para diagnostico/tela Sobre: qual voz foi usada por ultimo. */
    var vozEmUso: String? = null
        private set

    fun tocar(context: Context, escopo: CoroutineScope, segmentos: List<SegmentoFala>) {
        parar()
        val app = context.applicationContext
        tarefa = escopo.launch {
            _estado.value = EstadoNarracao.Preparando
            val narrador = escolherNarrador(app)
            if (narrador == null) {
                _estado.value = EstadoNarracao.Erro(
                    "Não há voz em português disponível. Instale uma em Configurações > Acessibilidade > Saída de texto para fala."
                )
                return@launch
            }
            atual = narrador
            vozEmUso = narrador.descricao
            pedirFoco(app)
            try {
                narrador.falar(segmentos) { i ->
                    _estado.value = EstadoNarracao.Falando(segmentos[i].parte)
                }
                _estado.value = EstadoNarracao.Parado
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Throwable) {
                if (narrador is NarradorNeural) neuralFalhou = true // da proxima vez, vai direto para a reserva
                _estado.value = EstadoNarracao.Erro("Não foi possível narrar agora. Tente de novo.")
            } finally {
                soltarFoco(app)
                atual = null
            }
        }
    }

    /**
     * Carrega a voz em segundo plano (ex.: ao abrir a tela da palavra), para o "Ouvir" responder rapido.
     * Nao muda o estado do botao; se ja estiver carregada, nao faz nada.
     */
    fun preaquecer(context: Context, escopo: CoroutineScope) {
        val app = context.applicationContext
        escopo.launch(kotlinx.coroutines.Dispatchers.Default) { escolherNarrador(app) }
    }

    fun parar() {
        atual?.parar()
        tarefa?.cancel()
        tarefa = null
        _estado.value = EstadoNarracao.Parado
    }

    private suspend fun escolherNarrador(context: Context): Narrador? = trava.withLock {
        if (!neuralFalhou) {
            val n = neural ?: NarradorNeural(context).also { neural = it }
            if (n.preparar()) return n
            neuralFalhou = true
        }
        val a = android ?: NarradorAndroid(context).also { android = it }
        if (a.preparar()) a else null
    }

    private fun pedirFoco(context: Context) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        val pedido = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setOnAudioFocusChangeListener { mudanca ->
                if (mudanca == AudioManager.AUDIOFOCUS_LOSS || mudanca == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) parar()
            }
            .build()
        pedidoFoco = pedido
        audio.requestAudioFocus(pedido)
    }

    private fun soltarFoco(context: Context) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        pedidoFoco?.let { audio.abandonAudioFocusRequest(it) }
        pedidoFoco = null
    }
}
