package com.ixeken.ulama.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.TemporalFilter
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Barra inferior adaptativa para dispositivos Fold desplegados construida con Material 3 Expressive.
 * Traslada los controles superiores al alcance de los pulgares manteniendo los tres bloques
 * alineados verticalmente: Ajustes apilado al inicio, filtros temporales compactos centrados
 * y pildora selectora de liga apilada con micro paginado al final.
 *
 * @param selectedLeague Liga actualmente activa.
 * @param selectedFilter Filtro temporal activo (Pasados, Hoy o Proximos).
 * @param onFilterSelected Callback al seleccionar una pestana temporal.
 * @param onLeaguePickerClick Accion al pulsar la pildora de liga para abrir el centro de competiciones.
 * @param onSettingsClick Accion al pulsar el boton de Ajustes.
 * @param quickLeagues Lista ordenada de vistas rapidas accesibles deslizando la pildora.
 * @param onQuickLeagueSelected Callback al cambiar de liga mediante gesto lateral.
 * @param showPagerIndicator Controla la visibilidad temporal del micro paginado bajo la pildora.
 * @param onLeaguePillDragChange Notifica el estado de arrastre horizontal sobre la pildora.
 * @param horizontalPadding Margen lateral exterior sincronizado con los paneles superiores.
 * @param modifier Modificador base de Compose.
 */
@Composable
fun UlamaFoldBottomBar(
    selectedLeague: League,
    selectedFilter: TemporalFilter,
    onFilterSelected: (TemporalFilter) -> Unit,
    onLeaguePickerClick: () -> Unit,
    onSettingsClick: () -> Unit,
    quickLeagues: List<League> = emptyList(),
    onQuickLeagueSelected: (League, Int) -> Unit = { _, _ -> },
    showPagerIndicator: Boolean = true,
    onLeaguePillDragChange: (Boolean) -> Unit = {},
    horizontalPadding: Dp = UlamaTheme.spacing.screenHorizontalCompact,
    modifier: Modifier = Modifier
) {
    // Compensamos la pista del micro paginado en los bloques izquierdo y central para que las
    // tres superficies queden alineadas en el mismo eje horizontal sin saltos al ocultar los puntos.
    val indicatorTrackHeight = UlamaTheme.dimensions.pagerDotSize +
        UlamaTheme.spacing.pillIndicatorTopSpacing

    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.foldBottomBarItemSpacing),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .defaultMinSize(minHeight = UlamaTheme.dimensions.foldBottomBarMinHeight)
                .padding(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = UlamaTheme.spacing.foldBottomBarPaddingVertical,
                    bottom = UlamaTheme.spacing.extraSmall
                )
        ) {
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = indicatorTrackHeight)
            ) {
                UlamaSettingsButton(
                    onClick = onSettingsClick,
                    isStacked = true
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(bottom = indicatorTrackHeight)
            ) {
                TemporalFilterTabs(
                    selectedFilter = selectedFilter,
                    onFilterSelected = onFilterSelected,
                    modifier = Modifier.widthIn(max = UlamaTheme.dimensions.foldTemporalTabsMaxWidth)
                )
            }

            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier.weight(1f)
            ) {
                UlamaLeagueSelectorPill(
                    selectedLeague = selectedLeague,
                    onLeaguePickerClick = onLeaguePickerClick,
                    quickLeagues = quickLeagues,
                    onQuickLeagueSelected = onQuickLeagueSelected,
                    showPagerIndicator = showPagerIndicator,
                    onLeaguePillDragChange = onLeaguePillDragChange,
                    isStacked = true,
                    reserveIndicatorSpace = true
                )
            }
        }
    }
}

@Preview(name = "UlamaFoldBottomBar - Dark Fold", widthDp = 780, showBackground = true)
@Composable
private fun UlamaFoldBottomBarDarkPreview() {
    UlamaTheme(darkTheme = true) {
        UlamaFoldBottomBar(
            selectedLeague = League.WOMENS_CHAMPIONS_LEAGUE,
            selectedFilter = TemporalFilter.TODAY,
            onFilterSelected = {},
            onLeaguePickerClick = {},
            onSettingsClick = {},
            quickLeagues = listOf(
                League.FAVORITES,
                League.MY_LEAGUES,
                League.LIGA_MX,
                League.WOMENS_CHAMPIONS_LEAGUE
            )
        )
    }
}

@Preview(name = "UlamaFoldBottomBar - Light Fold", widthDp = 680, showBackground = true)
@Composable
private fun UlamaFoldBottomBarLightPreview() {
    UlamaTheme(darkTheme = false) {
        UlamaFoldBottomBar(
            selectedLeague = League.PREMIER_LEAGUE,
            selectedFilter = TemporalFilter.UPCOMING,
            onFilterSelected = {},
            onLeaguePickerClick = {},
            onSettingsClick = {},
            quickLeagues = listOf(
                League.FAVORITES,
                League.MY_LEAGUES,
                League.PREMIER_LEAGUE
            )
        )
    }
}
