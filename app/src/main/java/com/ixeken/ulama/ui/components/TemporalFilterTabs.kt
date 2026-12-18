package com.ixeken.ulama.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ixeken.ulama.core.model.TemporalFilter
import com.ixeken.ulama.ui.theme.UlamaTheme

/**
 * Barra de pestanas temporales que permite alternar entre partidos pasados, de hoy y proximos.
 * Delega en UlamaSegmentedTabs garantizando la reutilizacion de codigo, tokens semanticos de nivel 3
 * y las animaciones de esquinas reactivas rememberAnimatedShape en formato horizontal o riel vertical.
 *
 * @param selectedFilter Filtro temporal activo.
 * @param onFilterSelected Callback invocado al elegir un filtro.
 * @param modifier Modificador base de Compose.
 * @param isVertical Cuando es verdadero despliega las pestanas apiladas verticalmente para tablet y computadora.
 * @param showLabels Cuando es falso muestra solo los iconos con descripcion accesible en celular horizontal.
 */
@Composable
fun TemporalFilterTabs(
    selectedFilter: TemporalFilter,
    onFilterSelected: (TemporalFilter) -> Unit,
    modifier: Modifier = Modifier,
    isVertical: Boolean = false,
    showLabels: Boolean = true,
    wrapVerticalContent: Boolean = false
) {
    UlamaSegmentedTabs(
        items = TemporalFilter.entries,
        selectedItem = selectedFilter,
        onItemSelected = onFilterSelected,
        label = { stringResource(it.titleRes) },
        iconRes = TemporalFilter::iconRes,
        isVertical = isVertical,
        showLabels = showLabels,
        wrapVerticalContent = wrapVerticalContent,
        modifier = modifier
    )
}

@Preview(name = "TemporalFilterTabs - Dark Theme", showBackground = true)
@Composable
private fun TemporalFilterTabsDarkPreview() {
    UlamaTheme(darkTheme = true) {
        TemporalFilterTabs(
            selectedFilter = TemporalFilter.TODAY,
            onFilterSelected = {}
        )
    }
}

@Preview(name = "TemporalFilterTabs - Vertical Rail", showBackground = true)
@Composable
private fun TemporalFilterTabsVerticalPreview() {
    UlamaTheme(darkTheme = true) {
        TemporalFilterTabs(
            selectedFilter = TemporalFilter.TODAY,
            onFilterSelected = {},
            isVertical = true,
            modifier = Modifier
                .width(UlamaTheme.dimensions.expandedRailWidth)
                .height(420.dp)
        )
    }
}
