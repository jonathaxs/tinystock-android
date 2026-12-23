package com.jonathaxs.tinystock.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jonathaxs.tinystock.R
import com.jonathaxs.tinystock.core.model.AppCurrency
import com.jonathaxs.tinystock.ui.components.AppPage
import com.jonathaxs.tinystock.ui.components.AppStyle

/**
 * Pagina Moeda: automatica (regiao do aparelho) ou uma moeda escolhida para mostrar os precos.
 * Porte do `CurrencySettingsView` do iOS.
 */
@Composable
fun CurrencySettingsScreen(selectedCode: String?, onSelect: (String?) -> Unit, onBack: () -> Unit) {
    // Ordenar pelos nomes traduzidos tem custo, entao a lista e montada uma vez ao abrir a pagina.
    val codes = remember { AppCurrency.sortedOptions() }

    AppPage(stringResource(R.string.settings_currency_title), onBack) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppStyle.HorizontalPadding, vertical = 16.dp),
        ) {
            SettingsCardSection(
                title = null,
                footer = stringResource(R.string.settings_currency_automatic_footer),
                dividerInset = 16.dp,
                rows = listOf {
                    CurrencyRow(
                        title = stringResource(R.string.settings_currency_automatic),
                        detail = AppCurrency.localizedName(AppCurrency.regionCode()),
                        isSelected = selectedCode == null,
                    ) { onSelect(null) }
                },
            )
            SettingsCardSection(
                title = stringResource(R.string.settings_currency_choose),
                footer = stringResource(R.string.settings_currency_choose_footer),
                dividerInset = 16.dp,
                rows = codes.map { code ->
                    {
                        CurrencyRow(
                            title = AppCurrency.localizedName(code),
                            detail = code,
                            isSelected = selectedCode == code,
                        ) { onSelect(code) }
                    }
                },
            )
        }
    }
}

@Composable
private fun CurrencyRow(title: String, detail: String, isSelected: Boolean, onSelect: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val hint = stringResource(R.string.settings_currency_hint)
    val select = {
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onSelect()
    }
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = select)
            .semantics { onClick(label = hint) { select(); true } }
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (isSelected) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
