package com.ixeken.ulama.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.TemporalFilter
import com.ixeken.ulama.ui.theme.UlamaTheme
import kotlinx.coroutines.launch

/**
 * Contenedor persistente de navegacion estilo centro de control sobre [BottomSheetScaffold].
 * Mantiene [TemporalFilterTabs] en la franja asomada para cambiar de fecha sin expandir el panel
 * ni bloquear el desplazamiento de la lista principal. Al expandirse ofrece los cuatro accesos
 * directos en forma de pildora con iconos limpios sin contenedor interno.
 *
 * @param selectedLeague Competicion activa para resaltar Mis equipos o Mis ligas cuando aplique.
 * @param selectedFilter Filtro temporal seleccionado en la franja asomada.
 * @param onFilterSelected Callback al elegir Pasados, Hoy o Proximos.
 * @param onSelectFavorites Abre la coleccion virtual Mis equipos y colapsa la hoja.
 * @param onSelectMyLeagues Abre la coleccion virtual Mis ligas y colapsa la hoja.
 * @param onOpenCompetitions Abre el selector completo de competiciones y colapsa la hoja.
 * @param onOpenSettings Abre la pantalla de Ajustes y colapsa la hoja.
 * @param modifier Modificador base del andamiaje.
 * @param content Contenido principal desplazable detras de la hoja; recibe el margen inferior real.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UlamaControlCenterSheet(
    selectedLeague: League,
    selectedFilter: TemporalFilter,
    onFilterSelected: (TemporalFilter) -> Unit,
    onSelectFavorites: () -> Unit,
    onSelectMyLeagues: () -> Unit,
    onOpenCompetitions: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        enabledValues = setOf(SheetValue.PartiallyExpanded, SheetValue.Expanded)
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val fallbackPeekHeight = UlamaTheme.dimensions.controlCenterPeekFallbackHeight
    val peekExtraBottom = UlamaTheme.spacing.small

    // Se mide la altura real del tirador mas las pestanas temporales para evitar recortes
    // cuando el usuario incrementa el tamano de fuente del sistema.
    var measuredPeekHeaderHeight by remember { mutableStateOf<Dp?>(null) }
    val effectivePeekHeight = (measuredPeekHeaderHeight ?: fallbackPeekHeight) +
        peekExtraBottom +
        navBarBottomPadding

    val isExpanded = sheetState.targetValue == SheetValue.Expanded
    val isCurrentlyExpanded = sheetState.currentValue == SheetValue.Expanded
    val scrimAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 0.36f else 0f,
        animationSpec = UlamaTheme.motion.effectsSpec(),
        label = "ControlCenterScrimAlpha"
    )
    val scrimColor = MaterialTheme.colorScheme.scrim

    val collapseSheet: () -> Unit = {
        coroutineScope.launch {
            sheetState.partialExpand()
        }
    }
    val toggleSheet: () -> Unit = {
        coroutineScope.launch {
            when (sheetState.currentValue) {
                SheetValue.Expanded -> sheetState.partialExpand()
                SheetValue.PartiallyExpanded,
                SheetValue.Hidden -> sheetState.expand()
            }
        }
    }

    BackHandler(enabled = isCurrentlyExpanded) {
        collapseSheet()
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = effectivePeekHeight,
        sheetMaxWidth = BottomSheetDefaults.SheetMaxWidth,
        sheetShape = UlamaTheme.shapes.bottomSheet,
        sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        sheetContentColor = MaterialTheme.colorScheme.onSurface,
        containerColor = MaterialTheme.colorScheme.surface,
        sheetDragHandle = null,
        modifier = modifier.fillMaxSize(),
        sheetContent = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = UlamaTheme.spacing.screenHorizontalCompact)
            ) {
                // Cabecera siempre visible en modo asomado y medida para fijar sheetPeekHeight
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            if (size.height > 0) {
                                val measured = with(density) { size.height.toDp() }
                                if (measured != measuredPeekHeaderHeight) {
                                    measuredPeekHeaderHeight = measured
                                }
                            }
                        }
                ) {
                    ControlCenterDragHandle(onToggle = toggleSheet)

                    TemporalFilterTabs(
                        selectedFilter = selectedFilter,
                        onFilterSelected = onFilterSelected,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
                    )
                }

                Spacer(modifier = Modifier.height(UlamaTheme.spacing.normal))

                ControlCenterPillGrid(
                    selectedLeague = selectedLeague,
                    onSelectFavorites = {
                        onSelectFavorites()
                        collapseSheet()
                    },
                    onSelectMyLeagues = {
                        onSelectMyLeagues()
                        collapseSheet()
                    },
                    onOpenCompetitions = {
                        onOpenCompetitions()
                        collapseSheet()
                    },
                    onOpenSettings = {
                        onOpenSettings()
                        collapseSheet()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
                        .padding(bottom = UlamaTheme.spacing.normal)
                )
            }
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                content(innerPadding)

                // El velo se lee solo en fase de dibujado para no recomponer la lista de partidos
                // durante la animacion de expansion o colapso.
                if (scrimAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                drawRect(color = scrimColor.copy(alpha = scrimAlpha))
                            }
                            .then(
                                if (isExpanded) {
                                    Modifier.clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = collapseSheet
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }
        }
    )
}

/**
 * Cabecera superior compacta y colapsable para el modo Centro de control. Muestra centrado el
 * nombre de la competicion activa con su emblema o icono pegado inmediatamente a la derecha, y
 * se oculta al desplazar hacia abajo para liberar el espacio vertical de los partidos.
 *
 * @param selectedLeague Competicion o coleccion virtual activa.
 * @param scrollBehavior Comportamiento de scroll para colapsar y reaparecer con la lista.
 * @param modifier Modificador base de Compose.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlCenterLeagueHeader(
    selectedLeague: League,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    logoSize: Dp = UlamaTheme.dimensions.leagueLogoList,
    modifier: Modifier = Modifier
) {
    val motion = UlamaTheme.motion
    val isDark = UlamaTheme.isDark

    CenterAlignedTopAppBar(
        title = {
            AnimatedContent(
                targetState = selectedLeague,
                transitionSpec = {
                    fadeIn(animationSpec = motion.effectsSpec()) togetherWith
                        fadeOut(animationSpec = motion.effectsSpec())
                },
                label = "ControlCenterHeaderTitle"
            ) { league ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small)
                ) {
                    Text(
                        text = stringResource(league.nameRes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    LeaguePillIcon(
                        league = league,
                        isDark = isDark,
                        size = logoSize
                    )
                }
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
    )
}

/**
 * Panel flotante lateral del Centro de control para Landscape, tablet y computadora.
 * Anclado junto al boton del riel izquierdo, contiene unicamente la cuadricula 2x2 reutilizada
 * sin titulos repetidos ni botones redundantes y con entradas escalonadas.
 */
