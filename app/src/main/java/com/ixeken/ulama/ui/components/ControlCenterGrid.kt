package com.ixeken.ulama.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ixeken.ulama.R
import com.ixeken.ulama.core.model.CONTROL_CENTER_GRID_COLUMNS
import com.ixeken.ulama.core.model.ControlCenterBuiltinTile
import com.ixeken.ulama.core.model.ControlCenterTileConfig
import com.ixeken.ulama.core.model.ControlCenterTileKind
import com.ixeken.ulama.core.model.ControlCenterTileSize
import com.ixeken.ulama.core.model.League
import com.ixeken.ulama.core.model.extractControlCenterLeagueCode
import com.ixeken.ulama.core.model.resolveControlCenterPlacements
import com.ixeken.ulama.ui.theme.UlamaTheme
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Instantanea inmutable del estado activo necesario para renderizar bloques del Centro de control
 * sin acoplar la cuadricula a ViewModels ni repositorios.
 */
@Immutable
data class ControlCenterRuntimeState(
    val selectedLeague: League,
    val myLeagueCodes: Set<String> = emptySet(),
    val isDarkActive: Boolean = false,
    val isExpressiveMotion: Boolean = true,
    val isDataSaverEnabled: Boolean = false,
    val isAutoFollowEnabled: Boolean = false
)

/**
 * Metadatos resueltos de presentacion para un bloque concreto en la cuadricula o el catalogo.
 */
@Immutable
internal data class ControlCenterTileSpec(
    val id: String,
    val title: String,
    val subtitle: String?,
    @param:DrawableRes val iconRes: Int?,
    val league: League?,
    val kind: ControlCenterTileKind,
    val isActive: Boolean,
    val isProtected: Boolean
)

/**
 * Resuelve los recursos localizados y estado visual de cualquier bloque integrado o liga favorita.
 * Se comparte entre [ControlCenterEditableGrid] y [ControlCenterCatalogView] para evitar divergencias.
 */
