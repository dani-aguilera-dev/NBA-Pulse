package com.nbapulse.app.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Un jugador. Copio también el nombre del equipo para no tener que
// hacer un JOIN cada vez que pinto la lista.
@Entity(
    tableName = "players",
    foreignKeys = [
        ForeignKey(
            entity = TeamEntity::class,
            parentColumns = ["id"],
            childColumns = ["teamId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("teamId"), Index("displayName")]
)
data class PlayerEntity(
    @PrimaryKey val id: Int,
    val teamId: Int,
    val displayName: String,
    val firstName: String?,
    val lastName: String?,
    val jersey: String?,
    val positionAbbr: String?,
    val positionName: String?,
    val height: String?,
    val weight: String?,
    val age: Int?,
    val headshotUrl: String?,
    val teamName: String,
    val teamLogoUrl: String?,
    val teamColor: String?,
    val active: Boolean,
    val updatedAt: Long
)
