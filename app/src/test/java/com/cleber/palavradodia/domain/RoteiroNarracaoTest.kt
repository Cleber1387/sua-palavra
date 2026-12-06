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
        // "...para sempre;" | "ainda que cause aflição," | "ele se compadecerá..." | "Curta."
        assertEquals(4, partes.size)
        assertEquals(RoteiroNarracao.PAUSA_ORACAO, partes[0].second)
        assertEquals("ainda que cause aflição," to RoteiroNarracao.PAUSA_VIRGULA, partes[1])
        assertEquals(RoteiroNarracao.PAUSA_FRASE, partes[2].second)
        assertEquals("Curta.", partes[3].first)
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
        // a virgula vira um respiro curto
        assertEquals(RoteiroNarracao.PAUSA_VIRGULA, roteiro.first { it.texto == "O Senhor é meu pastor," }.pausaDepoisMs)
        assertTrue(roteiro.any { it.texto == "nada me faltará." })
        // a referencia por extenso fica inteira
        assertEquals("Salmos, capítulo 23, versículo 1.", roteiro.first().texto)
        assertEquals(0, roteiro.last().pausaDepoisMs)
        assertEquals(RoteiroNarracao.PAUSA_PARAGRAFO, roteiro.first { it.texto == "Respire fundo." }.pausaDepoisMs)
    }
}
