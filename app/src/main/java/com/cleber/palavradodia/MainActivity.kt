package com.cleber.palavradodia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cleber.palavradodia.data.preferences.ThemeMode
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.Sentimento
import com.cleber.palavradodia.ui.MainViewModel
import com.cleber.palavradodia.ui.PalavraViewModel
import com.cleber.palavradodia.ui.components.FundoCeu
import com.cleber.palavradodia.ui.navigation.Routes
import com.cleber.palavradodia.ui.screens.BoasVindasScreen
import com.cleber.palavradodia.ui.screens.InicioScreen
import com.cleber.palavradodia.ui.screens.PalavraDoDiaScreen
import com.cleber.palavradodia.ui.screens.CapituloScreen
import com.cleber.palavradodia.ui.screens.ConfiguracoesScreen
import com.cleber.palavradodia.ui.screens.PrivacidadeScreen
import com.cleber.palavradodia.ui.screens.SobreScreen
import com.cleber.palavradodia.ui.screens.TutorialOverlay
import com.cleber.palavradodia.ui.theme.PalavraDoDiaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PalavraDoDiaApp()
        }
    }
}

@Composable
fun PalavraDoDiaApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (uiState.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    PalavraDoDiaTheme(darkTheme = isDarkTheme) {
        // O ceu fica fixo atras de todas as telas; so o conteudo transiciona.
        FundoCeu {
            if (uiState.isLoaded) {
                // Tamanho do texto (Configuracoes): multiplica a escala de fonte do proprio Android
                val densidade = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(densidade.density, densidade.fontScale * uiState.tamanhoTexto.escala)
                ) {
                    Navegacao(uiState = uiState, isDarkTheme = isDarkTheme, mainViewModel = mainViewModel)
                }
            }
        }
    }
}

private const val DURACAO_TRANSICAO = 420

