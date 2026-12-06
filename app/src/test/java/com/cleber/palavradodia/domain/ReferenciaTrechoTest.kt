package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReferenciaTrechoTest {

    @Test
    fun `le livro, capitulo e versiculos do id`() {
        assertEquals(ReferenciaTrecho("PSA", 4, 7, 8), ReferenciaTrecho.deId("PSA 4:7-8"))
        assertEquals(ReferenciaTrecho("JHN", 3, 16, 16), ReferenciaTrecho.deId("JHN 3:16"))
        assertEquals(ReferenciaTrecho("1CO", 13, 4, 7), ReferenciaTrecho.deId("1CO 13:4-7"))
        assertNull(ReferenciaTrecho.deId("Salmos 23"))
    }

    @Test
    fun `sabe quais versiculos destacar`() {
        val ref = ReferenciaTrecho("PSA", 23, 1, 3)
        assertTrue(ref.contem(1))
        assertTrue(ref.contem(3))
        assertFalse(ref.contem(4))
    }
}
