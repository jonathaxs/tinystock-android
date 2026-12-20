package com.jonathaxs.tinystock.ui.settings

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jonathaxs.tinystock.R
import com.jonathaxs.tinystock.container
import com.jonathaxs.tinystock.core.model.AppAccentColor
import com.jonathaxs.tinystock.core.report.HomeSummary
import com.jonathaxs.tinystock.core.widget.WidgetBackground
import com.jonathaxs.tinystock.core.widget.WidgetBackgroundMode
import com.jonathaxs.tinystock.core.widget.WidgetSnapshot
import com.jonathaxs.tinystock.ui.components.AppPage
import com.jonathaxs.tinystock.ui.components.AppSectionLabel
import com.jonathaxs.tinystock.ui.components.AppStyle
import com.jonathaxs.tinystock.ui.components.appCard
import com.jonathaxs.tinystock.ui.home.StockBox
import com.jonathaxs.tinystock.ui.home.StockBoxBar
import com.jonathaxs.tinystock.ui.home.StockBoxColors
import com.jonathaxs.tinystock.ui.theme.color
import com.jonathaxs.tinystock.ui.theme.isAppInDarkTheme
import com.jonathaxs.tinystock.widget.TinyStockWidgets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Fundo dos widgets e o retrato da loja para a previa. Gravar a preferencia ja redesenha os widgets. */
class WidgetSettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = application.container.preferences

    val mode: StateFlow<WidgetBackgroundMode> = preferences.widgetBackgroundMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, WidgetBackgroundMode.System)

    val customColor: StateFlow<Long> = preferences.widgetCustomColor
        .stateIn(viewModelScope, SharingStarted.Eagerly, WidgetBackground.DEFAULT_CUSTOM_ARGB)

    private val _snapshot = MutableStateFlow<WidgetSnapshot?>(null)

    /** Numeros de verdade da loja na previa, como no iOS. */
    val snapshot: StateFlow<WidgetSnapshot?> = _snapshot.asStateFlow()

    init {
        viewModelScope.launch { _snapshot.value = TinyStockWidgets.load(application).snapshot }
    }

    fun setMode(mode: WidgetBackgroundMode) {
        viewModelScope.launch { preferences.setWidgetBackgroundMode(mode) }
    }

    fun setCustomColor(argb: Long) {
        viewModelScope.launch { preferences.setWidgetCustomColor(argb) }
    }
}

private val WidgetBackgroundMode.titleRes: Int
    get() = when (this) {
        WidgetBackgroundMode.System -> R.string.widgets_background_mode_system
        WidgetBackgroundMode.Accent -> R.string.widgets_background_mode_accent
        WidgetBackgroundMode.Custom -> R.string.widgets_background_mode_custom
    }

private val WidgetBackgroundMode.footerRes: Int
    get() = when (this) {
        WidgetBackgroundMode.System -> R.string.widgets_background_footer_system
        WidgetBackgroundMode.Accent -> R.string.widgets_background_footer_accent
        WidgetBackgroundMode.Custom -> R.string.widgets_background_footer_custom
    }

/**
 * Pagina Widgets: fundo dos widgets (padrao do sistema, cor de destaque ou personalizada) com previa ao
 * vivo dos tamanhos pequeno e medio, e como adicionar um widget. Porte do `WidgetSettingsView` do iOS; no
 * lugar do seletor de cor do iOS fica uma paleta, como no Gym Nutshell.
 */
@Composable
fun WidgetSettingsScreen(accent: AppAccentColor, onBack: () -> Unit, viewModel: WidgetSettingsViewModel = viewModel()) {
    val mode by viewModel.mode.collectAsStateWithLifecycle()
    val custom by viewModel.customColor.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val dark = isAppInDarkTheme()
    val accentColor = accent.color(dark)
    val base: Long? = when (mode) {
        WidgetBackgroundMode.System -> null
        WidgetBackgroundMode.Accent -> if (dark) accent.darkArgb else accent.lightArgb
        WidgetBackgroundMode.Custom -> custom
    }

    AppPage(stringResource(R.string.widgets_title), onBack) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppStyle.HorizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Previa dos dois tamanhos, so visual: fica fora do TalkBack.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSectionLabel(stringResource(R.string.settings_color_preview))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clearAndSetSemantics { },
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                ) {
                    val name = snapshot?.storeName.orEmpty()
                    val summary = snapshot?.summary() ?: HomeSummary()
                    PreviewTile(base, name, summary, wide = false)
                    PreviewTile(base, name, summary, wide = true)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppSectionLabel(stringResource(R.string.widgets_background_header))
                for (option in WidgetBackgroundMode.entries) {
                    OptionCard(option, option == mode, accentColor, { viewModel.setMode(option) }) {
                        if (option == WidgetBackgroundMode.Custom) Palette(custom, viewModel::setCustomColor)
                    }
                }
            }

            Text(
                stringResource(R.string.widgets_howTo),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun OptionCard(
    option: WidgetBackgroundMode,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    extra: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Column(
        Modifier
            .fillMaxWidth()
            .appCard(isSelected = isSelected, accentColor = accent),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .selectable(selected = isSelected, role = Role.RadioButton) {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onClick()
                }
                .padding(18.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(option.titleRes), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(option.footerRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.Check,
                contentDescription = null,
                tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                modifier = Modifier.size(24.dp),
            )
        }
        if (isSelected) {
            Box(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 18.dp)) { extra() }
        }
    }
}

