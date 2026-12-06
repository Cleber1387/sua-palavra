package com.cleber.palavradodia.domain

/**
 * Livro, capitulo e versiculos de um trecho, lidos do id ("PSA 4:7-8", "JHN 3:16").
 * Usado pelo botao "Ler o capitulo inteiro".
 */
data class ReferenciaTrecho(val livro: String, val capitulo: Int, val inicio: Int, val fim: Int) {

    fun contem(versiculo: Int): Boolean = versiculo in inicio..fim

    companion object {
        private val FORMATO = Regex("""^([1-3]?[A-Z]{2,3})\s+(\d+):(\d+)(?:-(\d+))?$""")

        fun deId(id: String): ReferenciaTrecho? {
            val m = FORMATO.matchEntire(id.trim()) ?: return null
            val (livro, cap, ini, fim) = m.destructured
            val inicio = ini.toInt()
            return ReferenciaTrecho(livro, cap.toInt(), inicio, fim.toIntOrNull() ?: inicio)
        }
    }
}

/** Um livro da Biblia: nome por extenso e capitulos (cada um com seus versiculos; "" = versiculo ausente). */
data class LivroBiblia(val nome: String, val capitulos: List<List<String>>)
