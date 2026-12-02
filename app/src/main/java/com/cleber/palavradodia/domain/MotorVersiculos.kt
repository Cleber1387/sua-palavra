package com.cleber.palavradodia.domain

import kotlin.random.Random

/**
 * Escolhe o trecho biblico para os sentimentos do usuario (PLANO, item 6.2):
 * 1. soma as notas dos 3 sentimentos, com o 1o marcado pesando um pouco mais;
 * 2. fica com os ~40 melhores (empates na 40a posicao entram juntos);
 * 3. tira os ja mostrados (historico) e os ja vistos nesta sessao;
 * 4. sorteia entre os restantes, com mais chance para os de nota maior;
 * 5. se todos ja sairam, recomeca pelo mostrado ha mais tempo.
 */
object MotorVersiculos {
    const val TAMANHO_TOPO = 40
    val PESOS = listOf(1.3, 1.0, 1.0)

    fun pontuar(trecho: Trecho, indices: List<Int>): Double =
        indices.withIndex().sumOf { (ordem, i) -> trecho.notas.getOrElse(i) { 0 } * PESOS.getOrElse(ordem) { 1.0 } }

    /** Os candidatos (melhores trechos) para esta combinacao de sentimentos, do melhor para o pior. */
    fun candidatos(trechos: List<Trecho>, indices: List<Int>): List<Pair<Trecho, Double>> {
        val ordenados = trechos
            .map { it to pontuar(it, indices) }
            .filter { it.second > 0.0 }
            .sortedWith(compareByDescending<Pair<Trecho, Double>> { it.second }.thenBy { it.first.id })
        if (ordenados.size <= TAMANHO_TOPO) return ordenados
        val corte = ordenados[TAMANHO_TOPO - 1].second
        return ordenados.takeWhile { it.second >= corte }
    }

    fun escolher(
        trechos: List<Trecho>,
        indices: List<Int>,
        historico: Map<String, Long>,
        vistosNaSessao: Set<String> = emptySet(),
        random: Random = Random.Default
    ): Trecho? {
        val todos = candidatos(trechos, indices)
        if (todos.isEmpty()) return null
        val disponiveis = todos.filter { it.first.id !in vistosNaSessao }.ifEmpty { todos }
        val novos = disponiveis.filter { it.first.id !in historico }
        if (novos.isEmpty()) {
            return disponiveis.minBy { historico[it.first.id] ?: 0L }.first
        }
        // peso = pontuacao ao quadrado: os mais adequados saem mais, mas todos tem chance
        val pesos = novos.map { it.second * it.second }
        var sorteio = random.nextDouble() * pesos.sum()
        for ((i, p) in pesos.withIndex()) {
            sorteio -= p
            if (sorteio <= 0) return novos[i].first
        }
        return novos.last().first
    }
}
