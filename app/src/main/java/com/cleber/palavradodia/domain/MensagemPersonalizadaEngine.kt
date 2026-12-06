package com.cleber.palavradodia.domain

import kotlin.random.Random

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
    val fechamento: String,
    /** Cuidado para hoje: conselho ligado ao 2o ou 3o sentimento escolhido. */
    val cuidado: String = ""
) {
    val paragrafos: List<String>
        get() = listOf(abertura, leituraSentimentos, explicacaoVersiculo, cuidado, fechamento)
            .filter { it.isNotBlank() }

    val textoCompleto: String
        get() = paragrafos.joinToString(separator = "\n\n")
}

/** Resultado completo para a tela: mensagem, aviso do CVV e as chaves das frases usadas (historico). */
data class MensagemDoDia(
    val mensagem: MensagemMontada,
    val perfil: Perfil,
    val cvv: String?,
    val chavesUsadas: List<String>
)

/**
 * Sistema de personalizacao de mensagens por nome, genero (ele/ela, dele/dela, seu/sua etc.)
 * e sentimentos escolhidos, a partir dos textos de mensagens.json.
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
            g.flexionar(match.groupValues[1], match.groupValues[2])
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

    fun montarMensagem(
        contexto: MensagemContexto,
        aberturaTemplate: String,
        leituraTemplate: String,
        explicacaoVersiculoTemplate: String,
        fechamentoTemplate: String,
        cuidadoTemplate: String = ""
    ): MensagemMontada = MensagemMontada(
        abertura = aplicarMarcadores(aberturaTemplate, contexto),
        leituraSentimentos = aplicarMarcadores(leituraTemplate, contexto),
        explicacaoVersiculo = aplicarMarcadores(explicacaoVersiculoTemplate, contexto),
        fechamento = aplicarMarcadores(fechamentoTemplate, contexto),
        cuidado = aplicarMarcadores(cuidadoTemplate, contexto)
    )

    /**
     * Monta a mensagem do dia para um trecho, sorteando as frases e evitando as [recentes]
     * (chaves como "abertura:pesado:2"). Trechos da lista ouro usam a propria explicacao.
     */
    fun montarDoDia(
        contexto: MensagemContexto,
        conteudo: ConteudoMensagens,
        trecho: Trecho,
        recentes: Collection<String> = emptyList(),
        random: Random = Random.Default,
        /** Quando informado, evita frases presas a outro momento do dia ("esta noite" de manha etc.). */
        periodo: PeriodoDoDia? = null
    ): MensagemDoDia {
        val perfil = Perfil.de(contexto.sentimentos)
        val usadas = mutableListOf<String>()

        // recentes vem do mais antigo para o mais novo
        val posicao = recentes.withIndex().associate { (i, chave) -> chave to i }

        fun sortear(lista: List<String>?, prefixo: String): String {
            if (lista.isNullOrEmpty()) return ""
            // so frases que combinam com a hora (se nenhuma combinar, vale qualquer uma)
            val candidatos = lista.indices.filter { periodo == null || PeriodoDoDia.combina(lista[it], periodo) }
                .ifEmpty { lista.indices.toList() }
            val novos = candidatos.filter { "$prefixo:$it" !in posicao }
            // sem frase nova: usa a que foi usada ha mais tempo
            val i = if (novos.isNotEmpty()) novos.random(random) else candidatos.minBy { posicao.getValue("$prefixo:$it") }
            usadas += "$prefixo:$i"
            return lista[i]
        }

        val abertura = sortear(conteudo.aberturas[perfil], "abertura:${perfil.chave}")
        val leitura = sortear(conteudo.leitura[perfil], "leitura:${perfil.chave}")
        val primeiro = contexto.sentimentos.firstOrNull()?.id
        // a mensagem nasce dos sentimentos: acolhe o 1o, cuida de um dos outros dois e abencoa o 1o
        val acolhida = sortear(primeiro?.let { conteudo.acolhida[it] }, "acolhida:$primeiro")
        val explicacao = trecho.explicacao ?: sortear(conteudo.explicacoesTema[trecho.tema], "tema:${trecho.tema}")

        // entre o 2o e o 3o sentimento, cuida daquele cujos conselhos foram menos usados (empate: sorteio)
        fun usosRecentes(s: String) = conteudo.conselho[s].orEmpty().indices.count { "conselho:$s:$it" in posicao }
        val paraCuidar = contexto.sentimentos.drop(1).map { it.id }
            .filter { !conteudo.conselho[it].isNullOrEmpty() }
            .shuffled(random)
            .minByOrNull { usosRecentes(it) }
            ?: primeiro?.takeIf { !conteudo.conselho[it].isNullOrEmpty() }
        val cuidado = sortear(paraCuidar?.let { conteudo.conselho[it] }, "conselho:$paraCuidar")

        val bencoes = primeiro?.let { conteudo.bencao[it] }
        val fechamento = if (!bencoes.isNullOrEmpty() && random.nextBoolean()) {
            sortear(bencoes, "bencao:$primeiro")
        } else {
            sortear(conteudo.fechamentos[perfil], "fechamento:${perfil.chave}")
        }

        val mensagem = montarMensagem(
            contexto = contexto,
            aberturaTemplate = abertura,
            leituraTemplate = listOf(leitura, acolhida).filter { it.isNotBlank() }.joinToString(" "),
            explicacaoVersiculoTemplate = explicacao,
            fechamentoTemplate = fechamento,
            cuidadoTemplate = cuidado
        )
        return MensagemDoDia(
            mensagem = mensagem,
            perfil = perfil,
            cvv = if (perfil == Perfil.PESADO) conteudo.cvv else null,
            chavesUsadas = usadas
        )
    }
}
