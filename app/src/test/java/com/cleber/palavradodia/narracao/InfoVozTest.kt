package com.cleber.palavradodia.narracao

import org.junit.Assert.assertEquals
import org.junit.Test

class InfoVozTest {
    @Test
    fun `nome e licenca da voz instalada`() {
        assertEquals(InfoVoz("cadu-medium", "Cadu", "domínio público CC0"), InfoVoz.de("cadu-medium"))
        assertEquals("CC BY-NC-SA 4.0, uso não comercial", InfoVoz.de("miro-high").licenca)
    }
}
