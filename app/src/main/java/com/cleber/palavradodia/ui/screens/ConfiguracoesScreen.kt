package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.data.preferences.ThemeMode
import com.cleber.palavradodia.domain.TamanhoTexto
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.CartaoVidro
import com.cleber.palavradodia.ui.components.EstrelaBrilho
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.OpcaoBrilhante
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.EstiloVersiculo
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/**
 * Configuracoes: tamanho do texto (acessibilidade) e tema. As mudancas valem na hora para o app inteiro
 * e o exemplo abaixo mostra como o texto vai ficar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfiguracoesScreen(
    tamanhoTexto: TamanhoTexto,
    tema: ThemeMode,
    onTamanhoTexto: (TamanhoTexto) -> Unit,
    onTema: (ThemeMode) -> Unit,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Configurações", onVoltar = onVoltar) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            CartaoVidro(modifier = Modifier.entrada(0)) {
                TextoDourado("Tamanho do texto", MaterialTheme.typography.titleLarge)
                Text(
                    "Deixe as letras do jeito mais confortável para você ler.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TamanhoTexto.entries.forEach { opcao ->
                        OpcaoBrilhante(
                            rotulo = opcao.rotulo,
                            selecionado = opcao == tamanhoTexto,
                            papel = Role.RadioButton,
                            onClick = { onTamanhoTexto(opcao) }
                        )
                    }
                }
            }

            // Exemplo ao vivo: ja usa o tamanho escolhido
            CartaoVidro(destaque = true, modifier = Modifier.entrada(1)) {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    EstrelaBrilho(tamanho = 16.dp)
                    TextoDourado("Exemplo: Salmos 23:1", MaterialTheme.typography.titleMedium)
                }
                Text(
                    "O Senhor é meu pastor, nada me faltará.",
                    style = EstiloVersiculo,
                    color = MaterialTheme.colorScheme.onSurface
                )
                GoldenOrnamentDivider()
                Text(
                    "Assim ficam as mensagens: Deus cuida de cada detalhe do seu dia.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CartaoVidro(modifier = Modifier.entrada(2)) {
                TextoDourado("Tema", MaterialTheme.typography.titleLarge)
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        ThemeMode.DARK to "Escuro (céu estrelado)",
                        ThemeMode.LIGHT to "Claro (amanhecer)",
                        ThemeMode.SYSTEM to "Igual ao celular"
                    ).forEach { (modo, rotulo) ->
                        OpcaoBrilhante(
                            rotulo = rotulo,
                            selecionado = modo == tema,
                            papel = Role.RadioButton,
                            onClick = { onTema(modo) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfiguracoesPreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu {
            ConfiguracoesScreen(TamanhoTexto.PADRAO, ThemeMode.DARK, {}, {}, {})
        }
    }
}
