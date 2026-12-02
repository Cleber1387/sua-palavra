package com.cleber.palavradodia.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * A politica de privacidade precisa estar no app E num endereco publico (Play Console).
 * Este teste gera docs/privacidade.html a partir do mesmo texto do app; se a pagina estiver
 * desatualizada, ele a reescreve e falha, pedindo para conferir e fazer commit.
 */
class PoliticaPrivacidadeTest {

    private fun esc(t: String) = t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private fun html(): String = buildString {
        appendLine("<!doctype html>")
        appendLine("<html lang=\"pt-BR\">")
        appendLine("<head>")
        appendLine("<meta charset=\"utf-8\">")
        appendLine("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
        appendLine("<title>Política de privacidade · Sua Palavra</title>")
        appendLine("<style>")
        appendLine("body{margin:0;background:#060B1E;color:#F8F6EE;font:17px/1.6 system-ui,sans-serif}")
        appendLine("main{max-width:720px;margin:0 auto;padding:40px 22px 60px}")
        appendLine("h1,h2{font-family:Georgia,serif;color:#E6BE5A}h1{margin:0 0 4px}h2{margin:28px 0 6px;font-size:1.2em}")
        appendLine(".data{color:#C8CFE8;margin:0 0 20px}p{margin:0;color:#E4E7F3}")
        appendLine("</style>")
        appendLine("</head>")
        appendLine("<body><main>")
        appendLine("<h1>Política de privacidade — Sua Palavra</h1>")
        appendLine("<p class=\"data\">Atualizada em ${esc(PoliticaPrivacidade.ATUALIZADA_EM)}</p>")
        PoliticaPrivacidade.secoes.forEach {
            appendLine("<h2>${esc(it.titulo)}</h2>")
            appendLine("<p>${esc(it.texto)}</p>")
        }
        appendLine("</main></body>")
        appendLine("</html>")
    }

    @Test
    fun `pagina publica da politica bate com o texto do app`() {
        val arquivo = File("../docs/privacidade.html")
        val esperado = html()
        val atual = if (arquivo.exists()) arquivo.readText() else ""
        if (atual != esperado) {
            arquivo.parentFile.mkdirs()
            arquivo.writeText(esperado)
        }
        assertEquals("docs/privacidade.html estava desatualizada e foi regenerada; confira e faça commit", esperado, atual)
    }

    @Test
    fun `politica cobre os pontos exigidos pela Play Store`() {
        val texto = PoliticaPrivacidade.secoes.joinToString(" ") { it.titulo + " " + it.texto }
        for (ponto in listOf("não coletamos", "não enviamos", "compartilhamos", "apagar", "contato", "Crianças")) {
            assertTrue("faltou: $ponto", texto.contains(ponto, ignoreCase = true))
        }
    }
}
