package com.nbapulse.app.ui.common

import androidx.annotation.StringRes
import com.nbapulse.app.R
import com.nbapulse.app.domain.model.StatCategories

/**
 * Traduzco los nombres de ESPN al español solo al pintar.
 * En la base sigo guardando PTS, REB... para poder buscar por ellos.
 */
@StringRes
fun statLabelRes(raw: String): Int? = when (raw.uppercase()) {
    "GP" -> R.string.stat_gp
    "GS" -> R.string.stat_gs
    "MIN" -> R.string.stat_min
    "FG" -> R.string.stat_fg
    "FG%" -> R.string.stat_fg_pct
    "3PT" -> R.string.stat_3pt
    "3P%" -> R.string.stat_3p_pct
    "FT" -> R.string.stat_ft
    "FT%" -> R.string.stat_ft_pct
    "OR" -> R.string.stat_or
    "DR" -> R.string.stat_dr
    "REB" -> R.string.stat_reb
    "AST" -> R.string.stat_ast
    "BLK" -> R.string.stat_blk
    "STL" -> R.string.stat_stl
    "PF" -> R.string.stat_pf
    "TO" -> R.string.stat_to
    "PTS" -> R.string.stat_pts
    "DD2" -> R.string.stat_dd2
    "TD3" -> R.string.stat_td3
    "DQ" -> R.string.stat_dq
    "EJECT" -> R.string.stat_eject
    "TECH" -> R.string.stat_tech
    "FLAG" -> R.string.stat_flag
    "AST/TO" -> R.string.stat_ast_to
    "STL/TO" -> R.string.stat_stl_to
    "SC-EFF" -> R.string.stat_sc_eff
    "SH-EFF" -> R.string.stat_sh_eff
    else -> null
}

// Aclaración corta que sale debajo del nombre de la métrica.
// Si el nombre ya se entiende, devuelvo null y no pinto nada.
@StringRes
fun statHintRes(raw: String, category: String, isPair: Boolean): Int? {
    val key = raw.uppercase()
    return when {
        isPair -> R.string.hint_pair
        category == StatCategories.AVERAGES && key in SEASON_COUNTS -> R.string.hint_season
        category == StatCategories.AVERAGES && key in PER_GAME -> R.string.hint_per_game
        category == StatCategories.MISC && key in RATIOS -> R.string.hint_ratio
        category == StatCategories.MISC && key == "SC-EFF" -> R.string.hint_index
        category == StatCategories.MISC && key == "SH-EFF" -> R.string.hint_percentage
        category == StatCategories.MISC -> R.string.hint_times
        else -> null
    }
}

private val PER_GAME = setOf("MIN", "FG", "3PT", "FT", "OR", "DR", "REB", "AST", "BLK", "STL", "PF", "TO", "PTS")
private val SEASON_COUNTS = setOf("GP", "GS")
private val RATIOS = setOf("AST/TO", "STL/TO")

private val PAIR_REGEX = Regex("""^\d+(?:\.\d+)?-\d+(?:\.\d+)?$""")

// Los decimales los pongo con coma y los pares tipo 6.8-13.3
// los convierto en "6,8 de 13,3", que se entiende mucho mejor.
data class FormattedStat(
    val text: String,
    val isPair: Boolean
)

fun formatStatValue(raw: String): FormattedStat {
    val value = raw.trim()

    if (PAIR_REGEX.matches(value)) {
        val parts = value.split("-", limit = 2)
        return FormattedStat(
            text = "${decimal(parts[0])} de ${decimal(parts[1])}",
            isPair = true
        )
    }

    return FormattedStat(text = decimal(value), isPair = false)
}

private fun decimal(text: String): String = text.replace('.', ',')