@Composable
private fun Navegacao(
    uiState: com.cleber.palavradodia.ui.MainUiState,
    isDarkTheme: Boolean,
    mainViewModel: MainViewModel
) {
        val navController = rememberNavController()
        // Volta uma tela so se a atual ja terminou de abrir (RESUMED) e existe outra embaixo.
        // Sem isso, dois toques rapidos em "Voltar" tiravam tambem a tela inicial e sobrava so o ceu.
        val voltar: () -> Unit = {
            val atual = navController.currentBackStackEntry
            if (atual?.lifecycle?.currentState == Lifecycle.State.RESUMED &&
                navController.previousBackStackEntry != null
            ) {
                navController.popBackStack()
            }
        }
        val startDestination = remember {
            if (uiState.hasCompletedRegistration) Routes.INICIO else Routes.BOAS_VINDAS
        }
        val curva = tween<IntOffset>(DURACAO_TRANSICAO, easing = FastOutSlowInEasing)
        val curvaFade = tween<Float>(DURACAO_TRANSICAO)

        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = {
                slideInHorizontally(curva) { it / 4 } + fadeIn(curvaFade) + scaleIn(curvaFade, initialScale = 0.96f)
            },
            exitTransition = {
                slideOutHorizontally(curva) { -it / 6 } + fadeOut(curvaFade)
            },
            popEnterTransition = {
                slideInHorizontally(curva) { -it / 6 } + fadeIn(curvaFade)
            },
            popExitTransition = {
                slideOutHorizontally(curva) { it / 4 } + fadeOut(curvaFade) + scaleOut(curvaFade, targetScale = 0.96f)
            }
        ) {
            composable(Routes.BOAS_VINDAS) {
                val isEditing = navController.previousBackStackEntry != null
                BoasVindasScreen(
                    initialName = uiState.userName,
                    initialGender = uiState.userGender,
                    isEditing = isEditing,
                    onSalvarPerfil = { nome, genero ->
                        mainViewModel.saveUserProfile(nome, genero) {
                            if (isEditing) {
                                voltar()
                            } else {
                                navController.navigate(Routes.INICIO) {
                                    popUpTo(Routes.BOAS_VINDAS) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    },
                    onVoltar = if (isEditing) {
                        { voltar() }
                    } else {
                        null
                    },
                    onAbrirPrivacidade = {
                        navController.navigate(Routes.PRIVACIDADE) { launchSingleTop = true }
                    }
                )
            }
            composable(Routes.INICIO) {
                androidx.compose.foundation.layout.Box {
                InicioScreen(
                    userName = uiState.userName,
                    userGender = uiState.userGender,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { mainViewModel.toggleTheme(isDarkTheme) },
                    onEditarNome = {
                        navController.navigate(Routes.BOAS_VINDAS) {
                            launchSingleTop = true
                        }
                    },
                    onReceberPalavra = { selecionados ->
                        navController.navigate(Routes.palavraDoDia(selecionados)) {
                            launchSingleTop = true
                        }
                    },
                    onAbrirSobre = {
                        navController.navigate(Routes.SOBRE) {
                            launchSingleTop = true
                        }
                    },
                    onAbrirConfiguracoes = { navController.navigate(Routes.CONFIGURACOES) { launchSingleTop = true } },
                )
                // tutorial curto na primeira abertura (depois do cadastro); pode ser revisto em Sobre
                androidx.compose.animation.AnimatedVisibility(
                    visible = !uiState.tutorialVisto,
                    enter = androidx.compose.animation.fadeIn(),
                    exit = androidx.compose.animation.fadeOut()
                ) {
                    TutorialOverlay(onConcluir = { mainViewModel.setTutorialVisto(true) })
                }
                }
            }
            composable(
                route = Routes.PALAVRA_DO_DIA_PATTERN,
                arguments = listOf(
                    navArgument(Routes.ARG_SENTIMENTOS) {
                        type = NavType.StringType
                    }
                )
            ) {
                val palavraViewModel: PalavraViewModel = viewModel()
                val estado by palavraViewModel.estado.collectAsStateWithLifecycle()
                val narracao by palavraViewModel.narracao.collectAsStateWithLifecycle()
                PalavraDoDiaScreen(
                    estado = estado,
                    userGender = uiState.userGender ?: Genero.MASCULINO,
                    sentimentos = palavraViewModel.sentimentos,
                    narracao = narracao,
                    onOuvir = palavraViewModel::alternarNarracao,
                    onOutroVersiculo = palavraViewModel::outroVersiculo,
                    onVoltarParaSentimentos = { voltar() },
                    onAbrirSobre = {
                        navController.navigate(Routes.SOBRE) {
                            launchSingleTop = true
                        }
                    },
                    onAbrirConfiguracoes = { navController.navigate(Routes.CONFIGURACOES) { launchSingleTop = true } },
                    onLerCapitulo = { id -> navController.navigate(Routes.capitulo(id)) { launchSingleTop = true } },
                )
            }
            composable(
                route = Routes.CAPITULO_PATTERN,
                arguments = listOf(navArgument(Routes.ARG_TRECHO) { type = NavType.StringType })
            ) { entrada ->
                CapituloScreen(
                    trechoId = entrada.arguments?.getString(Routes.ARG_TRECHO).orEmpty(),
                    onVoltar = { voltar() }
                )
            }
            composable(Routes.CONFIGURACOES) {
                ConfiguracoesScreen(
                    tamanhoTexto = uiState.tamanhoTexto,
                    tema = uiState.themeMode,
                    onTamanhoTexto = mainViewModel::setTamanhoTexto,
                    onTema = mainViewModel::setTema,
                    onVoltar = { voltar() },
                    lembrete = uiState.lembrete,
                    onLembrete = mainViewModel::setLembrete,
                    musicaFundo = uiState.musicaFundo,
                    onMusicaFundo = mainViewModel::setMusicaFundo
                )
            }
            composable(Routes.SOBRE) {
                SobreScreen(
                    onVoltar = { voltar() },
                    onAbrirPrivacidade = {
                        navController.navigate(Routes.PRIVACIDADE) { launchSingleTop = true }
                    },
                    onVerTutorial = {
                        mainViewModel.setTutorialVisto(false)
                        navController.popBackStack(Routes.INICIO, inclusive = false)
                    }
                )
            }
            composable(Routes.PRIVACIDADE) {
                PrivacidadeScreen(onVoltar = { voltar() })
            }
        }
}
