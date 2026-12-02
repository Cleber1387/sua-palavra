package com.cleber.palavradodia.domain

import java.time.LocalTime

/**
 * Gera a saudacao adequada ao horario do aparelho conforme o plano do projeto:
 * - 05:00 as 11:59 -> Bom dia
 * - 12:00 as 17:59 -> Boa tarde
 * - 18:00 as 04:59 -> Boa noite
 */
object SaudacaoHelper {

    fun saudacaoPorHora(hour: Int): String = when (hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }

    fun saudacaoPorHorario(time: LocalTime = LocalTime.now()): String =
        saudacaoPorHora(time.hour)

    fun formatarSaudacao(
        nome: String?,
        time: LocalTime = LocalTime.now()
    ): String {
        val base = saudacaoPorHorario(time)
        val nomeLimpo = nome?.trim().orEmpty()
        return if (nomeLimpo.isEmpty()) "$base!" else "$base, $nomeLimpo!"
    }
}
