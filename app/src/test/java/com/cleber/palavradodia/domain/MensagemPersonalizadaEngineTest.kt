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
            leituraTemplate = "Hoje {o_a} {nome} está {sentimentos}; Deus acolhe tudo o que {ele_ela} vive.",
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
    fun `mensagem do dia usa perfil, evita frases recentes e mostra CVV so em dia pesado`() {
        val conteudo = ConteudoMensagens(
            aberturas = Perfil.entries.associateWith { p -> listOf("A0 ${p.chave} {nome}", "A1 ${p.chave} {nome}") },
            leitura = Perfil.entries.associateWith { listOf("L {sentimentos}") },
            acolhida = mapOf("triste" to listOf("S triste")),
            explicacoesTema = mapOf("paz_descanso" to listOf("E {o_a} {nome}")),
            fechamentos = Perfil.entries.associateWith { listOf("F {nome}") },
            cvv = "CVV 188"
        )
        val trecho = Trecho("PSA 4:8", "Salmos 4:8", "texto", List(12) { 1 }, "paz_descanso", null)
        val pesado = MensagemContexto("Ana", Genero.FEMININO, listOf(Sentimento.TRISTE, Sentimento.MEDO, Sentimento.DOENTE))

        val doDia = MensagemPersonalizadaEngine.montarDoDia(pesado, conteudo, trecho, recentes = listOf("abertura:pesado:0"))

        assertEquals(Perfil.PESADO, doDia.perfil)
        assertEquals("A1 pesado Ana", doDia.mensagem.abertura)
        assertEquals("L triste, com medo e doente S triste", doDia.mensagem.leituraSentimentos)
        assertEquals("E a Ana", doDia.mensagem.explicacaoVersiculo)
        assertEquals("CVV 188", doDia.cvv)
        assertTrue("abertura:pesado:1" in doDia.chavesUsadas)

        val positivo = MensagemContexto("João", Genero.MASCULINO, listOf(Sentimento.ALEGRE, Sentimento.FELIZ, Sentimento.COM_SAUDE))
        val trechoOuro = trecho.copy(explicacao = "Explicação própria {do_da} {nome}")
        val doDiaPositivo = MensagemPersonalizadaEngine.montarDoDia(positivo, conteudo, trechoOuro)
        assertEquals(Perfil.POSITIVO, doDiaPositivo.perfil)
        assertEquals(null, doDiaPositivo.cvv)
        assertEquals("Explicação própria do João", doDiaPositivo.mensagem.explicacaoVersiculo)

        // todas as aberturas ja usadas: volta a mais antiga (a 1 foi usada antes da 0)
        val todasUsadas = MensagemPersonalizadaEngine.montarDoDia(
            pesado, conteudo, trecho, recentes = listOf("abertura:pesado:1", "abertura:pesado:0")
        )
        assertEquals("A1 pesado Ana", todasUsadas.mensagem.abertura)
    }

    @Test
    fun `mensagem nasce dos sentimentos - conselho do 2o ou 3o e bencao do 1o`() {
        val conteudo = ConteudoMensagens(
            aberturas = Perfil.entries.associateWith { listOf("A") },
            leitura = Perfil.entries.associateWith { listOf("L") },
            acolhida = mapOf("magoado" to listOf("acolhe mágoa")),
            explicacoesTema = mapOf("paz_descanso" to listOf("E")),
            fechamentos = Perfil.entries.associateWith { listOf("F geral") },
            cvv = "CVV",
            conselho = mapOf(
                "magoado" to listOf("conselho mágoa"),
                "ansioso" to listOf("conselho ansiedade {nome}"),
                "medo" to listOf("conselho medo")
            ),
            bencao = mapOf("magoado" to listOf("bênção mágoa {nome}"))
        )
        val trecho = Trecho("PSA 4:8", "Salmos 4:8", "texto", List(12) { 1 }, "paz_descanso", null)
        val ctx = MensagemContexto("Ana", Genero.FEMININO, listOf(Sentimento.MAGOADO, Sentimento.ANSIOSO, Sentimento.MEDO))

        val cuidados = mutableSetOf<String>()
        val fechamentos = mutableSetOf<String>()
        repeat(60) { semente ->
            val msg = MensagemPersonalizadaEngine.montarDoDia(ctx, conteudo, trecho, random = kotlin.random.Random(semente)).mensagem
            assertEquals("L acolhe mágoa", msg.leituraSentimentos)
            cuidados += msg.cuidado
            fechamentos += msg.fechamento
            assertEquals(5, msg.paragrafos.size)
        }
        // o conselho vem do 2o ou do 3o sentimento (nunca do 1o, que ja foi acolhido)
        assertEquals(setOf("conselho ansiedade Ana", "conselho medo"), cuidados)
        // o fechamento alterna entre o geral e a bencao do 1o sentimento
        assertEquals(setOf("F geral", "bênção mágoa Ana"), fechamentos)

        // se o conselho da ansiedade foi usado ha pouco, o do medo tem prioridade
        val comHistorico = MensagemPersonalizadaEngine.montarDoDia(ctx, conteudo, trecho, recentes = listOf("conselho:ansioso:0"))
        assertEquals("conselho medo", comHistorico.mensagem.cuidado)
    }
}
