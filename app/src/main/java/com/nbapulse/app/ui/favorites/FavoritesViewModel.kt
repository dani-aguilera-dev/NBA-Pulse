package com.nbapulse.app.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbapulse.app.data.repository.NbaRepository
import com.nbapulse.app.domain.model.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val players: List<Player> = emptyList(),
    val isLoading: Boolean = true
)

// Cerebro de Favoritos. Todo es local: no hay red que pueda fallar.
class FavoritesViewModel(
    private val repository: NbaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        observarFavoritos()
    }

    fun quitar(playerId: Int) {
        viewModelScope.launch { repository.toggleFavorite(playerId) }
    }

    private fun observarFavoritos() {
        viewModelScope.launch {
            repository.observeFavorites().collect { players ->
                _uiState.update { it.copy(players = players, isLoading = false) }
            }
        }
    }
}
