package com.cleber.palavradodia.domain

/**
 * Genero informado pelo usuario para personalizacao dos textos e sentimentos.
 */
enum class Genero(val rotulo: String) {
    MASCULINO("Masculino"),
    FEMININO("Feminino");

    fun flexionar(masculino: String, feminino: String): String =
        if (this == FEMININO) feminino else masculino

    val eleEla: String get() = flexionar("ele", "ela")
    val deleDela: String get() = flexionar("dele", "dela")
    val neleNela: String get() = flexionar("nele", "nela")
    val oA: String get() = flexionar("o", "a")
    val aoA: String get() = flexionar("ao", "à")
    val doDa: String get() = flexionar("do", "da")
    val noNa: String get() = flexionar("no", "na")
    val peloPela: String get() = flexionar("pelo", "pela")
    val umUma: String get() = flexionar("um", "uma")
    val seuSua: String get() = flexionar("seu", "sua")

    companion object {
        fun porNome(raw: String?): Genero? =
            raw?.let { nome -> entries.find { it.name == nome } }
    }
}
