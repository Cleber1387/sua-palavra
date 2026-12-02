package com.cleber.palavradodia.domain

/**
 * Dados do usuario e do momento usados para montar a mensagem personalizada.
 */
data class MensagemContexto(
    val nome: String?,
    val genero: Genero,
    val sentimentos: List<Sentimento>
) {
    val nomeExibicao: String
        get() = nome?.trim()?.takeIf { it.isNotEmpty() } ?: genero.flexionar("amigo", "amiga")
}

/**
 * Mensagem personalizada em camadas: abertura, leitura dos sentimentos,
 * explicacao do versiculo aplicada ao usuario e fechamento.
 */
data class MensagemMontada(
    val abertura: String,
    val leituraSentimentos: String,
    val explicacaoVersiculo: String,
    val fechamento: String
) {
    val paragrafos: List<String>
        get() = listOf(abertura, leituraSentimentos, explicacaoVersiculo, fechamento)
            .filter { it.isNotBlank() }

    val textoCompleto: String
        get() = paragrafos.joinToString(separator = "\n\n")
}

/**
 * Sistema de personalizacao de mensagens por nome, genero (ele/ela, dele/dela, seu/sua etc.)
 * e sentimentos escolhidos. Na Fase 6, recebera os bancos de `mensagens.json` e `versiculos_pontuados.json`.
 */
object MensagemPersonalizadaEngine {

    private val PAR_GENERO_REGEX = Regex("""\{([^|{}]+)\|([^|{}]+)\}""")

    fun aplicarMarcadores(template: String, contexto: MensagemContexto): String {
        val g = contexto.genero
        val s1 = contexto.sentimentos.getOrNull(0)?.emFrase(g).orEmpty()
        val s2 = contexto.sentimentos.getOrNull(1)?.emFrase(g).orEmpty()
        val s3 = contexto.sentimentos.getOrNull(2)?.emFrase(g).orEmpty()
        val listaSentimentos = formatarListaSentimentos(contexto.sentimentos, g)

        val substituicoes = mapOf(
            "{nome}" to contexto.nomeExibicao,
            "{ele_ela}" to g.eleEla,
            "{Ele_Ela}" to g.eleEla.replaceFirstChar { it.uppercase() },
            "{dele_dela}" to g.deleDela,
            "{nele_nela}" to g.neleNela,
            "{o_a}" to g.oA,
            "{O_A}" to g.oA.uppercase(),
            "{ao_a}" to g.aoA,
            "{do_da}" to g.doDa,
            "{no_na}" to g.noNa,
            "{pelo_pela}" to g.peloPela,
            "{um_uma}" to g.umUma,
            "{seu_sua}" to g.seuSua,
            "{sent1}" to s1,
            "{sent2}" to s2,
            "{sent3}" to s3,
            "{sentimentos}" to listaSentimentos
        )

        var resultado = template
        for ((chave, valor) in substituicoes) {
            resultado = resultado.replace(chave, valor)
        }

        return PAR_GENERO_REGEX.replace(resultado) { match ->
            val masculino = match.groupValues[1]
            val feminino = match.groupValues[2]
            g.flexionar(masculino, feminino)
        }
    }

    fun formatarListaSentimentos(sentimentos: List<Sentimento>, genero: Genero): String {
        val formas = sentimentos.map { it.emFrase(genero) }
        return when (formas.size) {
            0 -> ""
            1 -> formas[0]
            2 -> "${formas[0]} e ${formas[1]}"
            else -> "${formas.dropLast(1).joinToString(", ")} e ${formas.last()}"
        }
    }

    fun descreverPerfilSentimentos(contexto: MensagemContexto): String {
        if (contexto.sentimentos.isEmpty()) return ""
        val positivos = contexto.sentimentos.count { it.ehPositivo }
        val template = when {
            positivos == contexto.sentimentos.size ->
                "Hoje {o_a} {nome} está se sentindo {sentimentos}. Que {ele_ela} possa celebrar essa graça com o coração grato."
            positivos == 0 ->
                "Hoje {o_a} {nome} está se sentindo {sentimentos}. Mesmo quando o dia pesa sobre {ele_ela}, Deus conhece cada detalhe do que se passa no coração {dele_dela}."
            else ->
                "Hoje {o_a} {nome} carrega ao mesmo tempo sentimentos como {sentimentos}. Deus acolhe por inteiro tudo o que {ele_ela} vive neste momento."
        }
        return aplicarMarcadores(template, contexto)
    }

    fun montarMensagem(
        contexto: MensagemContexto,
        aberturaTemplate: String,
        explicacaoVersiculoTemplate: String,
        fechamentoTemplate: String
    ): MensagemMontada {
        return MensagemMontada(
            abertura = aplicarMarcadores(aberturaTemplate, contexto),
            leituraSentimentos = descreverPerfilSentimentos(contexto),
            explicacaoVersiculo = aplicarMarcadores(explicacaoVersiculoTemplate, contexto),
            fechamento = aplicarMarcadores(fechamentoTemplate, contexto)
        )
    }

    fun montarPreviaFaseAtual(contexto: MensagemContexto): MensagemMontada {
        val abertura = "{nome}, esta palavra foi pensada especialmente para o seu dia, sabendo o quanto {ele_ela} é {amado|amada} e {cuidado|cuidada}."
        val explicacao = "Na Fase 6, este espaço explicará a mensagem do versículo escolhido conectando o texto bíblico ao que {o_a} {nome} está vivendo agora, sem deixar {ele_ela} {sozinho|sozinha}."
        val fechamento = "Que a paz acompanhe cada passo {dele_dela} hoje."
        return montarMensagem(
            contexto = contexto,
            aberturaTemplate = abertura,
            explicacaoVersiculoTemplate = explicacao,
            fechamentoTemplate = fechamento
        )
    }
}
