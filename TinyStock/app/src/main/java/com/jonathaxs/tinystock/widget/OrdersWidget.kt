package com.jonathaxs.tinystock.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.jonathaxs.tinystock.R
import com.jonathaxs.tinystock.core.widget.WidgetOrder
import java.time.Instant

/**
 * Widget "Pedidos": os proximos prazos de producao e despacho da loja, atrasados primeiro. Medio mostra
 * poucas linhas e o grande, mais. Porte do `OrdersWidget` do iOS; o toque abre o Calendario.
 */
class OrdersWidget : GlanceAppWidget() {

    // Tamanho real do widget: a quantidade de linhas depende da altura que a pessoa escolheu.
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = TinyStockWidgets.load(context)
        provideContent { GlanceTheme { Content(state) } }
    }

    @Composable
    private fun Content(state: WidgetState) {
        val context = LocalContext.current
        val palette = WidgetPalette(state, context)
        val now = Instant.now()
        val orders = state.snapshot.orders
        // Cabecalho de ~40dp e cada linha com ~40dp.
        val capacity = ((LocalSize.current.height.value - 48f) / 40f).toInt().coerceIn(1, 7)
        val visible = orders.take(capacity)
        val hidden = orders.size - visible.size

        Column(
            GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(22.dp)
                .then(palette.background())
                .clickable(actionStartActivity(WidgetLink.Calendar.intent(context)))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Image(
                    ImageProvider(R.drawable.ic_widget_calendar),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(palette.accent),
                    modifier = GlanceModifier.size(18.dp),
                )
                Spacer(GlanceModifier.width(6.dp))
                Text(
                    context.getString(R.string.widgets_orders_name),
                    style = TextStyle(color = palette.primary, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight(),
                )
                Text(
                    state.snapshot.storeName,
                    style = TextStyle(color = palette.secondary, fontSize = 12.sp),
                    maxLines = 1,
                )
            }
            Spacer(GlanceModifier.height(6.dp))
            if (orders.isEmpty()) {
                Box(GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.Center) {
                    Text(
                        context.getString(R.string.widgets_orders_empty),
                        style = TextStyle(color = palette.secondary, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                    )
                }
            } else {
                for (order in visible) {
                    OrderRow(context, order, order.isOverdue(now), palette)
                }
                if (hidden > 0) {
                    Text(
                        context.getString(R.string.widgets_orders_more, hidden),
                        style = TextStyle(color = palette.secondary, fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        modifier = GlanceModifier.padding(start = 26.dp, top = 2.dp),
                    )
                }
            }
        }
    }

    @Composable
    private fun OrderRow(context: Context, order: WidgetOrder, overdue: Boolean, palette: WidgetPalette) {
        val title = WidgetText.title(context, order)
        val deadline = WidgetText.deadline(context, order)
        val badge = context.getString(R.string.order_calendar_overdueBadge)
        val icon = when (order.stage) {
            WidgetOrder.Stage.Production -> R.drawable.ic_widget_hammer
            WidgetOrder.Stage.Shipping -> R.drawable.ic_widget_box
        }
        Row(
            GlanceModifier
                .fillMaxWidth()
                .height(40.dp)
                .semantics { contentDescription = listOfNotNull(title, deadline, badge.takeIf { overdue }).joinToString(", ") },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                ImageProvider(icon),
                contentDescription = null,
                colorFilter = ColorFilter.tint(palette.accent),
                modifier = GlanceModifier.size(18.dp),
            )
            Spacer(GlanceModifier.width(8.dp))
            Column(GlanceModifier.defaultWeight()) {
                Text(
                    title,
                    style = TextStyle(color = palette.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1,
                )
                Text(deadline, style = TextStyle(color = palette.secondary, fontSize = 12.sp), maxLines = 1)
            }
            if (overdue) {
                Text(badge, style = TextStyle(color = palette.overdue, fontSize = 12.sp, fontWeight = FontWeight.Bold))
            }
        }
    }
}

/** Liga o widget "Pedidos" ao sistema. */
class OrdersWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = OrdersWidget()
}
