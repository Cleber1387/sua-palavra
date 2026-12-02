package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoteiroNarracaoTest {

    @Test
    fun `referencias por extenso`() {
        assertEquals("Salmos, capítulo 23, versículos 1 a 3.", RoteiroNarracao.referenciaPorExtenso("Salmos 23:1-3"))
        assertEquals("Primeira carta de Pedro, capítulo 5, versículo 10.", RoteiroNarracao.referenciaPorExtenso("1 Pedro 5:10"))
        assertEquals("Segundo Samuel, capítulo 22, versículos 2 a 3.", RoteiroNarracao.referenciaPorExtenso("2 Samuel 22:2-3"))
        assertEquals("Terceira carta de João, capítulo 1, versículo 2.", RoteiroNarracao.referenciaPorExtenso("3 João 1:2"))
    }

    @Test
    fun `caixa alta e aspas nao atrapalham a voz`() {
        assertEquals(
            "O Senhor é meu pastor; diz o Senhor Deus: Vinde.",
            RoteiroNarracao.normalizar("O SENHOR é meu pastor; diz o Senhor DEUS: “Vinde.”")
        )
    }

    @Test
    fun `frases longas sao quebradas com pausa menor`() {
        val longa = "Pois o Senhor não rejeitará para sempre; ainda que cause aflição, ele se compadecerá " +
            "segundo a grandeza de suas leais bondades e de toda a sua fidelidade."
        val partes = RoteiroNarracao.frases(longa + " Curta.")
        assertEquals(3, partes.size)
        assertEquals(RoteiroNarracao.PAUSA_ORACAO, partes[0].second)
        assertEquals("Curta.", partes[2].first)
    }

    @Test
    fun `roteiro completo tem pausas maiores entre versiculo e mensagem`() {
        val roteiro = RoteiroNarracao.montar(
            "Salmos 23:1",
            "O SENHOR é meu pastor, nada me faltará.",
            listOf("Maria, Deus cuida de você. Respire fundo.", "Siga em paz.")
        )
        assertEquals(ParteNarracao.REFERENCIA, roteiro.first().parte)
        val fimVersiculo = roteiro.last { it.parte == ParteNarracao.VERSICULO }
        assertEquals(RoteiroNarracao.PAUSA_FIM_VERSICULO, fimVersiculo.pausaDepoisMs)
        assertTrue(roteiro.any { it.texto == "O Senhor é meu pastor, nada me faltará." })
        assertEquals(0, roteiro.last().pausaDepoisMs)
        assertEquals(RoteiroNarracao.PAUSA_PARAGRAFO, roteiro.first { it.texto == "Respire fundo." }.pausaDepoisMs)
    }
}
