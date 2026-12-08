package com.nbapulse.app.ui.players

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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.nbapulse.app.ui.common.ErrorScreen
import com.nbapulse.app.ui.common.LoadingScreen
import com.nbapulse.app.ui.common.PlayerAvatar

// La pantalla solo pinta el estado que recibe y manda eventos. No decide nada.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayersScreen(
    onPlayerClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayersViewModel = viewModel {
        PlayersViewModel(createSavedStateHandle(), AppContainer.repository)
    }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Si todavía no sé cuántos equipos hay, muestro un texto genérico.
    val syncText = if (state.syncTotal > 0) {
        stringResource(R.string.sync_progress, state.syncDone, state.syncTotal)
    } else {
        stringResource(R.string.syncing)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tab_players)) },
                actions = {
                    IconButton(onClick = { viewModel.recargar() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { viewModel.cambiarBusqueda(it) },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.cambiarBusqueda("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )

            if (state.isSyncing) {
                Text(
                    text = syncText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            when {
                state.isLoading -> LoadingScreen(message = syncText)

                state.error != null && state.players.isEmpty() -> ErrorScreen(
                    message = stringResource(state.error!!),
                    retry = stringResource(R.string.retry),
                    onRetry = { viewModel.recargar() }
                )

                state.isEmptySearch -> EmptyMessage(
                    text = stringResource(R.string.empty_search, state.query)
                )

                state.players.isEmpty() -> EmptyMessage(
                    text = stringResource(R.string.empty_players)
                )

                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(items = state.players, key = { it.id }) { player ->
                        PlayerRow(
                            player = player,
                            isFavorite = player.id in state.favoriteIds,
                            onClick = { onPlayerClick(player.id) },
                            onToggleFavorite = {
                                viewModel.alternarFavorito(player.id)
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(
    player: Player,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PlayerAvatar(url = player.headshotUrl, initials = player.initials)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = player.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = listOfNotNull(player.teamName, player.position, player.jersey?.let { "#$it" })
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(
                    if (isFavorite) R.string.remove_favorite else R.string.add_favorite
                )
            )
        }
    }
}
