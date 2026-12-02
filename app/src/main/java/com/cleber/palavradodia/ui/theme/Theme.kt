package com.cleber.palavradodia.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Tokens dourados da identidade visual: detalhes, bordas, textos de destaque e o gradiente
 * usado nos botoes principais e nos chips selecionados.
 */
@Immutable
data class GoldColors(
    val accent: Color,
    val text: Color,
    val container: Color,
    val onContainer: Color,
    /** Tres tons (claro, medio, escuro) do gradiente dourado. */
    val gradiente: List<Color>,
    /** Texto sobre o gradiente dourado. */
    val onGradiente: Color,
    /** Fundo translucido dos cartoes ("vidro" sobre o ceu). */
    val vidro: Color,
    /** Borda fina dos cartoes. */
    val bordaVidro: Color,
    /** Gradiente para TEXTO dourado (no claro e mais escuro, para ter contraste com o fundo creme). */
    val gradienteTexto: List<Color> = gradiente
) {
    val brush: Brush get() = Brush.linearGradient(gradiente)
    val brushTexto: Brush get() = Brush.linearGradient(gradienteTexto)
}

private val LightGoldColors = GoldColors(
    accent = LightGoldAccent,
    text = LightGoldText,
    container = LightGoldContainer,
    onContainer = LightOnGoldContainer,
    gradiente = listOf(Color(0xFFF2D27A), Color(0xFFDDAE45), Color(0xFFB8862B)),
    onGradiente = Color(0xFF1B1405),
    vidro = Color(0xCCFFFFFF),
    bordaVidro = Color(0x55B8862B),
    gradienteTexto = listOf(Color(0xFFB07D1E), Color(0xFF8A6412), Color(0xFF6B4A0B))
)

private val DarkGoldColors = GoldColors(
    accent = DarkGoldAccent,
    text = DarkGoldText,
    container = DarkGoldContainer,
    onContainer = DarkOnGoldContainer,
    gradiente = listOf(Color(0xFFFFE9A3), Color(0xFFE6BE5A), Color(0xFFC39431)),
    onGradiente = Color(0xFF16110A),
    vidro = Color(0xB3121D45),
    bordaVidro = Color(0x55E6BE5A)
)

val LocalGoldColors = staticCompositionLocalOf { LightGoldColors }

/** Indica aos componentes se o tema atual e o escuro (ceu estrelado). */
val LocalTemaEscuro = staticCompositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainer = DarkSurfaceContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainer = LightSurfaceContainer,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

/**
 * Tema Material 3 do app Palavra do Dia: ceu estrelado no modo escuro, amanhecer no claro,
 * detalhes dourados e icones das barras do sistema ajustados ao fundo.
 */
@Composable
fun PalavraDoDiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val goldColors = if (darkTheme) DarkGoldColors else LightGoldColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalGoldColors provides goldColors,
        LocalTemaEscuro provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
