package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.R
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.MensagemContexto
import com.cleber.palavradodia.domain.MensagemPersonalizadaEngine
import com.cleber.palavradodia.domain.Sentimento
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.GoldenTopBarDivider
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/**
 * Esqueleto da tela da Palavra do Dia.
 * Motor de versiculos, explicacao personalizada do versiculo e narracao (TTS) serao conectados na Fase 6.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
            MensagemContexto(
                nome = userName,
                genero = userGender,
                sentimentos = sentimentos
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(text = "Sua palavra") },
                    navigationIcon = {
                        IconButton(onClick = onVoltarParaSentimentos) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = "Voltar"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onAbrirSobre) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_info),
                                contentDescription = "Sobre o aplicativo"
                            )
                        }
                    }
                )
                GoldenTopBarDivider()
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (sentimentos.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sentimentos.forEachIndexed { index, sentimento ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "${index + 1}º ${sentimento.rotulo(userGender)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                border = BorderStroke(1.5.dp, gold.accent.copy(alpha = 0.75f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Referência do versículo",
                        style = MaterialTheme.typography.titleMedium,
                        color = gold.text
                    )
                    GoldenOrnamentDivider()
                    Text(
                        text = "O trecho bíblico escolhido para os seus sentimentos aparecerá aqui na Fase 6.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                border = BorderStroke(1.dp, gold.accent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Mensagem para você",
                        style = MaterialTheme.typography.titleMedium,
                        color = gold.text
                    )
                    Text(
                        text = mensagemPrevia.textoCompleto,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Ouvir (em breve)")
            }

            OutlinedButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Outro versículo (em breve)")
            }

            OutlinedButton(
                onClick = onVoltarParaSentimentos,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Escolher outros sentimentos")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PalavraDoDiaPreview() {
    PalavraDoDiaTheme {
        PalavraDoDiaScreen(
            userName = "Maria",
            userGender = Genero.FEMININO,
            sentimentos = listOf(Sentimento.DOENTE, Sentimento.ANSIOSO, Sentimento.PREOCUPADO),
            onVoltarParaSentimentos = {},
            onAbrirSobre = {}
        )
    }
}
