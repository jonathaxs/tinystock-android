package com.jonathaxs.tinystock.core.widget

import com.jonathaxs.tinystock.core.model.SalesOrder
import com.jonathaxs.tinystock.core.model.SalesOrderItem
import com.jonathaxs.tinystock.core.model.SalesOrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

/** Testes do retrato dos widgets e das contas de cor do fundo (porte dos testes do iOS). */
class WidgetSnapshotTest {

    private val storeID = UUID.randomUUID()
    private val zone: ZoneId = ZoneId.of("America/Sao_Paulo")

    private fun date(day: Int, hour: Int = 12): Instant =
        ZonedDateTime.of(2026, 12, day, hour, 0, 0, 0, zone).toInstant()

    private fun order(
        status: SalesOrderStatus,
        production: Instant? = null,
        shipping: Instant? = null,
        products: List<String> = listOf("Caneca"),
    ) = SalesOrder(
        storeID = storeID,
        statusRawValue = status.rawValue,
        productionDueAt = production,
        shippingDueAt = shipping,
        items = products.mapIndexed { index, name -> SalesOrderItem(storeID = storeID, productName = name, position = index) },
    )

    @Test
    fun pedidoSemPrazoOuEncerradoFicaDeFora() {
        assertNull(WidgetOrder.from(order(SalesOrderStatus.InProduction)))
        assertNull(WidgetOrder.from(order(SalesOrderStatus.Shipped, shipping = date(10))))
        assertNull(WidgetOrder.from(order(SalesOrderStatus.Completed, shipping = date(10))))
    }

    @Test
    fun producaoUsaOPrazoMaisCedo() {
        val widget = WidgetOrder.from(
            order(SalesOrderStatus.AwaitingProduction, production = date(12), shipping = date(9), products = listOf("A", "B", "C")),
        )!!
        assertEquals(WidgetOrder.Stage.Production, widget.stage)
        assertEquals(date(12), widget.dueAt)
        assertEquals(date(9), widget.earliestDeadline)
        assertEquals("A", widget.firstProductName)
        assertEquals(2, widget.extraItems)
    }

    @Test
    fun atrasoERecontadoNaHoraDoWidget() {
        val snapshot = WidgetSnapshot.build(
            storeName = "Loja",
            products = emptyList(),
            variants = emptyList(),
            orders = listOf(
                order(SalesOrderStatus.ReadyToShip, shipping = date(21)),
                order(SalesOrderStatus.InProduction, production = date(19)),
            ),
            now = date(18),
            zone = zone,
        )
        // Mais antigo primeiro.
        assertEquals(date(19), snapshot.orders.first().dueAt)
        assertEquals(0, snapshot.summary(date(18), zone).overdue)
        assertEquals(1, snapshot.summary(date(20), zone).overdue)
        assertEquals(2, snapshot.summary(date(22), zone).overdue)
        assertFalse(snapshot.orders.last().isOverdue(date(21, 23), zone))
        assertTrue(snapshot.orders.last().isOverdue(date(22, 0), zone))
    }

    @Test
    fun modoDeFundoDesconhecidoVoltaParaOSistema() {
        assertEquals(WidgetBackgroundMode.System, WidgetBackgroundMode.fromRawValue(null))
        assertEquals(WidgetBackgroundMode.System, WidgetBackgroundMode.fromRawValue("x"))
        assertEquals(WidgetBackgroundMode.Custom, WidgetBackgroundMode.fromRawValue("custom"))
    }

    @Test
    fun textoContrastaComOFundo() {
        assertEquals(0xFF000000L, WidgetBackground.contrastingTextArgb(0xFFFFCC00L))
        assertEquals(0xFFFFFFFFL, WidgetBackground.contrastingTextArgb(0xFF007AFFL))
        assertEquals(0xFFFFFFFFL, WidgetBackground.lighterArgb(0xFFFFFFFFL))
        assertEquals(0xFF000000L, WidgetBackground.darkerArgb(0xFF000000L))
    }
}