@Composable
internal fun resolveControlCenterTileSpec(
    tileId: String,
    state: ControlCenterRuntimeState
): ControlCenterTileSpec? {
    val builtin = ControlCenterBuiltinTile.fromId(tileId)
    if (builtin != null) {
        return when (builtin) {
            ControlCenterBuiltinTile.FAVORITES -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.league_favorites),
                subtitle = if (state.selectedLeague == League.FAVORITES) {
                    stringResource(R.string.control_center_state_active)
                } else {
                    null
                },
                iconRes = R.drawable.ic_star,
                league = null,
                kind = builtin.kind,
                isActive = state.selectedLeague == League.FAVORITES,
                isProtected = true
            )
            ControlCenterBuiltinTile.MY_LEAGUES -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.league_my_leagues),
                subtitle = if (state.selectedLeague == League.MY_LEAGUES) {
                    stringResource(R.string.control_center_state_active)
                } else {
                    null
                },
                iconRes = R.drawable.ic_trophy,
                league = null,
                kind = builtin.kind,
                isActive = state.selectedLeague == League.MY_LEAGUES,
                isProtected = true
            )
            ControlCenterBuiltinTile.COMPETITIONS -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.competitions_title),
                subtitle = null,
                iconRes = R.drawable.ic_public,
                league = null,
                kind = builtin.kind,
                isActive = false,
                isProtected = true
            )
            ControlCenterBuiltinTile.SETTINGS -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.settings_title),
                subtitle = null,
                iconRes = R.drawable.ic_settings,
                league = null,
                kind = builtin.kind,
                isActive = false,
                isProtected = true
            )
            ControlCenterBuiltinTile.APPEARANCE -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.settings_section_appearance),
                subtitle = null,
                iconRes = R.drawable.ic_palette,
                league = null,
                kind = builtin.kind,
                isActive = false,
                isProtected = false
            )
            ControlCenterBuiltinTile.LANGUAGE -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.settings_section_language),
                subtitle = null,
                iconRes = R.drawable.ic_language,
                league = null,
                kind = builtin.kind,
                isActive = false,
                isProtected = false
            )
            ControlCenterBuiltinTile.NOTIFICATIONS -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.settings_section_notifications),
                subtitle = null,
                iconRes = R.drawable.ic_notifications,
                league = null,
                kind = builtin.kind,
                isActive = false,
                isProtected = false
            )
            ControlCenterBuiltinTile.PERMISSIONS -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.settings_section_permissions),
                subtitle = null,
                iconRes = R.drawable.ic_security,
                league = null,
                kind = builtin.kind,
                isActive = false,
                isProtected = false
            )
            ControlCenterBuiltinTile.ABOUT -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.settings_section_about),
                subtitle = null,
                iconRes = R.drawable.ic_info,
                league = null,
                kind = builtin.kind,
                isActive = false,
                isProtected = false
            )
            ControlCenterBuiltinTile.DARK_MODE -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.control_center_tile_dark_mode),
                subtitle = stringResource(
                    if (state.isDarkActive) R.string.control_center_state_dark
                    else R.string.control_center_state_light
                ),
                iconRes = R.drawable.ic_dark_mode,
                league = null,
                kind = builtin.kind,
                isActive = state.isDarkActive,
                isProtected = false
            )
            ControlCenterBuiltinTile.MOTION_EXPRESSIVE -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.control_center_tile_motion),
                subtitle = stringResource(
                    if (state.isExpressiveMotion) R.string.settings_motion_expressive
                    else R.string.settings_motion_standard
                ),
                iconRes = R.drawable.ic_animation,
                league = null,
                kind = builtin.kind,
                isActive = state.isExpressiveMotion,
                isProtected = false
            )
            ControlCenterBuiltinTile.DATA_SAVER -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.control_center_tile_data_saver),
                subtitle = stringResource(
                    if (state.isDataSaverEnabled) R.string.control_center_state_on
                    else R.string.control_center_state_off
                ),
                iconRes = R.drawable.ic_data_saver_on,
                league = null,
                kind = builtin.kind,
                isActive = state.isDataSaverEnabled,
                isProtected = false
            )
            ControlCenterBuiltinTile.AUTO_FOLLOW -> ControlCenterTileSpec(
                id = tileId,
                title = stringResource(R.string.control_center_tile_auto_follow),
                subtitle = stringResource(
                    if (state.isAutoFollowEnabled) R.string.control_center_state_on
                    else R.string.control_center_state_off
                ),
                iconRes = R.drawable.ic_notifications_active,
                league = null,
                kind = builtin.kind,
                isActive = state.isAutoFollowEnabled,
                isProtected = false
            )
        }
    }

    val leagueCode = extractControlCenterLeagueCode(tileId) ?: return null
    val league = League.entries.firstOrNull { it.code == leagueCode && !it.isVirtual } ?: return null
    val isActive = state.selectedLeague == league
    return ControlCenterTileSpec(
        id = tileId,
        title = stringResource(league.nameRes),
        subtitle = stringResource(
            if (isActive) R.string.control_center_state_active
            else R.string.control_center_state_league
        ),
        iconRes = null,
        league = league,
        kind = ControlCenterTileKind.LEAGUE,
        isActive = isActive,
        isProtected = false
    )
}

/**
 * Cuadricula dinamica de cuatro columnas basada en [Layout] puro con interpolacion elastica
 * de tamano y posicion al redimensionar o reordenar bloques.
 */
