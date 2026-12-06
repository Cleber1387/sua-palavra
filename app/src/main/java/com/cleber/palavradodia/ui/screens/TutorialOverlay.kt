package com.cleber.palavradodia.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.R
import com.cleber.palavradodia.ui.components.BotaoDourado
import com.cleber.palavradodia.ui.components.CartaoVidro
import com.cleber.palavradodia.ui.components.EstrelaBrilho
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.LinkDourado
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme
import kotlinx.coroutines.launch

/** Um passo do tutorial: icone (null = estrela do app), titulo e explicacao curta. */
private data class PassoTutorial(val icone: Int?, val titulo: String, val texto: String)

private val PASSOS = listOf(
    PassoTutorial(
        null,
        "Como você está?",
        "Toque em 3 sentimentos que combinam com o seu dia. O primeiro que você marcar é o que mais guia a mensagem."
    ),
    PassoTutorial(
        R.drawable.ic_volume,
        "Receba a sua palavra",
        "Você recebe um versículo e uma mensagem feita para você. Toque em Ouvir para escutar a leitura, " +
            "ou em Outro versículo para receber mais um."
    ),
    PassoTutorial(
        R.drawable.ic_livro,
        "Compartilhe e vá mais fundo",
        "Compartilhar cria uma imagem do versículo para enviar a quem você quiser. " +
            "Ler o capítulo inteiro mostra o texto completo da Bíblia, com o seu versículo em destaque."
    ),
    PassoTutorial(
        R.drawable.ic_configuracoes,
        "Deixe do seu jeito",
        "Na engrenagem você ajusta o tamanho do texto e o tema, liga uma música suave para a leitura " +
            "e pode ativar um lembrete diário."
    )
)

/**
 * Tutorial curto mostrado por cima da tela inicial na primeira vez (e quando pedido em Sobre).
 * Quatro passos que se deslizam para o lado; "Pular" e o botao voltar encerram.
 */
@Composable
fun TutorialOverlay(onConcluir: () -> Unit, modifier: Modifier = Modifier) {
    val pager = rememberPagerState(pageCount = { PASSOS.size })
    val escopo = rememberCoroutineScope()
    val ultimo = pager.currentPage == PASSOS.lastIndex
    BackHandler(onBack = onConcluir)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            // segura os toques para nao irem para a tela de baixo
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center
    ) {
        CartaoVidro(destaque = true, modifier = Modifier.padding(horizontal = 22.dp).fillMaxWidth()) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth()) { pagina ->
                Passo(PASSOS[pagina], pagina)
            }
            Pontos(total = PASSOS.size, atual = pager.currentPage, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (!ultimo) LinkDourado("Pular", onClick = onConcluir) else Spacer(Modifier.width(1.dp))
                BotaoDourado(
                    texto = if (ultimo) "Começar" else "Próximo",
                    onClick = {
                        if (ultimo) onConcluir() else escopo.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    },
                    icone = painterResource(R.drawable.ic_seguir)
                )
            }
        }
    }
}

@Composable
private fun Passo(passo: PassoTutorial, indice: Int) {
    val gold = LocalGoldColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics(mergeDescendants = true) { contentDescription = "Passo ${indice + 1} de ${PASSOS.size}" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(gold.vidro)
                .border(1.dp, gold.bordaVidro, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (passo.icone == null) EstrelaBrilho(tamanho = 38.dp)
            else Icon(painterResource(passo.icone), contentDescription = null, tint = gold.accent, modifier = Modifier.size(36.dp))
        }
        TextoDourado(passo.titulo, MaterialTheme.typography.headlineSmall, alinhamento = TextAlign.Center)
        Text(
            passo.texto,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Pontos(total: Int, atual: Int, modifier: Modifier = Modifier) {
    val gold = LocalGoldColors.current
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { i ->
            val largura by animateDpAsState(if (i == atual) 22.dp else 8.dp, label = "ponto$i")
            val cor by animateColorAsState(
                if (i == atual) gold.accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                label = "corPonto$i"
            )
            Box(Modifier.height(8.dp).width(largura).clip(CircleShape).background(cor))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TutorialPreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu { TutorialOverlay(onConcluir = {}) }
    }
}
