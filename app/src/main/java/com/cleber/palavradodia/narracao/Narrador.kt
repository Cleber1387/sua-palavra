package com.cleber.palavradodia.narracao

import com.cleber.palavradodia.domain.SegmentoFala

/** Um motor de voz. A narracao usa o neural e, se ele falhar, o do Android. */
interface Narrador {
    /** Nome para diagnostico ("neural: faber-medium", "android: pt-br-x-...") */
    val descricao: String

    /** Carrega o motor. Devolve false se nao for possivel usar neste aparelho. */
    suspend fun preparar(): Boolean

    /**
     * Fala os segmentos em ordem, respeitando as pausas. Retorna quando terminar.
     * Cancelar a corrotina interrompe a fala. [aoIniciar] recebe o indice do segmento que comecou.
     */
    suspend fun falar(segmentos: List<SegmentoFala>, aoIniciar: (Int) -> Unit)

    /** Interrompe imediatamente o que estiver tocando. */
    fun parar()

    fun liberar()
}
