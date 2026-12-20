package com.jonathaxs.tinystock.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import androidx.glance.background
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
import androidx.glance.unit.ColorProvider
import com.jonathaxs.tinystock.R
import com.jonathaxs.tinystock.core.report.HomeSummary
import com.jonathaxs.tinystock.ui.home.StockBoxBar
import com.jonathaxs.tinystock.ui.home.StockBoxColors
import com.jonathaxs.tinystock.ui.home.stockBoxBitmap
import java.text.NumberFormat

/**
 * Widget "Estoque": a caixa da Inicio com os numeros da loja. Pequeno: nome e caixa. Medio: caixa, nome,
 * frase de status e as tres barras com legenda. Porte do `StockWidget` do iOS; o toque abre a Inicio.
 */
class StockWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(setOf(SMALL, MEDIUM))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = TinyStockWidgets.load(context)
        provideContent { GlanceTheme { Content(state) } }
    }

    @Composable
    private fun Content(state: WidgetState) {
        val context = LocalContext.current
        val palette = WidgetPalette(state, context)
        val summary = state.snapshot.summary()
        val wide = LocalSize.current.width >= MEDIUM.width
        val box = boxBitmap(context, summary, palette)
        Box(
            GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .cornerRadius(22.dp)
                .then(palette.background())
                .clickable(actionStartActivity(WidgetLink.Home.intent(context)))
                .semantics { contentDescription = "${state.snapshot.storeName}. ${WidgetText.boxDescription(context, summary)}" },
            contentAlignment = Alignment.Center,
        ) {
            if (wide) {
                Row(
                    GlanceModifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(ImageProvider(box), contentDescription = null, modifier = GlanceModifier.size(92.dp, 116.dp))
                    Spacer(GlanceModifier.width(10.dp))
                    Column(GlanceModifier.defaultWeight()) {
                        Text(
                            state.snapshot.storeName,
                            style = TextStyle(color = palette.primary, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                        Text(
                            WidgetText.status(context, summary),
                            style = TextStyle(color = palette.secondary, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                            maxLines = 2,
                        )
                        Spacer(GlanceModifier.height(6.dp))
                        LegendRow(StockBoxColors.teal.right, context.getString(R.string.home_box_info_production), summary.production, palette)
                        LegendRow(StockBoxColors.graphite(palette.isDark).right, context.getString(R.string.home_box_info_ready), summary.readyToShip, palette)
                        LegendRow(StockBoxColors.deepTeal.right, context.getString(R.string.home_box_info_shipped), summary.shipped, palette)
                    }
                }
            } else {
                Column(
                    GlanceModifier.fillMaxSize().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        state.snapshot.storeName,
                        style = TextStyle(color = palette.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    Image(
                        ImageProvider(box),
                        contentDescription = null,
                        modifier = GlanceModifier.defaultWeight().fillMaxWidth(),
                    )
                }
            }
        }
    }

    /** Desenho da caixa em bitmap, com os numeros e as cores das barras no tema atual. */
    private fun boxBitmap(context: Context, summary: HomeSummary, palette: WidgetPalette) = stockBoxBitmap(
        context = context,
        leftValue = summary.products,
        leftLabel = context.getString(R.string.home_box_products),
        rightValue = summary.units,
        rightLabel = context.getString(R.string.home_box_units),
        bars = listOf(
            StockBoxBar(summary.production, StockBoxColors.teal),
            StockBoxBar(summary.readyToShip, StockBoxColors.graphite(palette.isDark)),
            StockBoxBar(summary.shipped, StockBoxColors.deepTeal),
        ),
        labelColor = palette.primaryColor,
    )

    @Composable
    private fun LegendRow(dot: Color, label: String, value: Int, palette: WidgetPalette) {
        Row(GlanceModifier.fillMaxWidth().padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                GlanceModifier
                    .size(10.dp, 6.dp)
                    .cornerRadius(3.dp)
                    .background(ColorProvider(dot)),
            ) {}
            Spacer(GlanceModifier.width(6.dp))
            Text(
                label,
                style = TextStyle(color = palette.secondary, fontSize = 11.sp),
                maxLines = 1,
                modifier = GlanceModifier.defaultWeight(),
            )
            Text(
                NumberFormat.getIntegerInstance().format(value),
                style = TextStyle(color = palette.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold),
            )
        }
    }

    companion object {
        private val SMALL = DpSize(110.dp, 110.dp)
        private val MEDIUM = DpSize(250.dp, 110.dp)
    }
}

/** Liga o widget "Estoque" ao sistema. */
class StockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StockWidget()
}
