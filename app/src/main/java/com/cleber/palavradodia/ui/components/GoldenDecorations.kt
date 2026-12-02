package com.cleber.palavradodia.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.ui.theme.LocalGoldColors

/**
 * Filete dourado sutil usado como detalhe visual de destaque.
 */
@Composable
fun GoldenAccentLine(
    modifier: Modifier = Modifier,
    thickness: Dp = 2.dp
) {
    val gold = LocalGoldColors.current
    Box(
        modifier = modifier
            .height(thickness)
            .clip(RoundedCornerShape(50))
            .background(gold.accent)
    )
}

/**
 * Ornamento horizontal simples com ponto central dourado para separar cabecalhos ou secoes.
 */
@Composable
fun GoldenOrnamentDivider(
    modifier: Modifier = Modifier
) {
    val gold = LocalGoldColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(gold.accent.copy(alpha = 0.45f))
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(gold.accent)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(gold.accent.copy(alpha = 0.45f))
        )
    }
}

/**
 * Linha dourada sutil abaixo da barra superior como assinatura visual do app.
 */
@Composable
fun GoldenTopBarDivider(
    modifier: Modifier = Modifier
) {
    val gold = LocalGoldColors.current
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = gold.accent.copy(alpha = 0.4f)
    )
}
