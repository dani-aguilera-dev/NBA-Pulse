package com.nbapulse.app.ui.teams

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nbapulse.app.R
import com.nbapulse.app.core.di.AppContainer
import com.nbapulse.app.ui.common.EmptyMessage
import com.nbapulse.app.ui.common.ErrorScreen
import com.nbapulse.app.ui.common.LoadingScreen

// La grilla con los 30 equipos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamsScreen(
    onTeamClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TeamsViewModel = viewModel { TeamsViewModel(AppContainer.repository) }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.tab_teams)) }) }
    ) { padding ->
        when {
            state.isLoading -> LoadingScreen(
                message = stringResource(R.string.loading),
                modifier = Modifier.padding(padding)
            )

            state.error != null && state.teams.isEmpty() -> ErrorScreen(
                message = stringResource(state.error!!),
                retry = stringResource(R.string.retry),
                onRetry = viewModel::recargar,
                modifier = Modifier.padding(padding)
            )

            state.teams.isEmpty() -> EmptyMessage(
                text = stringResource(R.string.empty_players),
                modifier = Modifier.padding(padding)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(items = state.teams, key = { it.id }) { team ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTeamClick(team.id) }
                            .padding(16.dp)
                    ) {
                        Text(text = team.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = team.abbreviation,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
