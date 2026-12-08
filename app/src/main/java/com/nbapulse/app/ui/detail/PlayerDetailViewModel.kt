package com.nbapulse.app.ui.detail

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbapulse.app.data.repository.NbaRepository
import com.nbapulse.app.domain.model.Player
import com.nbapulse.app.domain.model.PlayerStats
import com.nbapulse.app.ui.common.toMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val NAV_ARG_PLAYER_ID = "playerId"

data class PlayerDetailUiState(
    val player: Player? = null,
    val stats: PlayerStats? = null,
    val isFavorite: Boolean = false,
    val tab: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    @StringRes val error: Int? = null
)

// El cerebro del detalle. El id del jugador me llega por la ruta
// y el resto de datos lo saco de Room.
class PlayerDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: NbaRepository
) : ViewModel() {

    private val playerId: Int = checkNotNull(savedStateHandle.get<Int>(NAV_ARG_PLAYER_ID)) {
        "PlayerDetailRoute necesita un playerId"
    }

    private val _uiState = MutableStateFlow(PlayerDetailUiState())
    val uiState: StateFlow<PlayerDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        observarJugador()
        observarEstadisticas()
        observarFavorito()
        cargarEstadisticas(force = false)
    }

    fun seleccionarPestana(index: Int) {
        _uiState.update { it.copy(tab = index) }
    }

    fun recargar() {
        cargarEstadisticas(force = true)
    }

    fun alternarFavorito() {
        viewModelScope.launch { repository.toggleFavorite(playerId) }
    }

    private fun observarJugador() {
        viewModelScope.launch {
            repository.observePlayer(playerId).collect { player ->
                _uiState.update { it.copy(player = player) }
            }
        }
    }

    private fun observarEstadisticas() {
        viewModelScope.launch {
            repository.observeStats(playerId).collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
    }

    private fun observarFavorito() {
        viewModelScope.launch {
            repository.observeIsFavorite(playerId).collect { isFavorite ->
                _uiState.update { it.copy(isFavorite = isFavorite) }
            }
        }
    }

    private fun cargarEstadisticas(force: Boolean) {
        if (loadJob?.isActive == true) return

        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }

            try {
                repository.refreshStats(playerId, force)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.toMessageRes()) }
            } finally {
                _uiState.update { it.copy(isRefreshing = false, isLoading = false) }
            }
        }
    }
}
