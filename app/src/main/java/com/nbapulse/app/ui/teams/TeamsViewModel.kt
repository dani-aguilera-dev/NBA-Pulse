package com.nbapulse.app.ui.teams

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbapulse.app.data.repository.NbaRepository
import com.nbapulse.app.domain.model.Team
import com.nbapulse.app.ui.common.toMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeamsUiState(
    val teams: List<Team> = emptyList(),
    val isLoading: Boolean = true,
    @StringRes val error: Int? = null
)

// Cerebro de Equipos. Casi todo el trabajo lo hace el repositorio;
// aquí solo guardo el estado de la descarga.
class TeamsViewModel(
    private val repository: NbaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamsUiState())
    val uiState: StateFlow<TeamsUiState> = _uiState.asStateFlow()

    private var syncJob: Job? = null

    init {
        observarEquipos()
        observarProgreso()
        sincronizar(force = false)
    }

    fun recargar() {
        sincronizar(force = true)
    }

    private fun observarEquipos() {
        viewModelScope.launch {
            repository.observeTeams().collect { teams ->
                _uiState.update {
                    it.copy(
                        teams = teams,
                        isLoading = if (teams.isEmpty()) it.isLoading else false
                    )
                }
            }
        }
    }

    private fun observarProgreso() {
        viewModelScope.launch {
            repository.catalogProgress.collect { progress ->
                _uiState.update {
                    it.copy(isLoading = progress.isRunning && it.teams.isEmpty())
                }
            }
        }
    }

    private fun sincronizar(force: Boolean) {
        if (syncJob?.isActive == true) return

        syncJob = viewModelScope.launch {
            _uiState.update { it.copy(error = null) }

            try {
                repository.syncCatalog(force)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.toMessageRes()) }
            }
        }
    }
}
