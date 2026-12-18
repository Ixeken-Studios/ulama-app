package com.ixeken.ulama.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.ControlCenterBuiltinTile
import com.ixeken.ulama.core.model.ControlCenterTileConfig
import com.ixeken.ulama.core.model.ControlCenterTileSize
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.TemporalFilter
import com.ixeken.ulama.core.model.defaultControlCenterTiles
import com.ixeken.ulama.core.model.isProtectedControlCenterTile
import com.ixeken.ulama.ui.theme.UlamaTheme
import kotlinx.coroutines.launch

/**
 * Modos internos del panel del Centro de control compartidos entre el BottomSheet y el panel lateral.
 */
private enum class ControlCenterPanelMode {
    NORMAL,
    EDIT,
    CATALOG
}

/**
 * Contenedor persistente de navegacion estilo centro de control sobre [BottomSheetScaffold].
 * Mantiene [TemporalFilterTabs] en la franja asomada y ofrece una cuadricula editable de cuatro
 * columnas con reordenamiento, redimensionamiento por arco curvo y catalogo categorizado.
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
    tiles: List<ControlCenterTileConfig> = defaultControlCenterTiles(),
    runtimeState: ControlCenterRuntimeState = ControlCenterRuntimeState(selectedLeague = selectedLeague),
    onTileClick: ((String) -> Unit)? = null,
    onTilesChanged: (List<ControlCenterTileConfig>) -> Unit = {},
    onResetTiles: () -> Unit = {},
    horizontalContentPadding: Dp = UlamaTheme.spacing.screenHorizontalCompact,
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

    var panelMode by remember { mutableStateOf(ControlCenterPanelMode.NORMAL) }
    var pendingRemovalTileId by remember { mutableStateOf<String?>(null) }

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

    // Al colapsar manualmente la hoja se cierra el modo edicion para evitar estados huerfanos.
    LaunchedEffect(isCurrentlyExpanded) {
        if (!isCurrentlyExpanded && panelMode != ControlCenterPanelMode.NORMAL) {
            panelMode = ControlCenterPanelMode.NORMAL
        }
    }

    val collapseSheet: () -> Unit = {
        panelMode = ControlCenterPanelMode.NORMAL
        coroutineScope.launch { sheetState.partialExpand() }
    }
    val toggleSheet: () -> Unit = {
        coroutineScope.launch {
            when (sheetState.currentValue) {
                SheetValue.Expanded -> {
                    panelMode = ControlCenterPanelMode.NORMAL
                    sheetState.partialExpand()
                }
                SheetValue.PartiallyExpanded,
                SheetValue.Hidden -> sheetState.expand()
            }
        }
    }

    BackHandler(enabled = isCurrentlyExpanded || panelMode != ControlCenterPanelMode.NORMAL) {
        when (panelMode) {
            ControlCenterPanelMode.CATALOG -> panelMode = ControlCenterPanelMode.EDIT
            ControlCenterPanelMode.EDIT -> panelMode = ControlCenterPanelMode.NORMAL
            ControlCenterPanelMode.NORMAL -> collapseSheet()
        }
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
                    .padding(horizontal = horizontalContentPadding)
            ) {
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

                val effectiveTileClick: (String) -> Unit = { tileId ->
                    if (onTileClick != null) {
                        onTileClick(tileId)
                    } else {
                        when (ControlCenterBuiltinTile.fromId(tileId)) {
                            ControlCenterBuiltinTile.FAVORITES -> onSelectFavorites()
                            ControlCenterBuiltinTile.MY_LEAGUES -> onSelectMyLeagues()
                            ControlCenterBuiltinTile.COMPETITIONS -> onOpenCompetitions()
                            ControlCenterBuiltinTile.SETTINGS -> onOpenSettings()
                            else -> Unit
                        }
                    }
                    // Los interruptores permanecen abiertos para alternar varios ajustes seguidos.
                    if (ControlCenterBuiltinTile.fromId(tileId)?.kind !=
                        com.ixeken.ulama.core.model.ControlCenterTileKind.TOGGLE
                    ) {
                        collapseSheet()
                    }
                }

                ControlCenterPanelBody(
                    panelMode = panelMode,
                    tiles = tiles,
                    runtimeState = runtimeState,
                    onModeChange = { nextMode ->
                        panelMode = nextMode
                        if (nextMode != ControlCenterPanelMode.NORMAL && !isCurrentlyExpanded) {
                            coroutineScope.launch { sheetState.expand() }
                        }
                    },
                    onTileClick = effectiveTileClick,
                    onTilesChanged = onTilesChanged,
                    onResetTiles = onResetTiles,
                    onRequestRemove = { tileId ->
                        if (isProtectedControlCenterTile(tileId)) {
                            pendingRemovalTileId = tileId
                        } else {
                            onTilesChanged(tiles.filterNot { it.id == tileId })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = UlamaTheme.dimensions.maxContentWidth)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = UlamaTheme.spacing.normal)
                )
            }
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                content(innerPadding)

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

    ControlCenterConfirmRemoveDialog(
        tileId = pendingRemovalTileId,
        runtimeState = runtimeState,
        onConfirm = { id ->
            onTilesChanged(tiles.filterNot { it.id == id })
            pendingRemovalTileId = null
        },
        onDismiss = { pendingRemovalTileId = null }
    )
}

/**
 * Cabecera superior compacta y colapsable para el modo Centro de control.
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
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
        title = {
            AnimatedContent(
                targetState = selectedLeague,
                contentAlignment = Alignment.Center,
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
 * Comparte [ControlCenterPanelBody], edicion y catalogo con el BottomSheet para mantener paridad.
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
    tiles: List<ControlCenterTileConfig> = defaultControlCenterTiles(),
    runtimeState: ControlCenterRuntimeState = ControlCenterRuntimeState(selectedLeague = selectedLeague),
    onTileClick: ((String) -> Unit)? = null,
    onTilesChanged: (List<ControlCenterTileConfig>) -> Unit = {},
    onResetTiles: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val motion = UlamaTheme.motion
    var panelMode by remember { mutableStateOf(ControlCenterPanelMode.NORMAL) }
    var pendingRemovalTileId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(visible) {
        if (!visible) {
            panelMode = ControlCenterPanelMode.NORMAL
            pendingRemovalTileId = null
        }
    }

    BackHandler(enabled = visible && panelMode != ControlCenterPanelMode.NORMAL) {
        panelMode = when (panelMode) {
            ControlCenterPanelMode.CATALOG -> ControlCenterPanelMode.EDIT
            ControlCenterPanelMode.EDIT -> ControlCenterPanelMode.NORMAL
            ControlCenterPanelMode.NORMAL -> ControlCenterPanelMode.NORMAL
        }
    }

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
                .widthIn(max = UlamaTheme.dimensions.controlCenterSidePanelWideWidth)
                .fillMaxWidth()
        ) {
            val effectiveTileClick: (String) -> Unit = { tileId ->
                if (onTileClick != null) {
                    onTileClick(tileId)
                } else {
                    when (ControlCenterBuiltinTile.fromId(tileId)) {
                        ControlCenterBuiltinTile.FAVORITES -> onSelectFavorites()
                        ControlCenterBuiltinTile.MY_LEAGUES -> onSelectMyLeagues()
                        ControlCenterBuiltinTile.COMPETITIONS -> onOpenCompetitions()
                        ControlCenterBuiltinTile.SETTINGS -> onOpenSettings()
                        else -> Unit
                    }
                }
                if (ControlCenterBuiltinTile.fromId(tileId)?.kind !=
                    com.ixeken.ulama.core.model.ControlCenterTileKind.TOGGLE
                ) {
                    onDismiss()
                }
            }

            ControlCenterPanelBody(
                panelMode = panelMode,
                tiles = tiles,
                runtimeState = runtimeState,
                animateEntries = true,
                entryKey = visible,
                onModeChange = { panelMode = it },
                onTileClick = effectiveTileClick,
                onTilesChanged = onTilesChanged,
                onResetTiles = onResetTiles,
                onRequestRemove = { tileId ->
                    if (isProtectedControlCenterTile(tileId)) {
                        pendingRemovalTileId = tileId
                    } else {
                        onTilesChanged(tiles.filterNot { it.id == tileId })
                    }
                },
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(UlamaTheme.spacing.cardPadding)
            )
        }
    }

    ControlCenterConfirmRemoveDialog(
        tileId = pendingRemovalTileId,
        runtimeState = runtimeState,
        onConfirm = { id ->
            onTilesChanged(tiles.filterNot { it.id == id })
            pendingRemovalTileId = null
        },
        onDismiss = { pendingRemovalTileId = null }
    )
}

/**
 * Cuerpo compartido del Centro de control que alterna suavemente entre Normal, Edicion y Catalogo.
 */
