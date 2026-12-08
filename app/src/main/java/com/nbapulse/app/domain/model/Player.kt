package com.nbapulse.app.domain.model

// Lo que la pantalla entiende por jugador. Sin Android y sin Room.
data class Player(
    val id: Int,
    val teamId: Int,
    val name: String,
    val position: String?,
    val jersey: String?,
    val height: String?,
    val weight: String?,
    val age: Int?,
    val headshotUrl: String?,
    val teamName: String,
    val teamColor: String?,
    val teamLogoUrl: String?,
    val isActive: Boolean
) {
    val initials: String
        get() = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
}