@Composable
fun ControlCenterSidePanel(
    visible: Boolean,
    selectedLeague: League,
    onSelectFavorites: () -> Unit,
    onSelectMyLeagues: () -> Unit,
    onOpenCompetitions: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motion = UlamaTheme.motion

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(animationSpec = motion.spatialSpec()) { -it / 4 } +
            scaleIn(
                animationSpec = motion.spatialSpec(),
                initialScale = 0.92f,
                transformOrigin = TransformOrigin(0f, 1f)
            ) +
            fadeIn(animationSpec = motion.effectsSpec()),
        exit = slideOutHorizontally(animationSpec = motion.spatialSpec()) { -it / 4 } +
            scaleOut(
                animationSpec = motion.spatialSpec(),
                targetScale = 0.94f,
                transformOrigin = TransformOrigin(0f, 1f)
            ) +
            fadeOut(animationSpec = motion.effectsSpec()),
        modifier = modifier
    ) {
        Surface(
            shape = UlamaTheme.shapes.card,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = UlamaTheme.borders.cardBorder,
            modifier = Modifier
                .widthIn(max = UlamaTheme.dimensions.controlCenterSidePanelWidth)
                .fillMaxWidth()
        ) {
            ControlCenterPillGrid(
                selectedLeague = selectedLeague,
                onSelectFavorites = {
                    onSelectFavorites()
                    onDismiss()
                },
                onSelectMyLeagues = {
                    onSelectMyLeagues()
                    onDismiss()
                },
                onOpenCompetitions = {
                    onOpenCompetitions()
                    onDismiss()
                },
                onOpenSettings = {
                    onOpenSettings()
                    onDismiss()
                },
                animateEntries = true,
                entryKey = visible,
                modifier = Modifier.padding(UlamaTheme.spacing.cardPadding)
            )
        }
    }
}

/**
 * Cuadricula 2x2 reutilizable de los cuatro accesos directos del Centro de control.
 * Se comparte entre [UlamaControlCenterSheet] en celular/Fold y el panel flotante lateral
 * en Landscape, tablet y computadora para mantener una sola fuente de verdad.
 */
