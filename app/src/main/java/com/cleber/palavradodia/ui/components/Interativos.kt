package com.cleber.palavradodia.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import kotlinx.coroutines.delay

/** Encolhe um pouco enquanto o dedo pressiona e volta com efeito de mola ao soltar. */
fun Modifier.toqueElastico(interactionSource: MutableInteractionSource, escalaPressionado: Float = 0.95f): Modifier =
    composed {
        val pressionado by interactionSource.collectIsPressedAsState()
        val escala by animateFloatAsState(
            targetValue = if (pressionado) escalaPressionado else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "toqueElastico"
        )
        graphicsLayer { scaleX = escala; scaleY = escala }
    }

/**
 * Entrada suave e escalonada: o elemento sobe e aparece. [ordem] define o atraso (cascata).
 * Respeita a preferencia do sistema de desligar animacoes.
 */
fun Modifier.entrada(ordem: Int = 0, deslocamento: Dp = 28.dp): Modifier = composed {
    val context = LocalContext.current
    val animar = remember { animacoesDoSistemaAtivas(context) }
    val progresso = remember { Animatable(if (animar) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animar) {
            delay(70L * ordem)
            progresso.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
        }
    }
    graphicsLayer {
        alpha = progresso.value
        translationY = (1f - progresso.value) * deslocamento.toPx()
    }
}

/** Texto pintado com o gradiente dourado (titulos e destaques). */
@Composable
fun TextoDourado(
    texto: String,
    estilo: TextStyle,
    modifier: Modifier = Modifier,
    alinhamento: TextAlign? = null,
    maxLinhas: Int = Int.MAX_VALUE
) {
    Text(
        text = texto,
        style = estilo.copy(brush = LocalGoldColors.current.brushTexto),
        textAlign = alinhamento,
        maxLines = maxLinhas,
        overflow = if (maxLinhas == Int.MAX_VALUE) androidx.compose.ui.text.style.TextOverflow.Clip
        else androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Botao principal: gradiente dourado, brilho que atravessa o botao de tempos em tempos,
 * mola ao tocar e vibracao leve. Desabilitado, vira um contorno discreto.
 */
@Composable
fun BotaoDourado(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icone: Painter? = null
) {
    val gold = LocalGoldColors.current
    val haptico = LocalHapticFeedback.current
    val interacao = remember { MutableInteractionSource() }
    val forma = RoundedCornerShape(50)
    val opacidadeAtivo by animateFloatAsState(if (enabled) 1f else 0f, tween(350), label = "ativo")

    val brilho = rememberInfiniteTransition(label = "brilho")
    val posicaoBrilho by brilho.animateFloat(
        initialValue = -0.6f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
        label = "posicaoBrilho"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .toqueElastico(interacao)
            .clip(forma)
            .background(gold.vidro)
            .border(1.dp, gold.bordaVidro, forma)
            .drawWithContent {
                // camada dourada aparece/desaparece suavemente conforme o botao habilita
                drawRect(brush = Brush.linearGradient(gold.gradiente), alpha = opacidadeAtivo)
                if (enabled && posicaoBrilho in 0f..1.6f) {
                    val x = size.width * posicaoBrilho
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.35f), Color.Transparent),
                            start = Offset(x - size.width * 0.25f, 0f),
                            end = Offset(x, size.height)
                        )
                    )
                }
                drawContent()
            }
            .clickable(
                interactionSource = interacao,
                indication = null,
                enabled = enabled,
                role = Role.Button
            ) {
                haptico.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        val corTexto = if (enabled) gold.onGradiente else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (icone != null) {
                Icon(painter = icone, contentDescription = null, tint = corTexto, modifier = Modifier.size(22.dp))
            }
            Text(text = texto, style = MaterialTheme.typography.labelLarge, color = corTexto)
        }
    }
}

/** Botao secundario: contorno dourado sobre vidro, com a mesma resposta ao toque. */
@Composable
fun BotaoContorno(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icone: Painter? = null
) {
    val gold = LocalGoldColors.current
    val haptico = LocalHapticFeedback.current
    val interacao = remember { MutableInteractionSource() }
    val forma = RoundedCornerShape(50)
    val cor = MaterialTheme.colorScheme.onBackground.copy(alpha = if (enabled) 1f else 0.45f)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .toqueElastico(interacao)
            .clip(forma)
            .background(gold.vidro)
            .border(1.dp, gold.accent.copy(alpha = if (enabled) 0.7f else 0.25f), forma)
            .clickable(interactionSource = interacao, indication = null, enabled = enabled, role = Role.Button) {
                haptico.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (icone != null) {
                Icon(painter = icone, contentDescription = null, tint = gold.accent, modifier = Modifier.size(20.dp))
            }
            Text(text = texto, style = MaterialTheme.typography.labelLarge, color = cor)
        }
    }
}

/**
 * Cartao de "vidro" sobre o ceu: fundo translucido, borda dourada fina e cantos bem arredondados.
 * Com [destaque], a borda vira um gradiente dourado.
 */
@Composable
fun CartaoVidro(
    modifier: Modifier = Modifier,
    destaque: Boolean = false,
    forma: Shape = RoundedCornerShape(26.dp),
    preenchimento: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val gold = LocalGoldColors.current
    val borda = if (destaque) BorderStroke(1.5.dp, gold.brush) else BorderStroke(1.dp, gold.bordaVidro)
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(forma)
                .background(gold.vidro)
                .border(borda, forma)
                .padding(preenchimento),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

/**
 * Icone que troca com giro e escala (ex.: sol <-> lua do alternador de tema).
 * [estado] decide qual icone mostrar; [icone] devolve o desenho para cada estado.
 */
@Composable
fun <T> IconeAnimado(
    estado: T,
    descricao: String,
    onClick: () -> Unit,
    icone: @Composable (T) -> Painter,
    modifier: Modifier = Modifier
) {
    val interacao = remember { MutableInteractionSource() }
    val haptico = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .size(48.dp)
            .toqueElastico(interacao, 0.85f)
            .clip(RoundedCornerShape(50))
            .clickable(interactionSource = interacao, indication = null, role = Role.Button) {
                haptico.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = estado,
            transitionSpec = {
                (fadeIn(tween(320)) + scaleIn(tween(420), initialScale = 0.3f)) togetherWith
                    (fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.3f))
            },
            label = "iconeAnimado"
        ) { alvo ->
            val giro = remember { Animatable(-120f) }
            LaunchedEffect(Unit) { giro.animateTo(0f, tween(480, easing = FastOutSlowInEasing)) }
            Icon(
                painter = icone(alvo),
                contentDescription = descricao,
                tint = LocalGoldColors.current.accent,
                modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = giro.value }
            )
        }
    }
}

/** Selo redondo dourado (ex.: ordem 1, 2, 3 dos sentimentos). */
@Composable
fun SeloDourado(texto: String, modifier: Modifier = Modifier, tamanho: Dp = 24.dp) {
    val gold = LocalGoldColors.current
    Box(
        modifier = modifier
            .size(tamanho)
            .clip(RoundedCornerShape(50))
            .background(Brush.linearGradient(gold.gradiente)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelMedium, color = gold.onGradiente)
    }
}
