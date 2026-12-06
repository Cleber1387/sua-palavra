package com.cleber.palavradodia.data.conteudo

import android.content.Context
import com.cleber.palavradodia.domain.LivroBiblia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Le um livro da Biblia de assets/biblia/<LIVRO>.json so quando o usuario pede o capitulo inteiro
 * (a Biblia toda tem ~3,9 MB; carregar so o livro e rapido e economiza memoria).
 */
object BibliaRepository {
    private val cache = mutableMapOf<String, LivroBiblia>()

    suspend fun livro(context: Context, id: String): LivroBiblia {
        synchronized(cache) { cache[id] }?.let { return it }
        val texto = withContext(Dispatchers.IO) {
            context.applicationContext.assets.open("biblia/$id.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        return parse(texto).also { synchronized(cache) { cache[id] = it } }
    }

    fun parse(json: String): LivroBiblia {
        val raiz = JSONObject(json)
        val caps = raiz.getJSONArray("capitulos")
        val capitulos = (0 until caps.length()).map { c ->
            val versos = caps.getJSONArray(c)
            (0 until versos.length()).map { versos.getString(it) }
        }
        return LivroBiblia(raiz.getString("nome"), capitulos)
    }
}
