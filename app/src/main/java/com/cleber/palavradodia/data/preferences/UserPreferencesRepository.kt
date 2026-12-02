package com.cleber.palavradodia.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.Historico
import com.cleber.palavradodia.domain.TamanhoTexto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * Preferencia de tema escolhida pelo usuario.
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

/**
 * Snapshot das preferencias locais armazenadas no aparelho.
 */
data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val userName: String? = null,
    val userGender: Genero? = null,
    val tamanhoTexto: TamanhoTexto = TamanhoTexto.PADRAO
)

/**
 * Repositorio de preferencias locais do aparelho usando DataStore.
 */
class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_GENDER = stringPreferencesKey("user_gender")
        val HISTORICO_TRECHOS = stringPreferencesKey("historico_trechos")
        val HISTORICO_MENSAGENS = stringPreferencesKey("historico_mensagens")
        val TAMANHO_TEXTO = stringPreferencesKey("tamanho_texto")
    }

    suspend fun setTamanhoTexto(tamanho: TamanhoTexto) {
        context.dataStore.edit { prefs -> prefs[Keys.TAMANHO_TEXTO] = tamanho.name }
    }

    /** Quando cada trecho foi mostrado pela ultima vez (id -> ms). */
    suspend fun historicoTrechos(): Map<String, Long> =
        Historico.lerTrechos(context.dataStore.data.first()[Keys.HISTORICO_TRECHOS])

    suspend fun registrarTrecho(id: String, quando: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HISTORICO_TRECHOS] = Historico.registrarTrecho(prefs[Keys.HISTORICO_TRECHOS], id, quando)
        }
    }

    /** Chaves das frases usadas recentemente (aberturas, fechamentos etc.), para variar. */
    suspend fun mensagensRecentes(): List<String> =
        Historico.lerMensagens(context.dataStore.data.first()[Keys.HISTORICO_MENSAGENS])

    suspend fun registrarMensagens(chaves: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HISTORICO_MENSAGENS] = Historico.registrarMensagens(prefs[Keys.HISTORICO_MENSAGENS], chaves)
        }
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val rawTheme = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(rawTheme) }.getOrDefault(ThemeMode.SYSTEM)
        val userName = prefs[Keys.USER_NAME]?.trim()?.takeIf { it.isNotEmpty() }
        val userGender = Genero.porNome(prefs[Keys.USER_GENDER])
        UserPreferences(
            themeMode = themeMode,
            userName = userName,
            userGender = userGender,
            tamanhoTexto = TamanhoTexto.porNome(prefs[Keys.TAMANHO_TEXTO])
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setUserProfile(name: String, gender: Genero) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = cleaned
            prefs[Keys.USER_GENDER] = gender.name
        }
    }
}
