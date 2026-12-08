package com.nbapulse.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.nbapulse.app.core.database.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

// El toggle va en una transacción para que dos toques rápidos
// no dejen la tabla a medias.
@Dao
abstract class FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE playerId = :playerId")
    abstract suspend fun delete(playerId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE playerId = :playerId)")
    abstract suspend fun isFavorite(playerId: Int): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE playerId = :playerId)")
    abstract fun observeIsFavorite(playerId: Int): Flow<Boolean>

    @Transaction
    open suspend fun toggle(playerId: Int) {
        if (isFavorite(playerId)) {
            delete(playerId)
        } else {
            insert(FavoriteEntity(playerId, System.currentTimeMillis()))
        }
    }
}
