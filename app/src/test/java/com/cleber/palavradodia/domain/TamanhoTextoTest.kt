package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TamanhoTextoTest {
    @Test
    fun `padrao e o tamanho original e valores desconhecidos voltam ao padrao`() {
        assertEquals(1.0f, TamanhoTexto.PADRAO.escala)
        assertEquals(TamanhoTexto.PADRAO, TamanhoTexto.porNome(null))
        assertEquals(TamanhoTexto.PADRAO, TamanhoTexto.porNome("lixo"))
        assertEquals(TamanhoTexto.MAIOR, TamanhoTexto.porNome("MAIOR"))
    }

    @Test
    fun `opcoes crescem em ordem`() {
        val escalas = TamanhoTexto.entries.map { it.escala }
        assertTrue(escalas.zipWithNext().all { (a, b) -> b > a })
    }
}
