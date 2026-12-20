package com.jonathaxs.tinystock.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.jonathaxs.tinystock.R
import com.jonathaxs.tinystock.TinyStockApplication
import com.jonathaxs.tinystock.core.model.AppAccentColor
import com.jonathaxs.tinystock.core.report.HomeSummary
import com.jonathaxs.tinystock.core.service.StoreProfileService
import com.jonathaxs.tinystock.core.widget.WidgetBackgroundMode
import com.jonathaxs.tinystock.core.widget.WidgetSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Tudo que um widget desenha: o retrato da loja e o fundo escolhido. */
data class WidgetState(
    val snapshot: WidgetSnapshot,
    val mode: WidgetBackgroundMode,
    val accent: AppAccentColor,
    val customArgb: Long,
)

/**
 * Ponto unico dos widgets da tela inicial: monta o retrato lendo o banco e manda redesenhar. Equivale ao
 * `WidgetSnapshotStore.publish` + `WidgetCenter.reloadAllTimelines()` do iOS.
 */
object TinyStockWidgets {

    /** Observa banco e preferencias e redesenha os widgets a cada mudanca (varias seguidas viram uma). */
    @OptIn(FlowPreview::class)
    fun start(context: Context, scope: CoroutineScope) {
        val container = (context.applicationContext as TinyStockApplication).container
        val preferences = container.preferences
        scope.launch {
            combine(
                container.store.observeWidgetChanges(),
                preferences.selectedStoreRaw,
                preferences.accentColor,
                preferences.widgetBackgroundMode,
                preferences.widgetCustomColor,
            ) { _, _, _, _, _ -> }
                // O primeiro valor e o estado atual: o sistema ja desenhou o widget ao ser adicionado.
                .drop(1)
                .debounce(600)
                .collect { updateAll(context) }
        }
    }

    suspend fun updateAll(context: Context) {
        try {
            StockWidget().updateAll(context)
            OrdersWidget().updateAll(context)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // Sem widget na tela ou sistema ocupado: fica para a proxima mudanca.
        }
    }

    /** Le a loja selecionada (ou a primeira ativa) e o fundo escolhido. */
    suspend fun load(context: Context): WidgetState {
        val container = (context.applicationContext as TinyStockApplication).container
        val preferences = container.preferences
        val store = container.store
        val snapshot = try {
            val active = StoreProfileService.orderedForDisplay(store.stores().filter { it.isActive })
            val selectedID = preferences.load()
            val selected = active.firstOrNull { it.id == selectedID } ?: active.firstOrNull()
            if (selected == null) {
                emptySnapshot(context)
            } else {
                WidgetSnapshot.build(
                    storeName = selected.name,
                    products = store.products(selected.id),
                    variants = store.variants(selected.id),
                    orders = store.orders(selected.id),
                )
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            emptySnapshot(context)
        }
        return WidgetState(
            snapshot = snapshot,
            mode = preferences.widgetBackgroundMode.first(),
            accent = preferences.accentColor.first(),
            customArgb = preferences.widgetCustomColor.first(),
        )
    }

    private fun emptySnapshot(context: Context) =
        WidgetSnapshot(context.getString(R.string.store_default_name), HomeSummary(), emptyList())
}
