package com.nbapulse.app.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nbapulse.app.core.database.entity.SyncMetaEntity

// Leer y guardar la fecha de la última sincronización.
@Dao
interface SyncMetaDao {

    @Query("SELECT value FROM sync_meta WHERE key = :key")
    suspend fun get(key: String): Long?

    @Upsert
    suspend fun set(entity: SyncMetaEntity)

    suspend fun set(key: String, value: Long) = set(SyncMetaEntity(key, value))
}
