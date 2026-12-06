package com.cleber.palavradodia.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.cleber.palavradodia.R
import com.cleber.palavradodia.compartilhar.CompartilharPalavra
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.ParteNarracao
import com.cleber.palavradodia.domain.Sentimento
import com.cleber.palavradodia.narracao.EstadoNarracao
import com.cleber.palavradodia.ui.PalavraUiState
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.BotaoContorno
import com.cleber.palavradodia.ui.components.BotaoDourado
import com.cleber.palavradodia.ui.components.CartaoVidro
import com.cleber.palavradodia.ui.components.EstrelaBrilho
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.IconeAnimado
import com.cleber.palavradodia.ui.components.LinkDourado
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.EstiloVersiculo
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/**
 * Tela da Palavra do Dia: o trecho biblico escolhido, a mensagem personalizada,
 * "Outro versiculo" e, nos dias pesados, a lembranca gentil do CVV.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PalavraDoDiaScreen(
    estado: PalavraUiState,
    userGender: Genero,
    sentimentos: List<Sentimento>,
    narracao: EstadoNarracao,
    onOuvir: () -> Unit,
    onOutroVersiculo: () -> Unit,
    onVoltarParaSentimentos: () -> Unit,
    onAbrirSobre: () -> Unit,
    onAbrirConfiguracoes: () -> Unit = {},
    onLerCapitulo: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val gold = LocalGoldColors.current
    val rolagem = rememberScrollState()
    // a cada novo versiculo, volta suavemente ao topo para ele aparecer inteiro
    LaunchedEffect(estado.trechoId) {
        if (estado.trechoId != null) rolagem.animateScrollTo(0)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            BarraSuperior(titulo = "Palavra de hoje", onVoltar = onVoltarParaSentimentos) {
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
                .verticalScroll(rolagem)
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

            // A cada novo trecho, o conteudo antigo sobe e some e o novo surge de baixo.
            AnimatedContent(
                targetState = estado,
                contentKey = { it.trechoId ?: it.erro ?: "carregando" },
                transitionSpec = {
                    (fadeIn(tween(500, delayMillis = 120)) + slideInVertically(tween(500, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                        (fadeOut(tween(220)) + slideOutVertically(tween(260)) { -it / 10 })
                },
                label = "trecho",
                modifier = Modifier.entrada(1)
            ) { atual ->
                when {
                    atual.trechoId != null -> ConteudoDaPalavra(atual, (narracao as? EstadoNarracao.Falando)?.parte)
                    atual.erro != null -> CartaoVidro {
                        Text(atual.erro, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    else -> Carregando()
                }
            }

            val falando = narracao is EstadoNarracao.Falando
            val preparando = narracao is EstadoNarracao.Preparando
            BotaoDourado(
                texto = when {
                    falando -> "Parar"
                    preparando -> "Preparando a voz…"
                    else -> "Ouvir"
                },
                onClick = onOuvir,
                enabled = estado.trechoId != null,
                icone = painterResource(if (falando || preparando) R.drawable.ic_parar else R.drawable.ic_volume),
                modifier = Modifier.fillMaxWidth().entrada(3)
            )
            AnimatedVisibility(visible = narracao is EstadoNarracao.Erro) {
                Text(
                    text = (narracao as? EstadoNarracao.Erro)?.mensagem.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            val contexto = LocalContext.current
            BotaoContorno(
                texto = "Compartilhar",
                onClick = {
                    if (estado.trechoId != null) CompartilharPalavra.compartilhar(contexto, estado.referencia, estado.texto)
                },
                enabled = estado.trechoId != null,
                icone = painterResource(R.drawable.ic_compartilhar),
                modifier = Modifier.fillMaxWidth().entrada(4)
            )
            BotaoContorno(
                texto = "Ler o capítulo inteiro",
                onClick = { estado.trechoId?.let(onLerCapitulo) },
                enabled = estado.trechoId != null,
                icone = painterResource(R.drawable.ic_livro),
                modifier = Modifier.fillMaxWidth().entrada(4)
            )
            BotaoContorno(
                texto = if (estado.erro != null) "Tentar de novo" else "Outro versículo",
                onClick = onOutroVersiculo,
                enabled = !estado.carregando,
                icone = painterResource(R.drawable.ic_renovar),
                modifier = Modifier.fillMaxWidth().entrada(4)
            )
            BotaoContorno(
                texto = "Escolher outros sentimentos",
                onClick = onVoltarParaSentimentos,
                modifier = Modifier.fillMaxWidth().entrada(5)
            )
            Text(
                text = "Texto bíblico: Bíblia Livre Para Todos (BLPT)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Estrela que pulsa enquanto a voz le aquele cartao. */
