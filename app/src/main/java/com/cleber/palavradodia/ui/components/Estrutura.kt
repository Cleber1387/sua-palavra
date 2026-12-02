package com.cleber.palavradodia.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.R
import com.cleber.palavradodia.ui.theme.LocalGoldColors

/**
 * Barra superior transparente (o ceu aparece por tras), com titulo dourado,
 * botao de voltar opcional e filete dourado embaixo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    onVoltar: (() -> Unit)? = null,
    acoes: @Composable RowScope.() -> Unit = {}
) {
    Column {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (onVoltar == null) EstrelaBrilho(tamanho = 16.dp)
                    TextoDourado(titulo, MaterialTheme.typography.titleLarge, maxLinhas = 1)
                }
            },
            navigationIcon = {
                if (onVoltar != null) {
                    IconeAnimado(
                        estado = Unit,
                        descricao = "Voltar",
                        onClick = onVoltar,
                        icone = { painterResource(R.drawable.ic_arrow_back) }
                    )
                }
            },
            actions = acoes,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            )
        )
        GoldenTopBarDivider()
    }
}

/**
 * Opcao selecionavel com animacao (sentimentos, genero): ao marcar, o fundo se enche de dourado,
 * o texto escurece, a opcao "pula" com efeito de mola e aparece o selo com a ordem.
 * [atenuado] = indisponivel (ex.: ja escolheu 3), fica translucida e nao responde.
 */
@Composable
fun OpcaoBrilhante(
    rotulo: String,
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selo: String? = null,
    atenuado: Boolean = false,
    papel: Role = Role.Checkbox,
    descricaoEstado: String? = null,
    centralizado: Boolean = false
) {
    val gold = LocalGoldColors.current
    val haptico = LocalHapticFeedback.current
    val interacao = remember { MutableInteractionSource() }
    val forma = RoundedCornerShape(18.dp)

    val preenchimento by animateFloatAsState(if (selecionado) 1f else 0f, tween(320), label = "preenchimento")
    val opacidade by animateFloatAsState(if (atenuado) 0.42f else 1f, tween(260), label = "atenuado")
    val pulo = remember { Animatable(1f) }
    LaunchedEffect(selecionado) {
        if (selecionado) {
            pulo.snapTo(0.9f)
            pulo.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }

    val corTexto = lerp(MaterialTheme.colorScheme.onSurface, gold.onGradiente, preenchimento)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 50.dp)
            .graphicsLayer { scaleX = pulo.value; scaleY = pulo.value; alpha = opacidade }
            .toqueElastico(interacao, 0.93f)
            .clip(forma)
            .background(gold.vidro)
            .drawBehind { drawRect(Brush.linearGradient(gold.gradiente), alpha = preenchimento) }
            .border(1.dp, lerp(gold.bordaVidro, gold.accent, preenchimento), forma)
            .semantics {
                selected = selecionado
                if (descricaoEstado != null) stateDescription = descricaoEstado
            }
            .clickable(interactionSource = interacao, indication = null, enabled = !atenuado, role = papel) {
                haptico.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (centralizado) Arrangement.Center else Arrangement.Start
        ) {
            AnimatedVisibility(
                visible = selecionado && selo != null,
                enter = fadeIn() + scaleIn(initialScale = 0.2f) + expandHorizontally(),
                exit = fadeOut() + scaleOut(targetScale = 0.2f) + shrinkHorizontally()
            ) {
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(22.dp)
                        .clip(RoundedCornerShape(50))
                        .background(gold.onGradiente),
                    contentAlignment = Alignment.Center
                ) {
                    Text(selo.orEmpty(), style = MaterialTheme.typography.labelMedium, color = gold.accent)
                }
            }
            Text(
                text = rotulo,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
                color = corTexto,
                textAlign = if (centralizado) TextAlign.Center else null
            )
        }
    }
}

/** Link discreto com icone (ex.: "Editar perfil"), com resposta ao toque. */
@Composable
fun LinkDourado(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icone: Int? = null
) {
    val gold = LocalGoldColors.current
    val interacao = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .toqueElastico(interacao, 0.92f)
            .clip(RoundedCornerShape(50))
            .clickable(interactionSource = interacao, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icone != null) {
            androidx.compose.material3.Icon(
                painter = painterResource(icone),
                contentDescription = null,
                tint = gold.accent,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = gold.text)
    }
}
