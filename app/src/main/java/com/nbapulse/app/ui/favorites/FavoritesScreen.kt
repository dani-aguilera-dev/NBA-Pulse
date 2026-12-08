package com.nbapulse.app.ui.favorites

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nbapulse.app.R
import com.nbapulse.app.core.di.AppContainer
import com.nbapulse.app.ui.common.LoadingScreen
import com.nbapulse.app.ui.common.PlayerAvatar

// Si no hay favoritos, enseño el estado vacío con el botón de explorar.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onPlayerClick: (Int) -> Unit,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = viewModel { FavoritesViewModel(AppContainer.repository) }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_favorites)) }) }
    ) { padding ->
        when {
            state.isLoading -> LoadingScreen(
                message = stringResource(R.string.loading),
                modifier = Modifier.padding(padding)
            )

            state.players.isEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = stringResource(R.string.favorites_empty))
                Button(onClick = onExplore, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.explore))
                }
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(items = state.players, key = { it.id }) { player ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayerClick(player.id) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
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
                            Text(text = player.teamName, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { viewModel.quitar(player.id) }) {
                            Icon(
                                Icons.Filled.Favorite,
                                contentDescription = stringResource(R.string.remove_favorite)
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
