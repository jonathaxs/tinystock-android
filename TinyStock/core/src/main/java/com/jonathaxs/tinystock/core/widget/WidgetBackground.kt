package com.jonathaxs.tinystock.core.widget

/** Fundo dos widgets. Porte do `WidgetBackgroundMode` do iOS, com os mesmos valores gravados. */
enum class WidgetBackgroundMode(val rawValue: String) {
    /** Fundo do sistema, claro ou escuro. */
    System("system"),

    /** Gradiente na cor de destaque do app. */
    Accent("accent"),

    /** Gradiente na cor escolhida pela pessoa. */
    Custom("custom");

    companion object {
        const val STORAGE_KEY = "widget.background.mode"

        fun fromRawValue(raw: String?): WidgetBackgroundMode = entries.firstOrNull { it.rawValue == raw } ?: System
    }
}

/**
 * Contas de cor do fundo dos widgets, iguais as do iOS. Fica no :core sem UI: trabalha com ARGB cru
 * (0xAARRGGBB) e a camada de UI monta o gradiente e a cor do texto.
 */
object WidgetBackground {
    const val COLOR_STORAGE_KEY = "widget.background.color"

    /** Azul padrao antes de a pessoa escolher outra cor (o mesmo do iOS). */
    const val DEFAULT_CUSTOM_ARGB = 0xFF007AFFL

    /** Cores do modo personalizado: o Android nao tem seletor de cor do sistema, entao vira uma paleta. */
    val palette: List<Long> = listOf(
        0xFFFF3B30L, 0xFFFF9500L, 0xFFFFCC00L, 0xFF34C759L,
        0xFF32ADE6L, 0xFF007AFFL, 0xFF5856D6L, 0xFFAF52DEL,
        0xFFFF2D55L, 0xFFA2845EL, 0xFF8E8E93L, 0xFF1C1C1EL,
    )

    /** Preto em fundo claro, branco em fundo escuro (luminancia acima de 0.6 pede preto), como no iOS. */
    fun contrastingTextArgb(baseArgb: Long): Long {
        val luminance = 0.299 * red(baseArgb) + 0.587 * green(baseArgb) + 0.114 * blue(baseArgb)
        return if (luminance > 0.6) 0xFF000000L else 0xFFFFFFFFL
    }

    /** Topo do gradiente: a base misturada com 18% de branco. */
    fun lighterArgb(baseArgb: Long): Long = mix(baseArgb) { it + (1 - it) * 0.18 }

    /** Pe do gradiente: a base 30% mais escura. */
    fun darkerArgb(baseArgb: Long): Long = mix(baseArgb) { it * (1 - 0.30) }

    private fun red(argb: Long) = ((argb shr 16) and 0xFF) / 255.0
    private fun green(argb: Long) = ((argb shr 8) and 0xFF) / 255.0
    private fun blue(argb: Long) = (argb and 0xFF) / 255.0

    private fun mix(argb: Long, transform: (Double) -> Double): Long {
        fun channel(value: Double) = (transform(value).coerceIn(0.0, 1.0) * 255).toLong() and 0xFF
        return 0xFF000000L or (channel(red(argb)) shl 16) or (channel(green(argb)) shl 8) or channel(blue(argb))
    }
}
