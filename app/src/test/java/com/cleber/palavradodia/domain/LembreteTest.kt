package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class LembreteTest {

    private val oitoEMeia = Lembrete(ativo = true, minutosDoDia = Lembrete.minutos(8, 30))

    @Test
    fun `dispara hoje se o horario ainda nao passou`() {
        assertEquals(
            LocalDateTime.of(2026, 12, 6, 8, 30),
            oitoEMeia.proximoDisparo(LocalDateTime.of(2026, 12, 6, 7, 0))
        )
    }

    @Test
    fun `dispara amanha se o horario ja passou ou e agora`() {
        assertEquals(
            LocalDateTime.of(2026, 12, 7, 8, 30),
            oitoEMeia.proximoDisparo(LocalDateTime.of(2026, 12, 6, 8, 30))
        )
        // virada de ano
        assertEquals(
            LocalDateTime.of(2027, 1, 1, 8, 30),
            oitoEMeia.proximoDisparo(LocalDateTime.of(2026, 12, 31, 22, 0))
        )
    }

    @Test
    fun `horario formatado e textos`() {
        assertEquals("08:30", oitoEMeia.horarioFormatado)
        assertEquals("08:00", Lembrete().horarioFormatado)
        assertEquals("Maria, a sua palavra chegou", Lembrete.titulo(" Maria "))
        assertEquals("A sua palavra chegou", Lembrete.titulo(null))
        (0..400).forEach { assertTrue(Lembrete.texto(it).isNotBlank()) }
    }
}
