package com.jonathaxs.tinystock.core.widget

import com.jonathaxs.tinystock.core.model.Product
import com.jonathaxs.tinystock.core.model.ProductVariant
import com.jonathaxs.tinystock.core.model.SalesOrder
import com.jonathaxs.tinystock.core.model.SalesOrderStatus
import com.jonathaxs.tinystock.core.report.HomeSummary
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

/**
 * Retrato da loja selecionada para os widgets: os numeros da caixa e os pedidos em aberto com prazo.
 * Porte do `WidgetSnapshot` do iOS. No Android o widget monta o retrato lendo o banco na hora.
 */
data class WidgetSnapshot(
    val storeName: String,
    val summary: HomeSummary,
    /** Pedidos em aberto com prazo, do prazo mais antigo para o mais novo (os atrasados vem primeiro). */
    val orders: List<WidgetOrder>,
) {
    /** Numeros da caixa com os atrasos recontados para a hora de agora. */
    fun summary(now: Instant = Instant.now(), zone: ZoneId = ZoneId.systemDefault()): HomeSummary =
        summary.copy(overdue = orders.count { it.isOverdue(now, zone) })

    companion object {
        /** Limite de pedidos guardados: o widget grande mostra poucos, mas a contagem de atrasos usa todos. */
        const val MAX_ORDERS = 50

        /** Retrato montado a partir do banco, so com o que e da loja. */
        fun build(
            storeName: String,
            products: List<Product>,
            variants: List<ProductVariant>,
            orders: List<SalesOrder>,
            now: Instant = Instant.now(),
            zone: ZoneId = ZoneId.systemDefault(),
        ): WidgetSnapshot = WidgetSnapshot(
            storeName = storeName,
            summary = HomeSummary.from(products, variants, orders, now, zone),
            orders = orders.mapNotNull(WidgetOrder::from).sortedBy { it.earliestDeadline }.take(MAX_ORDERS),
        )
    }
}

/** Um pedido em aberto no widget: o que e, em que etapa esta e o proximo prazo. */
data class WidgetOrder(
    val id: UUID,
    /** Nome do primeiro produto; null quando o pedido nao tem itens. */
    val firstProductName: String?,
    /** Quantos itens alem do primeiro, para o texto "Produto e mais N". */
    val extraItems: Int,
    val stage: Stage,
    /** Proximo prazo da etapa atual, o que aparece na linha. */
    val dueAt: Instant,
    /** Prazo mais antigo ainda pendente; passou de hoje, o pedido esta atrasado. */
    val earliestDeadline: Instant,
) {
    enum class Stage { Production, Shipping }

    fun isOverdue(now: Instant = Instant.now(), zone: ZoneId = ZoneId.systemDefault()): Boolean =
        earliestDeadline.atZone(zone).toLocalDate().isBefore(now.atZone(zone).toLocalDate())

    companion object {
        /** Mesmos prazos da regra de atraso do app (`SalesOrderSchedule.isOverdue`). Sem prazo, fica de fora. */
        fun from(order: SalesOrder): WidgetOrder? {
            val (stage, deadlines) = when (order.status) {
                SalesOrderStatus.AwaitingProduction, SalesOrderStatus.InProduction ->
                    Stage.Production to listOfNotNull(order.productionDueAt, order.shippingDueAt)
                SalesOrderStatus.ReadyToShip -> Stage.Shipping to listOfNotNull(order.shippingDueAt)
                else -> return null
            }
            val next = deadlines.firstOrNull() ?: return null
            val items = order.itemList
            return WidgetOrder(
                id = order.id,
                firstProductName = items.firstOrNull()?.productName,
                extraItems = (items.size - 1).coerceAtLeast(0),
                stage = stage,
                dueAt = next,
                earliestDeadline = deadlines.min(),
            )
        }
    }
}
