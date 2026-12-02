package com.cleber.palavradodia.data.conteudo

import android.content.Context
import com.cleber.palavradodia.domain.Conteudo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Carrega (uma unica vez por processo) os trechos e mensagens de assets/conteudo.
 */
object ConteudoRepository {
    private val trava = Mutex()
    @Volatile private var cache: Conteudo? = null

    suspend fun carregar(context: Context): Conteudo {
        cache?.let { return it }
        return trava.withLock {
            cache ?: withContext(Dispatchers.IO) {
                val assets = context.applicationContext.assets
                val trechos = assets.open("conteudo/trechos.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                val mensagens = assets.open("conteudo/mensagens.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
                ConteudoParser.parse(trechos, mensagens)
            }.also { cache = it }
        }
    }
}
