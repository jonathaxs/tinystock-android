package com.jonathaxs.tinystock.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceModeTest {

    @Test
    fun padraoSegueODispositivo() {
        assertEquals(AppearanceMode.System, AppearanceMode.Default)
        assertTrue(AppearanceMode.System.isDark(systemIsDark = true))
        assertFalse(AppearanceMode.System.isDark(systemIsDark = false))
    }

    @Test
    fun claroEEscuroIgnoramODispositivo() {
        assertFalse(AppearanceMode.Light.isDark(systemIsDark = true))
        assertTrue(AppearanceMode.Dark.isDark(systemIsDark = false))
    }

    @Test
    fun valorDesconhecidoVoltaParaOPadrao() {
        assertEquals(AppearanceMode.Dark, AppearanceMode.fromRawValue("dark"))
        assertEquals(AppearanceMode.System, AppearanceMode.fromRawValue("roxo"))
        assertEquals(AppearanceMode.System, AppearanceMode.fromRawValue(null))
    }
}
