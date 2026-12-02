package com.cleber.palavradodia.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.R
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.BotaoDourado
import com.cleber.palavradodia.ui.components.EstrelaBrilho
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.LinkDourado
import com.cleber.palavradodia.ui.components.OpcaoBrilhante
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

private const val MAX_NOME_CHARS = 40

/**
 * Tela de Boas-vindas (primeira abertura) e edicao do perfil (nome e genero).
 */
@Composable
fun BoasVindasScreen(
    initialName: String?,
    initialGender: Genero?,
    isEditing: Boolean,
    onSalvarPerfil: (String, Genero) -> Unit,
    onVoltar: (() -> Unit)? = null,
    onAbrirPrivacidade: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var nome by rememberSaveable(initialName) { mutableStateOf(initialName.orEmpty()) }
    var generoSelecionadoName by rememberSaveable(initialGender) { mutableStateOf(initialGender?.name) }
    val generoSelecionado = Genero.porNome(generoSelecionadoName)
    val cadastroValido = nome.trim().isNotEmpty() && generoSelecionado != null
    val focusManager = LocalFocusManager.current
    val gold = LocalGoldColors.current

    val enviar = {
        val limpo = nome.trim()
        if (limpo.isNotEmpty() && generoSelecionado != null) onSalvarPerfil(limpo, generoSelecionado)
    }

    val pulso = rememberInfiniteTransition(label = "pulso")
    val escalaEstrela by pulso.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "escalaEstrela"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            if (isEditing && onVoltar != null) BarraSuperior(titulo = "Editar perfil", onVoltar = onVoltar)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EstrelaBrilho(
                tamanho = 46.dp,
                modifier = Modifier
                    .entrada(0)
                    .graphicsLayer { scaleX = escalaEstrela; scaleY = escalaEstrela; rotationZ = (escalaEstrela - 1f) * 90f }
            )
            Spacer(modifier = Modifier.height(18.dp))
            TextoDourado(
                texto = if (isEditing) "Seu perfil" else "Boas-vindas ao app\nSua Palavra",
                estilo = MaterialTheme.typography.displaySmall,
                alinhamento = TextAlign.Center,
                modifier = Modifier.entrada(1)
            )
            Spacer(modifier = Modifier.height(16.dp))
            GoldenOrnamentDivider(modifier = Modifier.width(200.dp).entrada(2))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isEditing) {
                    "Usamos seu nome e gênero para preparar saudações e reflexões personalizadas, tudo salvo só no aparelho."
                } else {
                    "Um momento de pausa para ouvir a Palavra de Deus e receber uma mensagem de paz feita para o seu dia."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.entrada(3)
            )
            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = nome,
                onValueChange = { digitado ->
                    val semQuebra = digitado.replace("\n", "").replace("\r", "")
                    if (semQuebra.length <= MAX_NOME_CHARS) nome = semQuebra
                },
                label = { Text("Seu nome") },
                placeholder = { Text("Ex.: Maria") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = gold.accent,
                    unfocusedBorderColor = gold.bordaVidro,
                    focusedLabelColor = gold.text,
                    cursorColor = gold.accent,
                    focusedContainerColor = gold.vidro,
                    unfocusedContainerColor = gold.vidro
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { if (cadastroValido) enviar() else focusManager.clearFocus() }
                ),
                modifier = Modifier.fillMaxWidth().entrada(4)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth().entrada(5),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Gênero (para personalizar as mensagens)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Genero.entries.forEach { opcao ->
                        OpcaoBrilhante(
                            rotulo = opcao.rotulo,
                            selecionado = generoSelecionado == opcao,
                            papel = Role.RadioButton,
                            centralizado = true,
                            onClick = {
                                focusManager.clearFocus()
                                generoSelecionadoName = opcao.name
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            BotaoDourado(
                texto = if (isEditing) "Salvar" else "Começar",
                onClick = enviar,
                enabled = cadastroValido,
                icone = painterResource(R.drawable.ic_seguir),
                modifier = Modifier.fillMaxWidth().entrada(6)
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Seus dados ficam só neste aparelho.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.entrada(7)
            )
            LinkDourado(
                texto = "Política de privacidade",
                onClick = onAbrirPrivacidade,
                modifier = Modifier.entrada(7)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BoasVindasPreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu {
            BoasVindasScreen(
                initialName = "Maria",
                initialGender = Genero.FEMININO,
                isEditing = false,
                onSalvarPerfil = { _, _ -> }
            )
        }
    }
}
