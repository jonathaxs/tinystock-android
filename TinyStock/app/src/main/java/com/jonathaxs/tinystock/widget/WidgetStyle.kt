package com.jonathaxs.tinystock.widget

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.ImageProvider
import androidx.glance.background
import androidx.glance.unit.ColorProvider
import com.jonathaxs.tinystock.MainActivity
import com.jonathaxs.tinystock.core.widget.WidgetBackground
import com.jonathaxs.tinystock.core.widget.WidgetBackgroundMode

/**
 * Fundo e cores de texto dos widgets conforme o modo escolhido. Porte do `WidgetPalette` do iOS: no modo
 * do sistema segue claro/escuro; nos coloridos, gradiente na cor e texto preto ou branco por contraste.
 */
internal class WidgetPalette(private val state: WidgetState, context: Context) {
    private val dark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES

    /** Cor base do gradiente; null no modo do sistema. */
    val baseArgb: Long? = when (state.mode) {
        WidgetBackgroundMode.System -> null
        WidgetBackgroundMode.Accent -> if (dark) state.accent.darkArgb else state.accent.lightArgb
        WidgetBackgroundMode.Custom -> state.customArgb
    }

    val isDark: Boolean get() = dark

    private val contrast: Color? = baseArgb?.let { Color(WidgetBackground.contrastingTextArgb(it)) }

    /** Cor do texto principal ja resolvida, para o que vai desenhado em bitmap (numeros das barras). */
    val primaryColor: Color = contrast ?: if (dark) Color.White else Color.Black

    val primary: ColorProvider
        @Composable get() = contrast?.let { ColorProvider(it) } ?: GlanceTheme.colors.onSurface

    val secondary: ColorProvider
        @Composable get() = contrast?.let { ColorProvider(it.copy(alpha = 0.78f)) } ?: GlanceTheme.colors.onSurfaceVariant

    /** Icones na cor de destaque; sobre fundo colorido, na cor do texto. */
    val accent: ColorProvider
        get() = ColorProvider(contrast ?: Color(if (dark) state.accent.darkArgb else state.accent.lightArgb))

    /** Vermelho do atraso; sobre fundo colorido, na cor do texto (o vermelho sumiria no gradiente). */
    val overdue: ColorProvider
        get() = ColorProvider(contrast ?: Color(if (dark) 0xFFFF453A else 0xFFFF3B30))

    @Composable
    fun background(): GlanceModifier = when (val base = baseArgb) {
        null -> GlanceModifier.background(GlanceTheme.colors.widgetBackground)
        else -> GlanceModifier.background(ImageProvider(gradient(base)))
    }

    /** O Glance nao tem gradiente: vira uma imagem esticada, na diagonal claro para escuro, como no iOS. */
    private fun gradient(baseArgb: Long, sizePx: Int = 256): Bitmap {
        val bitmap = createBitmap(sizePx, sizePx)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, sizePx.toFloat(), sizePx.toFloat(),
                WidgetBackground.lighterArgb(baseArgb).toInt(),
                WidgetBackground.darkerArgb(baseArgb).toInt(),
                Shader.TileMode.CLAMP,
            )
        }
        Canvas(bitmap).drawRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), paint)
        return bitmap
    }
}

/** Para onde o toque no widget leva. A `data` diferente por destino evita que os PendingIntents colidam. */
enum class WidgetLink(val host: String) {
    Home("home"),
    Calendar("calendar");

    fun intent(context: Context): Intent = Intent(context, MainActivity::class.java).apply {
        action = Intent.ACTION_VIEW
        data = "tinystock://$host".toUri()
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    companion object {
        fun from(intent: Intent?): WidgetLink? {
            val uri = intent?.data ?: return null
            if (uri.scheme != "tinystock") return null
            return entries.firstOrNull { it.host == uri.host }
        }
    }
}
