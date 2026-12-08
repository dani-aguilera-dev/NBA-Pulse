package com.nbapulse.app.ui.teams

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nbapulse.app.data.repository.NbaRepository
import com.nbapulse.app.domain.model.Player
import com.nbapulse.app.domain.model.Team
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val NAV_ARG_TEAM_ID = "teamId"

data class TeamRosterUiState(
    val team: Team? = null,
    val players: List<Player> = emptyList(),
    val isLoading: Boolean = true
)

// Cerebro de la plantilla de un equipo.
// Aquí no hay red: todo sale de la base de datos.
class TeamRosterViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: NbaRepository
) : ViewModel() {

    private val teamId: Int = checkNotNull(savedStateHandle.get<Int>(NAV_ARG_TEAM_ID)) {
        "TeamRosterRoute necesita un teamId"
    }

    private val _uiState = MutableStateFlow(TeamRosterUiState())
    val uiState: StateFlow<TeamRosterUiState> = _uiState.asStateFlow()

    init {
        observarEquipo()
        observarPlantilla()
    }

    private fun observarEquipo() {
        viewModelScope.launch {
            repository.observeTeam(teamId).collect { team ->
                _uiState.update { it.copy(team = team, isLoading = false) }
            }
        }
    }

    private fun observarPlantilla() {
        viewModelScope.launch {
            repository.observeRoster(teamId).collect { players ->
                _uiState.update { it.copy(players = players, isLoading = false) }
            }
        }
    }
}
