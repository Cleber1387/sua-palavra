package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

class PeriodoDoDiaTest {

    @Test
    fun `faixas iguais as da saudacao`() {
        assertEquals(PeriodoDoDia.NOITE, PeriodoDoDia.de(LocalTime.of(4, 59)))
        assertEquals(PeriodoDoDia.MANHA, PeriodoDoDia.de(LocalTime.of(5, 0)))
        assertEquals(PeriodoDoDia.MANHA, PeriodoDoDia.de(LocalTime.of(11, 59)))
        assertEquals(PeriodoDoDia.TARDE, PeriodoDoDia.de(LocalTime.of(12, 0)))
        assertEquals(PeriodoDoDia.NOITE, PeriodoDoDia.de(LocalTime.of(18, 0)))
    }

    @Test
    fun `frases presas a um momento so aparecem na hora certa`() {
        val estaNoite = "Que esta noite traga descanso ao seu corpo e à sua alma, {nome}."
        assertFalse(PeriodoDoDia.combina(estaNoite, PeriodoDoDia.MANHA))
        assertTrue(PeriodoDoDia.combina(estaNoite, PeriodoDoDia.NOITE))

        val ateANoite = "Que a graça de Deus acompanhe você até a noite, {nome}."
        assertTrue(PeriodoDoDia.combina(ateANoite, PeriodoDoDia.TARDE))
        assertFalse(PeriodoDoDia.combina(ateANoite, PeriodoDoDia.NOITE))

        val comecou = "{nome}, o seu dia começou bonito. Que esta palavra o deixe ainda melhor."
        assertTrue(PeriodoDoDia.combina(comecou, PeriodoDoDia.MANHA))
        assertFalse(PeriodoDoDia.combina(comecou, PeriodoDoDia.TARDE))

        // sem expressao de horario: serve sempre
        PeriodoDoDia.entries.forEach { assertTrue(PeriodoDoDia.combina("Deus está perto, {nome}.", it)) }
    }

    @Test
    fun `o sorteio respeita o periodo`() {
        val noite = "Que esta noite traga descanso, {nome}."
        val sempre = "Que Deus cuide de você, {nome}."
        val conteudo = ConteudoMensagens(
            aberturas = mapOf(Perfil.PESADO to listOf("Olá, {nome}.")),
            leitura = mapOf(Perfil.PESADO to listOf("Você está {sentimentos}.")),
            acolhida = emptyMap(),
            explicacoesTema = mapOf("t" to listOf("Explicação.")),
            fechamentos = mapOf(Perfil.PESADO to listOf(noite, sempre)),
            cvv = "CVV"
        )
        val trecho = Trecho("x", "Ref 1:1", "Texto.", List(20) { 1 }, "t", null)
        val ctx = MensagemContexto("Ana", Genero.FEMININO, listOf(Sentimento.TRISTE, Sentimento.MEDO, Sentimento.ANSIOSO))
        repeat(50) { semente ->
            val msg = MensagemPersonalizadaEngine.montarDoDia(
                ctx, conteudo, trecho, random = kotlin.random.Random(semente), periodo = PeriodoDoDia.MANHA
            ).mensagem
            assertEquals("Que Deus cuide de você, Ana.", msg.fechamento)
        }
    }
}