@Composable
private fun ControlCenterPanelBody(
    panelMode: ControlCenterPanelMode,
    tiles: List<ControlCenterTileConfig>,
    runtimeState: ControlCenterRuntimeState,
    onModeChange: (ControlCenterPanelMode) -> Unit,
    onTileClick: (String) -> Unit,
    onTilesChanged: (List<ControlCenterTileConfig>) -> Unit,
    onResetTiles: () -> Unit,
    onRequestRemove: (String) -> Unit,
    animateEntries: Boolean = false,
    entryKey: Any = Unit,
    modifier: Modifier = Modifier
) {
    val motion = UlamaTheme.motion
    val activeIds = remember(tiles) { tiles.mapTo(mutableSetOf()) { it.id } }
    val totalAvailable = remember(runtimeState.myLeagueCodes) {
        ControlCenterBuiltinTile.entries.size +
            League.entries.count { !it.isVirtual && it.code in runtimeState.myLeagueCodes }
    }
    val addableCount = (totalAvailable - activeIds.size).coerceAtLeast(0)

    AnimatedContent(
        targetState = panelMode,
        transitionSpec = {
            (fadeIn(animationSpec = motion.effectsSpec()) togetherWith
                fadeOut(animationSpec = motion.effectsSpec()))
                .using(SizeTransform(clip = false) { _, _ -> motion.spatialSpec() })
        },
        label = "ControlCenterPanelMode",
        modifier = modifier
    ) { mode ->
        when (mode) {
            ControlCenterPanelMode.NORMAL -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.medium),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ControlCenterEditableGrid(
                        tiles = tiles,
                        runtimeState = runtimeState,
                        onTileClick = onTileClick,
                        animateEntries = animateEntries,
                        entryKey = entryKey,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ControlCenterEditFooterButton(
                            onClick = { onModeChange(ControlCenterPanelMode.EDIT) }
                        )
                    }
                }
            }

            ControlCenterPanelMode.EDIT -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.medium),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.control_center_edit_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ControlCenterEditableGrid(
                        tiles = tiles,
                        runtimeState = runtimeState,
                        onTileClick = {},
                        isEditing = true,
                        onReorderTile = { fromIndex, toIndex ->
                            val mutable = tiles.toMutableList()
                            if (fromIndex in mutable.indices && toIndex in mutable.indices) {
                                val moved = mutable.removeAt(fromIndex)
                                mutable.add(toIndex, moved)
                                onTilesChanged(mutable)
                            }
                        },
                        onResizeTile = { tileId, newSize ->
                            onTilesChanged(
                                tiles.map { tile ->
                                    if (tile.id == tileId) tile.copy(size = newSize) else tile
                                }
                            )
                        },
                        onRemoveTileClick = onRequestRemove,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Unica fila inferior compacta para ahorrar altura vertical: Reset izquierda, Add y Done derecha.
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ControlCenterPillAction(
                            label = stringResource(R.string.control_center_reset),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            onClick = onResetTiles
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val addLabel = if (addableCount > 0) {
                                "${stringResource(R.string.control_center_add_short)} ($addableCount)"
                            } else {
                                stringResource(R.string.control_center_add_short)
                            }
                            ControlCenterPillAction(
                                label = addLabel,
                                iconRes = R.drawable.ic_add,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                onClick = { onModeChange(ControlCenterPanelMode.CATALOG) }
                            )
                            ControlCenterPillAction(
                                label = stringResource(R.string.control_center_done),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                onClick = { onModeChange(ControlCenterPanelMode.NORMAL) }
                            )
                        }
                    }
                }
            }

            ControlCenterPanelMode.CATALOG -> {
                ControlCenterCatalogView(
                    activeTileIds = activeIds,
                    runtimeState = runtimeState,
                    onAddTile = { tileId, defaultSize ->
                        if (tileId !in activeIds) {
                            onTilesChanged(tiles + ControlCenterTileConfig(tileId, defaultSize))
                        }
                    },
                    onBackClick = { onModeChange(ControlCenterPanelMode.EDIT) }
                )
            }
        }
    }
}

