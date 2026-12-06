package com.cleber.palavradodia.domain

/**
 * Os 20 sentimentos disponiveis na tela inicial, com flexao de genero
 * (10 bons primeiro, depois os 10 que pesam; a ordem e a da grade na tela).
 */
enum class Sentimento(
    val id: String,
    val rotuloMasculino: String,
    val rotuloFeminino: String = rotuloMasculino,
    val formaFraseMasculino: String = rotuloMasculino.lowercase(),
    val formaFraseFeminino: String = rotuloFeminino.lowercase(),
    val ehPositivo: Boolean
) {
    ALEGRE(id = "alegre", rotuloMasculino = "Alegre", ehPositivo = true),
    FELIZ(id = "feliz", rotuloMasculino = "Feliz", ehPositivo = true),
    ANIMADO(
        id = "animado",
        rotuloMasculino = "Animado",
        rotuloFeminino = "Animada",
        ehPositivo = true
    ),
    COM_SAUDE(id = "com_saude", rotuloMasculino = "Com saúde", ehPositivo = true),
    GRATO(id = "grato", rotuloMasculino = "Grato", rotuloFeminino = "Grata", ehPositivo = true),
    EM_PAZ(id = "em_paz", rotuloMasculino = "Em paz", ehPositivo = true),
    ESPERANCOSO(
        id = "esperancoso",
        rotuloMasculino = "Esperançoso",
        rotuloFeminino = "Esperançosa",
        ehPositivo = true
    ),
    CONFIANTE(id = "confiante", rotuloMasculino = "Confiante", ehPositivo = true),
    AMADO(id = "amado", rotuloMasculino = "Amado", rotuloFeminino = "Amada", ehPositivo = true),
    VITORIOSO(
        id = "vitorioso",
        rotuloMasculino = "Vitorioso",
        rotuloFeminino = "Vitoriosa",
        ehPositivo = true
    ),
    TRISTE(id = "triste", rotuloMasculino = "Triste", ehPositivo = false),
    CHATEADO(
        id = "chateado",
        rotuloMasculino = "Chateado",
        rotuloFeminino = "Chateada",
        ehPositivo = false
    ),
    MAGOADO(
        id = "magoado",
        rotuloMasculino = "Magoado",
        rotuloFeminino = "Magoada",
        ehPositivo = false
    ),
    COM_RAIVA(id = "com_raiva", rotuloMasculino = "Com raiva", ehPositivo = false),
    ANSIOSO(
        id = "ansioso",
        rotuloMasculino = "Ansioso",
        rotuloFeminino = "Ansiosa",
        ehPositivo = false
    ),
    MEDO(
        id = "medo",
        rotuloMasculino = "Medo",
        formaFraseMasculino = "com medo",
        formaFraseFeminino = "com medo",
        ehPositivo = false
    ),
    PREOCUPADO(
        id = "preocupado",
        rotuloMasculino = "Preocupado",
        rotuloFeminino = "Preocupada",
        ehPositivo = false
    ),
    DOENTE(id = "doente", rotuloMasculino = "Doente", ehPositivo = false),
    CANSADO(id = "cansado", rotuloMasculino = "Cansado", rotuloFeminino = "Cansada", ehPositivo = false),
    COM_SAUDADE(id = "com_saudade", rotuloMasculino = "Com saudade", ehPositivo = false);

    fun rotulo(genero: Genero? = null): String =
        if (genero == Genero.FEMININO) rotuloFeminino else rotuloMasculino

    fun emFrase(genero: Genero): String =
        if (genero == Genero.FEMININO) formaFraseFeminino else formaFraseMasculino

    companion object {
        const val QUANTIDADE_EXATA = 3

        fun porId(id: String): Sentimento? = entries.find { it.id == id }

        /**
         * Alterna a selecao de um sentimento mantendo a ordem de escolha,
         * com limite maximo de 3 itens.
         */
        fun alternarSelecao(
            atual: List<Sentimento>,
            clicado: Sentimento
        ): List<Sentimento> = when {
            clicado in atual -> atual.filterNot { it == clicado }
            atual.size < QUANTIDADE_EXATA -> atual + clicado
            else -> atual
        }

        fun serializar(selecionados: List<Sentimento>): String =
            selecionados.joinToString(separator = ",") { it.id }

        fun deserializar(raw: String?): List<Sentimento> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split(",")
                .mapNotNull { porId(it.trim()) }
                .distinct()
                .take(QUANTIDADE_EXATA)
        }
    }
}
