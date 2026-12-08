package com.nbapulse.app.ui.players

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbapulse.app.data.repository.NbaRepository
import com.nbapulse.app.domain.model.Player
import com.nbapulse.app.ui.common.toMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KEY_QUERY = "query"
private const val SEARCH_DELAY_MS = 250L

// Todo lo que necesita la pantalla para pintarse.
// Si algo no está aquí, la pantalla no lo sabe.
data class PlayersUiState(
    val query: String = "",
    val players: List<Player> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val isSyncing: Boolean = true,
    val syncDone: Int = 0,
    val syncTotal: Int = 0,
    @StringRes val error: Int? = null
) {
    val isLoading: Boolean get() = isSyncing && players.isEmpty()
    val isEmptySearch: Boolean get() = query.isNotBlank() && players.isEmpty() && !isSyncing
}

// El cerebro de Jugadores. La pantalla llama a mis funciones y yo actualizo el estado.
class PlayersViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: NbaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PlayersUiState(query = savedStateHandle.get<String>(KEY_QUERY).orEmpty())
    )
    val uiState: StateFlow<PlayersUiState> = _uiState.asStateFlow()

    // La búsqueda la guardo aquí para que no se pierda al girar el móvil.
    private val queryFlow = savedStateHandle.getStateFlow(KEY_QUERY, "")
    private var syncJob: Job? = null

    init {
        observarJugadores()
        observarFavoritos()
        observarProgreso()
        sincronizar(force = false)
    }

    fun cambiarBusqueda(texto: String) {
        savedStateHandle[KEY_QUERY] = texto
        _uiState.update { it.copy(query = texto) }
    }

    fun recargar() {
        sincronizar(force = true)
    }

    fun alternarFavorito(playerId: Int) {
        viewModelScope.launch { repository.toggleFavorite(playerId) }
    }

    // Espero 250 ms desde la última tecla. Si no, buscaría en cada letra.
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observarJugadores() {
        viewModelScope.launch {
            queryFlow
                .debounce(SEARCH_DELAY_MS)
                .distinctUntilChanged()
                .flatMapLatest { repository.observePlayers(it) }
                .collect { players ->
                    _uiState.update { it.copy(players = players) }
                }
        }
    }

    private fun observarFavoritos() {
        viewModelScope.launch {
            repository.observeFavorites().collect { favorites ->
                _uiState.update {
                    it.copy(favoriteIds = favorites.map { player -> player.id }.toSet())
                }
            }
        }
    }

    private fun observarProgreso() {
        viewModelScope.launch {
            repository.catalogProgress.collect { progress ->
                _uiState.update {
                    it.copy(
                        isSyncing = progress.isRunning,
                        syncDone = progress.done,
                        syncTotal = progress.total
                    )
                }
            }
        }
    }

    private fun sincronizar(force: Boolean) {
        // Si ya hay una descarga en marcha, no lanzo otra.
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
