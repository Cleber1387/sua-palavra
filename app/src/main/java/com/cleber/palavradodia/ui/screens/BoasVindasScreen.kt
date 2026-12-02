package com.cleber.palavradodia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.R
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.ui.components.GoldenAccentLine
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.GoldenTopBarDivider
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

private const val MAX_NOME_CHARS = 40

/**
 * Tela de Boas-vindas (primeira abertura) e edicao do perfil (nome e genero).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoasVindasScreen(
    initialName: String?,
    initialGender: Genero?,
    isEditing: Boolean,
    onSalvarPerfil: (String, Genero) -> Unit,
    onVoltar: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var nome by rememberSaveable(initialName) { mutableStateOf(initialName.orEmpty()) }
    var generoSelecionadoName by rememberSaveable(initialGender) { mutableStateOf(initialGender?.name) }
    val generoSelecionado = Genero.porNome(generoSelecionadoName)
    val cadastroValido = nome.trim().isNotEmpty() && generoSelecionado != null
    val focusManager = LocalFocusManager.current

    val enviar = {
        val limpo = nome.trim()
        if (limpo.isNotEmpty() && generoSelecionado != null) {
            onSalvarPerfil(limpo, generoSelecionado)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (isEditing && onVoltar != null) {
                Column {
                    TopAppBar(
                        title = { Text(text = "Editar perfil") },
                        navigationIcon = {
                            IconButton(onClick = onVoltar) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_back),
                                    contentDescription = "Voltar"
                                )
                            }
                        }
                    )
                    GoldenTopBarDivider()
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GoldenAccentLine(modifier = Modifier.width(56.dp), thickness = 3.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isEditing) "Seu perfil" else "Bem-vindo ao Palavra do Dia",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            GoldenOrnamentDivider(modifier = Modifier.width(180.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isEditing) {
                    "Usamos seu nome e gênero para preparar saudações e reflexões personalizadas, tudo salvo só no aparelho."
                } else {
                    "Um espaço simples e offline para receber uma palavra bíblica e uma mensagem personalizada para o seu momento."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))

            OutlinedTextField(
                value = nome,
                onValueChange = { digitado ->
                    val semQuebra = digitado.replace("\n", "").replace("\r", "")
                    if (semQuebra.length <= MAX_NOME_CHARS) {
                        nome = semQuebra
                    }
                },
                label = { Text(text = "Seu nome") },
                placeholder = { Text(text = "Ex.: Maria") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (cadastroValido) {
                            enviar()
                        } else {
                            focusManager.clearFocus()
                        }
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Gênero (para personalizar as mensagens)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Genero.entries.forEach { opcao ->
                        val selecionado = generoSelecionado == opcao
                        GeneroOpcaoCard(
                            rotulo = opcao.rotulo,
                            selecionado = selecionado,
                            onClick = {
                                focusManager.clearFocus()
                                generoSelecionadoName = opcao.name
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = enviar,
                enabled = cadastroValido,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
            ) {
                Text(text = if (isEditing) "Salvar" else "Continuar")
            }
        }
    }
}

@Composable
private fun GeneroOpcaoCard(
    rotulo: String,
    selecionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .semantics { selected = selecionado }
            .clickable(
                role = Role.RadioButton,
                onClick = onClick
            ),
        shape = shape,
        color = if (selecionado) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (selecionado) 1.5.dp else 1.dp,
            color = if (selecionado) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Text(
            text = rotulo,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selecionado) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BoasVindasPreview() {
    PalavraDoDiaTheme {
        BoasVindasScreen(
            initialName = "Maria",
            initialGender = Genero.FEMININO,
            isEditing = false,
            onSalvarPerfil = { _, _ -> }
        )
    }
}
