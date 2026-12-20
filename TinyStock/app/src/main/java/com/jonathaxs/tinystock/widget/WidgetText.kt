package com.jonathaxs.tinystock.widget

import android.content.Context
import android.text.format.DateFormat
import com.jonathaxs.tinystock.R
import com.jonathaxs.tinystock.core.report.HomeSummary
import com.jonathaxs.tinystock.core.widget.WidgetOrder
import java.text.NumberFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Textos dos widgets, os mesmos da Inicio e da fila do Calendario. */
internal object WidgetText {

    /** Uma frase so, do que mais pede atencao para o que menos pede (igual a Inicio). */
    fun status(context: Context, summary: HomeSummary): String = when {
        summary.products == 0 -> context.getString(R.string.home_status_empty)
        summary.overdue > 0 -> context.getString(R.string.home_status_overdue, summary.overdue)
        summary.outOfStock > 0 -> context.getString(R.string.home_status_outOfStock, summary.outOfStock)
        summary.openOrders > 0 -> context.getString(R.string.home_status_open, summary.openOrders)
        else -> context.getString(R.string.home_status_allGood)
    }

    fun boxDescription(context: Context, summary: HomeSummary): String = context.getString(
        R.string.home_box_a11y,
        summary.products, summary.units, summary.production, summary.readyToShip, summary.shipped,
    )

    /** "Caneca" ou "Caneca e mais 2", como a linha do Calendario. */
    fun title(context: Context, order: WidgetOrder): String {
        val first = order.firstProductName ?: return context.getString(R.string.order_queue_untitled)
        if (order.extraItems == 0) return first
        return context.getString(
            R.string.order_queue_moreItems,
            first,
            NumberFormat.getIntegerInstance().format(order.extraItems),
        )
    }

    /** "Produzir ate 18 de dez." ou "Despachar ate ...", com dia e mes abreviado. */
    fun deadline(context: Context, order: WidgetOrder, zone: ZoneId = ZoneId.systemDefault()): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
        val pattern = DateFormat.getBestDateTimePattern(locale, "dMMM")
        val date = order.dueAt.atZone(zone).format(DateTimeFormatter.ofPattern(pattern, locale))
        val format = when (order.stage) {
            WidgetOrder.Stage.Production -> R.string.order_queue_productionDate
            WidgetOrder.Stage.Shipping -> R.string.order_queue_shippingDate
        }
        return context.getString(format, date)
    }
}
