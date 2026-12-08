package com.nbapulse.app.domain.model

// Un equipo tal como lo usa la app.
data class Team(
    val id: Int,
    val abbreviation: String,
    val name: String,
    val location: String,
    val color: String,
    val logoUrl: String?
)
