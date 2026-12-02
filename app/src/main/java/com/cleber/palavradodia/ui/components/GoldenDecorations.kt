package com.cleber.palavradodia.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.ui.theme.LocalGoldColors

/** Filete dourado em gradiente, usado como detalhe de destaque. */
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
            .background(Brush.horizontalGradient(gold.gradiente))
    )
}

/** Estrela de quatro pontas (o "brilho" da identidade visual). */
@Composable
fun EstrelaBrilho(
    modifier: Modifier = Modifier,
    tamanho: Dp = 14.dp,
    cor: Color = LocalGoldColors.current.accent
) {
    Canvas(modifier = modifier.size(tamanho)) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension / 2
        val i = r * 0.22f
        val estrela = Path().apply {
            moveTo(c.x, c.y - r)
            quadraticTo(c.x + i, c.y - i, c.x + r, c.y)
            quadraticTo(c.x + i, c.y + i, c.x, c.y + r)
            quadraticTo(c.x - i, c.y + i, c.x - r, c.y)
            quadraticTo(c.x - i, c.y - i, c.x, c.y - r)
            close()
        }
        // halo luminoso que se dissolve (nao um disco chapado)
        drawCircle(
            brush = Brush.radialGradient(listOf(cor.copy(alpha = 0.35f), Color.Transparent), center = c, radius = r),
            radius = r,
            center = c
        )
        drawPath(estrela, cor)
    }
}

/** Ornamento horizontal: linhas douradas que somem nas pontas e uma estrela no centro. */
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
                .background(Brush.horizontalGradient(listOf(Color.Transparent, gold.accent.copy(alpha = 0.7f))))
        )
        EstrelaBrilho(tamanho = 14.dp)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(gold.accent.copy(alpha = 0.7f), Color.Transparent)))
        )
    }
}

/** Linha dourada sutil abaixo da barra superior, mais forte no centro. */
@Composable
fun GoldenTopBarDivider(
    modifier: Modifier = Modifier
) {
    val gold = LocalGoldColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, gold.accent.copy(alpha = 0.55f), Color.Transparent)
                )
            )
    )
}
