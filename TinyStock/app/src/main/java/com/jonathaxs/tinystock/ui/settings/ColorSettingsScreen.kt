package com.jonathaxs.tinystock.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.jonathaxs.tinystock.R
import com.jonathaxs.tinystock.core.model.AppAccentColor
import com.jonathaxs.tinystock.core.model.AppearanceMode
import com.jonathaxs.tinystock.ui.components.AppPage
import com.jonathaxs.tinystock.ui.components.AppSectionLabel
import com.jonathaxs.tinystock.ui.components.AppStyle
import com.jonathaxs.tinystock.ui.components.appCard
import com.jonathaxs.tinystock.ui.icons.AppIcons
import com.jonathaxs.tinystock.ui.theme.color
import com.jonathaxs.tinystock.ui.theme.isAppInDarkTheme
import com.jonathaxs.tinystock.ui.theme.onColor

/** Nome de cada cor, os mesmos textos do iOS. */
private val AppAccentColor.nameRes: Int
    get() = when (this) {
        AppAccentColor.Cyan -> R.string.color_cyan
        AppAccentColor.Green -> R.string.color_green
        AppAccentColor.Blue -> R.string.color_blue
        AppAccentColor.Purple -> R.string.color_purple
        AppAccentColor.Red -> R.string.color_red
        AppAccentColor.Orange -> R.string.color_orange
        AppAccentColor.Yellow -> R.string.color_yellow
        AppAccentColor.Pink -> R.string.color_pink
    }

/** Nome e icone de cada modo, os mesmos do iOS. */
private val AppearanceMode.titleRes: Int
    get() = when (this) {
        AppearanceMode.System -> R.string.settings_appearance_mode_system
        AppearanceMode.Light -> R.string.settings_appearance_mode_light
        AppearanceMode.Dark -> R.string.settings_appearance_mode_dark
    }

private val AppearanceMode.icon: ImageVector
    get() = when (this) {
        AppearanceMode.System -> AppIcons.Phone
        AppearanceMode.Light -> AppIcons.Sun
        AppearanceMode.Dark -> AppIcons.Moon
    }

/**
 * Pagina Aparencia: modo do app (dispositivo, claro ou escuro) e cor de destaque com previa.
 * Porte do `ColorSettingsView` do iOS.
 */
@Composable
fun ColorSettingsScreen(
    selected: AppAccentColor,
    onSelect: (AppAccentColor) -> Unit,
    appearance: AppearanceMode,
    onAppearance: (AppearanceMode) -> Unit,
    onBack: () -> Unit,
) {
    val accent = selected.color(isAppInDarkTheme())
    AppPage(stringResource(R.string.settings_appearance_title), onBack) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppStyle.HorizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Modo: segue o dispositivo (padrao), sempre claro ou sempre escuro.
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppSectionLabel(stringResource(R.string.settings_appearance_mode_header))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .appCard()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (mode in AppearanceMode.entries) {
                        ModeButton(mode, mode == appearance, accent, { onAppearance(mode) }, Modifier.weight(1f))
                    }
                }
            }

            // Cores de destaque com a previa no mesmo cartao, logo abaixo da grade.
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppSectionLabel(stringResource(R.string.settings_color_subtitle))
                Column(Modifier.fillMaxWidth().appCard()) {
                    Column(
                        Modifier.padding(vertical = 20.dp, horizontal = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        for (row in AppAccentColor.entries.chunked(4)) {
                            Row(Modifier.fillMaxWidth()) {
                                for (color in row) {
                                    ColorButton(color, color == selected, { onSelect(color) }, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    // Previa ao vivo, so visual: fica fora do TalkBack.
                    Column(
                        Modifier
                            .padding(18.dp)
                            .clearAndSetSemantics { },
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            stringResource(R.string.settings_color_preview),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ColorPreview(accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeButton(
    mode: AppearanceMode,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(14.dp)
    val container = if (isSelected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHighest
    val tertiary = if (isAppInDarkTheme()) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
    Column(
        modifier
            .clip(shape)
            .background(if (isSelected) container else tertiary)
            .border(2.dp, if (isSelected) accent else Color.Transparent, shape)
            .selectable(selected = isSelected, role = Role.RadioButton) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            }
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            mode.icon,
            contentDescription = null,
            tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(28.dp),
        )
        Text(
            stringResource(mode.titleRes),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Mini versao da Inicio so com o que recebe a cor escolhida: os botoes redondos, o botao Adicionar e um
 * produto selecionado. A caixa fica de fora porque as cores dela sao fixas (as do icone).
 */
@Composable
private fun ColorPreview(accent: Color) {
    val neutral = MaterialTheme.colorScheme.surfaceContainerHighest
    val hairline = MaterialTheme.colorScheme.outlineVariant
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (icon in listOf(AppIcons.Grid, AppIcons.BarChart, Icons.Filled.DateRange, Icons.Filled.Settings)) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(neutral)
                        .border(Dp.Hairline, hairline, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
        }
        Row(
            Modifier
                .height(40.dp)
                .clip(CircleShape)
                .background(neutral)
                .border(Dp.Hairline, hairline, CircleShape)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Text(stringResource(R.string.home_add), color = accent, fontWeight = FontWeight.SemiBold)
        }
        Row(
            Modifier
                .fillMaxWidth()
                .appCard(isSelected = true, accentColor = accent)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.Box, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.settings_color_preview_product),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text("12", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = accent)
            }
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun ColorButton(color: AppAccentColor, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val fill = color.color(isAppInDarkTheme())
    val name = stringResource(color.nameRes)
    val state = stringResource(if (isSelected) R.string.accessibility_selected else R.string.accessibility_notSelected)
    val haptics = LocalHapticFeedback.current
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = isSelected, role = Role.RadioButton) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            }
            .padding(vertical = 6.dp)
            .semantics {
                contentDescription = name
                stateDescription = state
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .size(60.dp)
                .border(2.5.dp, if (isSelected) fill else Color.Transparent, CircleShape)
                .padding(4.dp)
                .clip(CircleShape)
                .background(fill),
            contentAlignment = Alignment.Center,
        ) {
            if (isSelected) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = color.onColor, modifier = Modifier.size(24.dp))
            }
        }
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clearAndSetSemantics { },
        )
    }
}