@Composable
internal fun ControlCenterEditableGrid(
    tiles: List<ControlCenterTileConfig>,
    runtimeState: ControlCenterRuntimeState,
    onTileClick: (String) -> Unit,
    isEditing: Boolean = false,
    onReorderTile: (fromIndex: Int, toIndex: Int) -> Unit = { _, _ -> },
    onResizeTile: (tileId: String, newSize: ControlCenterTileSize) -> Unit = { _, _ -> },
    onRemoveTileClick: (tileId: String) -> Unit = {},
    animateEntries: Boolean = false,
    entryKey: Any = Unit,
    modifier: Modifier = Modifier
) {
    if (tiles.isEmpty()) {
        Surface(
            shape = UlamaTheme.shapes.card,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.extraSmall),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(UlamaTheme.spacing.large)
            ) {
                Text(
                    text = stringResource(R.string.control_center_empty_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.control_center_empty_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val motion = UlamaTheme.motion
    val gridLayout = remember(tiles) {
        resolveControlCenterPlacements(tiles, columns = CONTROL_CENTER_GRID_COLUMNS)
    }
    val cellHeight = UlamaTheme.dimensions.controlCenterCellHeight
    val gap = UlamaTheme.spacing.small
    val density = LocalDensity.current
    val gapPxFloat = with(density) { gap.toPx() }
    val cellHeightPxFloat = with(density) { cellHeight.toPx() }

    // Ranuras tonales gruesas y translucidas sin lineas punteadas para el modo edicion.
    val slotFillColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)
    val slotStrokeColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)
    val slotStrokePx = with(density) { 2.dp.toPx() }

    // Altura animada suavemente al pasar entre filas (por ejemplo de 1x2 a 2x2 o 1x4).
    val targetTotalHeightPx = if (gridLayout.rowCount > 0) {
        (cellHeightPxFloat * gridLayout.rowCount + gapPxFloat * (gridLayout.rowCount - 1)).roundToInt()
    } else {
        0
    }
    val animatedTotalHeightPx by animateIntAsState(
        targetValue = targetTotalHeightPx,
        animationSpec = motion.spatialSpec(),
        label = "ControlCenterGridHeight"
    )

    val tileBounds = remember { mutableStateMapOf<String, Rect>() }
    var draggingId by remember(isEditing) { mutableStateOf<String?>(null) }
    var hoveredTargetId by remember(isEditing) { mutableStateOf<String?>(null) }
    var dragOffset by remember(isEditing) { mutableStateOf(Offset.Zero) }
    val haptics = LocalHapticFeedback.current

    // Coordenadas logicas animadas por bloque para evitar saltos rigidos al redimensionar o mover.
    val animatedCoords = gridLayout.placements.associate { placement ->
        val id = placement.config.id
        val animCol by animateFloatAsState(
            targetValue = placement.column.toFloat(),
            animationSpec = motion.spatialSpec(),
            label = "cc_col_$id"
        )
        val animRow by animateFloatAsState(
            targetValue = placement.row.toFloat(),
            animationSpec = motion.spatialSpec(),
            label = "cc_row_$id"
        )
        val animColSpan by animateFloatAsState(
            targetValue = placement.colSpan.toFloat(),
            animationSpec = motion.spatialSpec(),
            label = "cc_colSpan_$id"
        )
        val animRowSpan by animateFloatAsState(
            targetValue = placement.rowSpan.toFloat(),
            animationSpec = motion.spatialSpec(),
            label = "cc_rowSpan_$id"
        )
        id to floatArrayOf(animCol, animRow, animColSpan, animRowSpan)
    }

    Layout(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (!isEditing) return@drawBehind
                val cellWidthPx = ((size.width - gapPxFloat * (CONTROL_CENTER_GRID_COLUMNS - 1)) /
                    CONTROL_CENTER_GRID_COLUMNS.toFloat()).coerceAtLeast(1f)
                val rows = maxOf(gridLayout.rowCount, 1)
                for (r in 0 until rows) {
                    for (c in 0 until CONTROL_CENTER_GRID_COLUMNS) {
                        val left = c * (cellWidthPx + gapPxFloat)
                        val top = r * (cellHeightPxFloat + gapPxFloat)
                        drawRoundRect(
                            color = slotFillColor,
                            topLeft = Offset(left, top),
                            size = Size(cellWidthPx, cellHeightPxFloat),
                            cornerRadius = CornerRadius(cellHeightPxFloat / 2f)
                        )
                        drawRoundRect(
                            color = slotStrokeColor,
                            topLeft = Offset(left + slotStrokePx / 2f, top + slotStrokePx / 2f),
                            size = Size(cellWidthPx - slotStrokePx, cellHeightPxFloat - slotStrokePx),
                            cornerRadius = CornerRadius(cellHeightPxFloat / 2f),
                            style = Stroke(width = slotStrokePx)
                        )
                    }
                }
            },
        content = {
            gridLayout.placements.forEachIndexed { index, placement ->
                val tileId = placement.config.id
                key(tileId) {
                    val spec = resolveControlCenterTileSpec(
                        tileId = tileId,
                        state = runtimeState
                    )
                    if (spec != null) {
                        val isDragged = draggingId == tileId
                        val isDropTarget = hoveredTargetId == tileId && draggingId != null && !isDragged
                        val dragModifier = if (isEditing) {
                            Modifier
                                .zIndex(if (isDragged) 10f else 0f)
                                .graphicsLayer {
                                    if (isDragged) {
                                        translationX = dragOffset.x
                                        translationY = dragOffset.y
                                        scaleX = 1.04f
                                        scaleY = 1.04f
                                        alpha = 0.94f
                                    }
                                }
                                .pointerInput(tileId, tiles) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggingId = tileId
                                            dragOffset = Offset.Zero
                                            hoveredTargetId = null
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                            val origin = tileBounds[tileId] ?: return@detectDragGestures
                                            val center = origin.center + dragOffset
                                            val target = tileBounds.entries.firstOrNull { (id, rect) ->
                                                id != tileId && rect.contains(center)
                                            }?.key
                                            if (target != hoveredTargetId) {
                                                hoveredTargetId = target
                                                if (target != null) {
                                                    haptics.performHapticFeedback(
                                                        HapticFeedbackType.TextHandleMove
                                                    )
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            val target = hoveredTargetId
                                            if (target != null) {
                                                val fromIdx = tiles.indexOfFirst { it.id == tileId }
                                                val toIdx = tiles.indexOfFirst { it.id == target }
                                                if (fromIdx != -1 && toIdx != -1 && fromIdx != toIdx) {
                                                    onReorderTile(fromIdx, toIdx)
                                                }
                                            }
                                            draggingId = null
                                            hoveredTargetId = null
                                            dragOffset = Offset.Zero
                                        },
                                        onDragCancel = {
                                            draggingId = null
                                            hoveredTargetId = null
                                            dragOffset = Offset.Zero
                                        }
                                    )
                                }
                        } else {
                            Modifier
                        }

                        val entryModifier = if (animateEntries && !isEditing) {
                            Modifier.animateListEntry(
                                index = index,
                                key = "${entryKey}_${spec.id}"
                            )
                        } else {
                            Modifier
                        }

                        ControlCenterTileCard(
                            spec = spec,
                            size = placement.config.size,
                            isEditing = isEditing,
                            isDropTarget = isDropTarget,
                            onClick = { onTileClick(spec.id) },
                            onRemoveClick = { onRemoveTileClick(spec.id) },
                            onResizeTo = { nextSize -> onResizeTile(spec.id, nextSize) },
                            modifier = entryModifier.then(dragModifier)
                        )
                    } else {
                        Box(modifier = Modifier)
                    }
                }
            }
        }
    ) { measurables, constraints ->
        val totalWidth = constraints.maxWidth
        val cellWidthPx = ((totalWidth - gapPxFloat * (CONTROL_CENTER_GRID_COLUMNS - 1)) /
            CONTROL_CENTER_GRID_COLUMNS.toFloat()).coerceAtLeast(1f)

        val placeables = measurables.mapIndexed { index, measurable ->
            val placement = gridLayout.placements[index]
            val coords = animatedCoords[placement.config.id]
            val colSpan = coords?.get(2) ?: placement.colSpan.toFloat()
            val rowSpan = coords?.get(3) ?: placement.rowSpan.toFloat()

            val itemWidth = (cellWidthPx * colSpan + gapPxFloat * (colSpan - 1f))
                .roundToInt()
                .coerceAtLeast(1)
            val itemHeight = (cellHeightPxFloat * rowSpan + gapPxFloat * (rowSpan - 1f))
                .roundToInt()
                .coerceAtLeast(1)
            measurable.measure(Constraints.fixed(itemWidth, itemHeight))
        }

        val layoutHeight = maxOf(animatedTotalHeightPx, targetTotalHeightPx.coerceAtMost(animatedTotalHeightPx)).coerceAtLeast(0)

        layout(totalWidth, layoutHeight) {
            val activeIds = mutableSetOf<String>()
            placeables.forEachIndexed { index, placeable ->
                val placement = gridLayout.placements[index]
                val coords = animatedCoords[placement.config.id]
                val col = coords?.get(0) ?: placement.column.toFloat()
                val row = coords?.get(1) ?: placement.row.toFloat()

                val x = (col * (cellWidthPx + gapPxFloat)).roundToInt()
                val y = (row * (cellHeightPxFloat + gapPxFloat)).roundToInt()
                activeIds.add(placement.config.id)
                tileBounds[placement.config.id] = Rect(
                    offset = Offset(x.toFloat(), y.toFloat()),
                    size = Size(placeable.width.toFloat(), placeable.height.toFloat())
                )
                placeable.placeRelative(x, y)
            }
            tileBounds.keys.retainAll(activeIds)
        }
    }
}

