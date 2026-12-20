package com.jonathaxs.tinystock.core.model

/**
 * Modo de aparencia do app: segue o dispositivo (padrao), sempre claro ou sempre escuro.
 * Porte do `AppearanceMode` do iOS; o [rawValue] e a chave sao os mesmos.
 */
enum class AppearanceMode(val rawValue: String) {
    System("system"),
    Light("light"),
    Dark("dark");

    /** Escuro ou nao, dado o modo do dispositivo. */
    fun isDark(systemIsDark: Boolean): Boolean = when (this) {
        System -> systemIsDark
        Light -> false
        Dark -> true
    }

    companion object {
        /** Mesma chave do `@AppStorage` do iOS. */
        const val STORAGE_KEY = "app.appearanceMode"

        val Default = System

        /** Valor salvo para o modo; desconhecido ou vazio volta para o padrao. */
        fun fromRawValue(raw: String?): AppearanceMode = entries.firstOrNull { it.rawValue == raw } ?: Default
    }
}
