package com.nbapulse.app.ui.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.nbapulse.app.domain.model.StatCategories
import com.nbapulse.app.domain.model.StatLine
import com.nbapulse.app.ui.common.formatStatValue
import com.nbapulse.app.ui.common.statHintRes
import com.nbapulse.app.ui.common.statLabelRes
import com.nbapulse.app.ui.common.LoadingScreen
import com.nbapulse.app.ui.common.PlayerAvatar

private data class StatTabDef(
    val category: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val subtitleRes: Int
)

private val TABS = listOf(
    StatTabDef(StatCategories.AVERAGES, R.string.tab_averages, R.string.subtitle_averages),
    StatTabDef(StatCategories.TOTALS, R.string.tab_totals, R.string.subtitle_totals),
    StatTabDef(StatCategories.MISC, R.string.tab_misc, R.string.subtitle_misc)
)

// Las pestañas solo cambian qué categoría pinto; no vuelven a pedir datos.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerDetailViewModel = viewModel {
        PlayerDetailViewModel(createSavedStateHandle(), AppContainer.repository)
    }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.player?.name ?: stringResource(R.string.loading)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.recargar() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(onClick = { viewModel.alternarFavorito() }) {
                        Icon(
                            imageVector = if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(
                                if (state.isFavorite) R.string.remove_favorite else R.string.add_favorite
                            )
                        )
                    }
                }
            )
        }
    ) { padding ->
        val player = state.player

        if (player == null) {
            LoadingScreen(
                message = stringResource(R.string.loading),
                modifier = Modifier.padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PlayerAvatar(url = player.headshotUrl, initials = player.initials, size = 64)
                Column {
                    Text(text = player.name, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = listOfNotNull(
                            player.teamName,
                            player.position,
                            player.jersey?.let { "#$it" }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = listOfNotNull(
                    player.height?.let { "Altura $it" },
                    player.weight?.let { "Peso $it" },
                    player.age?.let { "$it años" }
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            TabRow(selectedTabIndex = state.tab) {
                TABS.forEachIndexed { index, tab ->
                    Tab(
                        selected = state.tab == index,
                        onClick = { viewModel.seleccionarPestana(index) },
                        text = { Text(stringResource(tab.labelRes)) }
                    )
                }
            }

            Text(
                text = stringResource(TABS[state.tab].subtitleRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
            )

            when {
                state.isLoading -> LoadingScreen(message = stringResource(R.string.loading))

                state.error != null && state.stats == null -> Column {
                    Text(stringResource(state.error!!))
                    TextButton(onClick = { viewModel.recargar() }) {
                        Text(stringResource(R.string.retry))
                    }
                }

                state.stats == null -> Text(stringResource(R.string.no_stats))

                else -> {
                    val stats = state.stats!!
                    val category = TABS[state.tab].category
                    val lines = stats.lines(category)

                    Text(
                        text = stringResource(R.string.season_label, stats.seasonLabel),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    if (lines.isEmpty()) {
                        Text(stringResource(R.string.no_stats))
                    } else {
                        lines.forEach { line ->
                            StatRow(line = line, category = category)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(line: StatLine, category: String) {
    val labelRes = statLabelRes(line.label)
    val label = if (labelRes != null) stringResource(labelRes) else line.label
    val formatted = formatStatValue(line.valueText)
    val hintRes = statHintRes(line.label, category, formatted.isPair)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            if (hintRes != null) {
                Text(
                    text = stringResource(hintRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = formatted.text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
    HorizontalDivider()
}
