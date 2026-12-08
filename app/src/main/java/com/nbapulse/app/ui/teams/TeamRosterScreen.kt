package com.nbapulse.app.ui.teams

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nbapulse.app.R
import com.nbapulse.app.core.di.AppContainer
import com.nbapulse.app.domain.model.Player
import com.nbapulse.app.ui.common.EmptyMessage
import com.nbapulse.app.ui.common.LoadingScreen
import com.nbapulse.app.ui.common.PlayerAvatar

// Plantilla del equipo. Al tocar un jugador se abre su detalle.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamRosterScreen(
    onBack: () -> Unit,
    onPlayerClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TeamRosterViewModel = viewModel {
        TeamRosterViewModel(createSavedStateHandle(), AppContainer.repository)
    }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.team?.name ?: stringResource(R.string.loading)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingScreen(
                message = stringResource(R.string.loading),
                modifier = Modifier.padding(padding)
            )

            state.players.isEmpty() -> EmptyMessage(
                text = stringResource(R.string.roster_empty),
                modifier = Modifier.padding(padding)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(items = state.players, key = { it.id }) { player ->
                    RosterRow(player = player, onClick = { onPlayerClick(player.id) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun RosterRow(player: Player, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlayerAvatar(url = player.headshotUrl, initials = player.initials)
        Column(Modifier.weight(1f)) {
            Text(
                text = player.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOfNotNull(player.position, player.jersey?.let { "#$it" })
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