@Composable
internal fun ControlCenterPillGrid(
    selectedLeague: League,
    onSelectFavorites: () -> Unit,
    onSelectMyLeagues: () -> Unit,
    onOpenCompetitions: () -> Unit,
    onOpenSettings: () -> Unit,
    animateEntries: Boolean = false,
    entryKey: Any = Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
        modifier = modifier
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
            modifier = Modifier.fillMaxWidth()
        ) {
            ControlCenterPillButton(
                label = stringResource(R.string.league_favorites),
                iconRes = R.drawable.ic_star,
                isActive = selectedLeague == League.FAVORITES,
                onClick = onSelectFavorites,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (animateEntries) Modifier.animateListEntry(index = 0, key = "${entryKey}_fav")
                        else Modifier
                    )
            )
            ControlCenterPillButton(
                label = stringResource(R.string.league_my_leagues),
                iconRes = R.drawable.ic_trophy,
                isActive = selectedLeague == League.MY_LEAGUES,
                onClick = onSelectMyLeagues,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (animateEntries) Modifier.animateListEntry(index = 1, key = "${entryKey}_my_leagues")
                        else Modifier
                    )
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
            modifier = Modifier.fillMaxWidth()
        ) {
            ControlCenterPillButton(
                label = stringResource(R.string.competitions_title),
                iconRes = R.drawable.ic_public,
                isActive = false,
                onClick = onOpenCompetitions,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (animateEntries) Modifier.animateListEntry(index = 2, key = "${entryKey}_competitions")
                        else Modifier
                    )
            )
            ControlCenterPillButton(
                label = stringResource(R.string.settings_title),
                iconRes = R.drawable.ic_settings,
                isActive = false,
                onClick = onOpenSettings,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (animateEntries) Modifier.animateListEntry(index = 3, key = "${entryKey}_settings")
                        else Modifier
                    )
            )
        }
    }
}

/**
 * Tirador tactil accesible que permite alternar la altura del panel mediante toque o TalkBack
 * sin exigir gestos de arrastre continuos.
 */
@Composable
private fun ControlCenterDragHandle(
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.cd_control_center_drag_handle)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = UlamaTheme.dimensions.minTouchTarget)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onToggle
            )
            .semantics {
                role = Role.Button
                contentDescription = description
            }
    ) {
        Box(
            modifier = Modifier
                .size(
                    width = UlamaTheme.dimensions.controlCenterDragHandleWidth,
                    height = UlamaTheme.dimensions.controlCenterDragHandleHeight
                )
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
        )
    }
}

/**
 * Boton en formato pildora del centro de control. El icono se renderiza sin contenedor interno
 * para mantener fidelidad visual con los controles compactos de Pixel y reducir capas graficas.
 */
@Composable
private fun ControlCenterPillButton(
    label: String,
    @DrawableRes iconRes: Int,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val motion = UlamaTheme.motion
    val targetContainer = if (isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val targetContent = if (isActive) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = motion.effectsSpec(),
        label = "ControlCenterTileContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = motion.effectsSpec(),
        label = "ControlCenterTileContent"
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .defaultMinSize(minHeight = UlamaTheme.dimensions.controlCenterTileHeight)
            .bounceClick(interactionSource = interactionSource, motion = motion)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = UlamaTheme.spacing.normal)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(name = "ControlCenterSheet - Light", widthDp = 390, heightDp = 760, showBackground = true)
@Composable
private fun UlamaControlCenterSheetLightPreview() {
    UlamaTheme(darkTheme = false) {
        UlamaControlCenterSheet(
            selectedLeague = League.FAVORITES,
            selectedFilter = TemporalFilter.TODAY,
            onFilterSelected = {},
            onSelectFavorites = {},
            onSelectMyLeagues = {},
            onOpenCompetitions = {},
            onOpenSettings = {}
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Preview(name = "ControlCenterSheet - Dark", widthDp = 390, heightDp = 760, showBackground = true)
@Composable
private fun UlamaControlCenterSheetDarkPreview() {
    UlamaTheme(darkTheme = true) {
        UlamaControlCenterSheet(
            selectedLeague = League.LIGA_MX,
            selectedFilter = TemporalFilter.UPCOMING,
            onFilterSelected = {},
            onSelectFavorites = {},
            onSelectMyLeagues = {},
            onOpenCompetitions = {},
            onOpenSettings = {}
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}
