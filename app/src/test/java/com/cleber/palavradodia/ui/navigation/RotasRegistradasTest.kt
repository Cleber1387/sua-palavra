package com.cleber.palavradodia.ui.navigation

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Toda rota declarada em [Routes] precisa ter uma tela registrada no NavHost (MainActivity).
 * Sem isso, tocar no botao que leva a ela fecha o app (aconteceu com Configuracoes em 02/12/2026).
 */
class RotasRegistradasTest {

    @Test
    fun `toda rota tem composable no NavHost`() {
        val rotas = File("src/main/java/com/cleber/palavradodia/ui/navigation/Routes.kt").readText()
        val main = File("src/main/java/com/cleber/palavradodia/MainActivity.kt").readText()
        val nomes = Regex("""const val (\w+) =""").findAll(rotas).map { it.groupValues[1] }
            .filterNot { it.startsWith("ARG_") }
            .map { if (it.endsWith("_PATTERN")) it else it }
            .toList()
        assertTrue("nenhuma rota encontrada", nomes.isNotEmpty())
        for (nome in nomes) {
            val registrada = main.contains("composable(Routes.$nome)") || main.contains("route = Routes.$nome")
            assertTrue("rota Routes.$nome sem tela registrada no NavHost", registrada)
        }
    }
}
