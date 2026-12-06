package com.cleber.palavradodia.ui.navigation

import com.cleber.palavradodia.domain.Sentimento

/**
 * Rotas de navegacao das 4 telas do app.
 */
object Routes {
    const val BOAS_VINDAS = "boas_vindas"
    const val INICIO = "inicio"
    const val ARG_SENTIMENTOS = "sentimentos"
    const val PALAVRA_DO_DIA_PATTERN = "palavra_do_dia/{$ARG_SENTIMENTOS}"
    const val SOBRE = "sobre"
    const val PRIVACIDADE = "privacidade"
    const val CONFIGURACOES = "configuracoes"
    const val ARG_TRECHO = "trecho"
    const val CAPITULO_PATTERN = "capitulo/{$ARG_TRECHO}"

    fun palavraDoDia(sentimentos: List<Sentimento>): String =
        "palavra_do_dia/${Sentimento.serializar(sentimentos)}"

    /** O id do trecho tem espaco e dois-pontos ("PSA 4:7-8"), por isso vai codificado. */
    fun capitulo(trechoId: String): String = "capitulo/${android.net.Uri.encode(trechoId)}"
}
