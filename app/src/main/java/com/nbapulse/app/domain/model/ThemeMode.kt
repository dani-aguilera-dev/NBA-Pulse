package com.nbapulse.app.domain.model

// Las tres opciones de tema que puede elegir el usuario.
enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromName(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}
