package com.nbapulse.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Un equipo. El color me llega sin # y así lo guardo.
@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey val id: Int,
    val abbreviation: String,
    val displayName: String,
    val location: String,
    val color: String,
    val logoUrl: String?,
    val updatedAt: Long
)