/**
 * Dialogo de confirmacion Material 3 para proteger los cuatro accesos estandar ante retiros accidentales.
 */
@Composable
private fun ControlCenterConfirmRemoveDialog(
    tileId: String?,
    runtimeState: ControlCenterRuntimeState,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (tileId == null) return
    val spec = resolveControlCenterTileSpec(tileId = tileId, state = runtimeState) ?: return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.control_center_remove_dialog_title, spec.title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = stringResource(R.string.control_center_remove_dialog_body),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.control_center_remove_dialog_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(tileId) }) {
                Text(
                    text = stringResource(R.string.control_center_remove_dialog_confirm),
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun ControlCenterPillAction(
    label: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    iconRes: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .defaultMinSize(minHeight = UlamaTheme.dimensions.minTouchTarget)
            .bounceClick(interactionSource = interactionSource, motion = UlamaTheme.motion)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall),
            modifier = Modifier.padding(horizontal = UlamaTheme.spacing.medium)
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Boton limpio de edicion al pie del Centro de control sin divisores ni etiquetas de version.
 */
@Composable
private fun ControlCenterEditFooterButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ControlCenterPillAction(
        label = stringResource(R.string.control_center_edit),
        iconRes = R.drawable.ic_edit,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Tirador tactil accesible que permite alternar la altura del panel mediante toque o TalkBack.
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
