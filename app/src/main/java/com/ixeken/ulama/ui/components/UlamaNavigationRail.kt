package com.ixeken.ulama.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.ixeken.ulama.R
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
    isControlCenterMode: Boolean = false,
    isControlCenterOpen: Boolean = false,
    onToggleControlCenter: () -> Unit = {},
    excludeTopInset: Boolean = false,
    modifier: Modifier = Modifier
) {
    val railWidth = if (showLabels) {
        UlamaTheme.dimensions.expandedRailWidth
    } else {
        UlamaTheme.dimensions.compactRailWidth
    }
    val railInsetSides = if (excludeTopInset) {
        WindowInsetsSides.Start + WindowInsetsSides.Bottom
    } else {
        WindowInsetsSides.Start + WindowInsetsSides.Vertical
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
                // Respetamos barra de estado, barra de tareas y recortes laterales sin duplicar el inset superior.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(railInsetSides))
                .padding(
                    start = UlamaTheme.spacing.expandedRailHorizontalPadding,
                    top = UlamaTheme.spacing.screenVertical,
                    bottom = UlamaTheme.spacing.screenVertical
                )
                .width(railWidth)
        ) {
            if (isControlCenterMode) {
                // En modo Centro de control centramos los filtros temporalmente y dejamos
                // un unico boton abajo que despliega el panel flotante lateral.
                Spacer(modifier = Modifier.weight(1f))

                TemporalFilterTabs(
                    selectedFilter = selectedFilter,
                    onFilterSelected = onFilterSelected,
                    isVertical = true,
                    showLabels = showLabels,
                    wrapVerticalContent = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.weight(1f))

                ControlCenterRailButton(
                    isOpen = isControlCenterOpen,
                    onClick = onToggleControlCenter,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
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
}

/**
 * Boton inferior unico del riel lateral para abrir o cerrar el panel flotante del Centro de control.
 */
@Composable
private fun ControlCenterRailButton(
    isOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val motion = UlamaTheme.motion
    val shape = rememberAnimatedShape(
        isPressed = isPressed,
        isSelected = isOpen,
        restRadius = UlamaTheme.shapes.tabRestRadius,
        morphedRadius = UlamaTheme.shapes.tabMorphedRadius
    )
    val containerColor by animateColorAsState(
        targetValue = if (isOpen) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = motion.effectsSpec(),
        label = "ControlCenterRailBtnContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isOpen) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = motion.effectsSpec(),
        label = "ControlCenterRailBtnContent"
    )
    val accessibilityLabel = stringResource(R.string.cd_control_center_toggle)

    Surface(
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .defaultMinSize(minHeight = UlamaTheme.dimensions.minTouchTarget)
            .bounceClick(interactionSource = interactionSource, motion = motion)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .semantics { contentDescription = accessibilityLabel }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = UlamaTheme.spacing.small)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_bottom_panel_open),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(UlamaTheme.dimensions.iconNormal)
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
