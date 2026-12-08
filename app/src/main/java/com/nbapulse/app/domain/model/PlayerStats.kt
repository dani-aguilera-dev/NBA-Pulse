package com.nbapulse.app.domain.model

// Una métrica ya lista para pintar: el nombre, el valor y si se puede usar como número.
data class StatLine(
    val label: String,
    val valueText: String,
    val valueNum: Double?,
    val sortOrder: Int
)

// Las stats de una temporada, agrupadas por categoría (promedios, totales, misc).
data class PlayerStats(
    val playerId: Int,
    val seasonYear: Int,
    val seasonLabel: String,
    val categories: Map<String, List<StatLine>>,
    val updatedAt: Long
) {
    fun lines(category: String): List<StatLine> =
        categories[category].orEmpty().sortedBy { it.sortOrder }
}

object StatCategories {
    const val AVERAGES = "averages"
    const val TOTALS = "totals"
    const val MISC = "miscellaneous"
}
