package com.nbapulse.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nbapulse.app.R
import com.nbapulse.app.ui.detail.PlayerDetailScreen
import com.nbapulse.app.ui.favorites.FavoritesScreen
import com.nbapulse.app.ui.players.PlayersScreen
import com.nbapulse.app.ui.settings.SettingsScreen
import com.nbapulse.app.ui.teams.TeamRosterScreen
import com.nbapulse.app.ui.teams.TeamsScreen
import kotlinx.serialization.Serializable

// ---------------- Rutas ----------------
// Las rutas son objetos. Así, si me equivoco con un argumento,
// me avisa el compilador en vez de enterarme en tiempo de ejecución.

@Serializable
data object PlayersRoute

@Serializable
data class PlayerDetailRoute(val playerId: Int)

@Serializable
data object TeamsRoute

@Serializable
data class TeamRosterRoute(val teamId: Int)

@Serializable
data object FavoritesRoute

@Serializable
data object SettingsRoute

// ---------------- Pestañas ----------------
// Las cuatro de abajo. Cada una sabe su ruta, su texto y su icono.

private data class AppTab(
    val route: Any,
    @param:StringRes val label: Int,
    val icon: ImageVector
)

private val TABS = listOf(
    AppTab(PlayersRoute, R.string.tab_players, Icons.Filled.Person),
    AppTab(TeamsRoute, R.string.tab_teams, Icons.Filled.List),
    AppTab(FavoritesRoute, R.string.tab_favorites, Icons.Filled.Favorite),
    AppTab(SettingsRoute, R.string.tab_settings, Icons.Filled.Settings)
)

// ---------------- App ----------------
// Aquí junto las rutas, la navegación y el contenedor de la pantalla.

@Composable
fun NbaPulseApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    BoxWithConstraints {
        // En móvil, barra abajo. A partir de 600 dp, rail lateral.
        // Lo decido por el ancho, sin mirar si es tablet o no.
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                AppNavigationRail(navController, currentDestination)
                AppNavHost(navController, Modifier.weight(1f))
            }
        } else {
            Scaffold(
                bottomBar = { AppNavigationBar(navController, currentDestination) }
            ) { padding ->
                AppNavHost(navController, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun AppNavigationBar(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    NavigationBar {
        TABS.forEach { tab ->
            NavigationBarItem(
                selected = currentDestination?.hasRoute(tab.route::class) == true,
                onClick = { navController.goToTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) }
            )
        }
    }
}

@Composable
private fun AppNavigationRail(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    NavigationRail(
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        TABS.forEach { tab ->
            NavigationRailItem(
                selected = currentDestination?.hasRoute(tab.route::class) == true,
                onClick = { navController.goToTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) }
            )
        }
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = PlayersRoute,
        modifier = modifier
    ) {
        composable<PlayersRoute> {
            PlayersScreen(
                onPlayerClick = { navController.navigate(PlayerDetailRoute(it)) }
            )
        }

        composable<PlayerDetailRoute> {
            PlayerDetailScreen(onBack = { navController.popBackStack() })
        }

        composable<TeamsRoute> {
            TeamsScreen(
                onTeamClick = { navController.navigate(TeamRosterRoute(it)) }
            )
        }

        composable<TeamRosterRoute> {
            TeamRosterScreen(
                onBack = { navController.popBackStack() },
                onPlayerClick = { navController.navigate(PlayerDetailRoute(it)) }
            )
        }

        composable<FavoritesRoute> {
            FavoritesScreen(
                onPlayerClick = { navController.navigate(PlayerDetailRoute(it)) },
                onExplore = { navController.goToTab(PlayersRoute) }
            )
        }

        composable<SettingsRoute> {
            SettingsScreen()
        }
    }
}

// Cambio de pestaña guardando el estado de la que dejo y recuperando
// el de la que abro. Así no pierdo el scroll ni la búsqueda.
private fun NavHostController.goToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
