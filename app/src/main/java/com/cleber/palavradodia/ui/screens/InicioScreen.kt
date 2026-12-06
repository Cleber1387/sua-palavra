package com.cleber.palavradodia.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cleber.palavradodia.R
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.SaudacaoHelper
import com.cleber.palavradodia.domain.Sentimento
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.BotaoDourado
import com.cleber.palavradodia.ui.components.EstrelaBrilho
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.IconeAnimado
import com.cleber.palavradodia.ui.components.LinkDourado
import com.cleber.palavradodia.ui.components.OpcaoBrilhante
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme
import java.time.LocalTime

/**
 * Tela Inicial: saudacao por horario, alternador de tema, as 20 opcoes de sentimentos
 * (exatamente 3, na ordem de escolha) e o botao para receber a palavra.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InicioScreen(
    userName: String?,
    userGender: Genero?,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onEditarNome: () -> Unit,
    onReceberPalavra: (List<Sentimento>) -> Unit,
    onAbrirSobre: () -> Unit,
    onAbrirConfiguracoes: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var horaAtual by remember { mutableStateOf(LocalTime.now()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) horaAtual = LocalTime.now()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var selecionadosRaw by rememberSaveable { mutableStateOf("") }
    val selecionados = remember(selecionadosRaw) { Sentimento.deserializar(selecionadosRaw) }
    val completo = selecionados.size == Sentimento.QUANTIDADE_EXATA
    val saudacao = remember(userName, horaAtual) { SaudacaoHelper.formatarSaudacao(userName, horaAtual) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(titulo = "Sua Palavra") {
                IconeAnimado(
                    estado = isDarkTheme,
                    descricao = if (isDarkTheme) "Mudar para tema claro" else "Mudar para tema escuro",
                    onClick = onToggleTheme,
                    icone = { escuro -> painterResource(if (escuro) R.drawable.ic_light_mode else R.drawable.ic_dark_mode) }
                )
                IconeAnimado(
                    estado = Unit,
                    descricao = "Configurações",
                    onClick = onAbrirConfiguracoes,
                    icone = { painterResource(R.drawable.ic_configuracoes) }
                )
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
                .padding(horizontal = 22.dp)
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(modifier = Modifier.entrada(0)) {
                    TextoDourado(saudacao, MaterialTheme.typography.headlineMedium)
                    LinkDourado("Editar perfil", onClick = onEditarNome, icone = R.drawable.ic_editar)
                }

                Text(
                    text = "Como você está se sentindo hoje?",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.entrada(1)
                )

                ContadorEstrelas(
                    escolhidos = selecionados.size,
                    onLimpar = { selecionadosRaw = "" },
                    modifier = Modifier.entrada(2)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Sentimento.entries.forEachIndexed { indice, sentimento ->
                        val ordem = selecionados.indexOf(sentimento) + 1
                        val estaSelecionado = ordem > 0
                        OpcaoBrilhante(
                            rotulo = sentimento.rotulo(userGender),
                            selecionado = estaSelecionado,
                            selo = if (estaSelecionado) ordem.toString() else null,
                            atenuado = completo && !estaSelecionado,
                            descricaoEstado = if (estaSelecionado) "${ordem}º selecionado" else "Não selecionado",
                            onClick = {
                                selecionadosRaw = Sentimento.serializar(Sentimento.alternarSelecao(selecionados, sentimento))
                            },
                            modifier = Modifier.entrada(3 + indice / 3) // 20 opcoes: entram de 3 em 3
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            BotaoDourado(
                texto = "Receber minha palavra",
                onClick = { onReceberPalavra(selecionados) },
                enabled = completo,
                icone = painterResource(R.drawable.ic_seguir),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .entrada(10)
            )
        }
    }
}

/** Tres estrelas que se acendem conforme os sentimentos sao escolhidos, com texto animado. */
@Composable
private fun ContadorEstrelas(escolhidos: Int, onLimpar: () -> Unit, modifier: Modifier = Modifier) {
    val gold = LocalGoldColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(Sentimento.QUANTIDADE_EXATA) { i ->
                val acesa = i < escolhidos
                val escala by animateFloatAsState(if (acesa) 1.25f else 0.85f, tween(300), label = "estrela$i")
                EstrelaBrilho(
                    tamanho = 18.dp,
                    cor = if (acesa) gold.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    modifier = Modifier.graphicsLayer { scaleX = escala; scaleY = escala }
                )
            }
            AnimatedContent(
                targetState = escolhidos,
                transitionSpec = {
                    (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                },
                label = "contador"
            ) { n ->
                Text(
                    text = when (n) {
                        3 -> "Pronto! Toque em receber"
                        else -> "Escolha ${3 - n} ${if (3 - n == 1) "sentimento" else "sentimentos"}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (n == 3) gold.text else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
        AnimatedVisibility(visible = escolhidos > 0, enter = fadeIn(), exit = fadeOut()) {
            LinkDourado("Limpar", onClick = onLimpar)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InicioPreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu {
            InicioScreen(
                userName = "Maria",
                userGender = Genero.FEMININO,
                isDarkTheme = true,
                onToggleTheme = {},
                onEditarNome = {},
                onReceberPalavra = {},
                onAbrirSobre = {}
            )
        }
    }
}
