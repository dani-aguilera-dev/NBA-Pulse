package com.nbapulse.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Aquí apunto la última sincronización para respetar el TTL.
@Entity(tableName = "sync_meta")
data class SyncMetaEntity(
    @PrimaryKey val key: String,
    val value: Long
)

object SyncKeys {
    const val CATALOG = "catalog_last_sync"
}
