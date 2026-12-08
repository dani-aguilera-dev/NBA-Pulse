package com.nbapulse.app.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// Una fila por métrica. La clave es jugador + temporada + categoría + nombre.
@Entity(
    tableName = "player_stats",
    primaryKeys = ["playerId", "seasonYear", "category", "label"],
    foreignKeys = [
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("playerId")]
)
data class PlayerStatEntity(
    val playerId: Int,
    val seasonYear: Int,
    val seasonLabel: String,
    val category: String,
    val label: String,
    val valueText: String,
    val valueNum: Double?,
    val sortOrder: Int,
    val updatedAt: Long
)
