package com.nbapulse.app.data.mapper

import com.nbapulse.app.core.database.entity.PlayerEntity
import com.nbapulse.app.core.database.entity.PlayerStatEntity
import com.nbapulse.app.core.database.entity.TeamEntity
import com.nbapulse.app.core.network.dto.AthleteDto
import com.nbapulse.app.core.network.dto.StatsResponse
import com.nbapulse.app.core.network.dto.TeamDto
import com.nbapulse.app.core.network.dto.TeamsResponse
import com.nbapulse.app.domain.model.Player
import com.nbapulse.app.domain.model.PlayerStats
import com.nbapulse.app.domain.model.StatLine
import com.nbapulse.app.domain.model.Team

// Aquí traduzco lo que llega de ESPN a filas de mi base de datos,
// y luego esas filas a los modelos que entiende la pantalla.

// ---------------- De ESPN a la base de datos ----------------

// ESPN anida los equipos en tres listas. Esto las aplana en una sola.
fun TeamsResponse.flattenTeams(): List<TeamDto> =
    sports.flatMap { it.leagues }.flatMap { it.teams }.map { it.team }

// Si el equipo no trae logo, lo saco por la abreviatura.
fun TeamDto.toEntity(now: Long) = TeamEntity(
    id = id.toInt(),
    abbreviation = abbreviation.uppercase(),
    displayName = displayName,
    location = location,
    color = color.orEmpty().trimStart('#').uppercase(),
    logoUrl = logos.firstOrNull()?.href ?: teamLogoUrl(abbreviation),
    updatedAt = now
)

// Si no viene la foto, la construyo con el id del jugador.
fun AthleteDto.toEntity(team: TeamEntity, now: Long) = PlayerEntity(
    id = id.toInt(),
    teamId = team.id,
    displayName = displayName,
    firstName = firstName,
    lastName = lastName,
    jersey = jersey,
    positionAbbr = position?.abbreviation,
    positionName = position?.displayName,
    height = displayHeight,
    weight = displayWeight,
    age = age,
    headshotUrl = headshot ?: playerHeadshotUrl(id.toInt()),
    teamName = team.displayName,
    teamLogoUrl = team.logoUrl,
    teamColor = team.color,
    active = active,
    updatedAt = now
)

// Me quedo con la temporada más nueva y emparejo cada label con su valor.
// Así, si ESPN cambia el orden de las columnas, esto sigue funcionando.
fun StatsResponse.toEntities(playerId: Int, now: Long): List<PlayerStatEntity> =
    categories.flatMap { category ->
        val season = category.statistics.maxBy { it.season.year }

        category.labels.mapIndexedNotNull { index, label ->
            val value = season.stats.getOrNull(index) ?: return@mapIndexedNotNull null

            PlayerStatEntity(
                playerId = playerId,
                seasonYear = season.season.year,
                seasonLabel = season.season.displayName,
                category = category.name,
                label = label,
                valueText = value,
                valueNum = value.toDoubleOrNull(),
                sortOrder = index,
                updatedAt = now
            )
        }
    }

fun playerHeadshotUrl(playerId: Int): String =
    "https://a.espncdn.com/i/headshots/nba/players/full/$playerId.png"

fun teamLogoUrl(abbreviation: String): String =
    "https://a.espncdn.com/i/teamlogos/nba/500/${abbreviation.lowercase()}.png"

// ---------------- De la base de datos a la app ----------------

fun PlayerEntity.toDomain(): Player = Player(
    id = id,
    teamId = teamId,
    name = displayName,
    position = positionAbbr,
    jersey = jersey,
    height = height,
    weight = weight,
    age = age,
    headshotUrl = headshotUrl,
    teamName = teamName,
    teamColor = teamColor,
    teamLogoUrl = teamLogoUrl,
    isActive = active
)

fun TeamEntity.toDomain(): Team = Team(
    id = id,
    abbreviation = abbreviation,
    name = displayName,
    location = location,
    color = color,
    logoUrl = logoUrl
)

// Agrupo las filas por categoría para que la pantalla tenga
// promedios, totales y misc por separado.
fun List<PlayerStatEntity>.toPlayerStats(): PlayerStats? {
    val lastSeason = maxByOrNull { it.seasonYear } ?: return null
    val rows = filter { it.seasonYear == lastSeason.seasonYear }

    return PlayerStats(
        playerId = lastSeason.playerId,
        seasonYear = lastSeason.seasonYear,
        seasonLabel = lastSeason.seasonLabel,
        updatedAt = rows.maxOf { it.updatedAt },
        categories = rows
            .groupBy { it.category }
            .mapValues { (_, stats) ->
                stats.sortedBy { it.sortOrder }
                    .map { StatLine(it.label, it.valueText, it.valueNum, it.sortOrder) }
            }
    )
}
