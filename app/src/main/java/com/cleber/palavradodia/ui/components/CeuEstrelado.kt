package com.cleber.palavradodia.ui.components

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import com.cleber.palavradodia.ui.theme.AmareloEstrela
import com.cleber.palavradodia.ui.theme.Amanhecer
import com.cleber.palavradodia.ui.theme.BrancoEstrela
import com.cleber.palavradodia.ui.theme.CeuManha
import com.cleber.palavradodia.ui.theme.LocalTemaEscuro
import com.cleber.palavradodia.ui.theme.NoiteAzul
import com.cleber.palavradodia.ui.theme.NoiteHorizonte
import com.cleber.palavradodia.ui.theme.NoiteNebulosa
import com.cleber.palavradodia.ui.theme.NoiteProfunda
import com.cleber.palavradodia.ui.theme.Ouro
import com.cleber.palavradodia.ui.theme.OuroEscuro
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val DOIS_PI = (2 * PI).toFloat()

private data class Estrela(
    val x: Float,          // 0..1 da largura
    val y: Float,          // 0..1 da altura
    val raio: Float,       // em px de referencia (multiplicado pela densidade)
    val fase: Float,
    val velocidade: Int,   // inteiro para o ciclo fechar sem "pulo"
    val cor: Color,
    val brilhoBase: Float,
    val comCruz: Boolean
)

private fun gerarEstrelas(quantidade: Int): List<Estrela> {
    val rnd = Random(20261202)
    return List(quantidade) { i ->
        val sorteio = rnd.nextFloat()
        val cor = when {
            sorteio < 0.10f -> AmareloEstrela
            sorteio < 0.18f -> Ouro
            else -> BrancoEstrela
        }
        val raio = 0.5f + rnd.nextFloat() * rnd.nextFloat() * 1.9f
        Estrela(
            x = rnd.nextFloat(),
            // mais estrelas no alto do ceu, menos perto do "horizonte"
            y = rnd.nextFloat() * rnd.nextFloat().coerceAtLeast(0.35f),
            raio = raio,
            fase = rnd.nextFloat() * DOIS_PI,
            velocidade = 1 + rnd.nextInt(3),
            cor = cor,
            brilhoBase = 0.45f + rnd.nextFloat() * 0.55f,
            comCruz = i % 23 == 0 && raio > 1.1f
        )
    }
}

/** true quando o usuario desligou as animacoes do sistema (acessibilidade). */
fun animacoesDoSistemaAtivas(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f

/**
 * Fundo vivo do app. Escuro: ceu estrelado com estrelas que cintilam, nevoa azulada e uma
 * estrela cadente de vez em quando. Claro: ceu de amanhecer com brilho dourado suave.
 * A animacao so redesenha o fundo (nao recompoe as telas) e para se o sistema pedir.
 */
@Composable
fun FundoCeu(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val escuro = LocalTemaEscuro.current
    val context = LocalContext.current
    val animar = remember { animacoesDoSistemaAtivas(context) }
    val estrelas = remember { gerarEstrelas(170) }

    val tempo: State<Float>
    val cadente: State<Float>
    if (animar) {
        val transicao = rememberInfiniteTransition(label = "ceu")
        tempo = transicao.animateFloat(
            initialValue = 0f,
            targetValue = DOIS_PI,
            animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
            label = "cintilar"
        )
        cadente = transicao.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
            label = "estrelaCadente"
        )
    } else {
        tempo = remember { mutableFloatStateOf(1f) }
        cadente = remember { mutableFloatStateOf(1f) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                if (escuro) desenharNoite(estrelas, tempo.value, cadente.value)
                else desenharAmanhecer(estrelas, tempo.value)
            },
        content = content
    )
}

