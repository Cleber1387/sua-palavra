package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class SaudacaoHelperTest {

    @Test
    fun `bom dia entre 05h00 e 11h59`() {
        assertEquals("Bom dia", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(5, 0)))
        assertEquals("Bom dia", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(9, 30)))
        assertEquals("Bom dia", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(11, 59)))
    }

    @Test
    fun `boa tarde entre 12h00 e 17h59`() {
        assertEquals("Boa tarde", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(12, 0)))
        assertEquals("Boa tarde", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(15, 15)))
        assertEquals("Boa tarde", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(17, 59)))
    }

    @Test
    fun `boa noite entre 18h00 e 04h59`() {
        assertEquals("Boa noite", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(18, 0)))
        assertEquals("Boa noite", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(23, 59)))
        assertEquals("Boa noite", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(0, 0)))
        assertEquals("Boa noite", SaudacaoHelper.saudacaoPorHorario(LocalTime.of(4, 59)))
    }

    @Test
    fun `formata saudacao com nome limpo ou ausente`() {
        assertEquals(
            "Bom dia, Maria!",
            SaudacaoHelper.formatarSaudacao("  Maria  ", LocalTime.of(8, 0))
        )
        assertEquals(
            "Boa noite!",
            SaudacaoHelper.formatarSaudacao("   ", LocalTime.of(21, 0))
        )
        assertEquals(
            "Boa tarde!",
            SaudacaoHelper.formatarSaudacao(null, LocalTime.of(14, 0))
        )
    }
}
