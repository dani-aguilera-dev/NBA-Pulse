package com.nbapulse.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nbapulse.app.core.database.dao.FavoriteDao
import com.nbapulse.app.core.database.dao.PlayerDao
import com.nbapulse.app.core.database.dao.SyncMetaDao
import com.nbapulse.app.core.database.dao.TeamDao
import com.nbapulse.app.core.database.entity.FavoriteEntity
import com.nbapulse.app.core.database.entity.PlayerEntity
import com.nbapulse.app.core.database.entity.PlayerStatEntity
import com.nbapulse.app.core.database.entity.SyncMetaEntity
import com.nbapulse.app.core.database.entity.TeamEntity

// Las 5 tablas de la app. Room me genera el resto.
@Database(
    entities = [
        TeamEntity::class,
        PlayerEntity::class,
        PlayerStatEntity::class,
        FavoriteEntity::class,
        SyncMetaEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NbaPulseDatabase : RoomDatabase() {
    abstract fun teamDao(): TeamDao
    abstract fun playerDao(): PlayerDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun syncMetaDao(): SyncMetaDao
}
