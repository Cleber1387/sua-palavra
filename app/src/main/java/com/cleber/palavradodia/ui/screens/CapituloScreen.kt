package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.cleber.palavradodia.data.conteudo.BibliaRepository
import com.cleber.palavradodia.domain.LivroBiblia
import com.cleber.palavradodia.domain.ReferenciaTrecho
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.theme.LocalGoldColors

/**
 * Capitulo inteiro do trecho do dia (opcional, pelo botao "Ler o capitulo inteiro").
 * Os versiculos do trecho aparecem destacados em dourado e a tela ja abre neles.
 */
@Composable
fun CapituloScreen(
    trechoId: String,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gold = LocalGoldColors.current
    val referencia = remember(trechoId) { ReferenciaTrecho.deId(trechoId) }
    var livro by remember { mutableStateOf<LivroBiblia?>(null) }
    var erro by remember { mutableStateOf(false) }
    val lista = rememberLazyListState()

    LaunchedEffect(referencia) {
        if (referencia == null) { erro = true; return@LaunchedEffect }
        livro = runCatching { BibliaRepository.livro(context, referencia.livro) }.getOrNull()
        erro = livro == null
    }

    val versiculos = referencia?.let { ref -> livro?.capitulos?.getOrNull(ref.capitulo - 1) }.orEmpty()
    // primeiro item e o titulo; o versiculo N fica no item N
    LaunchedEffect(versiculos.size) {
        if (versiculos.isNotEmpty() && referencia != null) {
            lista.animateScrollToItem((referencia.inicio - 1).coerceAtLeast(0))
        }
    }

    val titulo = if (livro != null && referencia != null) "${livro!!.nome} ${referencia.capitulo}" else "Capítulo"
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = titulo, onVoltar = onVoltar) }
    ) { innerPadding ->
        when {
            erro -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text(
                    "Não foi possível abrir este capítulo.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            versiculos.isEmpty() -> Unit
            else -> LazyColumn(
                state = lista,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    TextoDourado(titulo, MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 10.dp))
                }
                itemsIndexed(versiculos) { i, texto ->
                    val numero = i + 1
                    if (texto.isBlank()) return@itemsIndexed
                    val destaque = referencia!!.contem(numero)
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = gold.text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 0.7.em,
                                    baselineShift = BaselineShift.Superscript
                                )
                            ) { append("$numero ") }
                            append(texto)
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (destaque) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (destaque) Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(gold.vidro)
                                    .border(1.dp, gold.accent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                else Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                    )
                }
                item {
                    Text(
                        "Texto bíblico: Bíblia Livre Para Todos (BLPT)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    )
                }
            }
        }
    }
}
