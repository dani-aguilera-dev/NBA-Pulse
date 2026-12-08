package com.nbapulse.app.data.repository

import com.nbapulse.app.core.database.dao.FavoriteDao
import com.nbapulse.app.core.database.dao.PlayerDao
import com.nbapulse.app.core.database.dao.SyncMetaDao
import com.nbapulse.app.core.database.dao.TeamDao
import com.nbapulse.app.core.database.entity.SyncKeys
import com.nbapulse.app.core.network.EspnCommonApi
import com.nbapulse.app.core.network.EspnSiteApi
import com.nbapulse.app.data.mapper.flattenTeams
import com.nbapulse.app.data.mapper.toDomain
import com.nbapulse.app.data.mapper.toEntities
import com.nbapulse.app.data.mapper.toEntity
import com.nbapulse.app.data.mapper.toPlayerStats
import com.nbapulse.app.domain.model.CatalogProgress
import com.nbapulse.app.domain.model.Player
import com.nbapulse.app.domain.model.PlayerStats
import com.nbapulse.app.domain.model.Team
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger

/**
 * La clase que manda con los datos.
 * La pantalla nunca llama a ESPN: me pide a mí.
 * Yo leo de Room y, cuando toca, actualizo desde ESPN.
 */
class NbaRepository(
    private val siteApi: EspnSiteApi,
    private val commonApi: EspnCommonApi,
    private val teamDao: TeamDao,
    private val playerDao: PlayerDao,
    private val favoriteDao: FavoriteDao,
    private val syncMetaDao: SyncMetaDao,
    private val io: CoroutineDispatcher = Dispatchers.IO
) {

    // Si dos pantallas piden actualizar a la vez, la segunda espera aquí.
    private val syncMutex = Mutex()

    // Aquí publico cómo va la descarga. La pantalla lo observa, no le paso callbacks.
    private val _catalogProgress = MutableStateFlow(CatalogProgress())
    val catalogProgress: StateFlow<CatalogProgress> = _catalogProgress.asStateFlow()



    fun observePlayers(query: String): Flow<List<Player>> =
        playerDao.observePlayers(query).map { rows -> rows.map { it.toDomain() } }

    fun observePlayer(playerId: Int): Flow<Player?> =
        playerDao.observePlayer(playerId).map { it?.toDomain() }

    fun observeFavorites(): Flow<List<Player>> =
        playerDao.observeFavorites().map { rows -> rows.map { it.toDomain() } }

    fun observeIsFavorite(playerId: Int): Flow<Boolean> =
        favoriteDao.observeIsFavorite(playerId)

    fun observeTeams(): Flow<List<Team>> =
        teamDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    fun observeTeam(teamId: Int): Flow<Team?> =
        teamDao.observeTeam(teamId).map { it?.toDomain() }

    fun observeRoster(teamId: Int): Flow<List<Player>> =
        playerDao.observeByTeam(teamId).map { rows -> rows.map { it.toDomain() } }

    fun observeStats(playerId: Int): Flow<PlayerStats?> =
        playerDao.observeLatestStats(playerId).map { it.toPlayerStats() }

    // ---------------- Catálogo ----------------

    suspend fun syncCatalog(force: Boolean = false) {
        withContext(io) {
            syncMutex.withLock {
                // Marco la descarga como en marcha para que la pantalla lo sepa.
                _catalogProgress.value = CatalogProgress(isRunning = true)

                try {
                    if (!force && canUseSavedCatalog()) return@withLock
                    downloadCatalog()
                } finally {
                    _catalogProgress.value = _catalogProgress.value.copy(isRunning = false)
                }
            }
        }
    }

    // Si ya tengo jugadores y la última descarga es reciente, no hago nada.
    private suspend fun canUseSavedCatalog(): Boolean {
        if (playerDao.count() == 0) return false

        val lastSync = syncMetaDao.get(SyncKeys.CATALOG) ?: return false
        return System.currentTimeMillis() - lastSync <= CATALOG_TTL_MS
    }

    // Pido los 30 equipos, los guardo y luego voy a por las plantillas.
    private suspend fun downloadCatalog() {
        val now = System.currentTimeMillis()

        val teams = siteApi.teams()
            .flattenTeams()
            .map { it.toEntity(now) }

        teamDao.upsertAll(teams)

        // Ya sé cuántos equipos hay: el contador puede mostrar el total.
        _catalogProgress.value = CatalogProgress(isRunning = true, total = teams.size)

        val completed = AtomicInteger(0)
        // De 4 en 4, que si lanzo 30 peticiones a la vez ESPN se queja.
        val semaphore = Semaphore(permits = MAX_PARALLEL_DOWNLOADS)

        coroutineScope {
            teams.map { team ->
                async {
                    semaphore.withPermit {
                        val players = siteApi.roster(team.id).team.athletes
                            .map { it.toEntity(team, now) }

                        playerDao.upsertAll(players)

                        // Cada plantilla terminada suma uno al contador.
                        _catalogProgress.value = _catalogProgress.value.copy(
                            done = completed.incrementAndGet()
                        )
                    }
                }
            }.awaitAll()
        }

        // Apunto la hora para saber cuándo toca volver a descargar.
        syncMetaDao.set(SyncKeys.CATALOG, now)
    }

    // ---------------- Estadísticas ----------------

    suspend fun refreshStats(playerId: Int, force: Boolean = false) {
        withContext(io) {
            // Si las stats tienen menos de 6 horas, no las pido otra vez.
            if (!force && hasFreshStats(playerId)) return@withContext

            downloadStats(playerId)
        }
    }

    private suspend fun hasFreshStats(playerId: Int): Boolean {
        val lastUpdate = playerDao.statsUpdatedAt(playerId) ?: return false
        return System.currentTimeMillis() - lastUpdate < STATS_TTL_MS
    }

    private suspend fun downloadStats(playerId: Int) {
        val now = System.currentTimeMillis()
        val stats = commonApi.stats(playerId).toEntities(playerId, now)
        playerDao.upsertStats(stats)
    }

    // ---------------- Favoritos ----------------

    suspend fun toggleFavorite(playerId: Int) {
        withContext(io) { favoriteDao.toggle(playerId) }
    }

    suspend fun lastCatalogSync(): Long? = withContext(io) {
        syncMetaDao.get(SyncKeys.CATALOG)
    }

    suspend fun clearStats() {
        withContext(io) { playerDao.clearStats() }
    }

    companion object {
        private const val MAX_PARALLEL_DOWNLOADS = 4
        private const val CATALOG_TTL_MS = 12 * 60 * 60 * 1000L // 12 horas
        private const val STATS_TTL_MS = 6 * 60 * 60 * 1000L // 6 horas
    }
}
