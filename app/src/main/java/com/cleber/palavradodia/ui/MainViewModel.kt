package com.cleber.palavradodia.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cleber.palavradodia.data.preferences.ThemeMode
import com.cleber.palavradodia.data.preferences.UserPreferencesRepository
import com.cleber.palavradodia.domain.Genero
import com.cleber.palavradodia.domain.TamanhoTexto
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado global de inicializacao e preferencias do aplicativo.
 */
data class MainUiState(
    val isLoaded: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val userName: String? = null,
    val userGender: Genero? = null,
    val tamanhoTexto: TamanhoTexto = TamanhoTexto.PADRAO
) {
    val hasCompletedRegistration: Boolean
        get() = !userName.isNullOrBlank() && userGender != null
}

/**
 * ViewModel principal responsavel pelas preferencias globais do app (perfil e tema).
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserPreferencesRepository(application.applicationContext)

    val uiState: StateFlow<MainUiState> = repository.preferences
        .map { prefs ->
            MainUiState(
                isLoaded = true,
                themeMode = prefs.themeMode,
                userName = prefs.userName,
                userGender = prefs.userGender,
                tamanhoTexto = prefs.tamanhoTexto
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(isLoaded = false)
        )

    fun toggleTheme(currentlyDark: Boolean) {
        val nextMode = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        viewModelScope.launch {
            repository.setThemeMode(nextMode)
        }
    }

    fun setTema(modo: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(modo) }
    }

    fun setTamanhoTexto(tamanho: TamanhoTexto) {
        viewModelScope.launch { repository.setTamanhoTexto(tamanho) }
    }

    fun saveUserProfile(name: String, gender: Genero, onSaved: () -> Unit = {}) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            repository.setUserProfile(cleaned, gender)
            onSaved()
        }
    }
}
