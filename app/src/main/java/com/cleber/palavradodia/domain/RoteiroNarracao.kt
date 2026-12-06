package com.cleber.palavradodia.domain

/** Qual parte da tela esta sendo lida (para destacar o cartao certo). */
enum class ParteNarracao { REFERENCIA, VERSICULO, MENSAGEM }

/** Um trecho curto de fala seguido de uma pausa (em ms), para soar como leitura humana. */
data class SegmentoFala(val texto: String, val pausaDepoisMs: Int, val parte: ParteNarracao)

/**
 * Prepara o texto da tela para ser narrado com naturalidade:
 * - referencia por extenso ("Salmos, capitulo 23, versiculos 1 a 3"; "Primeira carta de Pedro");
 * - SENHOR/DEUS em caixa alta viram "Senhor"/"Deus" (senao a voz soletra);
 * - frases curtas, com pausas diferentes entre frases, entre o versiculo e a mensagem e entre paragrafos.
 */
object RoteiroNarracao {
    // pausas "5B leve", escolhidas de ouvido pelo Cleber em 06/12/2026 (+150 ms entre falas)
    const val PAUSA_REFERENCIA = 800
    const val PAUSA_FRASE = 470
    const val PAUSA_ORACAO = 350
    const val PAUSA_FIM_VERSICULO = 1150
    const val PAUSA_PARAGRAFO = 700
    /** Respiro curto nas virgulas: a frase e cortada ali e a voz faz a subida de "continua". */
    const val PAUSA_VIRGULA = 120
    private const val FRASE_LONGA = 140

    // livros numerados: cartas sao femininas ("Primeira carta de Pedro"), livros historicos masculinos
    private val CARTAS = setOf("Coríntios", "Tessalonicenses", "Timóteo", "Pedro", "João")
    private val ORDINAIS_MASC = listOf("Primeiro", "Segundo", "Terceiro")
    private val ORDINAIS_FEM = listOf("Primeira", "Segunda", "Terceira")

    fun montar(referencia: String, versiculo: String, paragrafos: List<String>): List<SegmentoFala> {
        val segmentos = mutableListOf<SegmentoFala>()
        segmentos += SegmentoFala(referenciaPorExtenso(referencia), PAUSA_REFERENCIA, ParteNarracao.REFERENCIA)

        val frasesVersiculo = frases(normalizar(versiculo))
        frasesVersiculo.forEachIndexed { i, (frase, pausa) ->
            val fim = i == frasesVersiculo.lastIndex
            segmentos += SegmentoFala(frase, if (fim) PAUSA_FIM_VERSICULO else pausa, ParteNarracao.VERSICULO)
        }

        paragrafos.filter { it.isNotBlank() }.forEachIndexed { p, paragrafo ->
            val lista = frases(normalizar(paragrafo))
            lista.forEachIndexed { i, (frase, pausa) ->
                val fimParagrafo = i == lista.lastIndex
                val ultimo = fimParagrafo && p == paragrafos.size - 1
                segmentos += SegmentoFala(
                    frase,
                    when {
                        ultimo -> 0
                        fimParagrafo -> PAUSA_PARAGRAFO
                        else -> pausa
                    },
                    ParteNarracao.MENSAGEM
                )
            }
        }
        return segmentos
    }

    /** "1 Pedro 5:10" -> "Primeira carta de Pedro, capítulo 5, versículo 10." */
    fun referenciaPorExtenso(referencia: String): String {
        val m = Regex("""^(?:([1-3])\s+)?(.+?)\s+(\d+):(\d+)(?:-(\d+))?$""").find(referencia.trim())
            ?: return referencia
        val (numero, livro, capitulo, inicio, fim) = m.destructured
        val nomeLivro = if (numero.isEmpty()) {
            livro
        } else {
            val i = numero.toInt() - 1
            if (livro in CARTAS) "${ORDINAIS_FEM[i]} carta de $livro" else "${ORDINAIS_MASC[i]} $livro"
        }
        val versos = if (fim.isEmpty()) "versículo $inicio" else "versículos $inicio a $fim"
        return "$nomeLivro, capítulo $capitulo, $versos."
    }

    fun normalizar(texto: String): String = texto
        .replace(Regex("""\b(\p{Lu})(\p{Lu}{2,})\b""")) { it.groupValues[1] + it.groupValues[2].lowercase() }
        .replace(Regex("""[“”"‘’]"""), "")
        .replace(Regex("""\s+"""), " ")
        .trim()

    /**
     * Divide em frases (. ! ?). Frases muito longas sao quebradas em ";" ou ":" com pausa menor,
     * o que tambem deixa a voz neural comecar a falar mais rapido. Depois, corta nas virgulas
     * com [PAUSA_VIRGULA].
     */
    fun frases(texto: String): List<Pair<String, Int>> {
        if (texto.isBlank()) return emptyList()
        val resultado = mutableListOf<Pair<String, Int>>()
        for (frase in texto.split(Regex("""(?<=[.!?])\s+"""))) {
            val partes = if (frase.length <= FRASE_LONGA) listOf(frase) else frase.split(Regex("""(?<=[;:])\s+"""))
            partes.forEachIndexed { i, parte ->
                val pausaFinal = if (i == partes.lastIndex) PAUSA_FRASE else PAUSA_ORACAO
                // cada pedaco ainda e dividido nas virgulas, com um respiro curto
                val pedacos = parte.split(Regex("""(?<=,)\s+"""))
                pedacos.forEachIndexed { j, pedaco ->
                    resultado += pedaco to if (j == pedacos.lastIndex) pausaFinal else PAUSA_VIRGULA
                }
            }
        }
        return resultado.filter { it.first.isNotBlank() }
    }
}
