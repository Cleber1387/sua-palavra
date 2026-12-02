package com.cleber.palavradodia.domain

/**
 * Tamanho das letras escolhido em Configuracoes. Multiplica o tamanho de fonte do proprio Android,
 * entao quem ja usa letra grande no celular continua com ela no app. PADRAO e o tamanho original.
 */
enum class TamanhoTexto(val rotulo: String, val escala: Float) {
    PADRAO("Padrão", 1.0f),
    GRANDE("Grande", 1.15f),
    MAIOR("Maior", 1.3f),
    MUITO_GRANDE("Muito grande", 1.5f);

    companion object {
        fun porNome(nome: String?): TamanhoTexto = entries.firstOrNull { it.name == nome } ?: PADRAO
    }
}