/**
 * Superficie individual del bloque en la cuadricula. Solo el propio bloque es contenedor;
 * ningun icono o escudo lleva circulo o fondo adicional detras.
 */
@Composable
private fun ControlCenterTileCard(
    spec: ControlCenterTileSpec,
    size: ControlCenterTileSize,
    isEditing: Boolean,
    isDropTarget: Boolean,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onResizeTo: (ControlCenterTileSize) -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val motion = UlamaTheme.motion
    val shape = when (size) {
        ControlCenterTileSize.TWO_BY_TWO -> UlamaTheme.shapes.card
        ControlCenterTileSize.ONE_BY_ONE,
        ControlCenterTileSize.ONE_BY_TWO,
        ControlCenterTileSize.ONE_BY_FOUR -> CircleShape
    }

    val targetContainer = if (spec.isActive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val targetContent = if (spec.isActive) {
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
    val useDarkCrest = containerColor.luminance() < 0.5f

    Box(modifier = modifier.fillMaxSize()) {
        Surface(
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            modifier = Modifier
                .fillMaxSize()
                .defaultMinSize(minHeight = UlamaTheme.dimensions.minTouchTarget)
                .then(
                    if (isDropTarget) {
                        Modifier.border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = shape
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (!isEditing) {
                        Modifier
                            .bounceClick(interactionSource = interactionSource, motion = motion)
                            .clip(shape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(),
                                onClick = onClick
                            )
                    } else {
                        Modifier.clip(shape)
                    }
                )
                .semantics {
                    role = Role.Button
                    contentDescription = if (spec.subtitle != null) {
                        "${spec.title}, ${spec.subtitle}"
                    } else {
                        spec.title
                    }
                }
        ) {
            when (size) {
                ControlCenterTileSize.ONE_BY_ONE -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        ControlCenterTileGlyph(
                            spec = spec,
                            tint = contentColor,
                            useDarkCrest = useDarkCrest,
                            glyphSize = UlamaTheme.dimensions.iconNormal
                        )
                    }
                }

                ControlCenterTileSize.ONE_BY_TWO -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.small),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = UlamaTheme.spacing.medium)
                    ) {
                        ControlCenterTileGlyph(
                            spec = spec,
                            tint = contentColor,
                            useDarkCrest = useDarkCrest,
                            glyphSize = UlamaTheme.dimensions.iconMedium
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = spec.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (spec.subtitle != null) {
                                Text(
                                    text = spec.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = contentColor.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                ControlCenterTileSize.ONE_BY_FOUR -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = UlamaTheme.spacing.normal)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(UlamaTheme.spacing.medium),
                            modifier = Modifier.weight(1f)
                        ) {
                            ControlCenterTileGlyph(
                                spec = spec,
                                tint = contentColor,
                                useDarkCrest = useDarkCrest,
                                glyphSize = UlamaTheme.dimensions.iconNormal
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = spec.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (spec.subtitle != null) {
                                    Text(
                                        text = spec.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = contentColor.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (!isEditing && spec.kind != ControlCenterTileKind.SHORTCUT) {
                            Spacer(modifier = Modifier.width(UlamaTheme.spacing.small))
                            ControlCenterTrailingBadge(spec = spec, contentColor = contentColor)
                        }
                    }
                }

                ControlCenterTileSize.TWO_BY_TWO -> {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(UlamaTheme.spacing.normal)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ControlCenterTileGlyph(
                                spec = spec,
                                tint = contentColor,
                                useDarkCrest = useDarkCrest,
                                glyphSize = UlamaTheme.dimensions.leagueLogoList
                            )
                            if (!isEditing && spec.kind != ControlCenterTileKind.SHORTCUT) {
                                ControlCenterTrailingBadge(spec = spec, contentColor = contentColor)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = spec.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = contentColor,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (spec.subtitle != null) {
                                Text(
                                    text = spec.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = contentColor.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isEditing) {
            // Se posiciona fuera del contorno recortado del bloque para evitar que la insignia '-' se corte.
            ControlCenterRemoveBadge(
                tileTitle = spec.title,
                onClick = onRemoveClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(-4.dp.roundToPx(), -4.dp.roundToPx()) }
            )
            ControlCenterResizeArcHandle(
                tileTitle = spec.title,
                currentSize = size,
                handleColor = if (spec.isActive) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                onResizeTo = onResizeTo,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

/**
 * Insignia circular superior izquierda estilo Samsung para retirar el bloque hacia el catalogo.
 * No recorta su propia area tactil con CircleShape para evitar mordidas en el borde de la insignia.
 */
@Composable
private fun ControlCenterRemoveBadge(
    tileTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeSize = UlamaTheme.dimensions.controlCenterRemoveBadgeSize
    val badgeBg = MaterialTheme.colorScheme.onSurface
    val borderCol = MaterialTheme.colorScheme.surfaceContainerLow
    val minusCol = MaterialTheme.colorScheme.error
    val description = stringResource(R.string.cd_control_center_remove_tile, tileTitle)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(badgeSize + 8.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 18.dp),
                onClick = onClick
            )
            .semantics {
                role = Role.Button
                contentDescription = description
            }
    ) {
        Canvas(modifier = Modifier.size(badgeSize)) {
            val radius = this.size.minDimension / 2f
            drawCircle(color = borderCol, radius = radius)
            drawCircle(color = badgeBg, radius = radius - 2.dp.toPx())
            val barWidth = this.size.width * 0.46f
            val barHeight = 2.5.dp.toPx()
            drawRoundRect(
                color = minusCol,
                topLeft = Offset(
                    x = (this.size.width - barWidth) / 2f,
                    y = (this.size.height - barHeight) / 2f
                ),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barHeight / 2f)
            )
        }
    }
}

/**
 * Arco curvo inferior derecho estilo Samsung One UI.
 * Permite arrastrar para cambiar de tamano en vivo o tocar una vez como alternativa accesible.
 */
@Composable
private fun ControlCenterResizeArcHandle(
    tileTitle: String,
    currentSize: ControlCenterTileSize,
    handleColor: Color,
    onResizeTo: (ControlCenterTileSize) -> Unit,
    modifier: Modifier = Modifier
) {
    val strokeWidth = UlamaTheme.dimensions.controlCenterResizeHandleStroke + 0.5.dp
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val description = stringResource(
        R.string.cd_control_center_resize_tile,
        tileTitle,
        currentSize.code
    )

    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = modifier
            .size(38.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 20.dp),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onResizeTo(currentSize.next())
                }
            )
            .pointerInput(currentSize) {
                val expandThresholdPx = with(density) { 40.dp.toPx() }
                val wideThresholdPx = with(density) { 104.dp.toPx() }
                val shrinkThresholdPx = with(density) { 40.dp.toPx() }
                val minDragPx = with(density) { 16.dp.toPx() }

                var totalDrag = Offset.Zero
                var lastApplied = currentSize
                var didDrag = false

                detectDragGestures(
                    onDragStart = {
                        totalDrag = Offset.Zero
                        lastApplied = currentSize
                        didDrag = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDrag += dragAmount
                        if (hypot(totalDrag.x, totalDrag.y) < minDragPx) return@detectDragGestures
                        didDrag = true

                        val next = resolveResizedTileSize(
                            startSize = currentSize,
                            dx = totalDrag.x,
                            dy = totalDrag.y,
                            expandThresholdPx = expandThresholdPx,
                            wideThresholdPx = wideThresholdPx,
                            shrinkThresholdPx = shrinkThresholdPx
                        )
                        if (next != lastApplied) {
                            lastApplied = next
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onResizeTo(next)
                        }
                    },
                    onDragEnd = {
                        if (!didDrag) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onResizeTo(currentSize.next())
                        }
                    }
                )
            }
            .semantics {
                role = Role.Button
                contentDescription = description
            }
    ) {
        Canvas(modifier = Modifier.size(24.dp).padding(2.dp)) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = handleColor,
                startAngle = 8f,
                sweepAngle = 74f,
                useCenter = false,
                topLeft = Offset(-size.width * 0.48f, -size.height * 0.48f),
                size = Size(size.width * 1.42f, size.height * 1.42f),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
    }
}

private fun resolveResizedTileSize(
    startSize: ControlCenterTileSize,
    dx: Float,
    dy: Float,
    expandThresholdPx: Float,
    wideThresholdPx: Float,
    shrinkThresholdPx: Float
): ControlCenterTileSize = when {
    dy > expandThresholdPx -> ControlCenterTileSize.TWO_BY_TWO
    dx > wideThresholdPx -> ControlCenterTileSize.ONE_BY_FOUR
    dx > expandThresholdPx -> when (startSize) {
        ControlCenterTileSize.ONE_BY_ONE -> ControlCenterTileSize.ONE_BY_TWO
        ControlCenterTileSize.ONE_BY_TWO -> ControlCenterTileSize.ONE_BY_FOUR
        ControlCenterTileSize.ONE_BY_FOUR -> ControlCenterTileSize.ONE_BY_FOUR
        ControlCenterTileSize.TWO_BY_TWO -> ControlCenterTileSize.ONE_BY_FOUR
    }
    dx < -shrinkThresholdPx && abs(dx) >= abs(dy) -> when (startSize) {
        ControlCenterTileSize.ONE_BY_FOUR -> ControlCenterTileSize.ONE_BY_TWO
        ControlCenterTileSize.TWO_BY_TWO -> ControlCenterTileSize.ONE_BY_TWO
        ControlCenterTileSize.ONE_BY_TWO -> ControlCenterTileSize.ONE_BY_ONE
        ControlCenterTileSize.ONE_BY_ONE -> ControlCenterTileSize.ONE_BY_ONE
    }
    dy < -shrinkThresholdPx && startSize == ControlCenterTileSize.TWO_BY_TWO -> {
        ControlCenterTileSize.ONE_BY_TWO
    }
    else -> startSize
}

/**
 * Renderiza el glifo o escudo directamente sobre la superficie del bloque sin circulo de fondo.
 */
@Composable
internal fun ControlCenterTileGlyph(
    spec: ControlCenterTileSpec,
    tint: Color,
    useDarkCrest: Boolean,
    glyphSize: Dp,
    modifier: Modifier = Modifier
) {
    if (spec.league != null) {
        LeagueCrestImage(
            logoUrl = spec.league.getLogoUrl(useDarkCrest),
            logoRes = spec.league.getLogoRes(useDarkCrest),
            contentDescription = null,
            modifier = modifier.size(glyphSize)
        )
    } else if (spec.iconRes != null) {
        Icon(
            painter = painterResource(spec.iconRes),
            contentDescription = null,
            tint = tint,
            modifier = modifier
                .size(glyphSize)
                .then(
                    if (spec.kind == ControlCenterTileKind.TOGGLE) {
                        Modifier.iconPop(trigger = spec.isActive)
                    } else {
                        Modifier
                    }
                )
        )
    }
}

/**
 * Indicador lateral minimalista en tamanos 1x4 y 2x2 para interruptores y ligas activas.
 * Los accesos directos omiten cualquier chevron para conservar limpieza visual.
 */
@Composable
private fun ControlCenterTrailingBadge(
    spec: ControlCenterTileSpec,
    contentColor: Color
) {
    when (spec.kind) {
        ControlCenterTileKind.SHORTCUT -> Unit
        ControlCenterTileKind.TOGGLE -> {
            Box(
                contentAlignment = if (spec.isActive) Alignment.CenterEnd else Alignment.CenterStart,
                modifier = Modifier
                    .size(width = 36.dp, height = 20.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = if (spec.isActive) 0.26f else 0.16f))
                    .padding(horizontal = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(contentColor)
                )
            }
        }
        ControlCenterTileKind.LEAGUE -> {
            if (spec.isActive) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(UlamaTheme.dimensions.iconMedium)
                )
            }
        }
    }
}
