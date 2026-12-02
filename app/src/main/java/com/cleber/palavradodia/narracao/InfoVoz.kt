package com.cleber.palavradodia.narracao

import android.content.Context

/** Qual voz neural esta instalada em assets/voz (gravada por scripts/preparar-narracao.ps1). */
data class InfoVoz(val id: String, val nome: String, val licenca: String) {
    companion object {
        /** Vozes com licenca nao comercial (CC BY-NC-SA 4.0); as demais pt-BR do Piper sao CC0. */
        private val NAO_COMERCIAIS = setOf("miro", "dii")

        fun ler(context: Context): InfoVoz? = runCatching {
            val id = context.assets.open("voz/nome.txt").bufferedReader().use { it.readText() }
                .removePrefix("﻿").trim()
            de(id)
        }.getOrNull()

        fun de(id: String): InfoVoz {
            val base = id.substringBefore('-')
            return InfoVoz(
                id = id,
                nome = base.replaceFirstChar { it.uppercase() },
                licenca = if (base in NAO_COMERCIAIS) "CC BY-NC-SA 4.0, uso não comercial" else "domínio público CC0"
            )
        }
    }
}
