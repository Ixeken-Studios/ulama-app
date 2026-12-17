package com.ixeken.ulama.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.TemporalFilter
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Riel de navegacion lateral izquierdo para tablet y computadora construido con Material 3 Expressive.
 * Reutiliza los controles compartidos de Ulama para mantener paridad total de gestos, fisica
 * y tokens sin duplicar logica: filtros temporales verticales ocupando la seccion superior,
 * pildora selectora deslizable con micro paginado debajo y boton de Ajustes anclado al fondo.
 *
 * @param selectedLeague Liga actualmente activa.
 * @param selectedFilter Filtro temporal activo (Pasados, Hoy o Proximos).
 * @param onFilterSelected Callback al seleccionar una pestana temporal.
 * @param onLeaguePickerClick Accion al pulsar la pildora para abrir el centro de competiciones.
 * @param onSettingsClick Accion al pulsar el boton de Ajustes.
 * @param quickLeagues Lista ordenada de vistas rapidas accesibles deslizando la pildora.
 * @param onQuickLeagueSelected Callback al cambiar de liga mediante gesto horizontal sobre la pildora.
 * @param showPagerIndicator Controla la visibilidad temporal del micro paginado bajo la pildora.
 * @param onLeaguePillDragChange Notifica el estado de arrastre horizontal sobre la pildora.
 * @param showLabels Cuando es falso activa el riel compacto de 64dp solo iconos para celular en landscape.
 * @param modifier Modificador base de Compose.
 */
@Composable
fun UlamaNavigationRail(
    selectedLeague: League,
    selectedFilter: TemporalFilter,
    onFilterSelected: (TemporalFilter) -> Unit,
    onLeaguePickerClick: () -> Unit,
    onSettingsClick: () -> Unit,
    quickLeagues: List<League> = emptyList(),
    onQuickLeagueSelected: (League, Int) -> Unit = { _, _ -> },
    showPagerIndicator: Boolean = true,
    onLeaguePillDragChange: (Boolean) -> Unit = {},
    showLabels: Boolean = true,
    modifier: Modifier = Modifier
) {
    val railWidth = if (showLabels) {
        UlamaTheme.dimensions.expandedRailWidth
    } else {
        UlamaTheme.dimensions.compactRailWidth
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxHeight()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxHeight()
                // Respetamos barra de estado, barra de tareas y recortes laterales sin invadir el borde derecho
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
                )
                .padding(
                    start = UlamaTheme.spacing.expandedRailHorizontalPadding,
                    top = UlamaTheme.spacing.screenVertical,
                    bottom = UlamaTheme.spacing.screenVertical
                )
                .width(railWidth)
        ) {
            TemporalFilterTabs(
                selectedFilter = selectedFilter,
                onFilterSelected = onFilterSelected,
                isVertical = true,
                showLabels = showLabels,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(
                    if (showLabels) UlamaTheme.spacing.contentSpacing else UlamaTheme.spacing.small
                )
            )

            UlamaLeagueSelectorPill(
                selectedLeague = selectedLeague,
                onLeaguePickerClick = onLeaguePickerClick,
                quickLeagues = quickLeagues,
                onQuickLeagueSelected = onQuickLeagueSelected,
                showPagerIndicator = showPagerIndicator,
                onLeaguePillDragChange = onLeaguePillDragChange,
                isStacked = true,
                reserveIndicatorSpace = true,
                fillWidth = true,
                showLabels = showLabels,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(UlamaTheme.spacing.small))

            UlamaSettingsButton(
                onClick = onSettingsClick,
                isStacked = true,
                showLabels = showLabels,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "UlamaNavigationRail - Dark Tablet", heightDp = 720, showBackground = true)
@Composable
private fun UlamaNavigationRailDarkPreview() {
    UlamaTheme(darkTheme = true) {
        UlamaNavigationRail(
            selectedLeague = League.CHAMPIONS_LEAGUE,
            selectedFilter = TemporalFilter.TODAY,
            onFilterSelected = {},
            onLeaguePickerClick = {},
            onSettingsClick = {},
            quickLeagues = listOf(
                League.FAVORITES,
                League.MY_LEAGUES,
                League.CHAMPIONS_LEAGUE,
                League.LIGA_MX
            )
        )
    }
}

@Preview(name = "UlamaNavigationRail - Light Tablet", heightDp = 720, showBackground = true)
@Composable
private fun UlamaNavigationRailLightPreview() {
    UlamaTheme(darkTheme = false) {
        UlamaNavigationRail(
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
