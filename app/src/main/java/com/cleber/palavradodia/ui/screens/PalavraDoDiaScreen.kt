package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.R
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.MensagemContexto
import com.cleber.palavradodia.domain.MensagemPersonalizadaEngine
import com.cleber.palavradodia.domain.Sentimento
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.BotaoContorno
import com.cleber.palavradodia.ui.components.BotaoDourado
import com.cleber.palavradodia.ui.components.CartaoVidro
import com.cleber.palavradodia.ui.components.EstrelaBrilho
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.IconeAnimado
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.EstiloVersiculo
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/**
 * Tela da Palavra do Dia (visual final; o conteudo real entra na Fase 6:
 * motor de versiculos, explicacao personalizada e narracao).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PalavraDoDiaScreen(
    userName: String?,
    userGender: Genero,
    sentimentos: List<Sentimento>,
    onVoltarParaSentimentos: () -> Unit,
    onAbrirSobre: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalGoldColors.current
    val mensagemPrevia = remember(userName, userGender, sentimentos) {
        MensagemPersonalizadaEngine.montarPreviaFaseAtual(
            MensagemContexto(nome = userName, genero = userGender, sentimentos = sentimentos)
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(titulo = "Sua palavra", onVoltar = onVoltarParaSentimentos) {
                IconeAnimado(
                    estado = Unit,
                    descricao = "Sobre o aplicativo",
                    onClick = onAbrirSobre,
                    icone = { painterResource(R.drawable.ic_info) }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (sentimentos.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.entrada(0),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sentimentos.forEachIndexed { index, sentimento ->
                        Text(
                            text = "${index + 1}º ${sentimento.rotulo(userGender)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = gold.text,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(gold.vidro)
                                .border(1.dp, gold.bordaVidro, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            CartaoVidro(destaque = true, preenchimento = 24.dp, modifier = Modifier.entrada(1)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EstrelaBrilho(tamanho = 16.dp)
                    TextoDourado("Referência do versículo", MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = "O trecho bíblico escolhido para os seus sentimentos aparecerá aqui na Fase 6.",
                    style = EstiloVersiculo,
                    color = MaterialTheme.colorScheme.onSurface
                )
                GoldenOrnamentDivider()
            }

            CartaoVidro(modifier = Modifier.entrada(2)) {
                TextoDourado("Mensagem para você", MaterialTheme.typography.titleLarge)
                mensagemPrevia.paragrafos.forEach { paragrafo ->
                    Text(
                        text = paragrafo,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            BotaoDourado(
                texto = "Ouvir (em breve)",
                onClick = {},
                enabled = false,
                icone = painterResource(R.drawable.ic_volume),
                modifier = Modifier.fillMaxWidth().entrada(3)
            )
            BotaoContorno(
                texto = "Outro versículo (em breve)",
                onClick = {},
                enabled = false,
                icone = painterResource(R.drawable.ic_renovar),
                modifier = Modifier.fillMaxWidth().entrada(4)
            )
            BotaoContorno(
                texto = "Escolher outros sentimentos",
                onClick = onVoltarParaSentimentos,
                modifier = Modifier.fillMaxWidth().entrada(5)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PalavraDoDiaPreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu {
            PalavraDoDiaScreen(
                userName = "Maria",
                userGender = Genero.FEMININO,
                sentimentos = listOf(Sentimento.DOENTE, Sentimento.ANSIOSO, Sentimento.PREOCUPADO),
                onVoltarParaSentimentos = {},
                onAbrirSobre = {}
            )
        }
    }
}
