package com.cleber.palavradodia.domain

/**
 * Formato texto do historico salvo no DataStore. Separado para poder testar no PC.
 * Trechos: uma linha por trecho, "id<TAB>quando(ms)". Mensagens: uma chave por linha, mais recente no fim.
 */
object Historico {
    const val MAX_TRECHOS = 400
    // ~6 frases por mensagem: guarda as ultimas ~25 mensagens para nao repetir frases tao cedo
    const val MAX_MENSAGENS = 150

    fun lerTrechos(raw: String?): Map<String, Long> =
        raw.orEmpty().lineSequence()
            .mapNotNull { linha ->
                val partes = linha.split('\t')
                val quando = partes.getOrNull(1)?.toLongOrNull()
                if (partes.size == 2 && quando != null) partes[0] to quando else null
            }
            .toMap()

    fun registrarTrecho(raw: String?, id: String, quando: Long): String {
        val atual = lerTrechos(raw).toMutableMap()
        atual[id] = quando
        return atual.entries
            .sortedBy { it.value }
            .takeLast(MAX_TRECHOS)
            .joinToString("\n") { "${it.key}\t${it.value}" }
    }

    fun lerMensagens(raw: String?): List<String> =
        raw.orEmpty().lineSequence().filter { it.isNotBlank() }.toList()

    fun registrarMensagens(raw: String?, chaves: List<String>): String =
        (lerMensagens(raw).filterNot { it in chaves } + chaves)
            .takeLast(MAX_MENSAGENS)
            .joinToString("\n")
}
