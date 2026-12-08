package com.nbapulse.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbapulse.app.data.local.SettingsDataStore
import com.nbapulse.app.data.repository.NbaRepository
import com.nbapulse.app.domain.model.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val lastSync: Long? = null,
    val isSyncing: Boolean = false
)

// Cerebro de Ajustes: cambio el tema y fuerzo la descarga del catálogo.
class SettingsViewModel(
    private val settings: SettingsDataStore,
    private val repository: NbaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        observarTema()
        observarProgreso()
        cargarUltimaSync()
    }

    fun cambiarTema(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun actualizarCatalogo() {
        if (_uiState.value.isSyncing) return

        viewModelScope.launch {
            try {
                repository.syncCatalog(force = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Si falla, se queda la fecha anterior y no rompo la pantalla.
            } finally {
                cargarUltimaSync()
            }
        }
    }

    fun borrarEstadisticas() {
        viewModelScope.launch { repository.clearStats() }
    }

    private fun observarTema() {
        viewModelScope.launch {
            settings.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
    }

    private fun observarProgreso() {
        viewModelScope.launch {
            repository.catalogProgress.collect { progress ->
                _uiState.update { it.copy(isSyncing = progress.isRunning) }
            }
        }
    }

    private fun cargarUltimaSync() {
        viewModelScope.launch {
            _uiState.update { it.copy(lastSync = repository.lastCatalogSync()) }
        }
    }
}
