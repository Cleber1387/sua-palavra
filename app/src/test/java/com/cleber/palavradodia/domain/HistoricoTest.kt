package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class HistoricoTest {

    @Test
    fun `registra e le trechos, atualizando o horario`() {
        var raw = Historico.registrarTrecho(null, "PSA 23:1-3", 10)
        raw = Historico.registrarTrecho(raw, "JHN 14:27", 20)
        raw = Historico.registrarTrecho(raw, "PSA 23:1-3", 30)
        assertEquals(mapOf("PSA 23:1-3" to 30L, "JHN 14:27" to 20L), Historico.lerTrechos(raw))
    }

    @Test
    fun `guarda no maximo os mais recentes`() {
        var raw: String? = null
        repeat(Historico.MAX_TRECHOS + 10) { raw = Historico.registrarTrecho(raw, "T$it", it.toLong()) }
        val lido = Historico.lerTrechos(raw)
        assertEquals(Historico.MAX_TRECHOS, lido.size)
        assertEquals(false, "T0" in lido)
    }

    @Test
    fun `mensagens recentes ficam no fim e sem duplicar`() {
        var raw = Historico.registrarMensagens(null, listOf("a", "b"))
        raw = Historico.registrarMensagens(raw, listOf("a"))
        assertEquals(listOf("b", "a"), Historico.lerMensagens(raw))
    }

    @Test
    fun `texto corrompido vira historico vazio`() {
        assertEquals(emptyMap<String, Long>(), Historico.lerTrechos("lixo\nsem\ttempo"))
    }
}
