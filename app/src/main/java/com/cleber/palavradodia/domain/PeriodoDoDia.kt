package com.cleber.palavradodia.domain

import java.time.LocalTime

/**
 * Periodo do dia, com as mesmas faixas da saudacao (manha 05h-11h59, tarde 12h-17h59, noite 18h-04h59).
 * Serve para nao sortear frases que falam de outro momento, como "esta noite" logo cedo
 * ou "o resto do dia" tarde da noite.
 */
enum class PeriodoDoDia {
    MANHA, TARDE, NOITE;

    companion object {
        fun de(hora: LocalTime = LocalTime.now()): PeriodoDoDia = when (hora.hour) {
            in 5..11 -> MANHA
            in 12..17 -> TARDE
            else -> NOITE
        }

        /** Expressoes que prendem a frase a alguns periodos. Frase sem nenhuma delas serve a qualquer hora. */
        private val REGRAS: List<Pair<Regex, Set<PeriodoDoDia>>> = listOf(
            // o dia esta comecando
            Regex("começou bonito|começar o dia|depois do almoço", RegexOption.IGNORE_CASE) to setOf(MANHA),
            // ainda ha dia pela frente
            Regex("até a noite|resto do dia|antes de o dia terminar|ainda pode terminar", RegexOption.IGNORE_CASE) to
                setOf(MANHA, TARDE),
            // a noite ja esta perto
            Regex("esta noite|noite tranquila", RegexOption.IGNORE_CASE) to setOf(TARDE, NOITE)
        )

        fun combina(texto: String, periodo: PeriodoDoDia): Boolean =
            REGRAS.all { (expressao, periodos) -> periodo in periodos || !expressao.containsMatchIn(texto) }
    }
}
