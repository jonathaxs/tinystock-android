package com.jonathaxs.tinystock.core.model

import java.text.Collator
import java.util.Currency
import java.util.Locale

/**
 * Moeda dos precos: a da regiao do aparelho (padrao) ou a escolhida em Ajustes > Moeda.
 * Porte do `AppCurrency` do iOS; a chave e a lista de moedas sao as mesmas.
 */
object AppCurrency {

    /** Mesma chave do iOS. */
    const val STORAGE_KEY = "app.currencyCode"

    /** Usada so quando o aparelho nao informa a regiao. */
    const val FALLBACK_CODE = "USD"

    /** Moedas oferecidas nos Ajustes. A da regiao do aparelho entra sozinha se nao estiver aqui. */
    val offeredCodes = listOf(
        "AED", "AOA", "ARS", "AUD", "BOB", "BRL", "CAD", "CHF", "CLP", "CNY", "COP", "CVE", "CZK", "DKK",
        "EGP", "EUR", "GBP", "HKD", "HUF", "IDR", "ILS", "INR", "JPY", "KES", "KRW", "MAD", "MXN", "MYR",
        "MZN", "NGN", "NOK", "NZD", "PEN", "PHP", "PLN", "PYG", "RON", "SAR", "SEK", "SGD", "THB", "TRY",
        "TWD", "UAH", "USD", "UYU", "VND", "ZAR",
    )

    /**
     * Le a moeda escolhida (null = automatica). O app troca por uma leitura de estado do Compose, para as
     * telas redesenharem os precos quando a escolha muda.
     */
    @Volatile
    var selectedCode: () -> String? = { null }

    /**
     * Locale do aparelho, de onde sai a regiao. Nao e o `Locale.getDefault()`: com um idioma escolhido so
     * para o app ele vem sem regiao ("de"). O app troca pela leitura do sistema.
     */
    @Volatile
    var deviceLocale: () -> Locale = { Locale.getDefault() }

    /** Moeda em uso agora no app. */
    fun currentCode(): String = resolvedCode(selectedCode())

    /** Moeda da regiao do aparelho, nao do idioma: celular em ingles no Brasil continua em real. */
    fun regionCode(locale: Locale = deviceLocale()): String =
        runCatching { Currency.getInstance(locale)?.currencyCode }.getOrNull() ?: FALLBACK_CODE

    /** Moeda em uso: a escolhida, se for valida, ou a da regiao. */
    fun resolvedCode(selected: String?, locale: Locale = deviceLocale()): String =
        selected?.takeIf { it in options(locale) } ?: regionCode(locale)

    /** Codigos da lista dos Ajustes, sem ordem de exibicao. */
    fun options(locale: Locale = deviceLocale()): List<String> {
        val region = regionCode(locale)
        return if (region in offeredCodes) offeredCodes else offeredCodes + region
    }

    /** Nome da moeda no idioma do aparelho, com inicial maiuscula para a lista. */
    fun localizedName(code: String, locale: Locale = Locale.getDefault()): String =
        Currency.getInstance(code).getDisplayName(locale).replaceFirstChar { it.titlecase(locale) }

    /** Lista dos Ajustes em ordem alfabetica do nome mostrado no idioma do app. */
    fun sortedOptions(language: Locale = Locale.getDefault()): List<String> {
        val collator = Collator.getInstance(language)
        return options()
            .map { it to localizedName(it, language) }
            .sortedWith { a, b -> collator.compare(a.second, b.second) }
            .map { it.first }
    }

    /** Casas decimais da moeda: 2 no real e no dolar, 0 no iene e no won. */
    fun fractionDigits(code: String): Int = Currency.getInstance(code).defaultFractionDigits.coerceIn(0, 2)
}
