package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MotorVersiculosTest {

    // 3 sentimentos ficticios: indice 0, 1 e 2
    private fun trecho(id: String, vararg notas: Int) =
        Trecho(id, id, "texto $id", notas.toList(), "paz_descanso", null)

    @Test
    fun `primeiro sentimento marcado pesa mais`() {
        val a = trecho("A", 3, 0, 0)
        val b = trecho("B", 0, 3, 0)
        assertTrue(MotorVersiculos.pontuar(a, listOf(0, 1)) > MotorVersiculos.pontuar(b, listOf(0, 1)))
        assertTrue(MotorVersiculos.pontuar(b, listOf(1, 0)) > MotorVersiculos.pontuar(a, listOf(1, 0)))
    }

    @Test
    fun `ignora trechos sem nota para os sentimentos escolhidos`() {
        val trechos = listOf(trecho("A", 0, 0, 3))
        assertNull(MotorVersiculos.escolher(trechos, listOf(0, 1), emptyMap()))
    }

    @Test
    fun `nao repete enquanto houver trecho novo e depois volta pelo mais antigo`() {
        val trechos = (1..5).map { trecho("T$it", 3, 2, 1) }
        val historico = mutableMapOf<String, Long>()
        val vistos = mutableListOf<String>()
        repeat(5) { vez ->
            val t = MotorVersiculos.escolher(trechos, listOf(0, 1, 2), historico, random = Random(vez))
            assertNotNull(t)
            vistos += t!!.id
            historico[t.id] = vez.toLong()
        }
        assertEquals("todos os 5 sem repetir", 5, vistos.toSet().size)
        val sexto = MotorVersiculos.escolher(trechos, listOf(0, 1, 2), historico, random = Random(99))
        assertEquals("o mais antigo volta primeiro", vistos.first(), sexto!!.id)
    }

    @Test
    fun `outro versiculo nao repete o que ja apareceu na mesma tela`() {
        val trechos = listOf(trecho("A", 3, 3, 3), trecho("B", 1, 0, 0))
        val historicoCheio = mapOf("A" to 1L, "B" to 2L)
        val escolhido = MotorVersiculos.escolher(trechos, listOf(0), historicoCheio, vistosNaSessao = setOf("A"))
        assertEquals("B", escolhido!!.id)
    }

    @Test
    fun `topo inclui empates na ultima posicao`() {
        val trechos = (1..60).map { trecho("T$it", 2, 0, 0) }
        assertEquals(60, MotorVersiculos.candidatos(trechos, listOf(0)).size)
    }
}
