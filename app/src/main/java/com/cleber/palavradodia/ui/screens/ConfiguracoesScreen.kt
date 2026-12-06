package com.cleber.palavradodia.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.ContextCompat
import com.cleber.palavradodia.domain.Lembrete
import com.cleber.palavradodia.ui.components.LinkDourado
import com.cleber.palavradodia.ui.theme.LocalGoldColors
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cleber.palavradodia.data.preferences.ThemeMode
import com.cleber.palavradodia.domain.TamanhoTexto
import com.cleber.palavradodia.ui.components.BarraSuperior
import com.cleber.palavradodia.ui.components.CartaoVidro
import com.cleber.palavradodia.ui.components.EstrelaBrilho
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.components.GoldenOrnamentDivider
import com.cleber.palavradodia.ui.components.OpcaoBrilhante
import com.cleber.palavradodia.ui.components.TextoDourado
import com.cleber.palavradodia.ui.components.entrada
import com.cleber.palavradodia.ui.theme.EstiloVersiculo
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

/**
 * Configuracoes: tamanho do texto (acessibilidade) e tema. As mudancas valem na hora para o app inteiro
 * e o exemplo abaixo mostra como o texto vai ficar.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfiguracoesScreen(
    tamanhoTexto: TamanhoTexto,
    tema: ThemeMode,
    onTamanhoTexto: (TamanhoTexto) -> Unit,
    onTema: (ThemeMode) -> Unit,
    onVoltar: () -> Unit,
    lembrete: Lembrete = Lembrete(),
    onLembrete: (Lembrete) -> Unit = {},
    musicaFundo: Boolean = false,
    onMusicaFundo: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { BarraSuperior(titulo = "Configurações", onVoltar = onVoltar) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            CartaoVidro(modifier = Modifier.entrada(0)) {
                TextoDourado("Tamanho do texto", MaterialTheme.typography.titleLarge)
                Text(
                    "Deixe as letras do jeito mais confortável para você ler.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TamanhoTexto.entries.forEach { opcao ->
                        OpcaoBrilhante(
                            rotulo = opcao.rotulo,
                            selecionado = opcao == tamanhoTexto,
                            papel = Role.RadioButton,
                            onClick = { onTamanhoTexto(opcao) }
                        )
                    }
                }
            }

            // Exemplo ao vivo: ja usa o tamanho escolhido
            CartaoVidro(destaque = true, modifier = Modifier.entrada(1)) {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    EstrelaBrilho(tamanho = 16.dp)
                    TextoDourado("Exemplo: Salmos 23:1", MaterialTheme.typography.titleMedium)
                }
                Text(
                    "O Senhor é meu pastor, nada me faltará.",
                    style = EstiloVersiculo,
                    color = MaterialTheme.colorScheme.onSurface
                )
                GoldenOrnamentDivider()
                Text(
                    "Assim ficam as mensagens: Deus cuida de cada detalhe do seu dia.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CartaoVidro(modifier = Modifier.entrada(2)) {
                TextoDourado("Tema", MaterialTheme.typography.titleLarge)
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        ThemeMode.DARK to "Escuro (céu estrelado)",
                        ThemeMode.LIGHT to "Claro (amanhecer)",
                        ThemeMode.SYSTEM to "Igual ao celular"
                    ).forEach { (modo, rotulo) ->
                        OpcaoBrilhante(
                            rotulo = rotulo,
                            selecionado = modo == tema,
                            papel = Role.RadioButton,
                            onClick = { onTema(modo) }
                        )
                    }
                }
            }

            CartaoVidro(modifier = Modifier.entrada(3)) {
                LinhaComInterruptor(
                    titulo = "Música de fundo",
                    descricao = "Uma melodia suave, bem baixinha, enquanto a palavra é lida em voz alta.",
                    ligado = musicaFundo,
                    onMudar = onMusicaFundo
                )
            }

            CartaoLembrete(lembrete = lembrete, onLembrete = onLembrete, modifier = Modifier.entrada(4))
        }
    }
}

/** Titulo e descricao a esquerda, interruptor dourado a direita. */
@Composable
private fun LinhaComInterruptor(titulo: String, descricao: String, ligado: Boolean, onMudar: (Boolean) -> Unit) {
    val gold = LocalGoldColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            TextoDourado(titulo, MaterialTheme.typography.titleLarge)
            Text(descricao, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = ligado,
            onCheckedChange = onMudar,
            colors = SwitchDefaults.colors(checkedTrackColor = gold.accent),
            modifier = Modifier.semantics { contentDescription = titulo }
        )
    }
}

/** Lembrete diario: liga/desliga e escolhe o horario. No Android 13+ pede a permissao de notificacao. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartaoLembrete(lembrete: Lembrete, onLembrete: (Lembrete) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var negado by remember { mutableStateOf(false) }
    var escolhendoHorario by remember { mutableStateOf(false) }

    val pedirPermissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        negado = !concedida
        if (concedida) onLembrete(lembrete.copy(ativo = true))
    }

    fun ligar() {
        val precisaPedir = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (precisaPedir) pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
        else onLembrete(lembrete.copy(ativo = true))
    }

    CartaoVidro(modifier = modifier) {
        LinhaComInterruptor(
            titulo = "Lembrete diário",
            descricao = "Um aviso por dia para receber a sua palavra.",
            ligado = lembrete.ativo,
            onMudar = { if (it) ligar() else onLembrete(lembrete.copy(ativo = false)) }
        )
        if (lembrete.ativo) {
            LinkDourado("Horário: ${lembrete.horarioFormatado} (toque para mudar)", onClick = { escolhendoHorario = true })
        }
        if (negado) {
            Text(
                "Sem a permissão de notificações o lembrete não aparece. Você pode liberar nas configurações do celular.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (escolhendoHorario) {
        val estado = rememberTimePickerState(
            initialHour = lembrete.minutosDoDia / 60,
            initialMinute = lembrete.minutosDoDia % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { escolhendoHorario = false },
            title = { Text("Horário do lembrete") },
            text = { TimePicker(state = estado) },
            confirmButton = {
                TextButton(onClick = {
                    onLembrete(lembrete.copy(minutosDoDia = Lembrete.minutos(estado.hour, estado.minute)))
                    escolhendoHorario = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { escolhendoHorario = false }) { Text("Cancelar") } }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ConfiguracoesPreview() {
    PalavraDoDiaTheme(darkTheme = true) {
        FundoCeu {
            ConfiguracoesScreen(TamanhoTexto.PADRAO, ThemeMode.DARK, {}, {}, {})
        }
    }
}
