package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.domain.PoliticaPrivacidade
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.CartaoVidro
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/** Politica de privacidade dentro do app (exigencia da Google Play). Texto em [PoliticaPrivacidade]. */
@Composable
fun PrivacidadeScreen(onVoltar: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Privacidade", onVoltar = onVoltar) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.entrada(0)) {
                TextoDourado("Política de privacidade", MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Atualizada em ${PoliticaPrivacidade.ATUALIZADA_EM}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            PoliticaPrivacidade.secoes.forEachIndexed { i, secao ->
                CartaoVidro(modifier = Modifier.entrada(1 + i.coerceAtMost(4))) {
                    TextoDourado(secao.titulo, MaterialTheme.typography.titleLarge)
                    Text(
                        text = secao.texto,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacidadePreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu { PrivacidadeScreen(onVoltar = {}) }
    }
}
