package com.jonathaxs.tinystock

import android.app.Application
import android.app.LocaleManager
import android.content.res.Resources
import android.os.Build
import androidx.compose.runtime.mutableStateOf
import com.jonathaxs.tinystock.core.data.AppPreferences
import com.jonathaxs.tinystock.core.data.DirectoryImageFileStore
import com.jonathaxs.tinystock.core.data.ImageFileStore
import com.jonathaxs.tinystock.core.data.TinyStockStore
import com.jonathaxs.tinystock.core.data.room.DatabaseProvider
import com.jonathaxs.tinystock.core.data.room.RoomTinyStockStore
import com.jonathaxs.tinystock.core.model.AppCurrency
import com.jonathaxs.tinystock.notifications.OrderReminderCoordinator
import com.jonathaxs.tinystock.notifications.ReminderNotifications
import com.jonathaxs.tinystock.notifications.WorkManagerOrderReminderCenter
import com.jonathaxs.tinystock.widget.TinyStockWidgets
import com.jonathaxs.tinystock.widget.WidgetLink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

/** Guarda as dependencias do app (sem Hilt/Koin): banco, preferencias, pasta das fotos e lembretes. */
class TinyStockApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        container.observeCurrency()
        ReminderNotifications.createChannels(this)
        container.reminders.start()
        TinyStockWidgets.start(this, container.appScope)
    }
}

class AppContainer(private val application: Application) {
    val store: TinyStockStore by lazy { RoomTinyStockStore(DatabaseProvider.get(application)) }
    val preferences: AppPreferences by lazy { AppPreferences.from(application) }
    val images: ImageFileStore by lazy { DirectoryImageFileStore(File(application.filesDir, "images")) }

    /** Vive enquanto o processo do app existir, inclusive so para mostrar um lembrete. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * Moeda escolhida (null = automatica). E um estado do Compose porque o formatador le daqui: a tela que
     * mostra um preco passa a redesenhar quando a escolha muda.
     */
    val currencyCode = mutableStateOf<String?>(null)

    /** Guardado porque perguntar ao sistema tem custo e cada preco da tela precisa da regiao. */
    private val deviceLocale = mutableStateOf(readSystemLocale())

    /** A regiao so muda nos ajustes do sistema, entao basta ler de novo quando o app volta. */
    fun refreshDeviceLocale() {
        deviceLocale.value = readSystemLocale()
    }

    fun observeCurrency() {
        AppCurrency.deviceLocale = { deviceLocale.value }
        AppCurrency.selectedCode = { currencyCode.value }
        appScope.launch { preferences.currencyCode.collect { currencyCode.value = it } }
    }

    /** Primeiro idioma do sistema que tem regiao, sem o idioma escolhido so para o app. */
    private fun readSystemLocale(): Locale {
        val locales = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            application.getSystemService(LocaleManager::class.java).systemLocales
        } else {
            Resources.getSystem().configuration.locales
        }
        return (0 until locales.size()).map(locales::get).firstOrNull { it.country.isNotEmpty() }
            ?: Locale.getDefault()
    }

    /** Toque num widget esperando a Inicio abrir o destino (null = nenhum). */
    val widgetLink = MutableStateFlow<WidgetLink?>(null)

    val reminders: OrderReminderCoordinator by lazy {
        OrderReminderCoordinator(store, preferences, WorkManagerOrderReminderCenter(application, preferences), appScope)
    }
}

/** Atalho para os ViewModels (`AndroidViewModel`) chegarem ao [AppContainer]. */
val Application.container: AppContainer
    get() = (this as TinyStockApplication).container