/** Cores do modo personalizado, quatro por linha. */
@Composable
private fun Palette(selected: Long, onSelect: (Long) -> Unit) {
    val label = stringResource(R.string.widgets_background_picker)
    val selectedText = stringResource(R.string.accessibility_selected)
    val notSelectedText = stringResource(R.string.accessibility_notSelected)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WidgetBackground.palette.chunked(4).forEachIndexed { row, colors ->
            Row(Modifier.fillMaxWidth()) {
                colors.forEachIndexed { column, argb ->
                    val color = Color(argb)
                    val isSelected = argb == selected
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .border(2.5.dp, if (isSelected) color else Color.Transparent, CircleShape)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(color)
                                .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(argb) }
                                .semantics {
                                    contentDescription = "$label ${row * 4 + column + 1}"
                                    stateDescription = if (isSelected) selectedText else notSelectedText
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color(WidgetBackground.contrastingTextArgb(argb)),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Mesmo desenho dos widgets: a caixa no pequeno; caixa, loja e status no medio. */
@Composable
private fun PreviewTile(base: Long?, storeName: String, summary: HomeSummary, wide: Boolean) {
    val height = 104.dp
    val shape = RoundedCornerShape(20.dp)
    val contrast = base?.let { Color(WidgetBackground.contrastingTextArgb(it)) }
    val primary = contrast ?: MaterialTheme.colorScheme.onSurface
    val secondary = contrast?.copy(alpha = 0.78f) ?: MaterialTheme.colorScheme.onSurfaceVariant
    val fill = base?.let {
        Brush.linearGradient(listOf(Color(WidgetBackground.lighterArgb(it)), Color(WidgetBackground.darkerArgb(it))))
    }
    Box(
        Modifier
            .size(if (wide) height * 2.1f else height, height)
            .clip(shape)
            .then(if (fill != null) Modifier.background(fill) else Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow))
            .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (wide) {
            Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                PreviewBox(summary, scale = 0.34f, label = primary)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        storeName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        previewStatus(summary),
                        style = MaterialTheme.typography.labelSmall,
                        color = secondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    storeName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                PreviewBox(summary, scale = 0.33f, label = primary)
            }
        }
    }
}

@Composable
private fun PreviewBox(summary: HomeSummary, scale: Float, label: Color) {
    Box(Modifier.size(200.dp * scale, 252.dp * scale), contentAlignment = Alignment.Center) {
        StockBox(
            leftValue = summary.products,
            leftLabel = stringResource(R.string.home_box_products),
            rightValue = summary.units,
            rightLabel = stringResource(R.string.home_box_units),
            bars = listOf(
                StockBoxBar(summary.production, StockBoxColors.teal),
                StockBoxBar(summary.readyToShip, StockBoxColors.graphite(isAppInDarkTheme())),
                StockBoxBar(summary.shipped, StockBoxColors.deepTeal),
            ),
            growth = 1f,
            labelColor = label,
            modifier = Modifier
                .wrapContentSize(unbounded = true)
                .scale(scale),
        )
    }
}

@Composable
private fun previewStatus(summary: HomeSummary): String = when {
    summary.products == 0 -> stringResource(R.string.home_status_empty)
    summary.overdue > 0 -> stringResource(R.string.home_status_overdue, summary.overdue)
    summary.outOfStock > 0 -> stringResource(R.string.home_status_outOfStock, summary.outOfStock)
    summary.openOrders > 0 -> stringResource(R.string.home_status_open, summary.openOrders)
    else -> stringResource(R.string.home_status_allGood)
}