@Composable
private fun EstrelaLeitura(lendo: Boolean) {
    val pulso = rememberInfiniteTransition(label = "lendo")
    val escala by pulso.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "escalaLendo"
    )
    EstrelaBrilho(
        tamanho = 16.dp,
        modifier = Modifier.graphicsLayer {
            val e = if (lendo) escala else 1f
            scaleX = e
            scaleY = e
        }
    )
}

@Composable
private fun ConteudoDaPalavra(estado: PalavraUiState, lendo: ParteNarracao?) {
    val context = LocalContext.current
    val lendoVersiculo = lendo == ParteNarracao.REFERENCIA || lendo == ParteNarracao.VERSICULO
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        CartaoVidro(
            destaque = true,
            preenchimento = 24.dp,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EstrelaLeitura(lendoVersiculo)
                TextoDourado(estado.referencia, MaterialTheme.typography.titleLarge)
            }
            Text(text = estado.texto, style = EstiloVersiculo, color = MaterialTheme.colorScheme.onSurface)
            GoldenOrnamentDivider()
        }

        CartaoVidro(destaque = lendo == ParteNarracao.MENSAGEM) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EstrelaLeitura(lendo == ParteNarracao.MENSAGEM)
                TextoDourado("Mensagem para você", MaterialTheme.typography.titleLarge)
            }
            estado.paragrafos.forEach { paragrafo ->
                Text(
                    text = paragrafo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedVisibility(visible = estado.cvv != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            CartaoVidro(preenchimento = 16.dp) {
                Text(
                    text = estado.cvv.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinkDourado(
                    texto = "Ligar para o 188",
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:188".toUri())) }
                )
            }
        }
    }
}

@Composable
private fun Carregando() {
    val pulso = rememberInfiniteTransition(label = "carregando")
    val escala by pulso.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "escala"
    )
    CartaoVidro(destaque = true, modifier = Modifier.heightIn(min = 180.dp)) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                EstrelaBrilho(tamanho = 34.dp, modifier = Modifier.graphicsLayer { scaleX = escala; scaleY = escala })
                Text(
                    "Preparando a sua palavra…",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PalavraDoDiaPreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu {
            PalavraDoDiaScreen(
                estado = PalavraUiState(
                    carregando = false,
                    trechoId = "PSA 23:1-3",
                    referencia = "Salmos 23:1-3",
                    texto = "O SENHOR é meu pastor, nada me faltará. Ele me faz deitar em verdes pastos, e leva-me a águas tranquilas.",
                    paragrafos = listOf("Maria, Deus conhece cada detalhe do seu dia.", "Que a paz acompanhe você hoje."),
                    cvv = "Se o peso estiver grande demais, conversar ajuda. O CVV atende de graça, 24 horas, pelo telefone 188."
                ),
                userGender = Genero.FEMININO,
                sentimentos = listOf(Sentimento.TRISTE, Sentimento.ANSIOSO, Sentimento.PREOCUPADO),
                narracao = EstadoNarracao.Falando(ParteNarracao.VERSICULO),
                onOuvir = {},
                onOutroVersiculo = {},
                onVoltarParaSentimentos = {},
                onAbrirSobre = {}
            )
        }
    }
}
