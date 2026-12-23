package com.jonathaxs.tinystock.core.model

import com.jonathaxs.tinystock.core.format.CurrencyFormatter
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.util.Locale

/** Porte de `AppCurrencyTests.swift`. */
class AppCurrencyTest {

    private val brazil = Locale.forLanguageTag("pt-BR")
    private val japan = Locale.JAPAN

    @Before
    fun setUp() {
        AppCurrency.deviceLocale = { brazil }
    }

    @After
    fun tearDown() {
        AppCurrency.selectedCode = { null }
        AppCurrency.deviceLocale = { Locale.getDefault() }
    }

    @Test
    fun automaticoUsaAMoedaDaRegiao() {
        assertEquals("BRL", AppCurrency.resolvedCode(null, brazil))
        assertEquals("USD", AppCurrency.resolvedCode(null, Locale.US))
        assertEquals("EUR", AppCurrency.resolvedCode(null, Locale.GERMANY))
    }

    @Test
    fun regiaoVenceOIdioma() {
        assertEquals("BRL", AppCurrency.regionCode(Locale.forLanguageTag("en-BR")))
    }

    @Test
    fun semRegiaoUsaOPadrao() {
        assertEquals(AppCurrency.FALLBACK_CODE, AppCurrency.regionCode(Locale.ENGLISH))
    }

    @Test
    fun escolhaValeEInvalidaVoltaParaARegiao() {
        assertEquals("EUR", AppCurrency.resolvedCode("EUR", brazil))
        assertEquals("BRL", AppCurrency.resolvedCode("", brazil))
        assertEquals("BRL", AppCurrency.resolvedCode("XYZ1", brazil))
    }

    @Test
    fun listaIncluiAMoedaDaRegiaoSemRepetir() {
        assertTrue("ISK" in AppCurrency.options(Locale.forLanguageTag("is-IS")))
        assertEquals(AppCurrency.offeredCodes.size, AppCurrency.options(brazil).toSet().size)
        assertEquals(AppCurrency.offeredCodes.size, AppCurrency.sortedOptions(brazil).size)
    }

    @Test
    fun todaMoedaOferecidaTemNome() {
        for (code in AppCurrency.offeredCodes) assertNotEquals(code, AppCurrency.localizedName(code, brazil))
    }

    @Test
    fun formatadorSegueARegiaoEAEscolha() {
        AppCurrency.deviceLocale = { Locale.US }
        assertEquals("$18.00", CurrencyFormatter.string(BigDecimal(18), Locale.US))
        AppCurrency.selectedCode = { "EUR" }
        assertEquals("€18.00", CurrencyFormatter.string(BigDecimal(18), Locale.US))
    }

    @Test
    fun idiomaDoAppSemRegiaoMantemAMoedaDoAparelho() {
        // App em alemao num aparelho brasileiro: separadores do alemao, moeda do Brasil.
        assertEquals("BRL", AppCurrency.currentCode())
        assertTrue(CurrencyFormatter.string(BigDecimal(18), Locale.GERMAN).startsWith("18,00"))
        assertTrue("R$" in CurrencyFormatter.string(BigDecimal(18), Locale.GERMAN) ||
            "BRL" in CurrencyFormatter.string(BigDecimal(18), Locale.GERMAN))
    }

    @Test
    fun moedaSemCentavosNaoMostraCasasDecimais() {
        assertEquals("1200", CurrencyFormatter.editableText(BigDecimal(1200), japan, "JPY"))
        assertEquals("10.5", CurrencyFormatter.editableText(BigDecimal("10.5"), japan, "JPY"))
        assertFalse(CurrencyFormatter.string(BigDecimal(1200), japan, "JPY").contains("."))
    }
}
