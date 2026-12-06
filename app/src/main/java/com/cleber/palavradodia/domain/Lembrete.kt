package com.cleber.palavradodia.domain

import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Lembrete diario opcional: uma notificacao por dia, no horario escolhido, convidando a abrir a palavra.
 * Tudo local (AlarmManager); nada sai do aparelho.
 */
data class Lembrete(
    val ativo: Boolean = false,
    /** Minutos desde a meia-noite. Padrao: 08:00. */
    val minutosDoDia: Int = PADRAO_MINUTOS
) {
    val horario: LocalTime get() = LocalTime.of(minutosDoDia / 60, minutosDoDia % 60)

    val horarioFormatado: String get() = "%02d:%02d".format(minutosDoDia / 60, minutosDoDia % 60)

    /** Proximo disparo depois de [agora]: hoje, se o horario ainda nao passou; senao amanha. */
    fun proximoDisparo(agora: LocalDateTime): LocalDateTime {
        val hoje = agora.toLocalDate().atTime(horario)
        return if (hoje.isAfter(agora)) hoje else hoje.plusDays(1)
    }

    companion object {
        const val PADRAO_MINUTOS = 8 * 60

        fun minutos(hora: Int, minuto: Int): Int = (hora.coerceIn(0, 23) * 60) + minuto.coerceIn(0, 59)

        /** Textos da notificacao; varia pelo dia do ano para nao repetir sempre a mesma frase. */
        private val TEXTOS = listOf(
            "Separe um minutinho: a sua palavra de hoje está esperando por você.",
            "Como está o seu coração hoje? Conte para nós e receba uma palavra.",
            "Uma pausa para ouvir a Palavra de Deus pode mudar o seu dia.",
            "A sua palavra de hoje já está pronta. Vamos juntos?",
            "Um momento de paz para você: escolha como se sente e receba a sua palavra.",
            "Deus tem uma palavra para o seu dia. Que tal ouvir agora?",
            "Respire fundo e venha receber a sua palavra de hoje."
        )

        fun titulo(nome: String?): String =
            nome?.trim()?.takeIf { it.isNotEmpty() }?.let { "$it, a sua palavra chegou" } ?: "A sua palavra chegou"

        fun texto(diaDoAno: Int): String = TEXTOS[Math.floorMod(diaDoAno, TEXTOS.size)]
    }
}
