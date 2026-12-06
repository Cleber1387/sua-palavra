package com.cleber.palavradodia.data.conteudo

import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.MensagemContexto
import com.cleber.palavradodia.domain.MensagemPersonalizadaEngine
import com.cleber.palavradodia.domain.PeriodoDoDia
import com.cleber.palavradodia.domain.ReferenciaTrecho
import com.cleber.palavradodia.domain.MotorVersiculos
import com.cleber.palavradodia.domain.Sentimento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

/**
 * Confere o conteudo REAL que vai no app (src/main/assets/conteudo), gerado por
 * conteudo/ferramentas/exportar_para_app.py.
 */
class ConteudoAssetsTest {

    private val conteudo by lazy {
        val pasta = File("src/main/assets/conteudo")
        ConteudoParser.parse(File(pasta, "trechos.json").readText(), File(pasta, "mensagens.json").readText())
    }

    @Test
    fun `sentimentos do conteudo batem com os do app`() {
        assertEquals(Sentimento.entries.map { it.id }.sorted(), conteudo.sentimentos.sorted())
        assertTrue(conteudo.trechos.size >= 500)
        assertTrue(conteudo.trechos.all { it.notas.size == conteudo.sentimentos.size && it.texto.isNotBlank() })
    }

    @Test
    fun `cada sentimento tem acolhida, conselho e bencao proprios`() {
        val m = conteudo.mensagens
        for (s in Sentimento.entries) {
            assertTrue("acolhida ${s.id}", m.acolhida[s.id].orEmpty().size >= 5)
            assertTrue("conselho ${s.id}", m.conselho[s.id].orEmpty().size >= 5)
            assertTrue("bencao ${s.id}", m.bencao[s.id].orEmpty().size >= 5)
        }
    }

    @Test
    fun `explicacao nao comeca com verbo sem sujeito`() {
        // "Convida a Maria a..." soava como instrucao; o certo e "Este versiculo convida a Maria a..."
        val verbos = setOf(
            "Aconselha", "Alerta", "Apresenta", "Assegura", "Celebra", "Chama", "Coloca", "Compara", "Convida",
            "Deseja", "Direciona", "Dá", "Ensina", "Fala", "Incentiva", "Lembra", "Mostra", "Promete",
            "Reconhece", "Reúne", "Une"
        )
        val soltas = conteudo.trechos.mapNotNull { it.explicacao }
            .filter { it.substringBefore(' ') in verbos }
        assertTrue("explicacoes sem sujeito: $soltas", soltas.isEmpty())
    }

    @Test
    fun `toda combinacao de 3 sentimentos tem pelo menos 40 trechos`() {
        val n = conteudo.sentimentos.size
        for (a in 0 until n) for (b in a + 1 until n) for (c in b + 1 until n) {
            val total = MotorVersiculos.candidatos(conteudo.trechos, listOf(a, b, c)).size
            assertTrue("combinacao ${conteudo.sentimentos[a]}, ${conteudo.sentimentos[b]}, ${conteudo.sentimentos[c]}: $total", total >= 40)
        }
    }

    @Test
    fun `nenhuma mensagem fica com marcador sem substituir`() {
        val rnd = Random(2026)
        val todos = Sentimento.entries
        for (genero in Genero.entries) {
            repeat(400) {
                val sentimentos = todos.shuffled(rnd).take(3)
                val indices = sentimentos.map { conteudo.sentimentos.indexOf(it.id) }
                val trecho = MotorVersiculos.escolher(conteudo.trechos, indices, emptyMap(), random = rnd)!!
                val msg = MensagemPersonalizadaEngine.montarDoDia(
                    MensagemContexto("Maria", genero, sentimentos), conteudo.mensagens, trecho, random = rnd
                ).mensagem
                assertFalse("${trecho.id}: ${msg.textoCompleto}", msg.textoCompleto.contains('{') || msg.textoCompleto.contains('}'))
                assertEquals("abertura, leitura, explicacao, cuidado e fechamento", 5, msg.paragrafos.size)
            }
        }
        // todas as explicacoes da lista ouro, nos dois generos
        for (genero in Genero.entries) {
            val ctx = MensagemContexto("Ana", genero, listOf(Sentimento.TRISTE, Sentimento.FELIZ, Sentimento.MEDO))
            conteudo.trechos.mapNotNull { it.explicacao }.forEach { exp ->
                val texto = MensagemPersonalizadaEngine.aplicarMarcadores(exp, ctx)
                assertFalse(texto, texto.contains('{') || texto.contains('}'))
            }
        }
    }

    @Test
    fun `mensagens reais respeitam o periodo do dia`() {
        val rnd = Random(77)
        val proibidas = mapOf(
            PeriodoDoDia.MANHA to listOf("esta noite", "noite tranquila"),
            PeriodoDoDia.TARDE to listOf("começou bonito", "começar o dia", "depois do almoço"),
            PeriodoDoDia.NOITE to listOf("até a noite", "resto do dia", "começou bonito", "começar o dia", "antes de o dia terminar")
        )
        for ((periodo, expressoes) in proibidas) {
            repeat(600) {
                val sentimentos = Sentimento.entries.shuffled(rnd).take(3)
                val indices = sentimentos.map { conteudo.sentimentos.indexOf(it.id) }
                val trecho = MotorVersiculos.escolher(conteudo.trechos, indices, emptyMap(), random = rnd)!!
                val texto = MensagemPersonalizadaEngine.montarDoDia(
                    MensagemContexto("Maria", Genero.FEMININO, sentimentos), conteudo.mensagens, trecho,
                    random = rnd, periodo = periodo
                ).mensagem.textoCompleto
                expressoes.forEach { assertFalse("$periodo: $texto", texto.contains(it, ignoreCase = true)) }
            }
        }
    }

    @Test
    fun `todo trecho abre o capitulo inteiro com os versiculos certos`() {
        val pasta = File("src/main/assets/biblia")
        assertEquals("66 livros", 66, pasta.listFiles { f -> f.extension == "json" }!!.size)
        val livros = mutableMapOf<String, com.cleber.palavradodia.domain.LivroBiblia>()
        for (trecho in conteudo.trechos) {
            val ref = ReferenciaTrecho.deId(trecho.id)
            assertTrue("id sem formato: ${trecho.id}", ref != null)
            val livro = livros.getOrPut(ref!!.livro) { BibliaRepository.parse(File(pasta, "${ref.livro}.json").readText()) }
            val capitulo = livro.capitulos.getOrNull(ref.capitulo - 1)
            assertTrue("capitulo ausente: ${trecho.id}", capitulo != null)
            assertTrue("versiculos fora do capitulo: ${trecho.id}", ref.inicio >= 1 && ref.fim <= capitulo!!.size)
            assertTrue("referencia por extenso: ${trecho.referencia}", trecho.referencia.startsWith(livro.nome + " "))
        }
        // nada de anotacao que so serve no texto original
        livros.values.flatMap { it.capitulos.flatten() }.forEach { v ->
            assertFalse(v, v.contains("(Selá") || v.contains("Selá)"))
        }
    }
}
