package com.nbapulse.app.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nbapulse.app.core.database.entity.TeamEntity
import kotlinx.coroutines.flow.Flow

// Consultas de equipos. Room me devuelve Flow y me avisa cuando cambia algo.
@Dao
interface TeamDao {

    @Query("SELECT * FROM teams ORDER BY displayName COLLATE NOCASE")
    fun observeAll(): Flow<List<TeamEntity>>

    @Query("SELECT * FROM teams WHERE id = :teamId")
    fun observeTeam(teamId: Int): Flow<TeamEntity?>

    @Upsert
    suspend fun upsertAll(teams: List<TeamEntity>)

    @Query("SELECT COUNT(*) FROM teams")
    suspend fun count(): Int
}
