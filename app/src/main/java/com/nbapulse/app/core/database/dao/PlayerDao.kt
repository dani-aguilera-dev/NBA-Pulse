package com.nbapulse.app.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nbapulse.app.core.database.entity.PlayerEntity
import com.nbapulse.app.core.database.entity.PlayerStatEntity
import kotlinx.coroutines.flow.Flow

// Consultas de jugadores. La búsqueda mira el nombre y el equipo a la vez.
@Dao
interface PlayerDao {

    @Query(
        """
        SELECT * FROM players
        WHERE :query = ''
           OR displayName LIKE '%' || :query || '%'
           OR teamName    LIKE '%' || :query || '%'
        ORDER BY displayName COLLATE NOCASE
        """
    )
    fun observePlayers(query: String): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE teamId = :teamId ORDER BY displayName COLLATE NOCASE")
    fun observeByTeam(teamId: Int): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE id = :playerId")
    fun observePlayer(playerId: Int): Flow<PlayerEntity?>

    @Query(
        """
        SELECT p.* FROM players p
        INNER JOIN favorites f ON f.playerId = p.id
        ORDER BY f.addedAt DESC
        """
    )
    fun observeFavorites(): Flow<List<PlayerEntity>>

    @Upsert
    suspend fun upsertAll(players: List<PlayerEntity>)

    @Query("SELECT COUNT(*) FROM players")
    suspend fun count(): Int

    @Query(
        """
        SELECT * FROM player_stats
        WHERE playerId = :playerId
          AND seasonYear = (
              SELECT MAX(seasonYear) FROM player_stats WHERE playerId = :playerId
          )
        ORDER BY category, sortOrder
        """
    )
    fun observeLatestStats(playerId: Int): Flow<List<PlayerStatEntity>>

    @Upsert
    suspend fun upsertStats(stats: List<PlayerStatEntity>)

    @Query("SELECT MAX(updatedAt) FROM player_stats WHERE playerId = :playerId")
    suspend fun statsUpdatedAt(playerId: Int): Long?

    @Query("DELETE FROM player_stats")
    suspend fun clearStats()
}
