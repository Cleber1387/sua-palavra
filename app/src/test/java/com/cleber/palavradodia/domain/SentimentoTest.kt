package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SentimentoTest {

    @Test
    fun `existem 20 sentimentos, metade bons e metade que pesam`() {
        assertEquals(20, Sentimento.entries.size)
        assertEquals(10, Sentimento.entries.count { it.ehPositivo })
        assertEquals(Sentimento.MAGOADO, Sentimento.porId("magoado"))
        assertEquals(Sentimento.DOENTE, Sentimento.porId("doente"))
        assertEquals(Sentimento.COM_SAUDE, Sentimento.porId("com_saude"))
        assertEquals(Sentimento.COM_SAUDADE, Sentimento.porId("com_saudade"))
        assertEquals(Sentimento.EM_PAZ, Sentimento.porId("em_paz"))
        assertNull(Sentimento.porId("inexistente"))
        // na grade, os bons vem primeiro
        assertEquals(List(10) { true } + List(10) { false }, Sentimento.entries.map { it.ehPositivo })
    }

    @Test
    fun `sentimentos novos flexionam no feminino`() {
        assertEquals("Grata", Sentimento.GRATO.rotulo(Genero.FEMININO))
        assertEquals("esperançosa", Sentimento.ESPERANCOSO.emFrase(Genero.FEMININO))
        assertEquals("Amada", Sentimento.AMADO.rotulo(Genero.FEMININO))
        assertEquals("vitoriosa", Sentimento.VITORIOSO.emFrase(Genero.FEMININO))
        assertEquals("Cansada", Sentimento.CANSADO.rotulo(Genero.FEMININO))
        assertEquals("em paz", Sentimento.EM_PAZ.emFrase(Genero.FEMININO))
        assertEquals("com saudade", Sentimento.COM_SAUDADE.emFrase(Genero.MASCULINO))
        assertEquals("Confiante", Sentimento.CONFIANTE.rotulo(Genero.FEMININO))
    }

    @Test
    fun `alternarSelecao preserva ordem e limita em exatamente 3`() {
        var selecao = emptyList<Sentimento>()
        selecao = Sentimento.alternarSelecao(selecao, Sentimento.DOENTE)
        selecao = Sentimento.alternarSelecao(selecao, Sentimento.ANSIOSO)
        selecao = Sentimento.alternarSelecao(selecao, Sentimento.COM_SAUDE)
        assertEquals(
            listOf(Sentimento.DOENTE, Sentimento.ANSIOSO, Sentimento.COM_SAUDE),
            selecao
        )

        // Quarto clique nao adiciona alem de 3
        val aposQuarto = Sentimento.alternarSelecao(selecao, Sentimento.ALEGRE)
        assertEquals(selecao, aposQuarto)

        // Desmarcar o segundo preserva a ordem dos restantes
        val aposRemover = Sentimento.alternarSelecao(selecao, Sentimento.ANSIOSO)
        assertEquals(listOf(Sentimento.DOENTE, Sentimento.COM_SAUDE), aposRemover)
    }

    @Test
    fun `serializacao e deserializacao preservam os 3 sentimentos`() {
        val original = listOf(Sentimento.FELIZ, Sentimento.COM_SAUDE, Sentimento.PREOCUPADO)
        val raw = Sentimento.serializar(original)
        assertEquals("feliz,com_saude,preocupado", raw)
        assertEquals(original, Sentimento.deserializar(raw))
        assertEquals(emptyList<Sentimento>(), Sentimento.deserializar(""))
    }

    @Test
    fun `flexao de sentimentos respeita masculino e feminino`() {
        assertEquals("Ansioso", Sentimento.ANSIOSO.rotulo(Genero.MASCULINO))
        assertEquals("Ansiosa", Sentimento.ANSIOSO.rotulo(Genero.FEMININO))
        assertEquals("chateada", Sentimento.CHATEADO.emFrase(Genero.FEMININO))
        assertEquals("com medo", Sentimento.MEDO.emFrase(Genero.MASCULINO))
        assertEquals("Magoado", Sentimento.MAGOADO.rotulo(Genero.MASCULINO))
        assertEquals("Magoada", Sentimento.MAGOADO.rotulo(Genero.FEMININO))
        assertEquals("magoada", Sentimento.MAGOADO.emFrase(Genero.FEMININO))
    }
}
