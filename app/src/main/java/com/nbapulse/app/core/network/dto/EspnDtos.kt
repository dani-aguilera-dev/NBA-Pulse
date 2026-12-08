package com.nbapulse.app.core.network.dto

import kotlinx.serialization.Serializable

// Estas clases son solo para leer el JSON de ESPN.
// No las uso en la pantalla: para eso tengo los modelos de domain.

// ---------------- Equipos ----------------
// ESPN mete los equipos dentro de sports -> leagues -> teams.
// Por eso necesito estas clases de en medio: una por cada nivel.

@Serializable
data class TeamsResponse(val sports: List<SportDto>)

@Serializable
data class SportDto(val leagues: List<LeagueDto>)

@Serializable
data class LeagueDto(val teams: List<TeamWrapperDto>)

@Serializable
data class TeamWrapperDto(val team: TeamDto)

// Solo pongo los campos que uso. Los demás los ignora el parser.
@Serializable
data class TeamDto(
    val id: String,
    val abbreviation: String,
    val displayName: String,
    val location: String,
    val color: String? = null,
    val logos: List<LogoDto> = emptyList()
)

@Serializable
data class LogoDto(val href: String)

// ---------------- Plantilla ----------------
// De la respuesta de plantilla solo me interesa team.athletes.
// El resto del equipo lo ignoro porque ya lo tengo de la lista de equipos.

@Serializable
data class TeamResponse(val team: TeamRosterDto)

/** Del equipo solo nos interesa su plantilla; el resto del JSON se ignora. */
@Serializable
data class TeamRosterDto(val athletes: List<AthleteDto>)

// Ojo con ESPN: el id viene como texto y el headshot como URL.
// Por eso aquí son String; luego los convierto yo en el mapper.
@Serializable
data class AthleteDto(
    val id: String,
    val displayName: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val jersey: String? = null,
    val position: PositionDto? = null,
    val displayHeight: String? = null,
    val displayWeight: String? = null,
    val age: Int? = null,
    val headshot: String? = null,
    val active: Boolean = true
)

@Serializable
data class PositionDto(
    val abbreviation: String,
    val displayName: String = ""
)

// ---------------- Estadísticas ----------------
// Cada categoría trae dos listas en paralelo: labels y stats.
// En la posición 0 está el nombre de la métrica y en la 0 de stats su valor.

@Serializable
data class StatsResponse(val categories: List<CategoryDto>)

@Serializable
data class CategoryDto(
    val name: String,
    val labels: List<String>,
    val statistics: List<SeasonStatsDto>
)

// Cada elemento de statistics es una temporada entera, no un partido.
@Serializable
data class SeasonStatsDto(
    val season: SeasonDto,
    val stats: List<String>
)

@Serializable
data class SeasonDto(
    val year: Int,
    val displayName: String
)
