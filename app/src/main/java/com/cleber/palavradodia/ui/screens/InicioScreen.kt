package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cleber.palavradodia.R
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.SaudacaoHelper
import com.cleber.palavradodia.domain.Sentimento
import com.cleber.palavradodia.ui.components.GoldenAccentLine
import com.cleber.palavradodia.ui.components.GoldenTopBarDivider
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme
import java.time.LocalTime

/**
 * Tela Inicial do aplicativo.
 * Exibe saudacao por horario, alternador de tema, as 11 opcoes de sentimentos
 * (exigindo exatamente 3 selecionados) e o botao para receber a palavra.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InicioScreen(
    userName: String?,
    userGender: Genero?,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onEditarNome: () -> Unit,
    onReceberPalavra: (List<Sentimento>) -> Unit,
    onAbrirSobre: () -> Unit,
    modifier: Modifier = Modifier
) {
    var horaAtual by remember { mutableStateOf(LocalTime.now()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                horaAtual = LocalTime.now()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var selecionadosRaw by rememberSaveable { mutableStateOf("") }
    val selecionados = remember(selecionadosRaw) {
        Sentimento.deserializar(selecionadosRaw)
    }
    val completo = selecionados.size == Sentimento.QUANTIDADE_EXATA
    val gold = LocalGoldColors.current

    val saudacao = remember(userName, horaAtual) {
        SaudacaoHelper.formatarSaudacao(userName, horaAtual)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(gold.accent)
                            )
                            Text(text = "Palavra do Dia")
                        }
                    },
                    actions = {
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                painter = painterResource(
                                    id = if (isDarkTheme) R.drawable.ic_light_mode else R.drawable.ic_dark_mode
                                ),
                                contentDescription = if (isDarkTheme) {
                                    "Mudar para tema claro"
                                } else {
                                    "Mudar para tema escuro"
                                }
                            )
                        }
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = saudacao,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GoldenAccentLine(modifier = Modifier.width(36.dp), thickness = 3.dp)
                        TextButton(
                            onClick = onEditarNome,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Editar perfil",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Text(
                    text = "Como você está se sentindo hoje?",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (completo) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (completo) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Text(
                            text = if (completo) {
                                "3 de 3 escolhidos • Pronto!"
                            } else {
                                "Escolha exatamente 3 (${selecionados.size}/3)"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (completo) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (completo) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    if (selecionados.isNotEmpty()) {
                        TextButton(
                            onClick = { selecionadosRaw = "" },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Limpar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Sentimento.entries.forEach { sentimento ->
                        val ordem = selecionados.indexOf(sentimento) + 1
                        val estaSelecionado = ordem > 0
                        val bloqueado = completo && !estaSelecionado

                        SentimentoChip(
                            rotulo = sentimento.rotulo(userGender),
                            ordem = ordem,
                            selecionado = estaSelecionado,
                            atenuado = bloqueado,
                            onClick = {
                                val atualizado = Sentimento.alternarSelecao(selecionados, sentimento)
                                selecionadosRaw = Sentimento.serializar(atualizado)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            Button(
                onClick = { onReceberPalavra(selecionados) },
                enabled = completo,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
            ) {
                Text(
                    text = "Receber minha palavra",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun SentimentoChip(
    rotulo: String,
    ordem: Int,
    selecionado: Boolean,
    atenuado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val descricaoEstado = if (selecionado) {
        "${ordem}º selecionado"
    } else {
        "Não selecionado"
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .alpha(if (atenuado) 0.58f else 1f)
            .clip(shape)
            .semantics {
                selected = selecionado
                stateDescription = descricaoEstado
            }
            .clickable(
                enabled = !atenuado,
                role = Role.Checkbox,
                onClick = onClick
            ),
        shape = shape,
        color = if (selecionado) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (selecionado) 1.5.dp else 1.dp,
            color = if (selecionado) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selecionado) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ordem.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Text(
                text = rotulo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selecionado) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InicioPreview() {
    PalavraDoDiaTheme {
        InicioScreen(
            userName = "Maria",
            userGender = Genero.FEMININO,
            isDarkTheme = false,
            onToggleTheme = {},
            onEditarNome = {},
            onReceberPalavra = {},
            onAbrirSobre = {}
        )
    }
}
