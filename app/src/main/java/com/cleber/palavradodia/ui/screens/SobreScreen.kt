package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.R
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.GoldenTopBarDivider
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/**
 * Tela Sobre com informacoes do aplicativo, creditos da Biblia e aviso de cuidado.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SobreScreen(
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalGoldColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(text = "Sobre") },
                    navigationIcon = {
                        IconButton(onClick = onVoltar) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = "Voltar"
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
            Text(
                text = "Palavra do Dia",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Versão 1.0 • Funciona 100% offline no seu aparelho.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            GoldenOrnamentDivider()

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                border = BorderStroke(1.dp, gold.accent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Texto bíblico",
                        style = MaterialTheme.typography.titleMedium,
                        color = gold.text
                    )
                    Text(
                        text = "Bíblia Livre Para Todos (BLPT)\n" +
                            "Autores: Diego Santos, Mario Sérgio e Marco Teles.\n" +
                            "Licença: Creative Commons Atribuição 3.0 Brasil (CC BY 3.0 BR).\n" +
                            "Fonte: ebible.org (porbr2018).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                border = BorderStroke(1.dp, gold.accent.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Aviso importante",
                        style = MaterialTheme.typography.titleMedium,
                        color = gold.text
                    )
                    Text(
                        text = "Este aplicativo oferece mensagens de conforto espiritual e reflexão. " +
                            "Ele não substitui acompanhamento médico ou psicológico profissional.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SobrePreview() {
    PalavraDoDiaTheme {
        SobreScreen(onVoltar = {})
    }
}
