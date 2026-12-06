package com.cleber.palavradodia.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import com.cleber.palavradodia.ui.components.BotaoContorno

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.cleber.palavradodia.narracao.InfoVoz
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.CartaoVidro
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.LinkDourado
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/**
 * Endereco publico do codigo-fonte (a GPL-3.0 pede que quem recebe o app saiba onde obte-lo).
 */
const val URL_CODIGO_FONTE = "https://github.com/Cleber1387/sua-palavra"

/**
 * Doacao por Pix (pedido do Cleber em 02/12/2026), so nas versoes distribuidas fora da Play Store:
 * la, gorjeta ao desenvolvedor precisa passar pelo faturamento da Google. Na versao da loja, use false.
 */
const val MOSTRAR_DOACAO = true
const val CHAVE_PIX = "cleber1387@gmail.com"

private fun copiarChavePix(contexto: Context) {
    val area = contexto.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    area.setPrimaryClip(ClipData.newPlainText("Chave Pix", CHAVE_PIX))
    // A partir do Android 13 o proprio sistema mostra a confirmacao da copia
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(contexto, "Chave Pix copiada. Obrigado!", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Tela Sobre com informacoes do aplicativo, creditos da Biblia e aviso de cuidado.
 */
@Composable
fun SobreScreen(
    onVoltar: () -> Unit,
    onAbrirPrivacidade: () -> Unit = {},
    onVerTutorial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Sobre", onVoltar = onVoltar) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(modifier = Modifier.entrada(0)) {
                TextoDourado("Sua Palavra", MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Versão 1.0.1 • Funciona 100% offline no seu aparelho.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinkDourado("Ver o tutorial de novo", onClick = onVerTutorial)
            }

            GoldenOrnamentDivider(modifier = Modifier.entrada(1))

            CartaoVidro(modifier = Modifier.entrada(2)) {
                TextoDourado("Texto bíblico", MaterialTheme.typography.titleLarge)
                Text(
                    text = "Bíblia Livre Para Todos (BLPT)\n" +
                        "Autores: Diego Santos, Mario Sérgio e Marco Teles.\n" +
                        "Licença: Creative Commons Atribuição 3.0 Brasil (CC BY 3.0 BR).\n" +
                        "Fonte: ebible.org (porbr2018).\n" +
                        "Alterações: correção de erros de digitação e de formatação.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CartaoVidro(modifier = Modifier.entrada(3)) {
                TextoDourado("Narração", MaterialTheme.typography.titleLarge)
                val contexto = LocalContext.current
                val voz = remember { InfoVoz.ler(contexto) }
                val descricaoVoz = voz?.let { "Voz neural offline \"${it.nome}\" (Piper, ${it.licenca})" } ?: "Voz neural offline (Piper)"
                Text(
                    text = "$descricaoVoz, executada com sherpa-onnx (Apache 2.0) e eSpeak NG (GPL-3.0) para a pronúncia.\n" +
                        "Se a voz neural não puder ser usada no aparelho, o app usa o leitor de voz do Android.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CartaoVidro(modifier = Modifier.entrada(4)) {
                TextoDourado("Aviso importante", MaterialTheme.typography.titleLarge)
                Text(
                    text = "Este aplicativo oferece mensagens de conforto espiritual e reflexão. " +
                        "Ele não substitui acompanhamento médico ou psicológico profissional.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CartaoVidro(modifier = Modifier.entrada(5)) {
                TextoDourado("Código aberto", MaterialTheme.typography.titleLarge)
                Text(
                    text = "Sua Palavra é software livre: você pode redistribuí-lo e modificá-lo sob os termos da " +
                        "GNU General Public License, versão 3 (GPL-3.0). Ele é distribuído sem nenhuma garantia. " +
                        "© 2026 Cleber Oliveira." +
                        if (URL_CODIGO_FONTE.isNotBlank()) "\nCódigo-fonte: $URL_CODIGO_FONTE" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CartaoVidro(modifier = Modifier.entrada(5)) {
                TextoDourado("Privacidade", MaterialTheme.typography.titleLarge)
                Text(
                    text = "O app funciona sem internet e não coleta nenhum dado. Seu nome e suas escolhas ficam só neste aparelho.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinkDourado("Ler a política de privacidade", onClick = onAbrirPrivacidade)
            }

            if (MOSTRAR_DOACAO) {
                CartaoVidro(modifier = Modifier.entrada(6)) {
                    TextoDourado("Apoie o Sua Palavra", MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Gostou do app? Se ele fez bem a você, considere fazer uma doação para ajudar a mantê-lo.\n" +
                            "Chave Pix (e-mail): $CHAVE_PIX",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val contexto = LocalContext.current
                    BotaoContorno(
                        texto = "Copiar chave Pix",
                        onClick = { copiarChavePix(contexto) },
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SobrePreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu { SobreScreen(onVoltar = {}) }
    }
}
