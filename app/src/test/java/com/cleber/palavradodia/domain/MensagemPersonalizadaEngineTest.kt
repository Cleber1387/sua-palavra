package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MensagemPersonalizadaEngineTest {

    @Test
    fun `aplica pronomes e flexoes para genero feminino`() {
        val contexto = MensagemContexto(
            nome = "Maria",
            genero = Genero.FEMININO,
            sentimentos = listOf(Sentimento.DOENTE, Sentimento.ANSIOSO, Sentimento.PREOCUPADO)
        )

        val texto = MensagemPersonalizadaEngine.aplicarMarcadores(
            "{nome} sabe que {ele_ela} não está {sozinho|sozinha}; Deus cuida {dele_dela} e {do_da} {seu|sua} força quando se sente {sentimentos}.",
            contexto
        )

        assertEquals(
            "Maria sabe que ela não está sozinha; Deus cuida dela e da sua força quando se sente doente, ansiosa e preocupada.",
            texto
        )
    }

    @Test
    fun `aplica pronomes e flexoes para genero masculino`() {
        val contexto = MensagemContexto(
            nome = "João",
            genero = Genero.MASCULINO,
            sentimentos = listOf(Sentimento.ANIMADO, Sentimento.COM_SAUDE, Sentimento.FELIZ)
        )

        val texto = MensagemPersonalizadaEngine.aplicarMarcadores(
            "{Ele_Ela} é muito {amado|amada}; a paz caminha com {ele_ela} porque {o_a} {nome} está {sentimentos}.",
            contexto
        )

        assertEquals(
            "Ele é muito amado; a paz caminha com ele porque o João está animado, com saúde e feliz.",
            texto
        )
    }

    @Test
    fun `monta mensagem em 4 camadas respeitando perfil misto`() {
        val contexto = MensagemContexto(
            nome = "Ana",
            genero = Genero.FEMININO,
            sentimentos = listOf(Sentimento.COM_SAUDE, Sentimento.MEDO, Sentimento.CHATEADO)
        )

        val montada = MensagemPersonalizadaEngine.montarMensagem(
            contexto = contexto,
            aberturaTemplate = "Olá, {nome}.",
            explicacaoVersiculoTemplate = "Esse versículo lembra que Deus fortalece {o_a} {nome} e renova o ânimo {dele_dela}.",
            fechamentoTemplate = "{Ele_Ela} pode descansar em paz."
        )

        assertEquals("Olá, Ana.", montada.abertura)
        assertTrue(montada.leituraSentimentos.contains("com saúde, com medo e chateada"))
        assertTrue(montada.leituraSentimentos.contains("ela"))
        assertEquals(
            "Esse versículo lembra que Deus fortalece a Ana e renova o ânimo dela.",
            montada.explicacaoVersiculo
        )
        assertEquals("Ela pode descansar em paz.", montada.fechamento)
    }

    @Test
    fun `artigo maiusculo no inicio da frase`() {
        val contexto = MensagemContexto("Ana", Genero.FEMININO, emptyList())
        assertEquals(
            "A Ana não precisa carregar esse peso sozinha.",
            MensagemPersonalizadaEngine.aplicarMarcadores(
                "{O_A} {nome} não precisa carregar esse peso {sozinho|sozinha}.",
                contexto
            )
        )
    }

    @Test
    fun `previa no feminino mantem concordancia de dia`() {
        val contexto = MensagemContexto("Ana", Genero.FEMININO, listOf(Sentimento.TRISTE))
        val previa = MensagemPersonalizadaEngine.montarPreviaFaseAtual(contexto)
        assertTrue(previa.abertura.contains("o seu dia"))
        assertTrue(!previa.textoCompleto.contains("{"))
    }
}