private fun DrawScope.desenharNoite(estrelas: List<Estrela>, t: Float, cadente: Float) {
    val w = size.width
    val h = size.height

    drawRect(Brush.verticalGradient(0f to NoiteProfunda, 0.55f to NoiteAzul, 1f to NoiteHorizonte))
    // nevoa (nebulosa) no alto e brilho quente no horizonte
    drawCircle(
        brush = Brush.radialGradient(
            listOf(NoiteNebulosa.copy(alpha = 0.38f), Color.Transparent),
            center = Offset(w * 0.86f, h * 0.16f), radius = w * 0.75f
        ),
        radius = w * 0.75f, center = Offset(w * 0.86f, h * 0.16f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Ouro.copy(alpha = 0.10f), Color.Transparent),
            center = Offset(w * 0.2f, h * 1.05f), radius = w * 0.9f
        ),
        radius = w * 0.9f, center = Offset(w * 0.2f, h * 1.05f)
    )

    val d = density
    for (e in estrelas) {
        val alpha = (e.brilhoBase * (0.55f + 0.45f * sin(t * e.velocidade + e.fase))).coerceIn(0f, 1f)
        val c = Offset(e.x * w, e.y * h)
        val r = e.raio * d
        if (e.cor != BrancoEstrela || e.comCruz) {
            drawCircle(e.cor.copy(alpha = alpha * 0.22f), radius = r * 3.2f, center = c) // halo
        }
        drawCircle(e.cor.copy(alpha = alpha), radius = r, center = c)
        if (e.comCruz) {
            val braco = r * 5f * (0.7f + 0.3f * alpha)
            val corCruz = e.cor.copy(alpha = alpha * 0.7f)
            drawLine(corCruz, Offset(c.x - braco, c.y), Offset(c.x + braco, c.y), strokeWidth = d * 0.8f, cap = StrokeCap.Round)
            drawLine(corCruz, Offset(c.x, c.y - braco), Offset(c.x, c.y + braco), strokeWidth = d * 0.8f, cap = StrokeCap.Round)
        }
    }

    // estrela cadente: aparece nos primeiros 12% de cada ciclo
    if (cadente < 0.12f) {
        val q = cadente / 0.12f
        val inicio = Offset(w * 0.18f, h * 0.06f)
        val fim = Offset(w * 0.62f, h * 0.24f)
        val cabeca = Offset(inicio.x + (fim.x - inicio.x) * q, inicio.y + (fim.y - inicio.y) * q)
        val cauda = Offset(cabeca.x - (fim.x - inicio.x) * 0.25f, cabeca.y - (fim.y - inicio.y) * 0.25f)
        val opacidade = sin(q * PI.toFloat())
        drawLine(
            brush = Brush.linearGradient(
                listOf(Color.Transparent, BrancoEstrela.copy(alpha = 0.9f * opacidade)),
                start = cauda, end = cabeca
            ),
            start = cauda, end = cabeca, strokeWidth = d * 1.6f, cap = StrokeCap.Round
        )
        drawCircle(AmareloEstrela.copy(alpha = opacidade), radius = d * 1.8f, center = cabeca)
    }
}

private fun DrawScope.desenharAmanhecer(estrelas: List<Estrela>, t: Float) {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(0f to CeuManha, 0.6f to Amanhecer, 1f to Amanhecer))
    val pulso = 0.85f + 0.15f * sin(t)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Ouro.copy(alpha = 0.28f * pulso), Color.Transparent),
            center = Offset(w * 0.88f, h * 0.04f), radius = w * 0.8f
        ),
        radius = w * 0.8f, center = Offset(w * 0.88f, h * 0.04f)
    )
    // particulas de luz bem discretas (as "ultimas estrelas" da manha)
    val d = density
    for ((i, e) in estrelas.withIndex()) {
        if (i % 6 != 0) continue
        val alpha = 0.18f * (0.5f + 0.5f * sin(t * e.velocidade + e.fase))
        drawCircle(OuroEscuro.copy(alpha = alpha), radius = e.raio * d * 1.2f, center = Offset(e.x * w, e.y * h))
    }
}
