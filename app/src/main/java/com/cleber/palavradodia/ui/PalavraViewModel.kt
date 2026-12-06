package com.cleber.palavradodia.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.cleber.palavradodia.data.conteudo.ConteudoRepository
import com.cleber.palavradodia.data.preferences.UserPreferencesRepository
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.MensagemContexto
import com.cleber.palavradodia.domain.MensagemPersonalizadaEngine
import com.cleber.palavradodia.domain.PeriodoDoDia
import com.cleber.palavradodia.domain.MotorVersiculos
import com.cleber.palavradodia.domain.RoteiroNarracao
import com.cleber.palavradodia.domain.Sentimento
import com.cleber.palavradodia.narracao.ControleNarracao
import com.cleber.palavradodia.narracao.EstadoNarracao
import com.cleber.palavradodia.narracao.MusicaFundo
import com.cleber.palavradodia.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** O que a tela da Palavra do Dia mostra. */
data class PalavraUiState(
    val carregando: Boolean = true,
    val trechoId: String? = null,
    val referencia: String = "",
    val texto: String = "",
    val paragrafos: List<String> = emptyList(),
    /** Texto do CVV, so quando o perfil do dia e pesado. */
    val cvv: String? = null,
    val erro: String? = null
)

/**
 * Escolhe o versiculo e monta a mensagem para os sentimentos recebidos pela navegacao.
 * "Outro versiculo" sorteia de novo sem repetir os ja vistos nesta tela.
 */
class PalavraViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    val sentimentos: List<Sentimento> = Sentimento.deserializar(savedStateHandle[Routes.ARG_SENTIMENTOS])

    private val preferencias = UserPreferencesRepository(application.applicationContext)
    private val vistosNaSessao = mutableSetOf<String>()
    private var sorteando = false

    private val _estado = MutableStateFlow(PalavraUiState())
    val estado: StateFlow<PalavraUiState> = _estado.asStateFlow()

    /** Estado do botao Ouvir/Parar. */
    val narracao: StateFlow<EstadoNarracao> = ControleNarracao.estado

    init {
        sortear()
        ControleNarracao.preaquecer(application, viewModelScope)
        // musica de fundo opcional (Configuracoes): toca enquanto a voz prepara e fala
        viewModelScope.launch {
            combine(narracao, preferencias.preferences) { estado, prefs ->
                prefs.musicaFundo && (estado is EstadoNarracao.Falando || estado is EstadoNarracao.Preparando)
            }.distinctUntilChanged().collect { tocar ->
                if (tocar) MusicaFundo.tocar(getApplication()) else MusicaFundo.parar()
            }
        }
    }

    fun outroVersiculo() {
        ControleNarracao.parar()
        sortear()
    }

    /** Ouvir: narra referencia, versiculo e mensagem. Se ja estiver falando, para. */
    fun alternarNarracao() {
        val ocupado = narracao.value is EstadoNarracao.Falando || narracao.value is EstadoNarracao.Preparando
        if (ocupado) {
            ControleNarracao.parar()
            return
        }
        val atual = _estado.value
        if (atual.trechoId == null) return
        ControleNarracao.tocar(
            context = getApplication(),
            escopo = viewModelScope,
            segmentos = RoteiroNarracao.montar(atual.referencia, atual.texto, atual.paragrafos)
        )
    }

    override fun onCleared() {
        ControleNarracao.parar()
        MusicaFundo.parar()
        super.onCleared()
    }

    private fun sortear() {
        if (sorteando) return
        sorteando = true
        viewModelScope.launch {
            try {
                _estado.update { it.copy(carregando = true, erro = null) }
                val conteudo = ConteudoRepository.carregar(getApplication())
                val perfil = preferencias.preferences.first()
                val indices = sentimentos.map { conteudo.sentimentos.indexOf(it.id) }.filter { it >= 0 }

                val trecho = MotorVersiculos.escolher(
                    trechos = conteudo.trechos,
                    indices = indices,
                    historico = preferencias.historicoTrechos(),
                    vistosNaSessao = vistosNaSessao
                ) ?: error("Nenhum trecho para $indices")

                val doDia = MensagemPersonalizadaEngine.montarDoDia(
                    contexto = MensagemContexto(perfil.userName, perfil.userGender ?: Genero.MASCULINO, sentimentos),
                    conteudo = conteudo.mensagens,
                    trecho = trecho,
                    recentes = preferencias.mensagensRecentes(),
                    periodo = PeriodoDoDia.de()
                )

                vistosNaSessao += trecho.id
                preferencias.registrarTrecho(trecho.id)
                preferencias.registrarMensagens(doDia.chavesUsadas)

                _estado.value = PalavraUiState(
                    carregando = false,
                    trechoId = trecho.id,
                    referencia = trecho.referencia,
                    texto = trecho.texto,
                    paragrafos = doDia.mensagem.paragrafos,
                    cvv = doDia.cvv
                )
            } catch (e: Exception) {
                _estado.update {
                    it.copy(carregando = false, erro = "Não foi possível preparar a sua palavra agora. Tente de novo.")
                }
            } finally {
                sorteando = false
            }
        }
    }
}
