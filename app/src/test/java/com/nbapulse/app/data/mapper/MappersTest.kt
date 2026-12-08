package com.nbapulse.app.data.mapper

import com.nbapulse.app.core.database.entity.TeamEntity
import com.nbapulse.app.core.network.dto.AthleteDto
import com.nbapulse.app.core.network.dto.StatsResponse
import com.nbapulse.app.core.network.dto.TeamsResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Compruebo que el mapper convierte bien lo que manda ESPN.
// Los JSON están recortados a mano para no depender de la red en los tests.
class MappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val team = TeamEntity(
        id = 13,
        abbreviation = "LAL",
        displayName = "Los Angeles Lakers",
        location = "Los Angeles",
        color = "552583",
        logoUrl = "https://a.espncdn.com/i/teamlogos/nba/500/lal.png",
        updatedAt = 0L
    )

    @Test
    fun `convierte los equipos de ESPN en filas`() {
        val raw = """
            {"sports":[{"leagues":[{"teams":[
              {"team":{"id":"13","abbreviation":"LAL","displayName":"Los Angeles Lakers",
                       "location":"Los Angeles","color":"552583"}}
            ]}]}]}
        """.trimIndent()

        val teams = json.decodeFromString<TeamsResponse>(raw)
            .flattenTeams()
            .map { it.toEntity(now = 1L) }

        assertEquals(1, teams.size)
        assertEquals(13, teams.first().id)
        assertEquals("LAL", teams.first().abbreviation)
        assertEquals("552583", teams.first().color)
        assertEquals(
            "https://a.espncdn.com/i/teamlogos/nba/500/lal.png",
            teams.first().logoUrl
        )
    }

    @Test
    fun `usa la foto por id cuando el jugador no trae headshot`() {
        val dto = AthleteDto(id = "1966", displayName = "LeBron James")

        val entity = dto.toEntity(team, now = 1L)

        assertEquals(1966, entity.id)
        assertEquals(
            "https://a.espncdn.com/i/headshots/nba/players/full/1966.png",
            entity.headshotUrl
        )
        assertEquals("Los Angeles Lakers", entity.teamName)
        assertEquals(team.logoUrl, entity.teamLogoUrl)
    }

    @Test
    fun `elige la temporada mas reciente`() {
        val raw = """
            {"categories":[{"name":"averages","labels":["GP","PTS","REB"],
              "statistics":[
                {"season":{"year":2026,"displayName":"2025-26"},"stats":["70","25.0","8.0"]},
                {"season":{"year":2027,"displayName":"2026-27"},"stats":["18","26.4","8.1"]}
              ]}]}
        """.trimIndent()

        val rows = json.decodeFromString<StatsResponse>(raw).toEntities(playerId = 1, now = 0L)
        val byLabel = rows.associateBy { it.label }

        assertEquals(3, rows.size)
        assertTrue(rows.all { it.seasonYear == 2027 })
        assertEquals("2026-27", rows.first().seasonLabel)
        assertEquals("26.4", byLabel.getValue("PTS").valueText)
        assertEquals(26.4, byLabel.getValue("PTS").valueNum!!, 0.001)
    }

    @Test
    fun `guarda los pares como texto y sin numero`() {
        val raw = """
            {"categories":[{"name":"miscellaneous","labels":["GP","FG"],
              "statistics":[{"season":{"year":2027,"displayName":"2026-27"},
                "stats":["18","6.8-13.3"]}]}]}
        """.trimIndent()

        val rows = json.decodeFromString<StatsResponse>(raw).toEntities(playerId = 1, now = 0L)
        val fg = rows.first { it.label == "FG" }

        assertEquals(2, rows.size)
        assertEquals("6.8-13.3", fg.valueText)
        assertNull(fg.valueNum)
        assertEquals("miscellaneous", fg.category)
    }
}
