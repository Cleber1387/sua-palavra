package com.cleber.palavradodia.data.conteudo

import com.cleber.palavradodia.domain.Conteudo
import com.cleber.palavradodia.domain.ConteudoMensagens
import com.cleber.palavradodia.domain.Perfil
import com.cleber.palavradodia.domain.Trecho
import org.json.JSONArray
import org.json.JSONObject

/**
 * Converte os JSON de assets/conteudo (gerados por conteudo/ferramentas/exportar_para_app.py)
 * nos modelos do app. Separado do Android para poder ser testado no PC.
 */
object ConteudoParser {

    fun parse(trechosJson: String, mensagensJson: String): Conteudo {
        val raiz = JSONObject(trechosJson)
        val sentimentos = raiz.getJSONArray("sentimentos").strings()
        val temas = raiz.getJSONArray("temas").strings()
        val lista = raiz.getJSONArray("trechos")
        val trechos = List(lista.length()) { i ->
            val t = lista.getJSONObject(i)
            val notas = t.getJSONArray("n")
            Trecho(
                id = t.getString("id"),
                referencia = t.getString("ref"),
                texto = t.getString("texto"),
                notas = List(notas.length()) { notas.getInt(it) },
                tema = temas[t.getInt("t")],
                explicacao = if (t.has("x")) t.getString("x") else null
            )
        }
        return Conteudo(sentimentos, trechos, parseMensagens(JSONObject(mensagensJson)))
    }

    private fun parseMensagens(m: JSONObject): ConteudoMensagens {
        fun porPerfil(chave: String): Map<Perfil, List<String>> {
            val o = m.getJSONObject(chave)
            return Perfil.entries.associateWith { p -> o.optJSONArray(p.chave)?.strings().orEmpty() }
        }
        fun mapa(chave: String): Map<String, List<String>> {
            val o = m.optJSONObject(chave) ?: return emptyMap()
            return o.keys().asSequence().associateWith { k -> o.getJSONArray(k).strings() }
        }
        return ConteudoMensagens(
            aberturas = porPerfil("aberturas"),
            leitura = porPerfil("leitura"),
            acolhida = mapa("acolhida_sentimento").ifEmpty { mapa("por_sentimento") },
            explicacoesTema = mapa("explicacoes_tema"),
            fechamentos = porPerfil("fechamentos"),
            cvv = m.getJSONObject("cvv").getString("texto"),
            conselho = mapa("conselho_sentimento"),
            bencao = mapa("bencao_sentimento")
        )
    }

    private fun JSONArray.strings(): List<String> = List(length()) { getString(it) }
}
