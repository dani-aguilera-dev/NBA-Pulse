package com.nbapulse.app.domain.model

/**
 * Cómo va la descarga del catálogo.
 * El repositorio la actualiza y las pantallas la observan.
 */
data class CatalogProgress(
    val isRunning: Boolean = false,
    val done: Int = 0,
    val total: Int = 0
)
