package com.cleber.palavradodia.domain

/**
 * Um trecho biblico pronto para mostrar e narrar (vem de assets/conteudo/trechos.json).
 * [notas] segue a ordem de [Conteudo.sentimentos] (0 = nao combina, 3 = combina muito).
 */
data class Trecho(
    val id: String,
    val referencia: String,
    val texto: String,
    val notas: List<Int>,
    val tema: String,
    /** Explicacao escrita a mao (lista ouro), com marcadores; null nos trechos da expansao. */
    val explicacao: String?
)

/** Perfil emocional do dia, usado para escolher o tom das mensagens. */
enum class Perfil(val chave: String) {
    POSITIVO("positivo"),
    PESADO("pesado"),
    MISTO("misto");

    companion object {
        fun de(sentimentos: List<Sentimento>): Perfil {
            val positivos = sentimentos.count { it.ehPositivo }
            return when {
                sentimentos.isNotEmpty() && positivos == sentimentos.size -> POSITIVO
                positivos == 0 -> PESADO
                else -> MISTO
            }
        }
    }
}

/**
 * Textos de mensagens.json, ja separados por perfil, sentimento e tema.
 * Por sentimento ha tres grupos, para a mensagem nascer do que o usuario escolheu:
 * [acolhida] (1o sentimento), [conselho] (2o ou 3o) e [bencao] (fechamento para o 1o).
 */
data class ConteudoMensagens(
    val aberturas: Map<Perfil, List<String>>,
    val leitura: Map<Perfil, List<String>>,
    val acolhida: Map<String, List<String>>,
    val explicacoesTema: Map<String, List<String>>,
    val fechamentos: Map<Perfil, List<String>>,
    val cvv: String,
    val conselho: Map<String, List<String>> = emptyMap(),
    val bencao: Map<String, List<String>> = emptyMap()
)

/** Todo o conteudo do app carregado dos assets. */
data class Conteudo(
    val sentimentos: List<String>,
    val trechos: List<Trecho>,
    val mensagens: ConteudoMensagens
)
